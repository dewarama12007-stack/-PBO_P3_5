package cineverse.katalog.view;

import cineverse.katalog.controller.ActionResult;
import cineverse.katalog.controller.FilmController;
import cineverse.katalog.controller.KategoriGenreController;
import cineverse.katalog.controller.StudioProduksiController;
import cineverse.katalog.model.Film;
import cineverse.katalog.model.KategoriGenre;
import cineverse.katalog.model.RingkasanAnalitik;
import cineverse.katalog.model.StudioProduksi;
import java.awt.BasicStroke;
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
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.geom.Path2D;
import java.io.File;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

@SuppressWarnings("serial")
public final class AnalitikNilaiTambahPanel extends JPanel {

    private final FilmController filmController;
    private final KategoriGenreController genreController;
    private final StudioProduksiController studioController;
    private final Consumer<Film> onEditInCrud;
    private final BiConsumer<String, Boolean> onNotify;

    private List<Film> cachedFilms = new ArrayList<>();

    private final JLabel kpiTotalKatalog = new JLabel("-");
    private final JLabel kpiSubKatalog = new JLabel("-");
    private final JLabel kpiSkorVs = new JLabel("-");
    private final JLabel kpiSubSkor = new JLabel("-");
    private final JLabel kpiBoxOffice = new JLabel("-");
    private final JLabel kpiSubBoxOffice = new JLabel("-");
    private final JLabel kpiTopIndeks = new JLabel("-");
    private final JLabel kpiSubTopIndeks = new JLabel("-");

    private final SparklineWidget sparkKatalog = new SparklineWidget(ModernUI.PRIMARY_LIGHT);
    private final SparklineWidget sparkSkor = new SparklineWidget(ModernUI.EMERALD_BRIGHT);
    private final SparklineWidget sparkBoxOffice = new SparklineWidget(ModernUI.GOLD_STAR);
    private final SparklineWidget sparkIndeks = new SparklineWidget(ModernUI.ANIME_PINK);

    private final PopularityChartPanel chartPanel;
    private final DefaultTableModel transformModel;
    private final DefaultTableModel genreAggModel;
    private final DefaultTableModel studioAggModel;

    public AnalitikNilaiTambahPanel(
            FilmController filmController,
            KategoriGenreController genreController,
            StudioProduksiController studioController
    ) {
        this(filmController, genreController, studioController, null, null);
    }

    public AnalitikNilaiTambahPanel(
            FilmController filmController,
            KategoriGenreController genreController,
            StudioProduksiController studioController,
            Consumer<Film> onEditInCrud,
            BiConsumer<String, Boolean> onNotify
    ) {
        this.filmController = filmController;
        this.genreController = genreController;
        this.studioController = studioController;
        this.onEditInCrud = onEditInCrud;
        this.onNotify = onNotify;
        this.chartPanel = new PopularityChartPanel(this::openFilmDetail);

        setLayout(new BorderLayout(12, 12));
        setOpaque(false);

        JPanel kpiRow = new JPanel(new GridLayout(1, 4, 12, 0));
        kpiRow.setOpaque(false);
        kpiRow.add(createKpiCard("Komposisi Katalog", kpiTotalKatalog, kpiSubKatalog, ModernUI.PRIMARY_LIGHT, sparkKatalog));
        kpiRow.add(createKpiCard("Rata-Rata Skor", kpiSkorVs, kpiSubSkor, ModernUI.EMERALD_BRIGHT, sparkSkor));
        kpiRow.add(createKpiCard("Akumulasi Box Office", kpiBoxOffice, kpiSubBoxOffice, ModernUI.GOLD_STAR, sparkBoxOffice));
        kpiRow.add(createKpiCard("Juara Indeks Popularitas", kpiTopIndeks, kpiSubTopIndeks, ModernUI.ANIME_PINK, sparkIndeks));
        add(kpiRow, BorderLayout.NORTH);

        JPanel centerBody = new JPanel(new GridLayout(2, 1, 0, 12));
        centerBody.setOpaque(false);

        JPanel chartCard = ModernUI.createCardPanel();
        chartCard.setLayout(new BorderLayout(0, 10));
        JPanel chartHeader = new JPanel(new BorderLayout());
        chartHeader.setOpaque(false);

        JPanel chartTitles = new JPanel();
        chartTitles.setLayout(new BoxLayout(chartTitles, BoxLayout.Y_AXIS));
        chartTitles.setOpaque(false);
        JLabel lblChartTitle = new JLabel("Peringkat Top 8 Indeks Popularitas (Klik batang untuk detail)");
        lblChartTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblChartTitle.setForeground(Color.WHITE);
        JLabel lblChartSub = new JLabel("Peringkat dihitung berdasarkan skor gabungan dan jumlah suara penonton.");
        lblChartSub.setFont(ModernUI.FONT_SMALL);
        lblChartSub.setForeground(ModernUI.TEXT_MUTED);
        chartTitles.add(lblChartTitle);
        chartTitles.add(lblChartSub);

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        legend.setOpaque(false);
        legend.add(ModernUI.createBadge("Film Populer", new Color(37, 99, 235, 65), ModernUI.PRIMARY_LIGHT));
        legend.add(ModernUI.createBadge("Anime Populer", new Color(236, 72, 153, 65), new Color(249, 168, 212)));

        chartHeader.add(chartTitles, BorderLayout.CENTER);
        chartHeader.add(legend, BorderLayout.EAST);

        chartCard.add(chartHeader, BorderLayout.NORTH);
        chartCard.add(chartPanel, BorderLayout.CENTER);

        transformModel = createReadOnlyModel(new String[]{
            "Judul", "Tipe", "Detail Rating & Vote",
            "Skor", "Indeks", "Predikat Rekomendasi", "Durasi & Tier Box Office"
        });
        JTable transformTable = new JTable(transformModel);
        ModernUI.styleTable(transformTable, 34);
        ModernUI.installNumericTableSorter(transformTable, transformModel, false, 3, 4);
        setWidths(transformTable, new int[]{165, 56, 235, 66, 62, 162, 235});
        transformTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int viewRow = transformTable.getSelectedRow();
                    if (viewRow >= 0) {
                        int modelRow = transformTable.convertRowIndexToModel(viewRow);
                        if (modelRow >= 0 && modelRow < cachedFilms.size()) {
                            openFilmDetail(cachedFilms.get(modelRow));
                        }
                    }
                }
            }
        });

        genreAggModel = createReadOnlyModel(new String[]{
            "Kode Genre", "Nama Genre", "Kelompok", "Total Tayangan",
            "Rata Skor", "Skor Tertinggi", "Total Box Office", "Total Vote"
        });
        JTable genreAggTable = new JTable(genreAggModel);
        ModernUI.styleTable(genreAggTable, 34);
        ModernUI.installNumericTableSorter(genreAggTable, genreAggModel, false, 3, 4, 5, 6, 7);
        setWidths(genreAggTable, new int[]{90, 210, 118, 100, 82, 95, 118, 108});

        studioAggModel = createReadOnlyModel(new String[]{
            "Kode Studio", "Nama Studio", "Negara", "Total Produksi",
            "Rata Skor", "Total Box Office", "Rata-rata / Film"
        });
        JTable studioAggTable = new JTable(studioAggModel);
        ModernUI.styleTable(studioAggTable, 34);
        ModernUI.installNumericTableSorter(studioAggTable, studioAggModel, false, 3, 4, 5, 6);
        setWidths(studioAggTable, new int[]{96, 220, 130, 102, 86, 126, 126});

        JTabbedPane viewTabs = new JTabbedPane();
        ModernUI.styleTabbedPane(viewTabs);
        viewTabs.addTab("Ringkasan Film & Anime", wrapTable(transformTable));
        viewTabs.addTab("Statistik Genre", wrapTable(genreAggTable));
        viewTabs.addTab("Statistik Studio", wrapTable(studioAggTable));

        JPanel tableCard = ModernUI.createCardPanel();
        tableCard.setLayout(new BorderLayout(0, 8));
        JPanel tblHead = new JPanel(new BorderLayout(8, 0));
        tblHead.setOpaque(false);
        JLabel lblTbl = new JLabel("Ringkasan Katalog Film & Anime (Klik 2x baris untuk detail)");
        lblTbl.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTbl.setForeground(Color.WHITE);
        viewTabs.addChangeListener(e -> {
            int idx = viewTabs.getSelectedIndex();
            if (idx == 0) {
                lblTbl.setText("Ringkasan Katalog Film & Anime (Klik 2x baris untuk detail)");
            } else if (idx == 1) {
                lblTbl.setText("Statistik Performa per Kategori Genre");
            } else {
                lblTbl.setText("Statistik Performa per Studio Produksi");
            }
        });

        JPanel tblActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        tblActions.setOpaque(false);
        JButton btnExportCsv = ModernUI.createSuccessButton("Ekspor CSV");
        btnExportCsv.addActionListener(e -> eksporCsv());
        tblActions.add(btnExportCsv);

        tblHead.add(lblTbl, BorderLayout.CENTER);
        tblHead.add(tblActions, BorderLayout.EAST);
        tableCard.add(tblHead, BorderLayout.NORTH);
        tableCard.add(viewTabs, BorderLayout.CENTER);

        centerBody.add(chartCard);
        centerBody.add(tableCard);
        add(centerBody, BorderLayout.CENTER);

        refreshAnalytics();
    }

    private void openFilmDetail(Film film) {
        if (film == null) {
            return;
        }
        Frame owner = (Frame) SwingUtilities.getWindowAncestor(this);
        Runnable editAction = onEditInCrud != null ? () -> onEditInCrud.accept(film) : null;
        new DetailFilmDialog(owner, film, editAction).setVisible(true);
    }

    private void eksporCsv() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Ekspor Laporan Katalog (CSV)");
        chooser.setSelectedFile(new File("Laporan_Katalog_CineVerse.csv"));
        chooser.setFileFilter(new FileNameExtensionFilter("Comma-Separated Values (*.csv)", "csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File target = chooser.getSelectedFile();
            if (!target.getName().toLowerCase().endsWith(".csv")) {
                target = new File(target.getParentFile(), target.getName() + ".csv");
            }
            ActionResult res = filmController.eksporLaporanCsv(target);
            if (onNotify != null) {
                onNotify.accept(res.getMessage(), res.isSuccess());
            } else {
                JOptionPane.showMessageDialog(
                        this,
                        res.getMessage(),
                        res.isSuccess() ? "Ekspor Berhasil" : "Gagal Ekspor",
                        res.isSuccess() ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    private void setWidths(JTable table, int[] widths) {
        for (int i = 0; i < widths.length && i < table.getColumnModel().getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private DefaultTableModel createReadOnlyModel(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JScrollPane wrapTable(JTable table) {
        JScrollPane sp = new JScrollPane(table);
        ModernUI.styleDarkBoxScrollPane(sp);
        return sp;
    }

    private JPanel createKpiCard(String title, JLabel mainValue, JLabel subValue, Color accent, SparklineWidget spark) {
        JPanel card = ModernUI.createAccentCard(accent);
        card.setLayout(new BorderLayout(0, 6));

        JPanel textCol = new JPanel();
        textCol.setLayout(new BoxLayout(textCol, BoxLayout.Y_AXIS));
        textCol.setOpaque(false);

        JLabel lblTitle = new JLabel(title.toUpperCase());
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 10));
        lblTitle.setForeground(accent);

        mainValue.setFont(new Font("Segoe UI", Font.BOLD, 18));
        mainValue.setForeground(Color.WHITE);

        subValue.setFont(ModernUI.FONT_SMALL);
        subValue.setForeground(ModernUI.TEXT_MUTED);

        textCol.add(lblTitle);
        textCol.add(Box.createVerticalStrut(4));
        textCol.add(mainValue);
        textCol.add(Box.createVerticalStrut(3));
        textCol.add(subValue);

        spark.setPreferredSize(new Dimension(120, 22));

        card.add(textCol, BorderLayout.CENTER);
        card.add(spark, BorderLayout.SOUTH);
        return card;
    }

    public void refreshAnalytics() {
        RingkasanAnalitik sum = filmController.ambilRingkasanAnalitik();
        List<Film> films = filmController.ambilSemuaFilm();
        this.cachedFilms = films;
        List<KategoriGenre> genres = genreController.ambilSemuaGenre();
        List<StudioProduksi> studios = studioController.ambilSemuaStudio();
        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.of("id", "ID"));

        kpiTotalKatalog.setText(sum.getTotalKatalog() + " Tayangan");
        kpiSubKatalog.setText(sum.getTotalFilmPopuler() + " Film  •  " + sum.getTotalAnimePopuler()
                + " Anime  •  " + genres.size() + " Genre  •  " + studios.size() + " Studio");

        kpiSkorVs.setText(String.format(Locale.US, "Film %.2f vs Anime %.2f", sum.getRataSkorFilm(), sum.getRataSkorAnime()));
        kpiSubSkor.setText("Total partisipasi: " + nf.format(sum.getTotalAkumulasiVote()) + " vote");

        kpiBoxOffice.setText(String.format(Locale.US, "$%,.1f Juta", sum.getTotalBoxOfficeGlobalJutaUsd()));
        kpiSubBoxOffice.setText("Tertinggi: " + sum.getJudulBoxOfficeTertinggi()
                + " ($" + String.format(Locale.US, "%.1fM", sum.getNilaiBoxOfficeTertinggi()) + ")");

        kpiTopIndeks.setText(sum.getJudulIndeksTertinggi());
        kpiSubTopIndeks.setText(String.format(Locale.US, "Indeks Popularitas: %.2f poin", sum.getNilaiIndeksTertinggi()));

        updateSparklinesFromLiveDb(films, genres);
        chartPanel.setFilms(films);

        transformModel.setRowCount(0);
        for (Film f : films) {
            String rawInfo = String.format(
                    Locale.US,
                    "K:%.1f | P:%.1f | %s vote | %d mnt",
                    f.getRatingKritikus(), f.getRatingPenonton(), nf.format(f.getJumlahVote()), f.getDurasiMenit()
            );
            transformModel.addRow(new Object[]{
                f.getJudul(),
                f.isAnime() ? "Anime" : "Film",
                rawInfo,
                String.format(Locale.US, "%.2f / 10", f.getSkorGabungan()),
                String.format(Locale.US, "%.2f", f.getIndeksPopularitas()),
                f.getPredikatRekomendasi(),
                f.getFormatDurasi() + " • " + f.getTierBoxOffice()
            });
        }

        genreAggModel.setRowCount(0);
        for (KategoriGenre g : genres) {
            genreAggModel.addRow(new Object[]{
                g.getKodeGenre(),
                g.getNamaGenre(),
                g.getKategoriUtama(),
                g.getTotalJudulTerhubung() + " judul",
                String.format(Locale.US, "%.2f", g.getRataSkorGabungan()),
                String.format(Locale.US, "%.2f", g.getSkorTertinggi()),
                String.format(Locale.US, "$%.1fM", g.getTotalBoxOfficeJutaUsd()),
                nf.format(g.getTotalVotePenonton())
            });
        }

        studioAggModel.setRowCount(0);
        for (StudioProduksi s : studios) {
            studioAggModel.addRow(new Object[]{
                s.getKodeStudio(),
                s.getNamaStudio(),
                s.getNegaraAsal(),
                s.getTotalProduksi() + " judul",
                String.format(Locale.US, "%.2f", s.getRataSkorStudio()),
                String.format(Locale.US, "$%.1fM", s.getTotalPendapatanJutaUsd()),
                String.format(Locale.US, "$%.1fM", s.getRataPendapatanPerFilm())
            });
        }
    }

    private void updateSparklinesFromLiveDb(List<Film> films, List<KategoriGenre> genres) {
        if (films.isEmpty()) {
            double[] empty = new double[]{0.2, 0.2};
            sparkKatalog.setSeries(empty);
            sparkSkor.setSeries(empty);
            sparkBoxOffice.setSeries(empty);
            sparkIndeks.setSeries(empty);
            return;
        }
        double[] genreCounts = genres.stream().mapToDouble(KategoriGenre::getTotalJudulTerhubung).toArray();
        sparkKatalog.setSeries(normalizeSeries(genreCounts));

        List<Film> top8 = films.subList(0, Math.min(8, films.size()));
        double[] skorSeries = new double[top8.size()];
        double[] idxSeries = new double[top8.size()];
        for (int i = 0; i < top8.size(); i++) {
            Film f = top8.get(top8.size() - 1 - i);
            skorSeries[i] = f.getSkorGabungan();
            idxSeries[i] = f.getIndeksPopularitas();
        }
        sparkSkor.setSeries(normalizeSeries(skorSeries));
        sparkIndeks.setSeries(normalizeSeries(idxSeries));

        List<Film> byBox = films.stream()
                .sorted(Comparator.comparingDouble(Film::getPendapatanJutaUsd).reversed())
                .limit(8)
                .toList();
        double[] boxSeries = new double[byBox.size()];
        for (int i = 0; i < byBox.size(); i++) {
            boxSeries[i] = byBox.get(byBox.size() - 1 - i).getPendapatanJutaUsd();
        }
        sparkBoxOffice.setSeries(normalizeSeries(boxSeries));
    }

    private static double[] normalizeSeries(double[] raw) {
        if (raw == null || raw.length < 2) {
            return new double[]{0.5, 0.5};
        }
        double min = raw[0];
        double max = raw[0];
        for (double v : raw) {
            if (v < min) {
                min = v;
            }
            if (v > max) {
                max = v;
            }
        }
        double span = max - min;
        double[] out = new double[raw.length];
        if (span < 0.0001) {
            for (int i = 0; i < raw.length; i++) {
                out[i] = 0.5;
            }
            return out;
        }
        for (int i = 0; i < raw.length; i++) {
            out[i] = 0.20 + 0.78 * ((raw[i] - min) / span);
        }
        return out;
    }

    private static final class SparklineWidget extends JPanel {
        private double[] points = {0.4, 0.7};
        private final Color accent;

        SparklineWidget(Color accent) {
            this.accent = accent;
            setOpaque(false);
        }

        void setSeries(double[] series) {
            this.points = (series != null && series.length >= 2) ? series : new double[]{0.4, 0.7};
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            if (points == null || points.length < 2 || w < 10) {
                g2.dispose();
                return;
            }
            Path2D.Double line = new Path2D.Double();
            Path2D.Double fill = new Path2D.Double();
            double stepX = (double) (w - 6) / (points.length - 1);
            for (int i = 0; i < points.length; i++) {
                double x = 3 + i * stepX;
                double y = h - 3 - points[i] * (h - 6);
                if (i == 0) {
                    line.moveTo(x, y);
                    fill.moveTo(x, h - 1);
                    fill.lineTo(x, y);
                } else {
                    line.lineTo(x, y);
                    fill.lineTo(x, y);
                }
            }
            fill.lineTo(3 + (points.length - 1) * stepX, h - 1);
            fill.closePath();

            g2.setPaint(new GradientPaint(0, 0, new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 75), 0, h, new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 0)));
            g2.fill(fill);
            g2.setColor(accent);
            g2.setStroke(new BasicStroke(2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(line);
            g2.dispose();
        }
    }

    private static final class PopularityChartPanel extends JPanel {

        private List<Film> films = Collections.emptyList();
        private int hoveredIndex = -1;
        private final Consumer<Film> onBarClick;

        PopularityChartPanel(Consumer<Film> onBarClick) {
            this.onBarClick = onBarClick;
            setOpaque(false);
            setPreferredSize(new Dimension(560, 210));

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    int idx = hitTestRow(e.getY());
                    if (idx != hoveredIndex) {
                        hoveredIndex = idx;
                        if (idx >= 0 && idx < films.size()) {
                            Film f = films.get(idx);
                            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                            setToolTipText(String.format(
                                    Locale.US,
                                    "#%d %s (%d) • Indeks: %.2f • Skor: %.2f • Box Office: $%.1fM (Klik untuk Detail)",
                                    idx + 1, f.getJudul(), f.getTahunRilis(), f.getIndeksPopularitas(),
                                    f.getSkorGabungan(), f.getPendapatanJutaUsd()
                            ));
                        } else {
                            setCursor(Cursor.getDefaultCursor());
                            setToolTipText(null);
                        }
                        repaint();
                    }
                }
            });

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseExited(MouseEvent e) {
                    if (hoveredIndex != -1) {
                        hoveredIndex = -1;
                        setCursor(Cursor.getDefaultCursor());
                        repaint();
                    }
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    int idx = hitTestRow(e.getY());
                    if (idx >= 0 && idx < films.size() && onBarClick != null) {
                        onBarClick.accept(films.get(idx));
                    }
                }
            });
        }

        private int computeRowHeight() {
            int rows = Math.max(1, films.size());
            return Math.min(34, Math.max(22, (getHeight() - 10) / rows));
        }

        private int hitTestRow(int y) {
            if (films.isEmpty()) {
                return -1;
            }
            int rowH = computeRowHeight();
            int idx = (y - 5) / rowH;
            return (idx >= 0 && idx < films.size()) ? idx : -1;
        }

        void setFilms(List<Film> list) {
            this.films = list == null ? Collections.emptyList() : list.subList(0, Math.min(8, list.size()));
            this.hoveredIndex = -1;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_LCD_HRGB);

            if (films.isEmpty()) {
                g2.setColor(ModernUI.TEXT_MUTED);
                g2.setFont(ModernUI.FONT_BODY);
                g2.drawString("Belum ada data katalog untuk divisualisasikan.", 20, 40);
                g2.dispose();
                return;
            }

            int w = getWidth();
            int h = getHeight();
            int leftLabelW = Math.min(248, Math.max(160, w / 3));
            int rightLabelW = 148;
            int chartW = Math.max(90, w - leftLabelW - rightLabelW);

            double maxVal = films.stream().mapToDouble(Film::getIndeksPopularitas).max().orElse(65.0);
            if (maxVal <= 0) {
                maxVal = 65.0;
            }

            g2.setColor(new Color(255, 255, 255, 16));
            for (int step = 1; step <= 4; step++) {
                int gx = leftLabelW + (chartW * step) / 4;
                g2.drawLine(gx, 4, gx, h - 4);
            }

            int rows = films.size();
            int rowH = computeRowHeight();

            for (int i = 0; i < rows; i++) {
                Film f = films.get(i);
                int y = 5 + i * rowH;
                int barH = Math.min(20, Math.max(13, rowH - 8));
                int barY = y + (rowH - barH) / 2;
                int textBaseline = barY + (barH + 9) / 2;
                boolean isHover = (i == hoveredIndex);

                if (isHover) {
                    g2.setColor(new Color(255, 255, 255, 16));
                    g2.fillRoundRect(0, barY - 3, w - 2, barH + 6, 10, 10);
                }

                g2.setColor(i == 0 ? ModernUI.GOLD_STAR : new Color(47, 52, 74));
                g2.fillOval(4, barY + (barH - 18) / 2, 18, 18);
                g2.setColor(i == 0 ? new Color(15, 23, 42) : Color.WHITE);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                g2.drawString(String.valueOf(i + 1), i + 1 >= 10 ? 7 : 10, barY + (barH + 7) / 2);

                g2.setColor(isHover ? Color.WHITE : ModernUI.TEXT_PRIMARY);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                String title = f.getJudul().length() > 26 ? f.getJudul().substring(0, 24) + ".." : f.getJudul();
                g2.drawString(title, 28, textBaseline);

                g2.setColor(new Color(12, 18, 40, 200));
                g2.fillRoundRect(leftLabelW, barY, chartW, barH, barH, barH);

                int fillW = Math.max(14, (int) Math.round((f.getIndeksPopularitas() / maxVal) * chartW));
                g2.setPaint(f.isAnime()
                        ? new GradientPaint(leftLabelW, barY, ModernUI.ANIME_PINK, leftLabelW + fillW, barY, ModernUI.ANIME_PURPLE)
                        : new GradientPaint(leftLabelW, barY, ModernUI.PRIMARY_BLUE, leftLabelW + fillW, barY, ModernUI.VIOLET_ACCENT));
                g2.fillRoundRect(leftLabelW, barY, fillW, barH, barH, barH);

                if (isHover) {
                    g2.setColor(new Color(255, 255, 255, 160));
                    g2.drawRoundRect(leftLabelW, barY, fillW - 1, barH - 1, barH, barH);
                }

                g2.setColor(f.isAnime() ? new Color(249, 168, 212) : ModernUI.PRIMARY_LIGHT);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
                g2.drawString(
                        String.format(Locale.US, "%.2f  (Skor %.2f)", f.getIndeksPopularitas(), f.getSkorGabungan()),
                        leftLabelW + chartW + 12,
                        textBaseline
                );
            }
            g2.dispose();
        }
    }
}
