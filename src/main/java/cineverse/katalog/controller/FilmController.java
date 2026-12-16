package cineverse.katalog.controller;

import cineverse.katalog.config.DatabaseConfig;
import cineverse.katalog.model.Film;
import cineverse.katalog.model.KategoriGenre;
import cineverse.katalog.model.RingkasanAnalitik;
import cineverse.katalog.model.StudioProduksi;
import cineverse.katalog.model.dao.FilmDAO;
import cineverse.katalog.util.ImageUtil;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.Year;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class FilmController {

    private final FilmDAO filmDAO;

    public FilmController() {
        this.filmDAO = new FilmDAO();
    }

    public List<Film> ambilSemuaFilm() {
        try {
            return filmDAO.findAll();
        } catch (SQLException e) {
            DatabaseConfig.markUnhealthy(e.getMessage());
            return Collections.emptyList();
        }
    }

    public List<Film> cariDanFilterFilm(String keyword, String tipeFilter, int idGenre, String sortClause) {
        try {
            return filmDAO.searchAndFilter(keyword, tipeFilter, idGenre, sortClause);
        } catch (SQLException e) {
            DatabaseConfig.markUnhealthy(e.getMessage());
            return Collections.emptyList();
        }
    }

    public Film ambilFilmBerdasarkanId(int idFilm) {
        try {
            return filmDAO.findById(idFilm);
        } catch (SQLException e) {
            DatabaseConfig.markUnhealthy(e.getMessage());
            return null;
        }
    }

    public String buatKodeFilmOtomatis() {
        try {
            return filmDAO.generateNextKodeFilm();
        } catch (SQLException e) {
            DatabaseConfig.markUnhealthy(e.getMessage());
            return "CAT-NEW";
        }
    }

    public RingkasanAnalitik ambilRingkasanAnalitik() {
        try {
            return filmDAO.fetchRingkasanAnalitik();
        } catch (SQLException e) {
            DatabaseConfig.markUnhealthy(e.getMessage());
            return new RingkasanAnalitik();
        }
    }

    public ActionResult simpanFilmBaru(
            String kode,
            String judul,
            String tipeTayangan,
            KategoriGenre genre,
            StudioProduksi studio,
            String sutradara,
            String tahunStr,
            String durasiStr,
            String ratingKritikusStr,
            String ratingPenontonStr,
            String voteStr,
            String pendapatanStr,
            String sinopsis,
            String posterPath,
            byte[] posterData
    ) {
        ParseResult parsed = parseAndValidate(
                0, kode, judul, tipeTayangan, genre, studio, sutradara,
                tahunStr, durasiStr, ratingKritikusStr, ratingPenontonStr,
                voteStr, pendapatanStr, sinopsis, posterPath, posterData
        );
        if (parsed.error != null) {
            return ActionResult.fail(parsed.error, parsed.fieldKey);
        }

        Film f = parsed.film;
        try {
            if (filmDAO.existsByKode(f.getKodeFilm(), 0)) {
                return ActionResult.fail("Kode Katalog '" + f.getKodeFilm() + "' sudah terdaftar. Klik 'Auto' untuk kode baru.", "kode");
            }
            if (filmDAO.existsByJudulAndTahun(f.getJudul(), f.getTahunRilis(), 0)) {
                return ActionResult.fail("Tayangan '" + f.getJudul() + " (" + f.getTahunRilis() + ")' sudah ada di dalam katalog.", "judul");
            }
            if ((f.getPosterData() == null || f.getPosterData().length == 0)
                    && f.getPosterPath() != null && !f.getPosterPath().isBlank()) {
                f.setPosterData(ImageUtil.readOptimizedPosterBlob(f.getPosterPath()));
            }
            boolean inserted = filmDAO.insert(f);
            return inserted
                    ? ActionResult.ok("Tayangan '" + f.getJudul() + "' berhasil disimpan ke database!")
                    : ActionResult.fail("Gagal menyimpan data tayangan ke database.");
        } catch (SQLException e) {
            return ActionResult.fail("Kesalahan database: " + e.getMessage());
        }
    }

    public ActionResult perbaruiFilm(
            int idFilm,
            String kode,
            String judul,
            String tipeTayangan,
            KategoriGenre genre,
            StudioProduksi studio,
            String sutradara,
            String tahunStr,
            String durasiStr,
            String ratingKritikusStr,
            String ratingPenontonStr,
            String voteStr,
            String pendapatanStr,
            String sinopsis,
            String posterPath,
            byte[] posterData
    ) {
        if (idFilm <= 0) {
            return ActionResult.fail("Pilih baris Film/Anime dari tabel terlebih dahulu sebelum menyimpan perubahan.");
        }

        ParseResult parsed = parseAndValidate(
                idFilm, kode, judul, tipeTayangan, genre, studio, sutradara,
                tahunStr, durasiStr, ratingKritikusStr, ratingPenontonStr,
                voteStr, pendapatanStr, sinopsis, posterPath, posterData
        );
        if (parsed.error != null) {
            return ActionResult.fail(parsed.error, parsed.fieldKey);
        }

        Film f = parsed.film;
        try {
            Film existing = filmDAO.findById(idFilm);
            if (existing == null) {
                return ActionResult.fail("Data Film/Anime tidak ditemukan di database.");
            }
            if (filmDAO.existsByKode(f.getKodeFilm(), idFilm)) {
                return ActionResult.fail("Kode Katalog '" + f.getKodeFilm() + "' sudah digunakan oleh tayangan lain.", "kode");
            }
            if (filmDAO.existsByJudulAndTahun(f.getJudul(), f.getTahunRilis(), idFilm)) {
                return ActionResult.fail("Tayangan lain dengan judul '" + f.getJudul() + " (" + f.getTahunRilis() + ")' sudah ada.", "judul");
            }
            if ((f.getPosterData() == null || f.getPosterData().length == 0)
                    && f.getPosterPath() != null && !f.getPosterPath().isBlank()) {
                f.setPosterData(ImageUtil.readOptimizedPosterBlob(f.getPosterPath()));
            }
            boolean updated = filmDAO.update(f);
            if (updated) {
                cleanupReplacedUpload(existing.getPosterPath(), f.getPosterPath(), idFilm);
                return ActionResult.ok("Perubahan pada '" + f.getJudul() + "' berhasil disimpan!");
            }
            return ActionResult.fail("Data Film/Anime tidak ditemukan di database.");
        } catch (SQLException e) {
            return ActionResult.fail("Gagal memperbarui data: " + e.getMessage());
        }
    }

    public ActionResult hapusFilm(int idFilm, String judul) {
        if (idFilm <= 0) {
            return ActionResult.fail("Pilih data Film/Anime yang ingin dihapus pada tabel terlebih dahulu.");
        }
        try {
            Film existing = filmDAO.findById(idFilm);
            boolean deleted = filmDAO.delete(idFilm);
            if (deleted) {
                if (existing != null) {
                    cleanupReplacedUpload(existing.getPosterPath(), "", idFilm);
                }
                return ActionResult.ok("Tayangan '" + judul + "' berhasil dihapus dari katalog.");
            }
            return ActionResult.fail("Gagal menghapus data dari database.");
        } catch (SQLException e) {
            return ActionResult.fail("Kesalahan database saat menghapus: " + e.getMessage());
        }
    }

    public ActionResult eksporLaporanCsv(File targetFile) {
        if (targetFile == null) {
            return ActionResult.fail("File tujuan ekspor belum dipilih.");
        }
        try {
            List<Film> films = filmDAO.findAll();
            try (BufferedWriter bw = new BufferedWriter(
                    new OutputStreamWriter(new FileOutputStream(targetFile), StandardCharsets.UTF_8))) {
                bw.write('\uFEFF');
                bw.write("Kode,Judul,Tipe,Genre,Batas Usia,Studio,Negara,Sutradara,Tahun,Durasi (Menit),Durasi Terformat,Rating Kritikus,Rating Penonton,Jumlah Vote,Box Office (Juta USD),Skor Gabungan,Indeks Popularitas,Predikat Rekomendasi,Tier Box Office,Usia (Tahun)");
                bw.newLine();
                for (Film f : films) {
                    bw.write(String.join(",",
                            csvCell(f.getKodeFilm()),
                            csvCell(f.getJudul()),
                            csvCell(f.getTipeTayangan()),
                            csvCell(f.getNamaGenre()),
                            csvCell(f.getBatasUsia()),
                            csvCell(f.getNamaStudio()),
                            csvCell(f.getNegaraStudio()),
                            csvCell(f.getSutradara()),
                            String.valueOf(f.getTahunRilis()),
                            String.valueOf(f.getDurasiMenit()),
                            csvCell(f.getFormatDurasi()),
                            String.format(Locale.US, "%.1f", f.getRatingKritikus()),
                            String.format(Locale.US, "%.1f", f.getRatingPenonton()),
                            String.valueOf(f.getJumlahVote()),
                            String.format(Locale.US, "%.2f", f.getPendapatanJutaUsd()),
                            String.format(Locale.US, "%.2f", f.getSkorGabungan()),
                            String.format(Locale.US, "%.2f", f.getIndeksPopularitas()),
                            csvCell(f.getPredikatRekomendasi()),
                            csvCell(f.getTierBoxOffice()),
                            String.valueOf(f.getUsiaTayanganTahun())
                    ));
                    bw.newLine();
                }
            }
            return ActionResult.ok("Laporan CSV (" + films.size() + " tayangan) berhasil diekspor ke " + targetFile.getName());
        } catch (SQLException | IOException ex) {
            return ActionResult.fail("Gagal mengekspor laporan CSV: " + ex.getMessage());
        }
    }

    private void cleanupReplacedUpload(String oldPath, String newPath, int excludeId) {
        if (oldPath == null || oldPath.isBlank()) {
            return;
        }
        String normOld = oldPath.replace('\\', '/');
        String normNew = newPath == null ? "" : newPath.replace('\\', '/');
        if (!normOld.startsWith("posters/upload_") || normOld.equals(normNew)) {
            return;
        }
        try {
            if (filmDAO.countByPosterPath(oldPath, excludeId) == 0) {
                ImageUtil.deleteUploadedPosterFile(oldPath);
            }
        } catch (SQLException ignored) {
        }
    }

    private static String csvCell(String val) {
        if (val == null) {
            return "\"\"";
        }
        return "\"" + val.replace("\"", "\"\"") + "\"";
    }

    private ParseResult parseAndValidate(
            int idFilm,
            String kode,
            String judul,
            String tipeTayangan,
            KategoriGenre genre,
            StudioProduksi studio,
            String sutradara,
            String tahunStr,
            String durasiStr,
            String ratingKritikusStr,
            String ratingPenontonStr,
            String voteStr,
            String pendapatanStr,
            String sinopsis,
            String posterPath,
            byte[] posterData
    ) {
        if (kode == null || kode.trim().isEmpty()) {
            return ParseResult.err("Kode Katalog wajib diisi (contoh: CAT-053).", "kode");
        }
        if (kode.trim().length() > 15 || !kode.trim().matches("[A-Za-z0-9_-]+")) {
            return ParseResult.err("Kode Katalog maksimal 15 karakter (huruf, angka, atau tanda hubung).", "kode");
        }
        String normJudul = normalizeSpaces(judul);
        if (normJudul.isEmpty()) {
            return ParseResult.err("Judul Film / Anime wajib diisi.", "judul");
        }
        if (normJudul.length() > 120) {
            return ParseResult.err("Judul maksimal 120 karakter.", "judul");
        }
        if (genre == null || genre.getIdGenre() <= 0) {
            return ParseResult.err("Pilih Kategori Genre terlebih dahulu.", "genre");
        }
        if (studio == null || studio.getIdStudio() <= 0) {
            return ParseResult.err("Pilih Studio Produksi terlebih dahulu.", "studio");
        }
        if (genre.getKategoriUtama() != null && tipeTayangan != null
                && !genre.getKategoriUtama().equalsIgnoreCase(tipeTayangan)) {
            return ParseResult.err("Genre '" + genre.getNamaGenre() + "' khusus untuk kategori '" + genre.getKategoriUtama() + "'. Sesuaikan Tipe Tayangan atau Genre.", "genre");
        }
        String normSutradara = normalizeSpaces(sutradara);
        if (normSutradara.isEmpty()) {
            return ParseResult.err("Nama Sutradara wajib diisi.", "sutradara");
        }
        if (normSutradara.length() > 90) {
            return ParseResult.err("Nama Sutradara maksimal 90 karakter.", "sutradara");
        }

        int maxReleaseYear = Year.now().getValue() + 3;
        int tahun;
        try {
            tahun = Integer.parseInt(tahunStr.trim());
            if (tahun < 1900 || tahun > maxReleaseYear) {
                return ParseResult.err("Tahun rilis harus berada di antara 1900 hingga " + maxReleaseYear + ".", "tahun");
            }
        } catch (Exception e) {
            return ParseResult.err("Tahun rilis harus berupa angka bulat (contoh: 2024).", "tahun");
        }

        int durasi;
        try {
            durasi = Integer.parseInt(durasiStr.trim());
            if (durasi < 15 || durasi > 600) {
                return ParseResult.err("Durasi tayangan harus di antara 15 hingga 600 menit.", "durasi");
            }
        } catch (Exception e) {
            return ParseResult.err("Durasi harus berupa angka menit (contoh: 148).", "durasi");
        }

        double rKritikus;
        double rPenonton;
        try {
            rKritikus = Math.round(Double.parseDouble(ratingKritikusStr.trim().replace(',', '.')) * 10.0) / 10.0;
            rPenonton = Math.round(Double.parseDouble(ratingPenontonStr.trim().replace(',', '.')) * 10.0) / 10.0;
            if (rKritikus < 0.0 || rKritikus > 10.0 || rPenonton < 0.0 || rPenonton > 10.0) {
                return ParseResult.err("Rating Kritikus & Penonton harus berada pada rentang 0.0 s/d 10.0.", "rating");
            }
        } catch (Exception e) {
            return ParseResult.err("Rating Kritikus & Penonton harus berupa angka desimal valid (contoh: 8.9).", "rating");
        }

        int vote;
        try {
            String cleanVote = voteStr.trim().replace(".", "").replace(",", "").replace(" ", "");
            vote = Integer.parseInt(cleanVote);
            if (vote < 1) {
                return ParseResult.err("Jumlah Vote minimal 1 suara.", "vote");
            }
        } catch (Exception e) {
            return ParseResult.err("Jumlah Vote harus berupa angka bulat positif (contoh: 850000).", "vote");
        }

        double pendapatan;
        try {
            String cleanBo = pendapatanStr.trim().replace("$", "").replace(" ", "").replace(',', '.');
            pendapatan = Math.round(Double.parseDouble(cleanBo) * 100.0) / 100.0;
            if (pendapatan < 0 || pendapatan > 999999.99) {
                return ParseResult.err("Pendapatan Box Office harus di antara 0 s/d 999999.99 Juta USD.", "pendapatan");
            }
        } catch (Exception e) {
            return ParseResult.err("Pendapatan Box Office (Juta USD) harus berupa angka valid (contoh: 520.5).", "pendapatan");
        }

        String normSinopsis = sinopsis == null ? "" : sinopsis.trim();
        if (normSinopsis.length() > 2000) {
            return ParseResult.err("Sinopsis maksimal 2000 karakter.", "sinopsis");
        }

        Film f = new Film();
        f.setIdFilm(idFilm);
        f.setKodeFilm(kode.trim().toUpperCase());
        f.setJudul(normJudul);
        f.setTipeTayangan(tipeTayangan);
        f.setIdGenre(genre.getIdGenre());
        f.setIdStudio(studio.getIdStudio());
        f.setSutradara(normSutradara);
        f.setTahunRilis(tahun);
        f.setDurasiMenit(durasi);
        f.setRatingKritikus(rKritikus);
        f.setRatingPenonton(rPenonton);
        f.setJumlahVote(vote);
        f.setPendapatanJutaUsd(pendapatan);
        f.setSinopsis(normSinopsis);
        f.setPosterPath(posterPath == null ? "" : posterPath);
        f.setPosterData(posterData);

        return ParseResult.ok(f);
    }

    private static String normalizeSpaces(String raw) {
        return raw == null ? "" : raw.trim().replaceAll("\\s+", " ");
    }

    private static class ParseResult {
        final Film film;
        final String error;
        final String fieldKey;

        private ParseResult(Film film, String error, String fieldKey) {
            this.film = film;
            this.error = error;
            this.fieldKey = fieldKey;
        }

        static ParseResult ok(Film f) {
            return new ParseResult(f, null, null);
        }

        static ParseResult err(String msg, String fieldKey) {
            return new ParseResult(null, msg, fieldKey);
        }
    }
}
