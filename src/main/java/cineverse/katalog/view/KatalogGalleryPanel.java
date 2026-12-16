package cineverse.katalog.view;

import cineverse.katalog.config.DatabaseConfig;
import cineverse.katalog.controller.FilmController;
import cineverse.katalog.controller.KategoriGenreController;
import cineverse.katalog.model.Film;
import cineverse.katalog.model.KategoriGenre;
import cineverse.katalog.model.RingkasanAnalitik;
import cineverse.katalog.util.ImageUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.Scrollable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

@SuppressWarnings("serial")
public final class KatalogGalleryPanel extends JPanel {

    private final FilmController filmController;
    private final KategoriGenreController genreController;
    private final Consumer<Film> onEditInCrud;

    private String selectedTipe = "Semua";
    private final ModernUI.FilterPillButton pillSemua = ModernUI.createFilterPill("Semua", ModernUI.PRIMARY_BLUE);
    private final ModernUI.FilterPillButton pillFilm = ModernUI.createFilterPill("Film Populer", ModernUI.WARNING_AMBER);
    private final ModernUI.FilterPillButton pillAnime = ModernUI.createFilterPill("Anime Populer", ModernUI.ANIME_PINK);

    private final JTextField txtSearch = ModernUI.createTextField(14, "Judul, sutradara, studio...");
    private final JComboBox<GenreFilterItem> cmbGenre = new JComboBox<>();
    private final JComboBox<SortOption> cmbSort = new JComboBox<>(new SortOption[]{
        new SortOption("Indeks Popularitas", "indeks_popularitas DESC", "TERPOPULER", true),
        new SortOption("Skor Gabungan Tertinggi", "skor_gabungan DESC", "SKOR TERTINGGI", true),
        new SortOption("Box Office Tertinggi", "pendapatan_juta_usd DESC", "BOX OFFICE TERTINGGI", true),
        new SortOption("Tahun Rilis Terbaru", "tahun_rilis DESC", "RILIS TERBARU", false),
        new SortOption("Judul (A - Z)", "judul ASC", "SOROTAN KATALOG", false)
    });

    private final JLabel lblCountInfo = new JLabel("Memuat katalog...");
    private final JPanel heroContainer = new JPanel(new BorderLayout());
    private final JPanel cardsGrid = new JPanel(new ModernUI.WrapLayout(FlowLayout.LEFT, 16, 16));
    private final JScrollPane mainScrollPane;
    private boolean updatingFilters = false;

    public KatalogGalleryPanel(
            FilmController filmController,
            KategoriGenreController genreController,
            Consumer<Film> onEditInCrud
    ) {
        this.filmController = filmController;
        this.genreController = genreController;
        this.onEditInCrud = onEditInCrud;

        setLayout(new BorderLayout(0, 10));
        setOpaque(false);

        ModernUI.styleComboBox(cmbGenre);
        ModernUI.styleComboBox(cmbSort);
        cmbGenre.setPreferredSize(new Dimension(176, 30));
        cmbSort.setPreferredSize(new Dimension(176, 30));
        txtSearch.setPreferredSize(new Dimension(168, 30));

        ViewportWidthPanel scrollContent = new ViewportWidthPanel(new BorderLayout(0, 10));
        scrollContent.setOpaque(false);
        scrollContent.setBorder(BorderFactory.createEmptyBorder(2, 2, 10, 8));

        JPanel topStack = new JPanel();
        topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));
        topStack.setOpaque(false);

        heroContainer.setOpaque(false);
        heroContainer.setAlignmentX(LEFT_ALIGNMENT);

        JPanel filterBar = buildFilterBar();
        filterBar.setAlignmentX(LEFT_ALIGNMENT);

        topStack.add(heroContainer);
        topStack.add(Box.createVerticalStrut(10));
        topStack.add(filterBar);

        cardsGrid.setOpaque(false);

        scrollContent.add(topStack, BorderLayout.NORTH);
        scrollContent.add(cardsGrid, BorderLayout.CENTER);

        mainScrollPane = new JScrollPane(scrollContent);
        ModernUI.styleScrollPane(mainScrollPane);
        mainScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        mainScrollPane.getVerticalScrollBar().setUnitIncrement(26);
        add(mainScrollPane, BorderLayout.CENTER);

        updatePillStates();
        reloadGenreFilterOptions();
        refreshGallery();
    }

    private JPanel buildFilterBar() {
        ModernUI.GlassCardPanel filterCard = new ModernUI.GlassCardPanel(18, new Color(20, 26, 52, 215), ModernUI.BORDER_LIGHT);
        filterCard.setLayout(new BorderLayout(8, 6));
        filterCard.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));

        JPanel row1 = new JPanel(new BorderLayout(8, 4));
        row1.setOpaque(false);

        JPanel pillsWrap = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        pillsWrap.setOpaque(false);
        pillSemua.addActionListener(e -> setTipeFilter("Semua"));
        pillFilm.addActionListener(e -> setTipeFilter("Film Populer"));
        pillAnime.addActionListener(e -> setTipeFilter("Anime Populer"));
        pillsWrap.add(pillSemua);
        pillsWrap.add(pillFilm);
        pillsWrap.add(pillAnime);

        JPanel searchQuick = new JPanel(new ModernUI.WrapLayout(FlowLayout.LEFT, 7, 4));
        searchQuick.setOpaque(false);
        searchQuick.add(ModernUI.createFieldLabel("Cari:"));
        txtSearch.setToolTipText("Ketik judul, sutradara, genre, atau studio...");
        searchQuick.add(txtSearch);
        searchQuick.add(ModernUI.createFieldLabel("Genre:"));
        searchQuick.add(cmbGenre);
        searchQuick.add(ModernUI.createFieldLabel("Urutkan:"));
        searchQuick.add(cmbSort);

        JButton btnReset = ModernUI.createOutlineButton("Reset");
        btnReset.addActionListener(e -> {
            updatingFilters = true;
            selectedTipe = "Semua";
            txtSearch.setText("");
            reloadGenreFilterOptions();
            if (cmbGenre.getItemCount() > 0) {
                cmbGenre.setSelectedIndex(0);
            }
            cmbSort.setSelectedIndex(0);
            updatingFilters = false;
            updatePillStates();
            refreshGallery();
        });
        searchQuick.add(btnReset);

        ModernUI.attachDebouncedSearch(txtSearch, 220, () -> {
            if (!updatingFilters) {
                refreshGallery();
            }
        });

        cmbGenre.addActionListener(e -> {
            if (!updatingFilters) {
                refreshGallery();
            }
        });
        cmbSort.addActionListener(e -> {
            if (!updatingFilters) {
                refreshGallery();
            }
        });

        row1.add(pillsWrap, BorderLayout.NORTH);
        JPanel controlsRow = new JPanel(new BorderLayout(8, 0));
        controlsRow.setOpaque(false);
        controlsRow.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
        controlsRow.add(searchQuick, BorderLayout.CENTER);

        JPanel bottomRow = new JPanel(new BorderLayout(10, 0));
        bottomRow.setOpaque(false);
        bottomRow.setBorder(BorderFactory.createEmptyBorder(2, 4, 0, 4));
        lblCountInfo.setFont(ModernUI.FONT_BOLD);
        lblCountInfo.setForeground(ModernUI.PRIMARY_LIGHT);
        JLabel hint = new JLabel("Klik poster untuk melihat detail tayangan");
        hint.setFont(ModernUI.FONT_SMALL);
        hint.setForeground(ModernUI.TEXT_MUTED);
        hint.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 4));
        bottomRow.add(lblCountInfo, BorderLayout.CENTER);
        bottomRow.add(hint, BorderLayout.EAST);

        filterCard.add(row1, BorderLayout.NORTH);
        filterCard.add(controlsRow, BorderLayout.CENTER);
        filterCard.add(bottomRow, BorderLayout.SOUTH);
        return filterCard;
    }

    private void setTipeFilter(String tipe) {
        this.selectedTipe = tipe;
        updatePillStates();
        reloadGenreFilterOptions();
        refreshGallery();
    }

    private void updatePillStates() {
        pillSemua.setPillSelected("Semua".equals(selectedTipe));
        pillFilm.setPillSelected("Film Populer".equals(selectedTipe));
        pillAnime.setPillSelected("Anime Populer".equals(selectedTipe));
    }

    public void reloadGenreFilterOptions() {
        boolean prevUpdating = updatingFilters;
        updatingFilters = true;
        GenreFilterItem current = (GenreFilterItem) cmbGenre.getSelectedItem();
        int prevId = current != null ? current.idGenre : 0;

        cmbGenre.removeAllItems();
        cmbGenre.addItem(new GenreFilterItem(0, "Semua Genre"));
        List<KategoriGenre> genres = genreController.ambilSemuaGenre();
        boolean restored = false;
        for (KategoriGenre g : genres) {
            if (!"Semua".equals(selectedTipe) && !selectedTipe.equalsIgnoreCase(g.getKategoriUtama())) {
                continue;
            }
            GenreFilterItem item = new GenreFilterItem(g.getIdGenre(), g.getNamaGenre());
            cmbGenre.addItem(item);
            if (g.getIdGenre() == prevId) {
                cmbGenre.setSelectedItem(item);
                restored = true;
            }
        }
        if (!restored && cmbGenre.getItemCount() > 0) {
            cmbGenre.setSelectedIndex(0);
        }
        updatingFilters = prevUpdating;
    }

    public void focusSearchBox() {
        txtSearch.requestFocusInWindow();
        txtSearch.selectAll();
    }

    public void refreshGallery() {
        String keyword = txtSearch.getText();
        GenreFilterItem genreItem = (GenreFilterItem) cmbGenre.getSelectedItem();
        int idGenre = genreItem != null ? genreItem.idGenre : 0;
        SortOption sortOpt = (SortOption) cmbSort.getSelectedItem();
        String sortSql = sortOpt != null ? sortOpt.sqlOrder : "indeks_popularitas DESC";
        boolean hasSearch = keyword != null && !keyword.isBlank();
        boolean showRank = (sortOpt == null || sortOpt.ranked) && !hasSearch;
        String heroBadgeLabel = hasSearch
                ? "HASIL PENCARIAN"
                : (sortOpt != null ? sortOpt.heroBadge : "TERPOPULER");

        RingkasanAnalitik sum = filmController.ambilRingkasanAnalitik();
        pillSemua.setText("Semua (" + sum.getTotalKatalog() + ")");
        pillFilm.setText("Film Populer (" + sum.getTotalFilmPopuler() + ")");
        pillAnime.setText("Anime Populer (" + sum.getTotalAnimePopuler() + ")");

        List<Film> films = filmController.cariDanFilterFilm(keyword, selectedTipe, idGenre, sortSql);

        long countAnime = films.stream().filter(Film::isAnime).count();
        long countMovie = films.size() - countAnime;
        lblCountInfo.setText(String.format(
                "Menampilkan %d Tayangan (%d Film Populer • %d Anime Populer)",
                films.size(), countMovie, countAnime
        ));

        heroContainer.removeAll();
        if (!films.isEmpty()) {
            heroContainer.add(buildHeroSpotlight(films.get(0), heroBadgeLabel, showRank), BorderLayout.CENTER);
        }
        heroContainer.revalidate();
        heroContainer.repaint();

        cardsGrid.removeAll();
        if (films.isEmpty()) {
            JPanel empty = ModernUI.createCardPanel();
            empty.setPreferredSize(new Dimension(620, 128));
            empty.setLayout(new BorderLayout(0, 6));
            String msg = DatabaseConfig.isConnectionHealthy()
                    ? "Tidak ada Film / Anime yang cocok dengan filter pencarian."
                    : "Koneksi database terputus. Pastikan layanan MySQL aktif lalu klik 'Segarkan Data'.";
            JLabel lblEmpty = new JLabel(msg, SwingConstants.CENTER);
            lblEmpty.setFont(ModernUI.FONT_SUBTITLE);
            lblEmpty.setForeground(DatabaseConfig.isConnectionHealthy() ? ModernUI.TEXT_MUTED : ModernUI.WARNING_AMBER);
            empty.add(lblEmpty, BorderLayout.CENTER);
            cardsGrid.add(empty);
        } else {
            int rank = 1;
            for (Film film : films) {
                cardsGrid.add(createPosterCard(film, showRank ? rank++ : 0));
            }
        }
        cardsGrid.revalidate();
        cardsGrid.repaint();
        SwingUtilities.invokeLater(() -> mainScrollPane.getVerticalScrollBar().setValue(0));
    }

    private JPanel buildHeroSpotlight(Film topFilm, String heroBadgeLabel, boolean showRank) {
        BufferedImage posterImg = ImageUtil.loadPosterImage(topFilm.getPosterData(), topFilm.getPosterPath(), topFilm.getJudul());
        HeroBannerPanel banner = new HeroBannerPanel(posterImg, topFilm.isAnime());
        banner.setLayout(new BorderLayout(16, 0));
        banner.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        ImageUtil.PosterCanvas heroPoster = new ImageUtil.PosterCanvas(posterImg, 94, 136, 14);
        if (showRank) {
            heroPoster.setOverlay(1, 0, topFilm.isAnime());
        }
        heroPoster.setBorderColor(new Color(255, 255, 255, 75));
        heroPoster.enableClickableCursor();
        heroPoster.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openDetail(topFilm);
            }
        });

        JPanel centerInfo = new JPanel();
        centerInfo.setLayout(new BoxLayout(centerInfo, BoxLayout.Y_AXIS));
        centerInfo.setOpaque(false);

        JPanel badgeLine = new JPanel(new FlowLayout(FlowLayout.LEFT, 7, 0));
        badgeLine.setOpaque(false);
        badgeLine.setAlignmentX(LEFT_ALIGNMENT);
        badgeLine.add(ModernUI.createBadge(heroBadgeLabel, new Color(245, 158, 11, 48), ModernUI.GOLD_STAR));
        badgeLine.add(ModernUI.createBadge(
                (topFilm.isAnime() ? "ANIME" : "FILM") + " • " + topFilm.getTahunRilis(),
                topFilm.isAnime() ? new Color(236, 72, 153, 55) : new Color(37, 99, 235, 55),
                topFilm.isAnime() ? new Color(249, 168, 212) : ModernUI.PRIMARY_LIGHT
        ));
        JLabel lblStudioDir = new JLabel(topFilm.getNamaStudio() + " • " + topFilm.getSutradara());
        lblStudioDir.setFont(ModernUI.FONT_SMALL_BOLD);
        lblStudioDir.setForeground(ModernUI.TEXT_SECONDARY);
        badgeLine.add(lblStudioDir);

        JLabel lblHeroTitle = new JLabel(topFilm.getJudul());
        lblHeroTitle.setFont(new Font("Segoe UI", Font.BOLD, 21));
        lblHeroTitle.setForeground(Color.WHITE);
        lblHeroTitle.setBorder(BorderFactory.createEmptyBorder(4, 6, 3, 0));
        lblHeroTitle.setAlignmentX(LEFT_ALIGNMENT);

        String sinText = (topFilm.getSinopsis() == null || topFilm.getSinopsis().isBlank())
                ? "Belum ada sinopsis untuk tayangan ini."
                : truncate(topFilm.getSinopsis().trim(), 190);
        JTextArea lblSinopsis = ModernUI.createTextArea(2, 0);
        lblSinopsis.setText(sinText);
        lblSinopsis.setEditable(false);
        lblSinopsis.setFocusable(false);
        lblSinopsis.setOpaque(false);
        lblSinopsis.setBackground(new Color(0, 0, 0, 0));
        lblSinopsis.setForeground(ModernUI.TEXT_SECONDARY);
        lblSinopsis.setFont(ModernUI.FONT_BODY);
        lblSinopsis.setBorder(BorderFactory.createEmptyBorder(0, 6, 5, 8));
        lblSinopsis.setAlignmentX(LEFT_ALIGNMENT);
        lblSinopsis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

        JPanel metricsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 0));
        metricsRow.setOpaque(false);
        metricsRow.setAlignmentX(LEFT_ALIGNMENT);

        JPanel starMetric = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(ModernUI.GOLD_STAR);
                ImageUtil.drawVectorStar(g2, 8.0, getHeight() / 2.0, 6.4, 2.8);
                g2.dispose();
            }
        };
        starMetric.setOpaque(false);
        starMetric.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 2));
        JLabel lblHeroScore = new JLabel(String.format(Locale.US, "%.2f", topFilm.getSkorGabungan()));
        lblHeroScore.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblHeroScore.setForeground(Color.WHITE);
        JLabel lblHeroScoreUnit = new JLabel("/ 10 (Skor Gabungan)");
        lblHeroScoreUnit.setFont(ModernUI.FONT_SMALL);
        lblHeroScoreUnit.setForeground(ModernUI.TEXT_MUTED);
        starMetric.add(lblHeroScore);
        starMetric.add(lblHeroScoreUnit);

        JLabel lblHeroIdx = new JLabel(String.format(Locale.US, "Indeks Popularitas: %.2f", topFilm.getIndeksPopularitas()));
        lblHeroIdx.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblHeroIdx.setForeground(ModernUI.PRIMARY_LIGHT);

        JLabel lblHeroBox = new JLabel(String.format(Locale.US, "Box Office: $%.1fM", topFilm.getPendapatanJutaUsd()));
        lblHeroBox.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblHeroBox.setForeground(ModernUI.EMERALD_BRIGHT);

        metricsRow.add(starMetric);
        metricsRow.add(lblHeroIdx);
        metricsRow.add(lblHeroBox);

        centerInfo.add(badgeLine);
        centerInfo.add(lblHeroTitle);
        centerInfo.add(lblSinopsis);
        centerInfo.add(metricsRow);

        JPanel ctaCol = new JPanel();
        ctaCol.setLayout(new BoxLayout(ctaCol, BoxLayout.Y_AXIS));
        ctaCol.setOpaque(false);
        ctaCol.setPreferredSize(new Dimension(176, 94));

        JButton btnHeroDetail = topFilm.isAnime()
                ? ModernUI.createAnimeButton("Lihat Detail Lengkap")
                : ModernUI.createPrimaryButton("Lihat Detail Lengkap");
        btnHeroDetail.setAlignmentX(CENTER_ALIGNMENT);
        btnHeroDetail.setMaximumSize(new Dimension(176, 36));
        btnHeroDetail.addActionListener(e -> openDetail(topFilm));

        JButton btnHeroEdit = ModernUI.createOutlineButton("Edit Tayangan");
        btnHeroEdit.setAlignmentX(CENTER_ALIGNMENT);
        btnHeroEdit.setMaximumSize(new Dimension(176, 34));
        btnHeroEdit.addActionListener(e -> {
            if (onEditInCrud != null) {
                onEditInCrud.accept(topFilm);
            }
        });

        ctaCol.add(Box.createVerticalGlue());
        ctaCol.add(btnHeroDetail);
        ctaCol.add(Box.createVerticalStrut(8));
        ctaCol.add(btnHeroEdit);
        ctaCol.add(Box.createVerticalGlue());

        banner.add(heroPoster, BorderLayout.WEST);
        banner.add(centerInfo, BorderLayout.CENTER);
        banner.add(ctaCol, BorderLayout.EAST);
        return banner;
    }

    private JPanel createPosterCard(Film film, int rank) {
        ModernUI.GlassCardPanel card = ModernUI.createHoverableCard(18, film.isAnime());
        card.setLayout(new BorderLayout(0, 8));
        card.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        card.setPreferredSize(new Dimension(226, 412));

        BufferedImage img = ImageUtil.loadPosterImage(film.getPosterData(), film.getPosterPath(), film.getJudul());
        ImageUtil.PosterCanvas posterCanvas = new ImageUtil.PosterCanvas(img, 206, 256, 14);
        posterCanvas.setOverlay(rank, film.getSkorGabungan(), film.isAnime());
        posterCanvas.enableClickableCursor();
        posterCanvas.setToolTipText("Klik poster untuk melihat detail tayangan");
        posterCanvas.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openDetail(film);
            }
        });

        JPanel infoBox = new JPanel();
        infoBox.setLayout(new BoxLayout(infoBox, BoxLayout.Y_AXIS));
        infoBox.setOpaque(false);
        infoBox.setBorder(BorderFactory.createEmptyBorder(1, 2, 0, 2));
        infoBox.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        infoBox.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                openDetail(film);
            }
        });

        JPanel tagRow = new JPanel(new BorderLayout(4, 0));
        tagRow.setOpaque(false);
        tagRow.setAlignmentX(LEFT_ALIGNMENT);

        JPanel leftTags = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        leftTags.setOpaque(false);
        Color tipeBg = film.isAnime() ? new Color(236, 72, 153, 46) : new Color(245, 158, 11, 46);
        Color tipeFg = film.isAnime() ? new Color(249, 168, 212) : ModernUI.GOLD_STAR;
        leftTags.add(ModernUI.createBadge(film.isAnime() ? "ANIME" : "FILM", tipeBg, tipeFg));
        leftTags.add(ModernUI.createBadge(film.getBatasUsia(), new Color(255, 255, 255, 16), ModernUI.TEXT_SECONDARY));
        JLabel lblYear = new JLabel(String.valueOf(film.getTahunRilis()));
        lblYear.setFont(ModernUI.FONT_SMALL_BOLD);
        lblYear.setForeground(ModernUI.TEXT_MUTED);
        leftTags.add(lblYear);

        JLabel lblDur = new JLabel(film.getDurasiMenit() + "m");
        lblDur.setFont(ModernUI.FONT_MONO);
        lblDur.setForeground(ModernUI.TEXT_MUTED);

        tagRow.add(leftTags, BorderLayout.WEST);
        tagRow.add(lblDur, BorderLayout.EAST);

        JLabel lblJudul = new JLabel(truncate(film.getJudul(), 24));
        lblJudul.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblJudul.setForeground(Color.WHITE);
        lblJudul.setToolTipText(film.getJudul());
        lblJudul.setAlignmentX(LEFT_ALIGNMENT);
        lblJudul.setMaximumSize(new Dimension(Integer.MAX_VALUE, 22));

        JPanel statLine = new JPanel(new BorderLayout());
        statLine.setOpaque(false);
        statLine.setAlignmentX(LEFT_ALIGNMENT);
        JLabel lblIdx = new JLabel(String.format(Locale.US, "Indeks: %.2f", film.getIndeksPopularitas()));
        lblIdx.setFont(ModernUI.FONT_SMALL_BOLD);
        lblIdx.setForeground(ModernUI.TEXT_SECONDARY);
        JLabel lblBox = new JLabel(String.format(Locale.US, "$%.1fM", film.getPendapatanJutaUsd()));
        lblBox.setFont(ModernUI.FONT_SMALL_BOLD);
        lblBox.setForeground(ModernUI.EMERALD_BRIGHT);
        statLine.add(lblIdx, BorderLayout.WEST);
        statLine.add(lblBox, BorderLayout.EAST);

        ScoreProgressBar scoreBar = new ScoreProgressBar(film.getSkorGabungan() / 10.0, film.isAnime());
        scoreBar.setAlignmentX(LEFT_ALIGNMENT);
        scoreBar.setPreferredSize(new Dimension(200, 5));
        scoreBar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 5));

        infoBox.add(tagRow);
        infoBox.add(Box.createVerticalStrut(5));
        infoBox.add(lblJudul);
        infoBox.add(Box.createVerticalStrut(3));
        infoBox.add(statLine);
        infoBox.add(Box.createVerticalStrut(5));
        infoBox.add(scoreBar);

        JPanel btnRow = new JPanel(new GridLayout(1, 2, 8, 0));
        btnRow.setOpaque(false);
        btnRow.setBorder(BorderFactory.createEmptyBorder(7, 2, 0, 2));

        JButton btnDetail = film.isAnime()
                ? ModernUI.createAnimeButton("Detail")
                : ModernUI.createPrimaryButton("Detail");
        btnDetail.addActionListener(e -> openDetail(film));

        JButton btnEdit = ModernUI.createOutlineButton("Edit");
        btnEdit.addActionListener(e -> {
            if (onEditInCrud != null) {
                onEditInCrud.accept(film);
            }
        });

        btnRow.add(btnDetail);
        btnRow.add(btnEdit);

        JPanel south = new JPanel(new BorderLayout());
        south.setOpaque(false);
        south.add(infoBox, BorderLayout.CENTER);
        south.add(btnRow, BorderLayout.SOUTH);

        card.add(posterCanvas, BorderLayout.CENTER);
        card.add(south, BorderLayout.SOUTH);
        card.propagateHoverToChildren();
        return card;
    }

    private void openDetail(Film film) {
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        Runnable editAction = onEditInCrud != null ? () -> onEditInCrud.accept(film) : null;
        new DetailFilmDialog(owner, film, editAction).setVisible(true);
    }

    private static String truncate(String text, int max) {
        if (text == null) {
            return "";
        }
        return text.length() <= max ? text : text.substring(0, Math.max(1, max - 2)) + "..";
    }

    private static final class HeroBannerPanel extends JPanel {
        private final BufferedImage backdrop;
        private final boolean isAnime;

        HeroBannerPanel(BufferedImage posterImg, boolean isAnime) {
            this.isAnime = isAnime;
            this.backdrop = posterImg != null ? ImageUtil.progressiveScale(posterImg, 120, 180) : null;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            int w = getWidth();
            int h = getHeight();

            Shape oldClip = g2.getClip();
            RoundRectangle2D.Float clip = new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 22, 22);
            g2.clip(clip);

            g2.setPaint(new GradientPaint(0, 0, new Color(13, 19, 44), w, h, isAnime ? new Color(48, 17, 66) : new Color(18, 35, 78)));
            g2.fillRect(0, 0, w, h);

            if (backdrop != null) {
                g2.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, 0.24f));
                int drawW = (int) (w * 0.52);
                g2.drawImage(backdrop, w - drawW, -30, drawW + 20, h + 60, null);
                g2.setComposite(java.awt.AlphaComposite.SrcOver);
            }

            g2.setPaint(new GradientPaint(0, 0, new Color(10, 15, 36, 242), w * 0.85f, 0, new Color(14, 21, 56, 150)));
            g2.fillRect(0, 0, w, h);

            g2.setClip(oldClip);
            g2.setColor(isAnime ? new Color(236, 72, 153, 95) : new Color(96, 165, 250, 95));
            g2.drawRoundRect(0, 0, w - 1, h - 1, 22, 22);
            g2.dispose();
        }
    }

    private static final class ScoreProgressBar extends JPanel {
        private final double ratio;
        private final boolean isAnime;

        ScoreProgressBar(double ratio, boolean isAnime) {
            this.ratio = Math.max(0.05, Math.min(1.0, ratio));
            this.isAnime = isAnime;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(ModernUI.SURFACE_HIGHEST);
            g2.fillRoundRect(0, 0, w, h, h, h);
            int fillW = Math.max(h, (int) Math.round(w * ratio));
            g2.setPaint(isAnime
                    ? new GradientPaint(0, 0, ModernUI.ANIME_PINK, fillW, 0, ModernUI.ANIME_PURPLE)
                    : new GradientPaint(0, 0, ModernUI.PRIMARY_BLUE, fillW, 0, ModernUI.VIOLET_ACCENT));
            g2.fillRoundRect(0, 0, fillW, h, h, h);
            g2.dispose();
        }
    }

    private static final class ViewportWidthPanel extends JPanel implements Scrollable {
        ViewportWidthPanel(java.awt.LayoutManager layout) {
            super(layout);
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 26;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 120;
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

    private record GenreFilterItem(int idGenre, String label) {
        @Override
        public String toString() {
            return label;
        }
    }

    private record SortOption(String label, String sqlOrder, String heroBadge, boolean ranked) {
        @Override
        public String toString() {
            return label;
        }
    }
}
