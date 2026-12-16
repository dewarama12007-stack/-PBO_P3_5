package cineverse.katalog.view;

import cineverse.katalog.controller.ActionResult;
import cineverse.katalog.controller.FilmController;
import cineverse.katalog.controller.KategoriGenreController;
import cineverse.katalog.controller.StudioProduksiController;
import cineverse.katalog.model.Film;
import cineverse.katalog.model.KategoriGenre;
import cineverse.katalog.model.StudioProduksi;
import cineverse.katalog.util.ImageUtil;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.BiConsumer;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSlider;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings("serial")
public final class FilmCrudPanel extends JPanel {

    private final FilmController filmController;
    private final KategoriGenreController genreController;
    private final StudioProduksiController studioController;
    private final Runnable onDataChanged;
    private final BiConsumer<String, Boolean> onNotify;

    private int selectedFilmId = 0;
    private Film loadedSnapshot = null;
    private String selectedFormTipe = "Film Populer";
    private String selectedTableFilter = "Semua";
    private String currentPosterPath = "";
    private byte[] currentPosterBlob = null;
    private String uncommittedUploadPath = null;
    private boolean isLoadingForm = false;
    private boolean suppressTableSelection = false;

    private List<KategoriGenre> allGenres = new ArrayList<>();
    private List<StudioProduksi> allStudios = new ArrayList<>();
    private List<Film> currentList = new ArrayList<>();

    private final JLabel lblModeBadge = ModernUI.createBadge("MODE: TAMBAH BARU", new Color(16, 185, 129, 48), ModernUI.EMERALD_BRIGHT);
    private final JLabel lblTableCount = ModernUI.createBadge("0 Entri", new Color(37, 99, 235, 55), ModernUI.PRIMARY_LIGHT);

    private final JTextField txtKode = ModernUI.createTextField(8, "CAT-053");
    private final ModernUI.FilterPillButton pillFormFilm = ModernUI.createFilterPill("FILM", ModernUI.WARNING_AMBER);
    private final ModernUI.FilterPillButton pillFormAnime = ModernUI.createFilterPill("ANIME", ModernUI.ANIME_PINK);

    private final JTextField txtJudul = ModernUI.createTextField(20, "Contoh: Spirited Away");
    private final JComboBox<KategoriGenre> cmbGenre = new JComboBox<>();
    private final JComboBox<StudioProduksi> cmbStudio = new JComboBox<>();
    private final JTextField txtSutradara = ModernUI.createTextField(14, "Contoh: Hayao Miyazaki");
    private final JTextField txtTahun = ModernUI.createTextField(6, String.valueOf(Year.now().getValue()));
    private final JTextField txtDurasi = ModernUI.createTextField(6, "120");
    private final JTextField txtJumlahVote = ModernUI.createTextField(9, "250000");
    private final JTextField txtPendapatan = ModernUI.createTextField(9, "300.0");

    private final JSlider sldKritikus = new JSlider(0, 100, 85);
    private final JSlider sldPenonton = new JSlider(0, 100, 88);
    private final JLabel lblKritikusVal = new JLabel("8.5 / 10");
    private final JLabel lblPenontonVal = new JLabel("8.8 / 10");
    private final JLabel lblLiveSkor = new JLabel("Skor: 8.67 • Indeks: 46.78 • Box Office");

    private final JTextArea txtSinopsis = ModernUI.createTextArea(3, 18);

    private final ImageUtil.PosterCanvas posterPreview = new ImageUtil.PosterCanvas(null, 76, 110, 12);
    private final JLabel lblPosterStatus = new JLabel("Belum ada gambar dipilih");

    private final JButton btnAdd = ModernUI.createSuccessButton("Simpan Baru");
    private final JButton btnUpdate = ModernUI.createWarningButton("Simpan Perubahan");
    private final JButton btnDelete = ModernUI.createDangerButton("Hapus");
    private final JButton btnReset = ModernUI.createOutlineButton("Reset Form");

    private final JTextField txtCariTabel = ModernUI.createTextField(14, "Cari kode, judul, genre...");
    private final ModernUI.FilterPillButton pillTblSemua = ModernUI.createFilterPill("Semua", ModernUI.PRIMARY_BLUE);
    private final ModernUI.FilterPillButton pillTblFilm = ModernUI.createFilterPill("Film", ModernUI.WARNING_AMBER);
    private final ModernUI.FilterPillButton pillTblAnime = ModernUI.createFilterPill("Anime", ModernUI.ANIME_PINK);

    private final DefaultTableModel tableModel;
    private final JTable table;

    public FilmCrudPanel(
            FilmController filmController,
            KategoriGenreController genreController,
            StudioProduksiController studioController,
            Runnable onDataChanged
    ) {
        this(filmController, genreController, studioController, onDataChanged, null);
    }

    public FilmCrudPanel(
            FilmController filmController,
            KategoriGenreController genreController,
            StudioProduksiController studioController,
            Runnable onDataChanged,
            BiConsumer<String, Boolean> onNotify
    ) {
        this.filmController = filmController;
        this.genreController = genreController;
        this.studioController = studioController;
        this.onDataChanged = onDataChanged;
        this.onNotify = onNotify;

        setLayout(new BorderLayout(12, 12));
        setOpaque(false);

        ModernUI.styleComboBox(cmbGenre);
        ModernUI.styleComboBox(cmbStudio);
        ModernUI.styleSlider(sldKritikus, ModernUI.WARNING_AMBER);
        ModernUI.styleSlider(sldPenonton, ModernUI.PRIMARY_LIGHT);

        wireLivePreviewListeners();

        String[] cols = {
            "Poster", "Kode", "Judul Tayangan", "Tipe", "Genre", "Skor", "Indeks", "Box Office"
        };
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? ImageIcon.class : Object.class;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoResizeMode(JTable.AUTO_RESIZE_SUBSEQUENT_COLUMNS);
        ModernUI.styleTable(table, 64);
        ModernUI.installNumericTableSorter(table, tableModel, true, 5, 6, 7);
        configureColumnWidths();

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && !suppressTableSelection) {
                Film f = getSelectedFilm();
                if (f != null) {
                    populateFormFromFilm(f);
                }
            }
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    openSelectedFilmDetail();
                }
            }
        });

        table.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) {
                    e.consume();
                    openSelectedFilmDetail();
                }
            }
        });

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, buildFormPanel(), buildTablePanel());
        splitPane.setDividerLocation(454);
        splitPane.setResizeWeight(0.37);
        splitPane.setDividerSize(8);
        splitPane.setBorder(BorderFactory.createEmptyBorder());
        splitPane.setOpaque(false);

        add(splitPane, BorderLayout.CENTER);

        updateTableFilterPills();
        reloadRelationalCombos();
        resetForm();
        refreshTable();
    }

    private Film getSelectedFilm() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) {
            return null;
        }
        int modelRow = table.convertRowIndexToModel(viewRow);
        if (modelRow >= 0 && modelRow < currentList.size()) {
            return currentList.get(modelRow);
        }
        return null;
    }

    private void openSelectedFilmDetail() {
        Film f = getSelectedFilm();
        if (f != null) {
            Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
            new DetailFilmDialog(owner, f).setVisible(true);
        }
    }

    public void focusSearchBox() {
        txtCariTabel.requestFocusInWindow();
        txtCariTabel.selectAll();
    }

    public void cleanupUncommittedUpload() {
        if (uncommittedUploadPath != null && !uncommittedUploadPath.isBlank()) {
            ImageUtil.deleteUploadedPosterFile(uncommittedUploadPath);
            uncommittedUploadPath = null;
        }
    }

    public boolean hasUnsavedChanges() {
        if (selectedFilmId == 0) {
            return !txtJudul.getText().trim().isEmpty()
                    || !txtSutradara.getText().trim().isEmpty()
                    || !txtSinopsis.getText().trim().isEmpty()
                    || uncommittedUploadPath != null;
        }
        if (loadedSnapshot == null) {
            return false;
        }
        KategoriGenre selGenre = (KategoriGenre) cmbGenre.getSelectedItem();
        StudioProduksi selStudio = (StudioProduksi) cmbStudio.getSelectedItem();
        String snapSinopsis = loadedSnapshot.getSinopsis() == null ? "" : loadedSnapshot.getSinopsis().trim();
        String snapPoster = loadedSnapshot.getPosterPath() == null ? "" : loadedSnapshot.getPosterPath();
        String curPoster = currentPosterPath == null ? "" : currentPosterPath;
        String snapBo = String.valueOf(loadedSnapshot.getPendapatanJutaUsd());
        return !Objects.equals(txtKode.getText().trim().toUpperCase(), loadedSnapshot.getKodeFilm())
                || !Objects.equals(txtJudul.getText().trim(), loadedSnapshot.getJudul())
                || !Objects.equals(selectedFormTipe, loadedSnapshot.getTipeTayangan())
                || (selGenre != null && selGenre.getIdGenre() != loadedSnapshot.getIdGenre())
                || (selStudio != null && selStudio.getIdStudio() != loadedSnapshot.getIdStudio())
                || !Objects.equals(txtSutradara.getText().trim(), loadedSnapshot.getSutradara())
                || !Objects.equals(txtTahun.getText().trim(), String.valueOf(loadedSnapshot.getTahunRilis()))
                || !Objects.equals(txtDurasi.getText().trim(), String.valueOf(loadedSnapshot.getDurasiMenit()))
                || sldKritikus.getValue() != clampSlider(loadedSnapshot.getRatingKritikus())
                || sldPenonton.getValue() != clampSlider(loadedSnapshot.getRatingPenonton())
                || !Objects.equals(txtJumlahVote.getText().trim(), String.valueOf(loadedSnapshot.getJumlahVote()))
                || !Objects.equals(txtPendapatan.getText().trim(), snapBo)
                || !Objects.equals(txtSinopsis.getText().trim(), snapSinopsis)
                || !Objects.equals(curPoster, snapPoster);
    }

    private void wireLivePreviewListeners() {
        sldKritikus.addChangeListener(e -> {
            double v = sldKritikus.getValue() / 10.0;
            lblKritikusVal.setText(String.format(Locale.US, "%.1f / 10", v));
            updateLivePreview();
        });
        sldPenonton.addChangeListener(e -> {
            double v = sldPenonton.getValue() / 10.0;
            lblPenontonVal.setText(String.format(Locale.US, "%.1f / 10", v));
            updateLivePreview();
        });
        DocumentListener calcListener = new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateLivePreview();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateLivePreview();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateLivePreview();
            }
        };
        txtJumlahVote.getDocument().addDocumentListener(calcListener);
        txtPendapatan.getDocument().addDocumentListener(calcListener);
    }

    private void updateLivePreview() {
        double k = sldKritikus.getValue() / 10.0;
        double p = sldPenonton.getValue() / 10.0;
        double rawSkor = (k * 0.45) + (p * 0.55);
        double skor = Math.round(rawSkor * 100.0) / 100.0;

        int vote = 10;
        try {
            String cv = txtJumlahVote.getText().trim().replace(".", "").replace(",", "").replace(" ", "");
            if (!cv.isEmpty()) {
                vote = Math.max(10, Integer.parseInt(cv));
            }
        } catch (NumberFormatException ignored) {
        }
        double indeks = Math.round((rawSkor * Math.log10(vote)) * 100.0) / 100.0;

        double bo = 0.0;
        try {
            String cb = txtPendapatan.getText().trim().replace("$", "").replace(",", ".");
            if (!cb.isEmpty()) {
                bo = Math.max(0.0, Double.parseDouble(cb));
            }
        } catch (NumberFormatException ignored) {
        }
        String tier = bo >= 1000 ? "Mega Blockbuster" : (bo >= 500 ? "Global Hit" : (bo >= 200 ? "Box Office" : "Teater/Spesial"));
        String predikat = skor >= 8.9 ? "Masterpiece" : (skor >= 8.4 ? "Sangat Direkom." : (skor >= 7.5 ? "Direkom." : "Santai"));
        lblLiveSkor.setText(String.format(Locale.US, "Skor: %.2f (%s) • Indeks: %.2f • %s", skor, predikat, indeks, tier));
    }

    private void configureColumnWidths() {
        int[] widths = {62, 74, 174, 62, 138, 52, 58, 86};
        for (int i = 0; i < widths.length && i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        table.getColumnModel().getColumn(0).setMinWidth(60);
        table.getColumnModel().getColumn(0).setMaxWidth(66);
        table.getColumnModel().getColumn(1).setMinWidth(70);
        table.getColumnModel().getColumn(3).setMinWidth(60);
        table.getColumnModel().getColumn(3).setMaxWidth(68);
        table.getColumnModel().getColumn(5).setMinWidth(48);
        table.getColumnModel().getColumn(6).setMinWidth(54);
        table.getColumnModel().getColumn(7).setMinWidth(82);
    }

    private JPanel buildFormPanel() {
        JPanel formCard = ModernUI.createCardPanel();
        formCard.setLayout(new BorderLayout(0, 10));

        JPanel headWrap = new JPanel(new BorderLayout(0, 3));
        headWrap.setOpaque(false);

        JPanel headTop = new JPanel(new BorderLayout(8, 0));
        headTop.setOpaque(false);
        JLabel formTitle = new JLabel("Form Data Film & Anime");
        formTitle.setFont(new Font("Segoe UI", Font.BOLD, 16));
        formTitle.setForeground(Color.WHITE);
        headTop.add(formTitle, BorderLayout.CENTER);
        headTop.add(lblModeBadge, BorderLayout.EAST);

        JLabel formHint = new JLabel("Klik baris tabel untuk edit • Klik header kolom untuk urutkan");
        formHint.setFont(ModernUI.FONT_SMALL);
        formHint.setForeground(ModernUI.TEXT_MUTED);

        headWrap.add(headTop, BorderLayout.NORTH);
        headWrap.add(formHint, BorderLayout.SOUTH);
        formCard.add(headWrap, BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(3, 4, 3, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        JPanel kodeWrap = new JPanel(new BorderLayout(5, 0));
        kodeWrap.setOpaque(false);
        JButton btnAutoKode = ModernUI.createOutlineButton("Auto");
        btnAutoKode.setBorder(BorderFactory.createEmptyBorder(5, 9, 5, 9));
        btnAutoKode.addActionListener(e -> txtKode.setText(filmController.buatKodeFilmOtomatis()));
        kodeWrap.add(txtKode, BorderLayout.CENTER);
        kodeWrap.add(btnAutoKode, BorderLayout.EAST);

        JPanel tipeToggle = new JPanel(new GridLayout(1, 2, 6, 0));
        tipeToggle.setOpaque(false);
        pillFormFilm.addActionListener(e -> setFormTipe("Film Populer", 0, true));
        pillFormAnime.addActionListener(e -> setFormTipe("Anime Populer", 0, true));
        tipeToggle.add(pillFormFilm);
        tipeToggle.add(pillFormAnime);

        int r = 0;
        addPairRow(fields, gbc, r++, "Kode Katalog", kodeWrap, "Tipe Tayangan", tipeToggle);
        addFullRow(fields, gbc, r++, "Judul Film / Anime", txtJudul);
        addFullRow(fields, gbc, r++, "Kategori Genre", cmbGenre);
        addFullRow(fields, gbc, r++, "Studio Produksi", cmbStudio);
        addPairRow(fields, gbc, r++, "Sutradara", txtSutradara, "Tahun Rilis", txtTahun);
        addPairRow(fields, gbc, r++, "Durasi (Menit)", txtDurasi, "Jumlah Vote", txtJumlahVote);

        JPanel slidersBox = new ModernUI.GlassCardPanel(14, new Color(12, 18, 40, 215), ModernUI.BORDER_SUBTLE);
        slidersBox.setLayout(new BorderLayout(0, 6));
        slidersBox.setBorder(BorderFactory.createEmptyBorder(9, 11, 9, 11));

        JPanel slidersGrid = new JPanel(new GridLayout(1, 2, 12, 0));
        slidersGrid.setOpaque(false);
        slidersGrid.add(buildSliderColumn("Rating Kritikus", lblKritikusVal, sldKritikus, ModernUI.GOLD_STAR));
        slidersGrid.add(buildSliderColumn("Rating Penonton", lblPenontonVal, sldPenonton, ModernUI.PRIMARY_LIGHT));

        lblLiveSkor.setFont(new Font("Consolas", Font.BOLD, 10));
        lblLiveSkor.setForeground(ModernUI.EMERALD_BRIGHT);

        slidersBox.add(slidersGrid, BorderLayout.CENTER);
        slidersBox.add(lblLiveSkor, BorderLayout.SOUTH);

        gbc.gridx = 0;
        gbc.gridy = r * 2;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        fields.add(slidersBox, gbc);
        r++;

        addFullRow(fields, gbc, r++, "Pendapatan Box Office Global (Juta USD)", txtPendapatan);

        JScrollPane spSin = new JScrollPane(txtSinopsis);
        spSin.setPreferredSize(new Dimension(220, 66));
        spSin.setMinimumSize(new Dimension(120, 62));
        spSin.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        ModernUI.styleDarkBoxScrollPane(spSin);
        addFullRow(fields, gbc, r++, "Sinopsis Cerita", spSin);

        JPanel posterBox = new JPanel(new BorderLayout(12, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(12, 18, 40, 210));
                g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                g2.setColor(new Color(96, 165, 250, 100));
                g2.setStroke(new BasicStroke(1.3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 0, new float[]{5f, 4f}, 0));
                g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 14, 14);
                g2.dispose();
            }
        };
        posterBox.setOpaque(false);
        posterBox.setBorder(BorderFactory.createEmptyBorder(9, 11, 9, 11));

        lblPosterStatus.setFont(ModernUI.FONT_SMALL);
        lblPosterStatus.setForeground(ModernUI.TEXT_MUTED);

        JPanel posterInfoCol = new JPanel(new BorderLayout(0, 5));
        posterInfoCol.setOpaque(false);
        JLabel lblPosterHeading = new JLabel("Poster Tayangan");
        lblPosterHeading.setFont(ModernUI.FONT_SMALL_BOLD);
        lblPosterHeading.setForeground(Color.WHITE);

        JPanel posterBtns = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        posterBtns.setOpaque(false);
        JButton btnUploadImg = ModernUI.createPrimaryButton("Pilih Gambar");
        JButton btnClearImg = ModernUI.createOutlineButton("Hapus");
        btnUploadImg.addActionListener(e -> pilihGambarPoster());
        btnClearImg.addActionListener(e -> {
            cleanupUncommittedUpload();
            currentPosterPath = "";
            currentPosterBlob = null;
            posterPreview.setPosterImage(ImageUtil.createPlaceholder(152, 220, "Tanpa Poster"));
            lblPosterStatus.setText("Poster dikosongkan");
        });
        posterBtns.add(btnUploadImg);
        posterBtns.add(btnClearImg);

        posterInfoCol.add(lblPosterHeading, BorderLayout.NORTH);
        posterInfoCol.add(lblPosterStatus, BorderLayout.CENTER);
        posterInfoCol.add(posterBtns, BorderLayout.SOUTH);

        posterBox.add(posterPreview, BorderLayout.WEST);
        posterBox.add(posterInfoCol, BorderLayout.CENTER);

        gbc.gridx = 0;
        gbc.gridy = r * 2;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        fields.add(posterBox, gbc);

        JPanel scrollWrap = new ViewportTrackPanel(fields);
        JScrollPane scrollFields = new JScrollPane(scrollWrap);
        ModernUI.styleScrollPane(scrollFields);
        scrollFields.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollFields.getVerticalScrollBar().setUnitIncrement(18);
        formCard.add(scrollFields, BorderLayout.CENTER);

        JPanel crudBtns = new JPanel(new GridLayout(2, 2, 8, 8));
        crudBtns.setOpaque(false);
        crudBtns.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, ModernUI.BORDER_SUBTLE),
                BorderFactory.createEmptyBorder(10, 0, 0, 0)
        ));

        btnAdd.addActionListener(e -> aksiTambah());
        btnUpdate.addActionListener(e -> aksiUbah());
        btnDelete.addActionListener(e -> aksiHapus());
        btnReset.addActionListener(e -> resetForm());

        crudBtns.add(btnAdd);
        crudBtns.add(btnUpdate);
        crudBtns.add(btnDelete);
        crudBtns.add(btnReset);
        formCard.add(crudBtns, BorderLayout.SOUTH);

        return formCard;
    }

    private static final class ViewportTrackPanel extends JPanel implements Scrollable {
        ViewportTrackPanel(JPanel inner) {
            super(new BorderLayout());
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(0, 0, 4, 6));
            add(inner, BorderLayout.NORTH);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 18;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 90;
        }

        @Override
        public boolean getScrollableTracksViewportWidth() {
            return true;
        }

        @Override
        public boolean getScrollableTracksViewportHeight() {
            return false;
        }
    }

    private JPanel buildSliderColumn(String title, JLabel valLabel, JSlider slider, Color valColor) {
        JPanel col = new JPanel(new BorderLayout(0, 3));
        col.setOpaque(false);
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel lblT = ModernUI.createFieldLabel(title);
        valLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        valLabel.setForeground(valColor);
        top.add(lblT, BorderLayout.WEST);
        top.add(valLabel, BorderLayout.EAST);
        col.add(top, BorderLayout.NORTH);
        col.add(slider, BorderLayout.CENTER);
        return col;
    }

    private void setFormTipe(String tipe, int preferredGenreId, boolean smartStudio) {
        this.selectedFormTipe = "Anime Populer".equals(tipe) ? "Anime Populer" : "Film Populer";
        pillFormFilm.setPillSelected("Film Populer".equals(selectedFormTipe));
        pillFormAnime.setPillSelected("Anime Populer".equals(selectedFormTipe));
        if (!isLoadingForm) {
            filterGenreComboByTipe(selectedFormTipe, preferredGenreId);
            if (smartStudio && selectedFilmId == 0) {
                preselectMatchingStudio(selectedFormTipe);
            }
        }
    }

    private void preselectMatchingStudio(String tipe) {
        boolean wantAnime = "Anime Populer".equalsIgnoreCase(tipe);
        StudioProduksi current = (StudioProduksi) cmbStudio.getSelectedItem();
        if (current != null) {
            boolean curIsAnime = current.getSpesialisasi() != null && current.getSpesialisasi().toLowerCase().contains("anime");
            if (curIsAnime == wantAnime) {
                return;
            }
        }
        for (int i = 0; i < cmbStudio.getItemCount(); i++) {
            StudioProduksi s = cmbStudio.getItemAt(i);
            boolean sIsAnime = s.getSpesialisasi() != null && s.getSpesialisasi().toLowerCase().contains("anime");
            if (sIsAnime == wantAnime) {
                cmbStudio.setSelectedIndex(i);
                break;
            }
        }
    }

    private void addPairRow(
            JPanel panel, GridBagConstraints gbc, int logicalRow,
            String lbl1, java.awt.Component c1,
            String lbl2, java.awt.Component c2
    ) {
        int baseY = logicalRow * 2;
        gbc.gridwidth = 1;
        gbc.weightx = 0.5;

        gbc.gridx = 0;
        gbc.gridy = baseY;
        panel.add(ModernUI.createFieldLabel(lbl1), gbc);
        gbc.gridx = 1;
        panel.add(ModernUI.createFieldLabel(lbl2), gbc);

        gbc.gridx = 0;
        gbc.gridy = baseY + 1;
        panel.add(c1, gbc);
        gbc.gridx = 1;
        panel.add(c2, gbc);
    }

    private void addFullRow(JPanel panel, GridBagConstraints gbc, int logicalRow, String label, java.awt.Component comp) {
        int baseY = logicalRow * 2;
        gbc.gridx = 0;
        gbc.gridy = baseY;
        gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        panel.add(ModernUI.createFieldLabel(label), gbc);

        gbc.gridy = baseY + 1;
        panel.add(comp, gbc);
    }

    private JPanel buildTablePanel() {
        JPanel rightCard = ModernUI.createCardPanel();
        rightCard.setLayout(new BorderLayout(0, 10));

        JPanel topBar = new JPanel(new BorderLayout(8, 8));
        topBar.setOpaque(false);

        JPanel titleRow = new JPanel(new BorderLayout(8, 0));
        titleRow.setOpaque(false);
        JLabel tblTitle = new JLabel("Daftar Film & Anime (Klik 2x / Enter untuk detail)");
        tblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        tblTitle.setForeground(Color.WHITE);
        titleRow.add(tblTitle, BorderLayout.CENTER);
        titleRow.add(lblTableCount, BorderLayout.EAST);

        JPanel controlsRow = new JPanel(new BorderLayout(8, 4));
        controlsRow.setOpaque(false);

        JPanel filterPills = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        filterPills.setOpaque(false);
        pillTblSemua.addActionListener(e -> setTableFilter("Semua"));
        pillTblFilm.addActionListener(e -> setTableFilter("Film Populer"));
        pillTblAnime.addActionListener(e -> setTableFilter("Anime Populer"));
        filterPills.add(pillTblSemua);
        filterPills.add(pillTblFilm);
        filterPills.add(pillTblAnime);

        JPanel searchWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchWrap.setOpaque(false);
        searchWrap.add(ModernUI.createFieldLabel("Cari:"));
        searchWrap.add(txtCariTabel);

        JButton btnDetail = ModernUI.createPrimaryButton("Lihat Detail");
        btnDetail.addActionListener(e -> {
            if (getSelectedFilm() != null) {
                openSelectedFilmDetail();
            } else {
                notifyUser("Pilih salah satu baris film/anime pada tabel terlebih dahulu.", false);
            }
        });
        searchWrap.add(btnDetail);

        ModernUI.attachDebouncedSearch(txtCariTabel, 220, this::refreshTable);

        controlsRow.add(filterPills, BorderLayout.WEST);
        controlsRow.add(searchWrap, BorderLayout.EAST);

        topBar.add(titleRow, BorderLayout.NORTH);
        topBar.add(controlsRow, BorderLayout.SOUTH);

        JScrollPane sp = new JScrollPane(table);
        ModernUI.styleDarkBoxScrollPane(sp);
        rightCard.add(topBar, BorderLayout.NORTH);
        rightCard.add(sp, BorderLayout.CENTER);
        return rightCard;
    }

    private void setTableFilter(String tipe) {
        this.selectedTableFilter = tipe;
        updateTableFilterPills();
        refreshTable();
    }

    private void updateTableFilterPills() {
        pillTblSemua.setPillSelected("Semua".equals(selectedTableFilter));
        pillTblFilm.setPillSelected("Film Populer".equals(selectedTableFilter));
        pillTblAnime.setPillSelected("Anime Populer".equals(selectedTableFilter));
    }

    public void reloadRelationalCombos() {
        isLoadingForm = true;
        KategoriGenre prevGenre = (KategoriGenre) cmbGenre.getSelectedItem();
        StudioProduksi prevStudio = (StudioProduksi) cmbStudio.getSelectedItem();

        allGenres = genreController.ambilSemuaGenre();
        allStudios = studioController.ambilSemuaStudio();

        filterGenreComboByTipe(selectedFormTipe, prevGenre != null ? prevGenre.getIdGenre() : 0);

        cmbStudio.removeAllItems();
        for (StudioProduksi s : allStudios) {
            cmbStudio.addItem(s);
        }
        if (prevStudio != null) {
            cmbStudio.setSelectedItem(prevStudio);
        }
        isLoadingForm = false;
    }

    private void filterGenreComboByTipe(String tipe, int preferredGenreId) {
        cmbGenre.removeAllItems();
        KategoriGenre matched = null;
        for (KategoriGenre g : allGenres) {
            if (tipe == null || tipe.equalsIgnoreCase(g.getKategoriUtama())) {
                cmbGenre.addItem(g);
                if (g.getIdGenre() == preferredGenreId) {
                    matched = g;
                }
            }
        }
        if (cmbGenre.getItemCount() == 0) {
            for (KategoriGenre g : allGenres) {
                cmbGenre.addItem(g);
                if (g.getIdGenre() == preferredGenreId) {
                    matched = g;
                }
            }
        }
        if (matched != null) {
            cmbGenre.setSelectedItem(matched);
        }
    }

    public void refreshTable() {
        String kw = txtCariTabel.getText();
        currentList = filmController.cariDanFilterFilm(kw, selectedTableFilter, 0, "indeks_popularitas DESC");
        lblTableCount.setText(currentList.size() + " Entri");
        tableModel.setRowCount(0);

        for (Film f : currentList) {
            ImageIcon thumb = ImageUtil.createCachedThumbnailIcon(f.getPosterData(), f.getPosterPath(), f.getJudul(), 38, 54, 7);
            tableModel.addRow(new Object[]{
                thumb,
                f.getKodeFilm(),
                f.getJudul() + " (" + f.getTahunRilis() + ")",
                f.isAnime() ? "Anime" : "Film",
                f.getNamaGenre(),
                String.format(Locale.US, "%.2f", f.getSkorGabungan()),
                String.format(Locale.US, "%.2f", f.getIndeksPopularitas()),
                String.format(Locale.US, "$%.1fM", f.getPendapatanJutaUsd())
            });
        }
    }

    private void reselectFilmById(int idFilm) {
        for (int modelIdx = 0; modelIdx < currentList.size(); modelIdx++) {
            if (currentList.get(modelIdx).getIdFilm() == idFilm) {
                int viewIdx = table.convertRowIndexToView(modelIdx);
                if (viewIdx >= 0) {
                    suppressTableSelection = true;
                    try {
                        table.setRowSelectionInterval(viewIdx, viewIdx);
                        table.scrollRectToVisible(table.getCellRect(viewIdx, 0, true));
                    } finally {
                        suppressTableSelection = false;
                    }
                }
                populateFormFromFilm(currentList.get(modelIdx));
                break;
            }
        }
    }

    public void selectAndLoadFilm(Film target) {
        if (target == null) {
            return;
        }
        txtCariTabel.setText("");
        selectedTableFilter = "Semua";
        updateTableFilterPills();
        reloadRelationalCombos();
        refreshTable();
        reselectFilmById(target.getIdFilm());
    }

    private void populateFormFromFilm(Film f) {
        cleanupUncommittedUpload();
        isLoadingForm = true;
        selectedFilmId = f.getIdFilm();
        loadedSnapshot = f;
        txtKode.setText(f.getKodeFilm());
        txtJudul.setText(f.getJudul());
        setFormTipe(f.getTipeTayangan(), f.getIdGenre(), false);
        filterGenreComboByTipe(f.getTipeTayangan(), f.getIdGenre());

        for (int i = 0; i < cmbStudio.getItemCount(); i++) {
            if (cmbStudio.getItemAt(i).getIdStudio() == f.getIdStudio()) {
                cmbStudio.setSelectedIndex(i);
                break;
            }
        }

        txtSutradara.setText(f.getSutradara());
        txtTahun.setText(String.valueOf(f.getTahunRilis()));
        txtDurasi.setText(String.valueOf(f.getDurasiMenit()));
        sldKritikus.setValue(clampSlider(f.getRatingKritikus()));
        sldPenonton.setValue(clampSlider(f.getRatingPenonton()));
        lblKritikusVal.setText(String.format(Locale.US, "%.1f / 10", f.getRatingKritikus()));
        lblPenontonVal.setText(String.format(Locale.US, "%.1f / 10", f.getRatingPenonton()));
        txtJumlahVote.setText(String.valueOf(f.getJumlahVote()));
        txtPendapatan.setText(String.valueOf(f.getPendapatanJutaUsd()));
        txtSinopsis.setText(f.getSinopsis());
        updateLivePreview();

        currentPosterPath = f.getPosterPath();
        currentPosterBlob = f.getPosterData();
        BufferedImage img = ImageUtil.loadPosterImage(currentPosterBlob, currentPosterPath, f.getJudul());
        posterPreview.setPosterImage(img);
        if (currentPosterBlob != null && currentPosterBlob.length > 0) {
            lblPosterStatus.setText("Poster tersimpan (" + Math.max(1, currentPosterBlob.length / 1024) + " KB)");
        } else if (currentPosterPath != null && !currentPosterPath.isBlank()) {
            lblPosterStatus.setText("Poster tersimpan (Lokal)");
        } else {
            lblPosterStatus.setText("Belum ada gambar poster");
        }

        isLoadingForm = false;
        updateFormModeButtons();
    }

    private int clampSlider(double val) {
        return Math.max(0, Math.min(100, (int) Math.round(val * 10)));
    }

    public void resetForm() {
        cleanupUncommittedUpload();
        isLoadingForm = true;
        selectedFilmId = 0;
        loadedSnapshot = null;
        txtKode.setText(filmController.buatKodeFilmOtomatis());
        txtJudul.setText("");
        setFormTipe("Film Populer", 0, false);
        filterGenreComboByTipe("Film Populer", 0);
        preselectMatchingStudio("Film Populer");
        txtSutradara.setText("");
        txtTahun.setText(String.valueOf(Year.now().getValue()));
        txtDurasi.setText("120");
        sldKritikus.setValue(85);
        sldPenonton.setValue(88);
        lblKritikusVal.setText("8.5 / 10");
        lblPenontonVal.setText("8.8 / 10");
        txtJumlahVote.setText("250000");
        txtPendapatan.setText("300.0");
        txtSinopsis.setText("");
        updateLivePreview();
        currentPosterPath = "";
        currentPosterBlob = null;
        suppressTableSelection = true;
        try {
            table.clearSelection();
        } finally {
            suppressTableSelection = false;
        }
        posterPreview.setPosterImage(ImageUtil.createPlaceholder(152, 220, "Pilih Poster"));
        lblPosterStatus.setText("Belum ada gambar dipilih (JPG / PNG)");
        isLoadingForm = false;
        updateFormModeButtons();
    }

    private void updateFormModeButtons() {
        boolean isEdit = selectedFilmId > 0;
        btnAdd.setEnabled(!isEdit);
        btnUpdate.setEnabled(isEdit);
        btnDelete.setEnabled(isEdit);
        btnReset.setText(isEdit ? "Batal Edit" : "Reset Form");

        if (isEdit) {
            lblModeBadge.setText("MODE EDIT: " + txtKode.getText());
            lblModeBadge.setBackground(new Color(245, 158, 11, 48));
            lblModeBadge.setForeground(ModernUI.GOLD_STAR);
        } else {
            lblModeBadge.setText("MODE: TAMBAH BARU");
            lblModeBadge.setBackground(new Color(16, 185, 129, 48));
            lblModeBadge.setForeground(ModernUI.EMERALD_BRIGHT);
        }
        lblModeBadge.repaint();
    }

    private void pilihGambarPoster() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Gambar Poster Film / Anime (JPG, JPEG, PNG)");
        chooser.setFileFilter(new FileNameExtensionFilter("File Gambar (JPG, JPEG, PNG)", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File selected = chooser.getSelectedFile();
            try {
                ImageUtil.UploadResult res = ImageUtil.processUploadedImage(selected, txtKode.getText());
                cleanupUncommittedUpload();
                uncommittedUploadPath = res.getRelativePath();
                currentPosterPath = res.getRelativePath();
                currentPosterBlob = res.getBlobBytes();
                posterPreview.setPosterImage(res.getBufferedImage());
                lblPosterStatus.setText(selected.getName() + " (" + Math.max(1, currentPosterBlob.length / 1024) + " KB)");
                notifyUser("Poster '" + selected.getName() + "' siap disimpan.", true);
            } catch (IOException ex) {
                notifyUser(ex.getMessage(), false);
            }
        }
    }

    private void aksiTambah() {
        ActionResult res = filmController.simpanFilmBaru(
                txtKode.getText(),
                txtJudul.getText(),
                selectedFormTipe,
                (KategoriGenre) cmbGenre.getSelectedItem(),
                (StudioProduksi) cmbStudio.getSelectedItem(),
                txtSutradara.getText(),
                txtTahun.getText(),
                txtDurasi.getText(),
                String.format(Locale.US, "%.1f", sldKritikus.getValue() / 10.0),
                String.format(Locale.US, "%.1f", sldPenonton.getValue() / 10.0),
                txtJumlahVote.getText(),
                txtPendapatan.getText(),
                txtSinopsis.getText(),
                currentPosterPath,
                currentPosterBlob
        );
        tampilkanHasilDanSegarkan(res, true, 0);
    }

    private void aksiUbah() {
        int keepId = selectedFilmId;
        ActionResult res = filmController.perbaruiFilm(
                selectedFilmId,
                txtKode.getText(),
                txtJudul.getText(),
                selectedFormTipe,
                (KategoriGenre) cmbGenre.getSelectedItem(),
                (StudioProduksi) cmbStudio.getSelectedItem(),
                txtSutradara.getText(),
                txtTahun.getText(),
                txtDurasi.getText(),
                String.format(Locale.US, "%.1f", sldKritikus.getValue() / 10.0),
                String.format(Locale.US, "%.1f", sldPenonton.getValue() / 10.0),
                txtJumlahVote.getText(),
                txtPendapatan.getText(),
                txtSinopsis.getText(),
                currentPosterPath,
                currentPosterBlob
        );
        tampilkanHasilDanSegarkan(res, false, keepId);
    }

    private void aksiHapus() {
        if (selectedFilmId <= 0) {
            return;
        }
        String targetJudul = (loadedSnapshot != null && loadedSnapshot.getJudul() != null && !loadedSnapshot.getJudul().isBlank())
                ? loadedSnapshot.getJudul()
                : txtJudul.getText().trim();
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus tayangan '" + targetJudul + "' dari katalog?",
                "Konfirmasi Hapus Data",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirm == JOptionPane.YES_OPTION) {
            ActionResult res = filmController.hapusFilm(selectedFilmId, targetJudul);
            tampilkanHasilDanSegarkan(res, true, 0);
        }
    }

    private void focusFieldByKey(String key) {
        if (key == null) {
            return;
        }
        JComponent target = switch (key) {
            case "kode" -> txtKode;
            case "judul" -> txtJudul;
            case "genre" -> cmbGenre;
            case "studio" -> cmbStudio;
            case "sutradara" -> txtSutradara;
            case "tahun" -> txtTahun;
            case "durasi" -> txtDurasi;
            case "vote" -> txtJumlahVote;
            case "pendapatan" -> txtPendapatan;
            case "sinopsis" -> txtSinopsis;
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
                    success ? "Berhasil" : "Validasi / Perhatian",
                    success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE
            );
        }
    }

    private void tampilkanHasilDanSegarkan(ActionResult res, boolean resetAfter, int keepId) {
        if (res.isSuccess()) {
            uncommittedUploadPath = null;
            notifyUser(res.getMessage(), true);
            refreshTable();
            if (resetAfter) {
                resetForm();
            } else if (keepId > 0) {
                reselectFilmById(keepId);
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
