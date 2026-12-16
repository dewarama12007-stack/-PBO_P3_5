package cineverse.katalog.view;

import cineverse.katalog.config.DatabaseConfig;
import cineverse.katalog.controller.FilmController;
import cineverse.katalog.controller.KategoriGenreController;
import cineverse.katalog.controller.StudioProduksiController;
import cineverse.katalog.model.Film;
import cineverse.katalog.model.RingkasanAnalitik;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

@SuppressWarnings("serial")
public final class MainFrame extends JFrame {

    private static final String PAGE_GALLERY = "GALLERY";
    private static final String PAGE_FILM = "FILM_CRUD";
    private static final String PAGE_GENRE = "GENRE_CRUD";
    private static final String PAGE_STUDIO = "STUDIO_CRUD";
    private static final String PAGE_ANALITIK = "ANALITIK";

    private final FilmController filmController;
    private final KategoriGenreController genreController;
    private final StudioProduksiController studioController;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentCards = new JPanel(cardLayout);
    private final Map<String, ModernUI.SidebarNavButton> navButtons = new LinkedHashMap<>();
    private String activePageKey = PAGE_GALLERY;

    private final JLabel lblPageTitle = new JLabel("Galeri Katalog Film & Anime Populer");
    private final JLabel lblPageTag = ModernUI.createBadge("GALERI", new Color(37, 99, 235, 55), ModernUI.PRIMARY_LIGHT);
    private final JLabel lblPageSubtitle = new JLabel("Jelajahi koleksi poster, skor gabungan kritikus & penonton, serta indeks popularitas.");
    private final JLabel lblDbStatus = new JLabel("● Database Terhubung");
    private final JLabel lblDbName = new JLabel();
    private final JLabel lblDbHost = new JLabel();

    private final JLabel lblSidebarTotal = new JLabel("0 Judul");
    private final JLabel lblSidebarSplit = new JLabel("0 Film • 0 Anime");
    private final RatioBarWidget ratioBar = new RatioBarWidget();
    private final ModernUI.ToastBanner toastBanner = new ModernUI.ToastBanner();

    private KatalogGalleryPanel galleryPanel;
    private FilmCrudPanel filmCrudPanel;
    private GenreCrudPanel genreCrudPanel;
    private StudioCrudPanel studioCrudPanel;
    private AnalitikNilaiTambahPanel analitikPanel;

    public MainFrame() {
        super("CineVerse — Katalog Film & Anime Populer");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1360, 820);
        setMinimumSize(new Dimension(1120, 680));
        setLocationRelativeTo(null);

        this.filmController = new FilmController();
        this.genreController = new KategoriGenreController();
        this.studioController = new StudioProduksiController();

        ModernUI.CinematicRootPanel root = new ModernUI.CinematicRootPanel();
        root.setLayout(new BorderLayout(14, 0));
        root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        setContentPane(root);

        root.add(buildSidebar(), BorderLayout.WEST);
        root.add(buildRightWorkspace(), BorderLayout.CENTER);

        installKeyboardShortcuts();
        installCloseGuard();
        updateSidebarMetrics();
        switchPageInternal(PAGE_GALLERY, false);
    }

    private boolean confirmDiscardUnsavedChanges(String actionLabel) {
        String dirtyFormName = null;
        if (PAGE_FILM.equals(activePageKey) && filmCrudPanel != null && filmCrudPanel.hasUnsavedChanges()) {
            dirtyFormName = "Form Film & Anime";
        } else if (PAGE_GENRE.equals(activePageKey) && genreCrudPanel != null && genreCrudPanel.hasUnsavedChanges()) {
            dirtyFormName = "Form Kategori Genre";
        } else if (PAGE_STUDIO.equals(activePageKey) && studioCrudPanel != null && studioCrudPanel.hasUnsavedChanges()) {
            dirtyFormName = "Form Studio Produksi";
        }
        if (dirtyFormName == null) {
            return true;
        }
        int choice = JOptionPane.showConfirmDialog(
                MainFrame.this,
                "Masih ada perubahan yang belum disimpan pada " + dirtyFormName + ".\nYakin ingin " + actionLabel + " dan membuang perubahan?",
                "Perubahan Belum Disimpan",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (choice != JOptionPane.YES_OPTION) {
            return false;
        }
        if (PAGE_FILM.equals(activePageKey) && filmCrudPanel != null) {
            filmCrudPanel.resetForm();
        } else if (PAGE_GENRE.equals(activePageKey) && genreCrudPanel != null) {
            genreCrudPanel.resetForm();
        } else if (PAGE_STUDIO.equals(activePageKey) && studioCrudPanel != null) {
            studioCrudPanel.resetForm();
        }
        return true;
    }

    private void installCloseGuard() {
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (!confirmDiscardUnsavedChanges("menutup CineVerse")) {
                    return;
                }
                if (filmCrudPanel != null) {
                    filmCrudPanel.cleanupUncommittedUpload();
                }
                dispose();
                System.exit(0);
            }
        });
    }

    private void installKeyboardShortcuts() {
        JComponent rootPane = getRootPane();

        rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK), "FOCUS_SEARCH");
        rootPane.getActionMap().put("FOCUS_SEARCH", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                focusActiveSearch();
            }
        });

        rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_N, InputEvent.CTRL_DOWN_MASK), "QUICK_ADD");
        rootPane.getActionMap().put("QUICK_ADD", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                openQuickAddFilm(true);
            }
        });

        KeyStroke ksF5 = KeyStroke.getKeyStroke(KeyEvent.VK_F5, 0);
        KeyStroke ksCtrlR = KeyStroke.getKeyStroke(KeyEvent.VK_R, InputEvent.CTRL_DOWN_MASK);
        rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ksF5, "REFRESH_ALL");
        rootPane.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(ksCtrlR, "REFRESH_ALL");
        rootPane.getActionMap().put("REFRESH_ALL", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                refreshWithFeedback();
            }
        });
    }

    private void focusActiveSearch() {
        switch (activePageKey) {
            case PAGE_GALLERY -> galleryPanel.focusSearchBox();
            case PAGE_FILM -> filmCrudPanel.focusSearchBox();
            case PAGE_GENRE -> genreCrudPanel.focusSearchBox();
            case PAGE_STUDIO -> studioCrudPanel.focusSearchBox();
            default -> {
            }
        }
    }

    private JPanel buildSidebar() {
        ModernUI.GlassCardPanel sidebar = new ModernUI.GlassCardPanel(24, ModernUI.SIDEBAR_BG, ModernUI.BORDER_LIGHT);
        sidebar.setLayout(new BorderLayout(0, 14));
        sidebar.setPreferredSize(new Dimension(256, 0));
        sidebar.setBorder(BorderFactory.createEmptyBorder(18, 14, 16, 14));

        JPanel topSection = new JPanel();
        topSection.setLayout(new BoxLayout(topSection, BoxLayout.Y_AXIS));
        topSection.setOpaque(false);

        JPanel brandRow = new JPanel(new BorderLayout(11, 0));
        brandRow.setOpaque(false);
        brandRow.setAlignmentX(LEFT_ALIGNMENT);
        brandRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JPanel logoIcon = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                ModernUI.drawBrandLogo((Graphics2D) g, 0, 2, 40);
            }
        };
        logoIcon.setOpaque(false);
        logoIcon.setPreferredSize(new Dimension(42, 44));

        JPanel brandText = new JPanel();
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        brandText.setOpaque(false);

        JLabel lblBrand = new JLabel("CINEVERSE");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 21));
        lblBrand.setForeground(Color.WHITE);

        JLabel lblTag = new JLabel("KATALOG FILM & ANIME");
        lblTag.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblTag.setForeground(ModernUI.GOLD_STAR);

        brandText.add(lblBrand);
        brandText.add(Box.createVerticalStrut(2));
        brandText.add(lblTag);

        brandRow.add(logoIcon, BorderLayout.WEST);
        brandRow.add(brandText, BorderLayout.CENTER);

        JPanel divider = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setPaint(new GradientPaint(0, 0, new Color(255, 255, 255, 0), getWidth() / 2f, 0, new Color(255, 255, 255, 40), true));
                g2.fillRect(0, 0, getWidth(), 1);
                g2.dispose();
            }
        };
        divider.setOpaque(false);
        divider.setAlignmentX(LEFT_ALIGNMENT);
        divider.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        divider.setPreferredSize(new Dimension(210, 1));

        topSection.add(brandRow);
        topSection.add(Box.createVerticalStrut(14));
        topSection.add(divider);
        topSection.add(Box.createVerticalStrut(14));

        JLabel lblMenuTitle = new JLabel("NAVIGASI UTAMA");
        lblMenuTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblMenuTitle.setForeground(ModernUI.TEXT_MUTED);
        lblMenuTitle.setAlignmentX(LEFT_ALIGNMENT);
        lblMenuTitle.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 0));
        topSection.add(lblMenuTitle);

        addNavItem(topSection, PAGE_GALLERY, "Galeri Katalog", null);
        addNavItem(topSection, PAGE_FILM, "Kelola Film & Anime", null);
        addNavItem(topSection, PAGE_GENRE, "Kategori Genre", null);
        addNavItem(topSection, PAGE_STUDIO, "Studio Produksi", null);
        addNavItem(topSection, PAGE_ANALITIK, "Statistik & Analitik", null);

        topSection.add(Box.createVerticalStrut(14));
        topSection.add(buildSidebarStatsCard());

        JPanel dbCard = new ModernUI.GlassCardPanel(16, new Color(11, 16, 36, 230), ModernUI.BORDER_SUBTLE);
        dbCard.setLayout(new BoxLayout(dbCard, BoxLayout.Y_AXIS));
        dbCard.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        lblDbStatus.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblDbStatus.setForeground(ModernUI.EMERALD_BRIGHT);
        lblDbStatus.setAlignmentX(LEFT_ALIGNMENT);
        lblDbStatus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

        lblDbName.setFont(new Font("Consolas", Font.BOLD, 11));
        lblDbName.setForeground(ModernUI.TEXT_SECONDARY);
        lblDbName.setAlignmentX(LEFT_ALIGNMENT);
        lblDbName.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));

        lblDbHost.setFont(new Font("Consolas", Font.PLAIN, 10));
        lblDbHost.setForeground(ModernUI.TEXT_MUTED);
        lblDbHost.setAlignmentX(LEFT_ALIGNMENT);
        lblDbHost.setMaximumSize(new Dimension(Integer.MAX_VALUE, 18));
        refreshDbLabels();

        JButton btnDbConfig = ModernUI.createOutlineButton("Pengaturan Database");
        btnDbConfig.setFont(ModernUI.FONT_SMALL_BOLD);
        btnDbConfig.setAlignmentX(LEFT_ALIGNMENT);
        btnDbConfig.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        btnDbConfig.addActionListener(e -> {
            DatabaseSettingDialog dlg = new DatabaseSettingDialog(this);
            dlg.setVisible(true);
            if (dlg.isConnectedSuccess()) {
                refreshDbLabels();
                synchronizeAllViews();
                toastBanner.showToast("Koneksi database diperbarui: " + DatabaseConfig.getConnectionSummary(), true);
            }
        });

        dbCard.add(lblDbStatus);
        dbCard.add(Box.createVerticalStrut(5));
        dbCard.add(lblDbName);
        dbCard.add(Box.createVerticalStrut(2));
        dbCard.add(lblDbHost);
        dbCard.add(Box.createVerticalStrut(10));
        dbCard.add(btnDbConfig);

        sidebar.add(topSection, BorderLayout.NORTH);
        sidebar.add(dbCard, BorderLayout.SOUTH);
        return sidebar;
    }

    private void refreshDbLabels() {
        boolean healthy = DatabaseConfig.isConnectionHealthy();
        lblDbStatus.setText(healthy ? "● Database Terhubung" : "● Database Terputus");
        lblDbStatus.setForeground(healthy ? ModernUI.EMERALD_BRIGHT : ModernUI.DANGER_RED);
        lblDbName.setText(DatabaseConfig.getDatabaseName());
        lblDbHost.setText(DatabaseConfig.getHost() + ":" + DatabaseConfig.getPort());
    }

    private JPanel buildSidebarStatsCard() {
        ModernUI.GlassCardPanel statsCard = new ModernUI.GlassCardPanel(16, new Color(15, 22, 46, 210), ModernUI.BORDER_SUBTLE);
        statsCard.setLayout(new BoxLayout(statsCard, BoxLayout.Y_AXIS));
        statsCard.setAlignmentX(LEFT_ALIGNMENT);
        statsCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 94));
        statsCard.setBorder(BorderFactory.createEmptyBorder(11, 12, 11, 12));

        JPanel headRow = new JPanel(new BorderLayout(6, 0));
        headRow.setOpaque(false);
        headRow.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lblHead = new JLabel("Total Entri Aktif");
        lblHead.setFont(ModernUI.FONT_SMALL);
        lblHead.setForeground(ModernUI.TEXT_MUTED);

        lblSidebarTotal.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblSidebarTotal.setForeground(ModernUI.PRIMARY_LIGHT);

        headRow.add(lblHead, BorderLayout.CENTER);
        headRow.add(lblSidebarTotal, BorderLayout.EAST);

        ratioBar.setAlignmentX(LEFT_ALIGNMENT);
        ratioBar.setPreferredSize(new Dimension(200, 8));
        ratioBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 8));

        lblSidebarSplit.setFont(ModernUI.FONT_SMALL_BOLD);
        lblSidebarSplit.setForeground(ModernUI.TEXT_SECONDARY);
        lblSidebarSplit.setAlignmentX(LEFT_ALIGNMENT);

        statsCard.add(headRow);
        statsCard.add(Box.createVerticalStrut(8));
        statsCard.add(ratioBar);
        statsCard.add(Box.createVerticalStrut(7));
        statsCard.add(lblSidebarSplit);
        return statsCard;
    }

    private void addNavItem(JPanel container, String pageKey, String label, String badge) {
        ModernUI.SidebarNavButton btn = ModernUI.createSidebarButton(label, badge);
        btn.setAlignmentX(LEFT_ALIGNMENT);
        btn.addActionListener(e -> switchPage(pageKey));
        navButtons.put(pageKey, btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(6));
    }

    private JPanel buildRightWorkspace() {
        JPanel workspace = new JPanel(new BorderLayout(0, 10));
        workspace.setOpaque(false);

        ModernUI.GlassCardPanel topHeader = new ModernUI.GlassCardPanel(20, new Color(20, 26, 52, 215), ModernUI.BORDER_LIGHT);
        topHeader.setLayout(new BorderLayout(14, 0));
        topHeader.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 18));

        JPanel titleWrap = new JPanel(new BorderLayout(0, 3));
        titleWrap.setOpaque(false);

        JPanel titleLine = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        titleLine.setOpaque(false);
        lblPageTitle.setFont(ModernUI.FONT_TITLE);
        lblPageTitle.setForeground(ModernUI.TEXT_PRIMARY);
        lblPageTitle.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 12));
        titleLine.add(lblPageTitle);
        titleLine.add(lblPageTag);

        lblPageSubtitle.setFont(ModernUI.FONT_SMALL);
        lblPageSubtitle.setForeground(ModernUI.TEXT_MUTED);

        titleWrap.add(titleLine, BorderLayout.NORTH);
        titleWrap.add(lblPageSubtitle, BorderLayout.SOUTH);

        JPanel topRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        topRight.setOpaque(false);
        JButton btnRefreshAll = ModernUI.createOutlineButton("Segarkan Data");
        btnRefreshAll.setToolTipText("Segarkan seluruh data (F5 / Ctrl+R)");
        btnRefreshAll.addActionListener(e -> refreshWithFeedback());

        JButton btnQuickAdd = ModernUI.createPrimaryButton("+ Tambah Film / Anime");
        btnQuickAdd.setToolTipText("Tambah tayangan baru (Ctrl+N)");
        btnQuickAdd.addActionListener(e -> openQuickAddFilm(false));
        topRight.add(btnRefreshAll);
        topRight.add(btnQuickAdd);

        topHeader.add(titleWrap, BorderLayout.CENTER);
        topHeader.add(topRight, BorderLayout.EAST);

        Runnable syncCallback = this::synchronizeAllViews;
        BiConsumer<String, Boolean> toastCallback = toastBanner::showToast;
        java.util.function.Consumer<Film> editCallback = (Film selectedFilm) -> {
            if (switchPageInternal(PAGE_FILM, true)) {
                filmCrudPanel.selectAndLoadFilm(selectedFilm);
            }
        };

        galleryPanel = new KatalogGalleryPanel(filmController, genreController, editCallback);
        filmCrudPanel = new FilmCrudPanel(filmController, genreController, studioController, syncCallback, toastCallback);
        genreCrudPanel = new GenreCrudPanel(genreController, syncCallback, toastCallback);
        studioCrudPanel = new StudioCrudPanel(studioController, syncCallback, toastCallback);
        analitikPanel = new AnalitikNilaiTambahPanel(filmController, genreController, studioController, editCallback, toastCallback);

        contentCards.setOpaque(false);
        contentCards.add(galleryPanel, PAGE_GALLERY);
        contentCards.add(filmCrudPanel, PAGE_FILM);
        contentCards.add(genreCrudPanel, PAGE_GENRE);
        contentCards.add(studioCrudPanel, PAGE_STUDIO);
        contentCards.add(analitikPanel, PAGE_ANALITIK);

        JPanel southStack = new JPanel(new BorderLayout(0, 6));
        southStack.setOpaque(false);
        southStack.add(toastBanner, BorderLayout.NORTH);

        ModernUI.GlassCardPanel statusBar = new ModernUI.GlassCardPanel(14, new Color(16, 22, 46, 200), ModernUI.BORDER_SUBTLE);
        statusBar.setLayout(new BorderLayout(12, 0));
        statusBar.setBorder(BorderFactory.createEmptyBorder(7, 16, 7, 16));
        JLabel left = new JLabel("Pintasan: Ctrl+F Cari  •  Ctrl+N Tambah  •  F5 Segarkan  •  ESC Tutup Dialog");
        left.setFont(ModernUI.FONT_SMALL);
        left.setForeground(ModernUI.TEXT_MUTED);
        JLabel right = new JLabel("CineVerse • Katalog Film & Anime");
        right.setFont(ModernUI.FONT_SMALL_BOLD);
        right.setForeground(ModernUI.PRIMARY_LIGHT);
        statusBar.add(left, BorderLayout.CENTER);
        statusBar.add(right, BorderLayout.EAST);
        southStack.add(statusBar, BorderLayout.SOUTH);

        workspace.add(topHeader, BorderLayout.NORTH);
        workspace.add(contentCards, BorderLayout.CENTER);
        workspace.add(southStack, BorderLayout.SOUTH);
        return workspace;
    }

    private void openQuickAddFilm(boolean showToast) {
        if (!confirmDiscardUnsavedChanges("membuat entri baru")) {
            return;
        }
        switchPageInternal(PAGE_FILM, false);
        filmCrudPanel.resetForm();
        if (showToast) {
            toastBanner.showToast("Mode Tambah Baru siap (Ctrl+N).", true);
        }
    }

    private void switchPage(String pageKey) {
        switchPageInternal(pageKey, true);
    }

    private boolean switchPageInternal(String pageKey, boolean checkGuard) {
        if (checkGuard && !pageKey.equals(activePageKey) && !confirmDiscardUnsavedChanges("berpindah halaman")) {
            return false;
        }
        this.activePageKey = pageKey;
        cardLayout.show(contentCards, pageKey);
        for (Map.Entry<String, ModernUI.SidebarNavButton> entry : navButtons.entrySet()) {
            entry.getValue().setActive(entry.getKey().equals(pageKey));
        }

        switch (pageKey) {
            case PAGE_GALLERY -> {
                lblPageTitle.setText("Galeri Katalog Film & Anime Populer");
                setHeaderTag("GALERI", new Color(37, 99, 235, 65), ModernUI.PRIMARY_LIGHT);
                lblPageSubtitle.setText("Jelajahi koleksi poster, skor gabungan kritikus & penonton, serta indeks popularitas.");
                galleryPanel.refreshGallery();
            }
            case PAGE_FILM -> {
                lblPageTitle.setText("Kelola Katalog Film & Anime");
                setHeaderTag("KATALOG", new Color(16, 185, 129, 55), ModernUI.EMERALD_BRIGHT);
                lblPageSubtitle.setText("Tambah, ubah, dan kelola data film, anime, genre, studio, serta poster tayangan.");
            }
            case PAGE_GENRE -> {
                lblPageTitle.setText("Kategori Genre");
                setHeaderTag("GENRE", new Color(168, 85, 247, 55), new Color(216, 180, 254));
                lblPageSubtitle.setText("Kelola daftar genre, klasifikasi batas usia, dan ringkasan statistik per genre.");
            }
            case PAGE_STUDIO -> {
                lblPageTitle.setText("Studio Produksi");
                setHeaderTag("STUDIO", new Color(245, 158, 11, 55), ModernUI.GOLD_STAR);
                lblPageSubtitle.setText("Kelola daftar studio film global & anime Jepang beserta performa box office.");
            }
            case PAGE_ANALITIK -> {
                lblPageTitle.setText("Statistik & Analitik Katalog");
                setHeaderTag("ANALITIK", new Color(236, 72, 153, 55), new Color(244, 114, 182));
                lblPageSubtitle.setText("Ringkasan peringkat popularitas, skor gabungan, serta performa genre dan studio.");
                analitikPanel.refreshAnalytics();
            }
            default -> {
            }
        }
        updateSidebarMetrics();
        return true;
    }

    private void setHeaderTag(String text, Color bg, Color fg) {
        lblPageTag.setText(text);
        lblPageTag.setBackground(bg);
        lblPageTag.setForeground(fg);
        lblPageTag.repaint();
    }

    private void updateSidebarMetrics() {
        RingkasanAnalitik sum = filmController.ambilRingkasanAnalitik();
        refreshDbLabels();
        int total = sum.getTotalKatalog();
        int films = sum.getTotalFilmPopuler();
        int anime = sum.getTotalAnimePopuler();
        lblSidebarTotal.setText(total + " Judul");
        lblSidebarSplit.setText(films + " Film  •  " + anime + " Anime");
        ratioBar.setCounts(films, anime);
    }

    private void refreshWithFeedback() {
        boolean ok = DatabaseConfig.pingDatabase();
        synchronizeAllViews();
        if (ok) {
            toastBanner.showToast("Seluruh data katalog berhasil disegarkan.", true);
        } else {
            toastBanner.showToast("Koneksi database terputus (" + DatabaseConfig.getLastErrorMessage() + ")", ModernUI.DANGER_RED);
        }
    }

    private void synchronizeAllViews() {
        updateSidebarMetrics();
        galleryPanel.reloadGenreFilterOptions();
        galleryPanel.refreshGallery();
        filmCrudPanel.reloadRelationalCombos();
        filmCrudPanel.refreshTable();
        genreCrudPanel.refreshTable();
        studioCrudPanel.refreshTable();
        analitikPanel.refreshAnalytics();
    }

    private static final class RatioBarWidget extends JPanel {
        private int filmCount = 1;
        private int animeCount = 1;

        RatioBarWidget() {
            setOpaque(false);
        }

        void setCounts(int films, int anime) {
            this.filmCount = Math.max(0, films);
            this.animeCount = Math.max(0, anime);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(ModernUI.SURFACE_HIGHEST);
            g2.fillRoundRect(0, 0, w, h, h, h);

            int total = filmCount + animeCount;
            if (total > 0) {
                if (filmCount > 0 && animeCount == 0) {
                    g2.setPaint(new GradientPaint(0, 0, ModernUI.PRIMARY_BLUE, w, 0, ModernUI.PRIMARY_LIGHT));
                    g2.fillRoundRect(0, 0, w, h, h, h);
                } else if (animeCount > 0 && filmCount == 0) {
                    g2.setPaint(new GradientPaint(0, 0, ModernUI.ANIME_PINK, w, 0, ModernUI.ANIME_PURPLE));
                    g2.fillRoundRect(0, 0, w, h, h, h);
                } else {
                    int filmW = Math.max(8, Math.min(w - 8, (int) Math.round((double) filmCount * w / total)));
                    int animeW = Math.max(0, w - filmW);
                    g2.setPaint(new GradientPaint(0, 0, ModernUI.PRIMARY_BLUE, filmW, 0, ModernUI.PRIMARY_LIGHT));
                    g2.fillRoundRect(0, 0, filmW, h, h, h);
                    if (animeW > 0) {
                        g2.setPaint(new GradientPaint(filmW, 0, ModernUI.ANIME_PINK, w, 0, ModernUI.ANIME_PURPLE));
                        g2.fillRoundRect(Math.max(0, filmW - 2), 0, Math.min(w, animeW + 2), h, h, h);
                    }
                }
            }
            g2.dispose();
        }
    }
}
