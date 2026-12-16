package cineverse.katalog.view;

import cineverse.katalog.model.Film;
import cineverse.katalog.util.ImageUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.Scrollable;

@SuppressWarnings("serial")
public final class DetailFilmDialog extends JDialog {

    public DetailFilmDialog(Frame owner, Film film) {
        this(owner, film, null);
    }

    public DetailFilmDialog(Frame owner, Film film, Runnable onEditClick) {
        super(owner, "Detail Tayangan - " + film.getJudul(), true);
        setSize(1020, 720);
        setLocationRelativeTo(owner);

        ModernUI.CinematicRootPanel root = new ModernUI.CinematicRootPanel();
        root.setLayout(new BorderLayout(0, 0));
        setContentPane(root);

        NumberFormat intFmt = NumberFormat.getIntegerInstance(Locale.of("id", "ID"));

        JPanel header = new JPanel(new BorderLayout(12, 4));
        header.setOpaque(true);
        header.setBackground(new Color(14, 19, 42));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, ModernUI.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(14, 24, 12, 24)
        ));

        JPanel headLeft = new JPanel(new BorderLayout(0, 3));
        headLeft.setOpaque(false);

        JLabel lblRecordTag = new JLabel("● CINEVERSE  •  DETAIL KATALOG");
        lblRecordTag.setFont(ModernUI.FONT_MONO);
        lblRecordTag.setForeground(ModernUI.EMERALD_BRIGHT);

        JLabel lblModalTitle = new JLabel("Detail Informasi Tayangan");
        lblModalTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblModalTitle.setForeground(Color.WHITE);

        headLeft.add(lblRecordTag, BorderLayout.NORTH);
        headLeft.add(lblModalTitle, BorderLayout.SOUTH);

        JPanel badgeWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        badgeWrap.setOpaque(false);
        badgeWrap.add(ModernUI.createBadge(
                film.getTipeTayangan().toUpperCase(),
                film.isAnime() ? new Color(236, 72, 153, 55) : new Color(245, 158, 11, 55),
                film.isAnime() ? new Color(249, 168, 212) : ModernUI.GOLD_STAR
        ));
        badgeWrap.add(ModernUI.createBadge(
                film.getPredikatRekomendasi(),
                new Color(16, 185, 129, 48),
                ModernUI.EMERALD_BRIGHT
        ));

        header.add(headLeft, BorderLayout.CENTER);
        header.add(badgeWrap, BorderLayout.EAST);
        root.add(header, BorderLayout.NORTH);

        ScrollableBody bodyWrap = new ScrollableBody();
        bodyWrap.setLayout(new BorderLayout(0, 16));
        bodyWrap.setOpaque(false);
        bodyWrap.setBorder(BorderFactory.createEmptyBorder(16, 22, 14, 22));

        JPanel upperSection = new JPanel(new BorderLayout(20, 0));
        upperSection.setOpaque(false);

        JPanel leftPosterCol = new JPanel(new BorderLayout(0, 6));
        leftPosterCol.setOpaque(false);
        BufferedImage img = ImageUtil.loadPosterImage(film.getPosterData(), film.getPosterPath(), film.getJudul());
        ImageUtil.PosterCanvas posterCanvas = new ImageUtil.PosterCanvas(img, 196, 286, 16);
        posterCanvas.setOverlay(0, film.getSkorGabungan(), film.isAnime());
        posterCanvas.setTopBadgeText(film.isAnime() ? "ANIME POPULER" : "FILM POPULER");
        posterCanvas.setBorderColor(new Color(255, 255, 255, 65));

        leftPosterCol.add(posterCanvas, BorderLayout.CENTER);

        JPanel rightInfoCol = new JPanel(new BorderLayout(0, 10));
        rightInfoCol.setOpaque(false);

        JPanel rightMetaTop = new JPanel();
        rightMetaTop.setLayout(new BoxLayout(rightMetaTop, BoxLayout.Y_AXIS));
        rightMetaTop.setOpaque(false);

        JLabel lblFilmJudul = new JLabel(film.getJudul() + " (" + film.getTahunRilis() + ")");
        lblFilmJudul.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblFilmJudul.setForeground(Color.WHITE);
        lblFilmJudul.setAlignmentX(LEFT_ALIGNMENT);

        JPanel metaRow1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        metaRow1.setOpaque(false);
        metaRow1.setAlignmentX(LEFT_ALIGNMENT);
        metaRow1.add(makeMetaSpan("Kode: ", ModernUI.TEXT_MUTED, false));
        metaRow1.add(makeMetaSpan(film.getKodeFilm(), ModernUI.PRIMARY_LIGHT, true));
        metaRow1.add(makeMetaSpan("   •   Sutradara: ", ModernUI.TEXT_MUTED, false));
        metaRow1.add(makeMetaSpan(film.getSutradara(), Color.WHITE, true));

        JPanel metaRow2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        metaRow2.setOpaque(false);
        metaRow2.setAlignmentX(LEFT_ALIGNMENT);
        metaRow2.add(makeMetaSpan("Genre: ", ModernUI.TEXT_MUTED, false));
        metaRow2.add(makeMetaSpan(film.getNamaGenre(), ModernUI.TEXT_PRIMARY, true));
        metaRow2.add(makeMetaSpan("   •   Studio: ", ModernUI.TEXT_MUTED, false));
        metaRow2.add(makeMetaSpan(film.getNamaStudio() + " (" + film.getNegaraStudio() + ")", Color.WHITE, true));

        JPanel chipsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chipsRow.setOpaque(false);
        chipsRow.setAlignmentX(LEFT_ALIGNMENT);
        chipsRow.add(ModernUI.createBadge("Tahun: " + film.getTahunRilis(), new Color(255, 255, 255, 18), ModernUI.TEXT_PRIMARY));
        chipsRow.add(ModernUI.createBadge("Durasi: " + film.getDurasiMenit() + " Menit", new Color(255, 255, 255, 18), ModernUI.TEXT_PRIMARY));
        chipsRow.add(ModernUI.createBadge("Batas Usia: " + film.getBatasUsia(), new Color(255, 255, 255, 18), ModernUI.TEXT_PRIMARY));

        rightMetaTop.add(lblFilmJudul);
        rightMetaTop.add(Box.createVerticalStrut(6));
        rightMetaTop.add(metaRow1);
        rightMetaTop.add(Box.createVerticalStrut(3));
        rightMetaTop.add(metaRow2);
        rightMetaTop.add(Box.createVerticalStrut(10));
        rightMetaTop.add(chipsRow);

        ModernUI.GlassCardPanel sinopsisCard = new ModernUI.GlassCardPanel(16, new Color(20, 26, 50, 220), ModernUI.BORDER_SUBTLE);
        sinopsisCard.setLayout(new BorderLayout(0, 6));
        sinopsisCard.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        JLabel sinTitle = new JLabel("SINOPSIS CERITA");
        sinTitle.setFont(new Font("Segoe UI", Font.BOLD, 11));
        sinTitle.setForeground(ModernUI.GOLD_STAR);

        JTextArea txtSinopsis = ModernUI.createTextArea(4, 0);
        String sinopsisText = (film.getSinopsis() == null || film.getSinopsis().isBlank())
                ? "Belum ada sinopsis untuk tayangan ini."
                : film.getSinopsis().trim();
        txtSinopsis.setText(sinopsisText);
        txtSinopsis.setEditable(false);
        txtSinopsis.setOpaque(false);
        txtSinopsis.setBackground(new Color(0, 0, 0, 0));
        txtSinopsis.setForeground(ModernUI.TEXT_SECONDARY);
        txtSinopsis.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 4));

        sinopsisCard.add(sinTitle, BorderLayout.NORTH);
        sinopsisCard.add(txtSinopsis, BorderLayout.CENTER);

        rightInfoCol.add(rightMetaTop, BorderLayout.NORTH);
        rightInfoCol.add(sinopsisCard, BorderLayout.CENTER);

        upperSection.add(leftPosterCol, BorderLayout.WEST);
        upperSection.add(rightInfoCol, BorderLayout.CENTER);

        JPanel valueSection = new JPanel(new BorderLayout(0, 10));
        valueSection.setOpaque(false);

        JPanel valHead = new JPanel(new BorderLayout(0, 2));
        valHead.setOpaque(false);
        JLabel valTitle = new JLabel("Ringkasan Penilaian & Performa");
        valTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        valTitle.setForeground(Color.WHITE);
        JLabel valSub = new JLabel("Skor gabungan, popularitas, box office, dan detail rilis tayangan.");
        valSub.setFont(ModernUI.FONT_SMALL);
        valSub.setForeground(ModernUI.TEXT_MUTED);
        valHead.add(valTitle, BorderLayout.NORTH);
        valHead.add(valSub, BorderLayout.SOUTH);

        JPanel metricsGrid = new JPanel(new GridLayout(2, 3, 12, 10));
        metricsGrid.setOpaque(false);

        metricsGrid.add(createMetricTile(
                "SKOR GABUNGAN",
                String.format(Locale.US, "%.2f / 10", film.getSkorGabungan()),
                String.format(Locale.US, "Kritikus %.1f • Penonton %.1f", film.getRatingKritikus(), film.getRatingPenonton()),
                ModernUI.EMERALD_BRIGHT
        ));
        metricsGrid.add(createMetricTile(
                "INDEKS POPULARITAS",
                String.format(Locale.US, "%.2f Poin", film.getIndeksPopularitas()),
                "Berdasarkan " + intFmt.format(film.getJumlahVote()) + " suara penonton",
                ModernUI.ANIME_PINK
        ));
        metricsGrid.add(createMetricTile(
                "REKOMENDASI",
                film.getPredikatRekomendasi(),
                resolvePredikatNote(film.getSkorGabungan()),
                ModernUI.PRIMARY_LIGHT
        ));
        metricsGrid.add(createMetricTile(
                "TIER BOX OFFICE",
                film.getTierBoxOffice(),
                String.format(Locale.US, "Pendapatan Global: $%.2f Juta USD", film.getPendapatanJutaUsd()),
                ModernUI.GOLD_STAR
        ));
        metricsGrid.add(createMetricTile(
                "DURASI TAYANGAN",
                film.getFormatDurasi(),
                film.getDurasiMenit() + " menit total",
                ModernUI.ANIME_PURPLE
        ));
        String usiaLabel = film.getUsiaTayanganTahun() <= 0
                ? "Rilis Tahun Ini"
                : film.getUsiaTayanganTahun() + " Tahun";
        metricsGrid.add(createMetricTile(
                "USIA TAYANGAN",
                usiaLabel,
                "Rilis " + film.getTahunRilis() + " • " + film.getNamaStudio(),
                new Color(129, 140, 248)
        ));

        valueSection.add(valHead, BorderLayout.NORTH);
        valueSection.add(metricsGrid, BorderLayout.CENTER);

        bodyWrap.add(upperSection, BorderLayout.NORTH);
        bodyWrap.add(valueSection, BorderLayout.CENTER);

        JScrollPane mainScroll = new JScrollPane(bodyWrap);
        ModernUI.styleScrollPane(mainScroll);
        mainScroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        mainScroll.getVerticalScrollBar().setUnitIncrement(20);
        root.add(mainScroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(true);
        footer.setBackground(new Color(14, 19, 42));
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, ModernUI.BORDER_LIGHT),
                BorderFactory.createEmptyBorder(11, 24, 11, 24)
        ));

        JLabel lblViewRef = new JLabel("Kode: " + film.getKodeFilm() + "  •  " + film.getNamaGenre());
        lblViewRef.setFont(ModernUI.FONT_SMALL);
        lblViewRef.setForeground(ModernUI.TEXT_MUTED);

        JPanel btnRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnRight.setOpaque(false);
        if (onEditClick != null) {
            JButton btnEditCrud = ModernUI.createOutlineButton("Edit Tayangan");
            btnEditCrud.addActionListener(e -> {
                dispose();
                onEditClick.run();
            });
            btnRight.add(btnEditCrud);
        }
        JButton btnClose = ModernUI.createPrimaryButton("Tutup Detail");
        btnClose.addActionListener(e -> dispose());
        btnRight.add(btnClose);

        footer.add(lblViewRef, BorderLayout.CENTER);
        footer.add(btnRight, BorderLayout.EAST);
        root.add(footer, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnClose);
        ModernUI.installEscapeToClose(this);
    }

    private JLabel makeMetaSpan(String text, Color fg, boolean bold) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", bold ? Font.BOLD : Font.PLAIN, 12));
        lbl.setForeground(fg);
        return lbl;
    }

    private static String resolvePredikatNote(double skor) {
        if (skor >= 8.9) {
            return "Kategori skor tertinggi (≥ 8.9)";
        }
        if (skor >= 8.4) {
            return "Kategori skor sangat tinggi (≥ 8.4)";
        }
        if (skor >= 7.5) {
            return "Kategori skor baik (≥ 7.5)";
        }
        return "Kategori tontonan ringan (< 7.5)";
    }

    private JPanel createMetricTile(String labelUpper, String processedValue, String subtitleText, Color accent) {
        JPanel p = ModernUI.createAccentCard(accent);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));

        JLabel lblTop = new JLabel(labelUpper);
        lblTop.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblTop.setForeground(ModernUI.TEXT_MUTED);

        JLabel lblVal = new JLabel(processedValue);
        lblVal.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblVal.setForeground(accent);

        JLabel lblFormula = new JLabel(subtitleText);
        lblFormula.setFont(ModernUI.FONT_SMALL);
        lblFormula.setForeground(ModernUI.TEXT_SECONDARY);

        p.add(lblTop);
        p.add(Box.createVerticalStrut(4));
        p.add(lblVal);
        p.add(Box.createVerticalStrut(3));
        p.add(lblFormula);
        return p;
    }

    private static final class ScrollableBody extends JPanel implements Scrollable {
        @Override
        public Dimension getPreferredScrollableViewportSize() {
            return getPreferredSize();
        }

        @Override
        public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 20;
        }

        @Override
        public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
            return 100;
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
}
