package cineverse.katalog.view;

import cineverse.katalog.controller.ActionResult;
import cineverse.katalog.controller.StudioProduksiController;
import cineverse.katalog.model.StudioProduksi;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.BiConsumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings("serial")
public final class StudioCrudPanel extends JPanel {

    private final StudioProduksiController studioController;
    private final Runnable onDataChanged;
    private final BiConsumer<String, Boolean> onNotify;

    private int selectedStudioId = 0;
    private StudioProduksi loadedSnapshot = null;
    private String selectedSpesialisasi = "Live Action Global";
    private boolean suppressTableSelection = false;
    private final JLabel lblModeBadge = ModernUI.createBadge("MODE: TAMBAH STUDIO", new Color(16, 185, 129, 48), ModernUI.EMERALD_BRIGHT);
    private final JLabel lblKpiStudios = new JLabel("0 Studio");
    private final JLabel lblKpiProduksi = new JLabel("0 Judul Produksi");
    private final JLabel lblKpiGlobalBox = new JLabel("$0.0M");

    private final JTextField txtKode = ModernUI.createTextField(12, "STD-18");
    private final JTextField txtNama = ModernUI.createTextField(18, "Contoh: A24 Films");
    private final JTextField txtNegara = ModernUI.createTextField(16, "Contoh: Amerika Serikat");
    private final JTextField txtTahunBerdiri = ModernUI.createTextField(8, "2012");
    private final ModernUI.FilterPillButton pillLiveAction = ModernUI.createFilterPill("Live Action Global", ModernUI.PRIMARY_BLUE);
    private final ModernUI.FilterPillButton pillAnimeJp = ModernUI.createFilterPill("Animasi & Anime", ModernUI.ANIME_PINK);

    private final JButton btnAdd = ModernUI.createSuccessButton("Simpan Baru");
    private final JButton btnUpdate = ModernUI.createWarningButton("Simpan Perubahan");
    private final JButton btnDelete = ModernUI.createDangerButton("Hapus");
    private final JButton btnReset = ModernUI.createOutlineButton("Reset Form");

    private final JTextField txtSearch = ModernUI.createTextField(16, "Cari nama atau negara studio...");
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<StudioProduksi> studioList = new ArrayList<>();

    public StudioCrudPanel(StudioProduksiController studioController, Runnable onDataChanged) {
        this(studioController, onDataChanged, null);
    }

    public StudioCrudPanel(StudioProduksiController studioController, Runnable onDataChanged, BiConsumer<String, Boolean> onNotify) {
        this.studioController = studioController;
        this.onDataChanged = onDataChanged;
        this.onNotify = onNotify;

        setLayout(new BorderLayout(12, 12));
        setOpaque(false);

        add(buildSummaryChipsBar(), BorderLayout.NORTH);

        String[] cols = {
            "Kode", "Nama Studio", "Negara", "Thn",
            "Spesialisasi", "Judul", "Skor", "Box Office"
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
        ModernUI.installNumericTableSorter(table, tableModel, false, 3, 5, 6, 7);
        configureColumnWidths();

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !suppressTableSelection) {
                int viewRow = table.getSelectedRow();
                if (viewRow >= 0) {
                    int modelRow = table.convertRowIndexToModel(viewRow);
                    if (modelRow >= 0 && modelRow < studioList.size()) {
                        loadStudioIntoForm(studioList.get(modelRow));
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
        int[] widths = {84, 158, 102, 58, 124, 74, 54, 92};
        for (int i = 0; i < widths.length && i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.getColumnModel().getColumn(0).setMinWidth(82);
        table.getColumnModel().getColumn(3).setMinWidth(56);
        table.getColumnModel().getColumn(3).setMaxWidth(64);
        table.getColumnModel().getColumn(5).setMinWidth(68);
        table.getColumnModel().getColumn(5).setMaxWidth(84);
        table.getColumnModel().getColumn(6).setMinWidth(50);
        table.getColumnModel().getColumn(6).setMaxWidth(60);
        table.getColumnModel().getColumn(7).setMinWidth(86);
    }

    public boolean hasUnsavedChanges() {
        if (selectedStudioId == 0) {
            return !txtNama.getText().trim().isEmpty() || !txtNegara.getText().trim().isEmpty();
        }
        if (loadedSnapshot == null) {
            return false;
        }
        return !Objects.equals(txtKode.getText().trim().toUpperCase(), loadedSnapshot.getKodeStudio())
                || !Objects.equals(txtNama.getText().trim(), loadedSnapshot.getNamaStudio())
                || !Objects.equals(txtNegara.getText().trim(), loadedSnapshot.getNegaraAsal())
                || !Objects.equals(txtTahunBerdiri.getText().trim(), String.valueOf(loadedSnapshot.getTahunBerdiri()))
                || !Objects.equals(selectedSpesialisasi, loadedSnapshot.getSpesialisasi());
    }

    private void loadStudioIntoForm(StudioProduksi s) {
        selectedStudioId = s.getIdStudio();
        loadedSnapshot = s;
        txtKode.setText(s.getKodeStudio());
        txtNama.setText(s.getNamaStudio());
        txtNegara.setText(s.getNegaraAsal());
        txtTahunBerdiri.setText(String.valueOf(s.getTahunBerdiri()));
        setSpesialisasi(s.getSpesialisasi());
        updateModeButtons();
    }

    private JPanel buildSummaryChipsBar() {
        JPanel bar = new JPanel(new GridLayout(1, 3, 12, 0));
        bar.setOpaque(false);
        bar.add(createMiniKpi("TOTAL STUDIO", lblKpiStudios, ModernUI.PRIMARY_LIGHT));
        bar.add(createMiniKpi("TOTAL PRODUKSI", lblKpiProduksi, ModernUI.GOLD_STAR));
        bar.add(createMiniKpi("TOTAL BOX OFFICE", lblKpiGlobalBox, ModernUI.EMERALD_BRIGHT));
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
        JLabel lblTitle = new JLabel("Form Studio Produksi");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTitle.setForeground(Color.WHITE);
        head.add(lblTitle, BorderLayout.CENTER);
        head.add(lblModeBadge, BorderLayout.EAST);
        card.add(head, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 5, 7, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JPanel kodeWrap = new JPanel(new BorderLayout(6, 0));
        kodeWrap.setOpaque(false);
        JButton btnAutoKode = ModernUI.createOutlineButton("Auto");
        btnAutoKode.addActionListener(e -> txtKode.setText(studioController.buatKodeOtomatis()));
        kodeWrap.add(txtKode, BorderLayout.CENTER);
        kodeWrap.add(btnAutoKode, BorderLayout.EAST);

        JPanel specWrap = new JPanel(new GridLayout(1, 2, 6, 0));
        specWrap.setOpaque(false);
        pillLiveAction.addActionListener(e -> setSpesialisasi("Live Action Global"));
        pillAnimeJp.addActionListener(e -> setSpesialisasi("Animasi & Anime Jepang"));
        specWrap.add(pillLiveAction);
        specWrap.add(pillAnimeJp);

        addRow(fields, gbc, 0, "Kode Studio:", kodeWrap);
        addRow(fields, gbc, 1, "Nama Studio:", txtNama);
        addRow(fields, gbc, 2, "Negara Asal:", txtNegara);
        addRow(fields, gbc, 3, "Tahun Berdiri:", txtTahunBerdiri);
        addRow(fields, gbc, 4, "Spesialisasi:", specWrap);

        JPanel topAlign = new JPanel(new BorderLayout());
        topAlign.setOpaque(false);
        topAlign.add(fields, BorderLayout.NORTH);
        card.add(topAlign, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new GridLayout(2, 2, 8, 8));
        btnRow.setOpaque(false);

        btnAdd.addActionListener(e -> {
            ActionResult res = studioController.tambahStudio(
                    txtKode.getText(),
                    txtNama.getText(),
                    txtNegara.getText(),
                    txtTahunBerdiri.getText(),
                    selectedSpesialisasi
            );
            handleResult(res, true, 0);
        });

        btnUpdate.addActionListener(e -> {
            int keepId = selectedStudioId;
            ActionResult res = studioController.ubahStudio(
                    selectedStudioId,
                    txtKode.getText(),
                    txtNama.getText(),
                    txtNegara.getText(),
                    txtTahunBerdiri.getText(),
                    selectedSpesialisasi
            );
            handleResult(res, false, keepId);
        });

        btnDelete.addActionListener(e -> {
            if (selectedStudioId <= 0) {
                return;
            }
            String targetNama = (loadedSnapshot != null && loadedSnapshot.getNamaStudio() != null && !loadedSnapshot.getNamaStudio().isBlank())
                    ? loadedSnapshot.getNamaStudio()
                    : txtNama.getText().trim();
            int c = JOptionPane.showConfirmDialog(
                    this,
                    "Hapus studio produksi '" + targetNama + "'?",
                    "Konfirmasi Hapus",
                    JOptionPane.YES_NO_OPTION
            );
            if (c == JOptionPane.YES_OPTION) {
                handleResult(studioController.hapusStudio(selectedStudioId, targetNama), true, 0);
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

    private void setSpesialisasi(String spec) {
        this.selectedSpesialisasi = "Animasi & Anime Jepang".equals(spec)
                ? "Animasi & Anime Jepang"
                : "Live Action Global";
        pillLiveAction.setPillSelected("Live Action Global".equals(selectedSpesialisasi));
        pillAnimeJp.setPillSelected("Animasi & Anime Jepang".equals(selectedSpesialisasi));
    }

    private JPanel buildTableCard() {
        JPanel card = ModernUI.createCardPanel();
        card.setLayout(new BorderLayout(0, 10));

        JPanel head = new JPanel(new BorderLayout(8, 4));
        head.setOpaque(false);

        JLabel title = new JLabel("Daftar Studio Produksi");
        title.setFont(new Font("Segoe UI", Font.BOLD, 15));
        title.setForeground(Color.WHITE);

        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        searchWrap.setOpaque(false);
        searchWrap.add(ModernUI.createFieldLabel("Cari Studio:"));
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
        studioList = studioController.cariStudio(txtSearch.getText());
        tableModel.setRowCount(0);
        int totalProd = 0;
        double totalBox = 0;
        for (StudioProduksi s : studioList) {
            totalProd += s.getTotalProduksi();
            totalBox += s.getTotalPendapatanJutaUsd();
            tableModel.addRow(new Object[]{
                s.getKodeStudio(),
                s.getNamaStudio(),
                s.getNegaraAsal(),
                s.getTahunBerdiri(),
                s.getSpesialisasi(),
                s.getTotalProduksi() + " judul",
                String.format(Locale.US, "%.2f", s.getRataSkorStudio()),
                String.format(Locale.US, "$%.1fM", s.getTotalPendapatanJutaUsd())
            });
        }
        lblKpiStudios.setText(studioList.size() + " Studio Aktif");
        lblKpiProduksi.setText(totalProd + " Judul Terhubung");
        lblKpiGlobalBox.setText(String.format(Locale.US, "$%,.1f Juta USD", totalBox));
    }

    private void reselectStudioById(int idStudio) {
        for (int modelIdx = 0; modelIdx < studioList.size(); modelIdx++) {
            if (studioList.get(modelIdx).getIdStudio() == idStudio) {
                int viewIdx = table.convertRowIndexToView(modelIdx);
                if (viewIdx >= 0) {
                    suppressTableSelection = true;
                    try {
                        table.setRowSelectionInterval(viewIdx, viewIdx);
                    } finally {
                        suppressTableSelection = false;
                    }
                }
                loadStudioIntoForm(studioList.get(modelIdx));
                break;
            }
        }
    }

    public void resetForm() {
        selectedStudioId = 0;
        loadedSnapshot = null;
        txtKode.setText(studioController.buatKodeOtomatis());
        txtNama.setText("");
        txtNegara.setText("");
        txtTahunBerdiri.setText("2000");
        setSpesialisasi("Live Action Global");
        suppressTableSelection = true;
        try {
            table.clearSelection();
        } finally {
            suppressTableSelection = false;
        }
        updateModeButtons();
    }

    private void updateModeButtons() {
        boolean isEdit = selectedStudioId > 0;
        btnAdd.setEnabled(!isEdit);
        btnUpdate.setEnabled(isEdit);
        btnDelete.setEnabled(isEdit);
        btnReset.setText(isEdit ? "Batal Edit" : "Reset Form");
        if (isEdit) {
            lblModeBadge.setText("MODE EDIT: " + txtKode.getText());
            lblModeBadge.setBackground(new Color(245, 158, 11, 48));
            lblModeBadge.setForeground(ModernUI.GOLD_STAR);
        } else {
            lblModeBadge.setText("MODE: TAMBAH STUDIO");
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
            case "negara" -> txtNegara;
            case "tahun" -> txtTahunBerdiri;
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
                reselectStudioById(keepId);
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
