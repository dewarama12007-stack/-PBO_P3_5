package cineverse.katalog.view;

import cineverse.katalog.controller.ActionResult;
import cineverse.katalog.controller.KategoriGenreController;
import cineverse.katalog.model.KategoriGenre;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.BiConsumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings("serial")
public final class GenreCrudPanel extends JPanel {

    private final KategoriGenreController genreController;
    private final Runnable onDataChanged;
    private final BiConsumer<String, Boolean> onNotify;

    private int selectedGenreId = 0;
    private KategoriGenre loadedSnapshot = null;
    private String loadedOriginalKategori = null;
    private String selectedKategoriUtama = "Film Populer";
    private boolean suppressTableSelection = false;
    private final JLabel lblModeBadge = ModernUI.createBadge("MODE: TAMBAH GENRE", new Color(16, 185, 129, 48), ModernUI.EMERALD_BRIGHT);
    private final JLabel lblKpiGenres = new JLabel("0 Genre Aktif");
    private final JLabel lblKpiTitles = new JLabel("0 Judul Katalog");
    private final JLabel lblKpiBoxOffice = new JLabel("$0.0M");

    private final JTextField txtKode = ModernUI.createTextField(12, "FLM-05");
    private final JTextField txtNama = ModernUI.createTextField(18, "Contoh: Cyberpunk & Sci-Fi");
    private final ModernUI.FilterPillButton pillKatFilm = ModernUI.createFilterPill("Film Populer", ModernUI.WARNING_AMBER);
    private final ModernUI.FilterPillButton pillKatAnime = ModernUI.createFilterPill("Anime Populer", ModernUI.ANIME_PINK);
    private final JComboBox<String> cmbBatasUsia = new JComboBox<>(new String[]{
        "SU", "13+", "17+", "21+"
    });
    private final JTextArea txtDeskripsi = ModernUI.createTextArea(4, 18);

    private final JButton btnAdd = ModernUI.createSuccessButton("Simpan Baru");
    private final JButton btnUpdate = ModernUI.createWarningButton("Simpan Perubahan");
    private final JButton btnDelete = ModernUI.createDangerButton("Hapus");
    private final JButton btnReset = ModernUI.createOutlineButton("Reset Form");

    private final JTextField txtSearch = ModernUI.createTextField(16, "Cari kode atau nama genre...");
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<KategoriGenre> genreList = new ArrayList<>();

    public GenreCrudPanel(KategoriGenreController genreController, Runnable onDataChanged) {
        this(genreController, onDataChanged, null);
    }

    public GenreCrudPanel(KategoriGenreController genreController, Runnable onDataChanged, BiConsumer<String, Boolean> onNotify) {
        this.genreController = genreController;
        this.onDataChanged = onDataChanged;
        this.onNotify = onNotify;

        setLayout(new BorderLayout(12, 12));
        setOpaque(false);

        ModernUI.styleComboBox(cmbBatasUsia);

        add(buildSummaryChipsBar(), BorderLayout.NORTH);

        String[] cols = {
            "Kode", "Nama Genre", "Kelompok", "Usia",
            "Judul", "Skor", "Box Office", "Vote"
        };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ModernUI.styleTable(table, 40);
        ModernUI.installNumericTableSorter(table, tableModel, false, 4, 5, 6, 7);
        configureColumnWidths();

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !suppressTableSelection) {
                int viewRow = table.getSelectedRow();
                if (viewRow >= 0) {
                    int modelRow = table.convertRowIndexToModel(viewRow);
                    if (modelRow >= 0 && modelRow < genreList.size()) {
                        loadGenreIntoForm(genreList.get(modelRow));
                    }
                }
            }
        });

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildFormCard(), buildTableCard());
        split.setDividerLocation(425);
        split.setResizeWeight(0.35);
        split.setDividerSize(8);
        split.setBorder(BorderFactory.createEmptyBorder());
        split.setOpaque(false);

        add(split, BorderLayout.CENTER);
        resetForm();
        refreshTable();
    }

    public void focusSearchBox() {
        txtSearch.requestFocusInWindow();
        txtSearch.selectAll();
    }

    private void configureColumnWidths() {
        int[] widths = {82, 180, 108, 46, 72, 52, 90, 86};
        for (int i = 0; i < widths.length && i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.getColumnModel().getColumn(0).setMinWidth(78);
        table.getColumnModel().getColumn(3).setMaxWidth(52);
        table.getColumnModel().getColumn(4).setMaxWidth(82);
        table.getColumnModel().getColumn(5).setMaxWidth(60);
        table.getColumnModel().getColumn(6).setMinWidth(84);
    }

    public boolean hasUnsavedChanges() {
        if (selectedGenreId == 0) {
            return !txtNama.getText().trim().isEmpty() || !txtDeskripsi.getText().trim().isEmpty();
        }
        if (loadedSnapshot == null) {
            return false;
        }
        String snapDesc = loadedSnapshot.getDeskripsi() == null ? "" : loadedSnapshot.getDeskripsi().trim();
        return !Objects.equals(txtKode.getText().trim().toUpperCase(), loadedSnapshot.getKodeGenre())
                || !Objects.equals(txtNama.getText().trim(), loadedSnapshot.getNamaGenre())
                || !Objects.equals(selectedKategoriUtama, loadedSnapshot.getKategoriUtama())
                || !Objects.equals(cmbBatasUsia.getSelectedItem(), loadedSnapshot.getBatasUsia())
                || !Objects.equals(txtDeskripsi.getText().trim(), snapDesc);
    }

    private void loadGenreIntoForm(KategoriGenre g) {
        selectedGenreId = g.getIdGenre();
        loadedSnapshot = g;
        loadedOriginalKategori = g.getKategoriUtama();
        txtKode.setText(g.getKodeGenre());
        txtNama.setText(g.getNamaGenre());
        setKategoriUtama(g.getKategoriUtama(), false);
        cmbBatasUsia.setSelectedItem(g.getBatasUsia());
        txtDeskripsi.setText(g.getDeskripsi());
        updateModeButtons();
    }

    private JPanel buildSummaryChipsBar() {
        JPanel bar = new JPanel(new GridLayout(1, 3, 12, 0));
        bar.setOpaque(false);
        bar.add(createMiniKpi("TOTAL GENRE", lblKpiGenres, ModernUI.PRIMARY_LIGHT));
        bar.add(createMiniKpi("TOTAL TAYANGAN", lblKpiTitles, ModernUI.ANIME_PURPLE));
        bar.add(createMiniKpi("TOTAL BOX OFFICE", lblKpiBoxOffice, ModernUI.EMERALD_BRIGHT));
        return bar;
    }

    private JPanel createMiniKpi(String caption, JLabel valueLabel, Color accent) {
        JPanel card = ModernUI.createAccentCard(accent);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        JLabel lblCap = new JLabel(caption);
        lblCap.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblCap.setForeground(ModernUI.TEXT_MUTED);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        valueLabel.setForeground(accent);
        card.add(lblCap);
        card.add(Box.createVerticalStrut(3));
        card.add(valueLabel);
        return card;
    }

    private JPanel buildFormCard() {
        JPanel card = ModernUI.createCardPanel();
        card.setLayout(new BorderLayout(0, 12));

        JPanel head = new JPanel(new BorderLayout(8, 0));
        head.setOpaque(false);
        JLabel lblTitle = new JLabel("Form Kategori Genre");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(Color.WHITE);
        head.add(lblTitle, BorderLayout.CENTER);
        head.add(lblModeBadge, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 5, 6, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JPanel kodeWrap = new JPanel(new BorderLayout(6, 0));
        kodeWrap.setOpaque(false);
        JButton btnAutoKode = ModernUI.createOutlineButton("Auto");
        btnAutoKode.addActionListener(e -> txtKode.setText(genreController.buatKodeOtomatis(selectedKategoriUtama)));
        kodeWrap.add(txtKode, BorderLayout.CENTER);
        kodeWrap.add(btnAutoKode, BorderLayout.EAST);

        JPanel segWrap = new JPanel(new GridLayout(1, 2, 6, 0));
        segWrap.setOpaque(false);
        pillKatFilm.addActionListener(e -> setKategoriUtama("Film Populer", true));
        pillKatAnime.addActionListener(e -> setKategoriUtama("Anime Populer", true));
        segWrap.add(pillKatFilm);
        segWrap.add(pillKatAnime);

        addRow(fields, gbc, 0, "Kode Genre:", kodeWrap);
        addRow(fields, gbc, 1, "Nama Genre:", txtNama);
        addRow(fields, gbc, 2, "Kategori Utama:", segWrap);
        addRow(fields, gbc, 3, "Batas Usia:", cmbBatasUsia);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0.34;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        fields.add(ModernUI.createFieldLabel("Deskripsi:"), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.66;
        gbc.fill = GridBagConstraints.BOTH;
        JScrollPane spDesc = new JScrollPane(txtDeskripsi);
        spDesc.setPreferredSize(new Dimension(220, 96));
        spDesc.setMinimumSize(new Dimension(120, 84));
        spDesc.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        ModernUI.styleDarkBoxScrollPane(spDesc);
        fields.add(spDesc, gbc);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JPanel topAlign = new JPanel(new BorderLayout());
        topAlign.setOpaque(false);
        topAlign.add(fields, BorderLayout.NORTH);
        card.add(topAlign, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new GridLayout(2, 2, 8, 8));
        btnRow.setOpaque(false);

        btnAdd.addActionListener(e -> {
            ActionResult res = genreController.tambahGenre(
                    txtKode.getText(),
                    txtNama.getText(),
                    selectedKategoriUtama,
                    (String) cmbBatasUsia.getSelectedItem(),
                    txtDeskripsi.getText()
            );
            handleResult(res, true, 0);
        });

        btnUpdate.addActionListener(e -> {
            int keepId = selectedGenreId;
            if (keepId > 0 && loadedOriginalKategori != null && !loadedOriginalKategori.equalsIgnoreCase(selectedKategoriUtama)) {
                int relCount = genreController.hitungTayanganTerhubung(keepId);
                if (relCount > 0) {
                    int confirm = JOptionPane.showConfirmDialog(
                            this,
                            "Genre ini digunakan oleh " + relCount + " tayangan.\n"
                            + "Mengubah Kategori Utama ke '" + selectedKategoriUtama
                            + "' akan menyesuaikan tipe seluruh tayangan tersebut.\nLanjutkan?",
                            "Konfirmasi Perubahan Kategori",
                            JOptionPane.YES_NO_OPTION,
                            JOptionPane.WARNING_MESSAGE
                    );
                    if (confirm != JOptionPane.YES_OPTION) {
                        return;
                    }
                }
            }
            ActionResult res = genreController.ubahGenre(
                    selectedGenreId,
                    txtKode.getText(),
                    txtNama.getText(),
                    selectedKategoriUtama,
                    (String) cmbBatasUsia.getSelectedItem(),
                    txtDeskripsi.getText()
            );
            handleResult(res, false, keepId);
        });

        btnDelete.addActionListener(e -> {
            if (selectedGenreId <= 0) {
                return;
            }
            String targetNama = (loadedSnapshot != null && loadedSnapshot.getNamaGenre() != null && !loadedSnapshot.getNamaGenre().isBlank())
                    ? loadedSnapshot.getNamaGenre()
                    : txtNama.getText().trim();
            int c = JOptionPane.showConfirmDialog(
                    this,
                    "Hapus kategori genre '" + targetNama + "'?",
                    "Konfirmasi Hapus",
                    JOptionPane.YES_NO_OPTION
            );
            if (c == JOptionPane.YES_OPTION) {
                handleResult(genreController.hapusGenre(selectedGenreId, targetNama), true, 0);
            }
        });

        btnReset.addActionListener(e -> resetForm());

        btnRow.add(btnAdd);
        btnRow.add(btnUpdate);
        btnRow.add(btnDelete);
        btnRow.add(btnReset);
        card.add(btnRow, BorderLayout.SOUTH);
        return card;
    }

    private void setKategoriUtama(String kategori, boolean autoRefreshKodeIfNew) {
        this.selectedKategoriUtama = "Anime Populer".equals(kategori) ? "Anime Populer" : "Film Populer";
        pillKatFilm.setPillSelected("Film Populer".equals(selectedKategoriUtama));
        pillKatAnime.setPillSelected("Anime Populer".equals(selectedKategoriUtama));
        if (autoRefreshKodeIfNew && selectedGenreId == 0) {
            txtKode.setText(genreController.buatKodeOtomatis(selectedKategoriUtama));
        }
    }

    private JPanel buildTableCard() {
        JPanel card = ModernUI.createCardPanel();
        card.setLayout(new BorderLayout(0, 10));

        JPanel head = new JPanel(new BorderLayout(8, 4));
        head.setOpaque(false);

        JLabel title = new JLabel("Daftar Kategori Genre");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(Color.WHITE);

        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchWrap.setOpaque(false);
        searchWrap.add(ModernUI.createFieldLabel("Cari Genre:"));
        searchWrap.add(txtSearch);

        ModernUI.attachDebouncedSearch(txtSearch, 220, this::refreshTable);

        head.add(title, BorderLayout.CENTER);
        head.add(searchWrap, BorderLayout.EAST);

        JScrollPane sp = new JScrollPane(table);
        ModernUI.styleDarkBoxScrollPane(sp);
        card.add(head, BorderLayout.NORTH);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private void addRow(JPanel p, GridBagConstraints gbc, int row, String label, java.awt.Component comp) {
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.34;
        p.add(ModernUI.createFieldLabel(label), gbc);
        gbc.gridx = 1;
        gbc.weightx = 0.66;
        p.add(comp, gbc);
    }

    public void refreshTable() {
        genreList = genreController.cariGenre(txtSearch.getText());
        tableModel.setRowCount(0);
        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.of("id", "ID"));
        int totalTitles = 0;
        double totalBox = 0;
        for (KategoriGenre g : genreList) {
            totalTitles += g.getTotalJudulTerhubung();
            totalBox += g.getTotalBoxOfficeJutaUsd();
            tableModel.addRow(new Object[]{
                g.getKodeGenre(),
                g.getNamaGenre(),
                g.getKategoriUtama(),
                g.getBatasUsia(),
                g.getTotalJudulTerhubung() + " judul",
                String.format(Locale.US, "%.2f", g.getRataSkorGabungan()),
                String.format(Locale.US, "$%.1fM", g.getTotalBoxOfficeJutaUsd()),
                nf.format(g.getTotalVotePenonton())
            });
        }
        lblKpiGenres.setText(genreList.size() + " Genre Aktif");
        lblKpiTitles.setText(totalTitles + " Judul Terhubung");
        lblKpiBoxOffice.setText(String.format(Locale.US, "$%,.1f Juta USD", totalBox));
    }

    private void reselectGenreById(int idGenre) {
        for (int modelIdx = 0; modelIdx < genreList.size(); modelIdx++) {
            if (genreList.get(modelIdx).getIdGenre() == idGenre) {
                int viewIdx = table.convertRowIndexToView(modelIdx);
                if (viewIdx >= 0) {
                    suppressTableSelection = true;
                    try {
                        table.setRowSelectionInterval(viewIdx, viewIdx);
                    } finally {
                        suppressTableSelection = false;
                    }
                }
                loadGenreIntoForm(genreList.get(modelIdx));
                break;
            }
        }
    }

    public void resetForm() {
        selectedGenreId = 0;
        loadedSnapshot = null;
        loadedOriginalKategori = null;
        setKategoriUtama("Film Populer", false);
        txtKode.setText(genreController.buatKodeOtomatis("Film Populer"));
        txtNama.setText("");
        cmbBatasUsia.setSelectedIndex(1);
        txtDeskripsi.setText("");
        suppressTableSelection = true;
        try {
            table.clearSelection();
        } finally {
            suppressTableSelection = false;
        }
        updateModeButtons();
    }

    private void updateModeButtons() {
        boolean isEdit = selectedGenreId > 0;
        btnAdd.setEnabled(!isEdit);
        btnUpdate.setEnabled(isEdit);
        btnDelete.setEnabled(isEdit);
        btnReset.setText(isEdit ? "Batal Edit" : "Reset Form");
        if (isEdit) {
            lblModeBadge.setText("MODE EDIT: " + txtKode.getText());
            lblModeBadge.setBackground(new Color(245, 158, 11, 48));
            lblModeBadge.setForeground(ModernUI.GOLD_STAR);
        } else {
            lblModeBadge.setText("MODE: TAMBAH GENRE");
            lblModeBadge.setBackground(new Color(16, 185, 129, 48));
            lblModeBadge.setForeground(ModernUI.EMERALD_BRIGHT);
        }
        lblModeBadge.repaint();
    }

    private void focusFieldByKey(String key) {
        if (key == null) {
            return;
        }
        JComponent target = switch (key) {
            case "kode" -> txtKode;
            case "nama" -> txtNama;
            case "deskripsi" -> txtDeskripsi;
            default -> null;
        };
        ModernUI.focusInvalidField(target);
    }

    private void notifyUser(String msg, boolean success) {
        if (onNotify != null) {
            onNotify.accept(msg, success);
        } else {
            JOptionPane.showMessageDialog(
                    this,
                    msg,
                    success ? "Berhasil" : "Perhatian",
                    success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void handleResult(ActionResult res, boolean reset, int keepId) {
        if (res.isSuccess()) {
            notifyUser(res.getMessage(), true);
            refreshTable();
            if (reset) {
                resetForm();
            } else if (keepId > 0) {
                reselectGenreById(keepId);
            }
            if (onDataChanged != null) {
                onDataChanged.run();
            }
        } else {
            focusFieldByKey(res.getFieldKey());
            notifyUser(res.getMessage(), false);
        }
    }
}
