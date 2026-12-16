package cineverse.katalog.model.dao;

import cineverse.katalog.config.DatabaseConfig;
import cineverse.katalog.model.Film;
import cineverse.katalog.model.RingkasanAnalitik;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class FilmDAO implements CrudRepository<Film> {

    @Override
    public List<Film> findAll() throws SQLException {
        return searchAndFilter(null, "Semua", 0, "indeks_popularitas DESC");
    }

    public List<Film> searchAndFilter(String keyword, String tipeFilter, int idGenreFilter, String sortClause) throws SQLException {
        List<Film> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT * FROM v_katalog_film_nilai_tambah WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (LOWER(judul) LIKE ? OR LOWER(sutradara) LIKE ? OR LOWER(nama_genre) LIKE ? OR LOWER(nama_studio) LIKE ? OR LOWER(kode_film) LIKE ?) ");
            String kw = "%" + keyword.trim().toLowerCase() + "%";
            for (int i = 0; i < 5; i++) {
                params.add(kw);
            }
        }

        if (tipeFilter != null && !tipeFilter.equalsIgnoreCase("Semua")) {
            sql.append("AND tipe_tayangan = ? ");
            params.add(tipeFilter);
        }

        if (idGenreFilter > 0) {
            sql.append("AND id_genre = ? ");
            params.add(idGenreFilter);
        }

        String safeOrder = switch (sortClause == null ? "" : sortClause) {
            case "skor_gabungan DESC" -> "skor_gabungan DESC, jumlah_vote DESC";
            case "pendapatan_juta_usd DESC" -> "pendapatan_juta_usd DESC";
            case "tahun_rilis DESC" -> "tahun_rilis DESC, skor_gabungan DESC";
            case "judul ASC" -> "judul ASC";
            default -> "indeks_popularitas DESC, skor_gabungan DESC";
        };
        sql.append("ORDER BY ").append(safeOrder);

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapViewRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public Film findById(int id) throws SQLException {
        String sql = "SELECT * FROM v_katalog_film_nilai_tambah WHERE id_film = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapViewRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public boolean insert(Film f) throws SQLException {
        String sql = """
            INSERT INTO katalog_film
            (kode_film, judul, tipe_tayangan, id_genre, id_studio, sutradara,
             tahun_rilis, durasi_menit, rating_kritikus, rating_penonton,
             jumlah_vote, pendapatan_juta_usd, sinopsis, poster_path, poster_data)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            fillStatement(ps, f);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(Film f) throws SQLException {
        String sql = """
            UPDATE katalog_film
            SET kode_film = ?, judul = ?, tipe_tayangan = ?, id_genre = ?, id_studio = ?,
                sutradara = ?, tahun_rilis = ?, durasi_menit = ?, rating_kritikus = ?,
                rating_penonton = ?, jumlah_vote = ?, pendapatan_juta_usd = ?,
                sinopsis = ?, poster_path = ?, poster_data = ?
            WHERE id_film = ?
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            fillStatement(ps, f);
            ps.setInt(16, f.getIdFilm());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM katalog_film WHERE id_film = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean existsByKode(String kode, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM katalog_film WHERE UPPER(kode_film) = UPPER(?) AND id_film <> ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean existsByJudulAndTahun(String judul, int tahun, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM katalog_film WHERE LOWER(judul) = LOWER(?) AND tahun_rilis = ? AND id_film <> ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, judul.trim());
            ps.setInt(2, tahun);
            ps.setInt(3, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int countByPosterPath(String posterPath, int excludeId) throws SQLException {
        if (posterPath == null || posterPath.isBlank()) {
            return 0;
        }
        String sql = "SELECT COUNT(*) FROM katalog_film WHERE poster_path = ? AND id_film <> ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, posterPath.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public String generateNextKodeFilm() throws SQLException {
        int maxNum = 0;
        String sql = "SELECT kode_film FROM katalog_film WHERE kode_film LIKE 'CAT-%'";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String k = rs.getString(1);
                if (k != null && k.length() > 4) {
                    try {
                        int num = Integer.parseInt(k.substring(4).trim());
                        if (num > maxNum) {
                            maxNum = num;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        int next = maxNum + 1;
        while (existsByKode(String.format("CAT-%03d", next), 0)) {
            next++;
        }
        return String.format("CAT-%03d", next);
    }

    public RingkasanAnalitik fetchRingkasanAnalitik() throws SQLException {
        RingkasanAnalitik summary = new RingkasanAnalitik();

        String aggSql = """
            SELECT
                COUNT(*) AS total_semua,
                COALESCE(SUM(CASE WHEN tipe_tayangan = 'Film Populer' THEN 1 ELSE 0 END), 0) AS jml_film,
                COALESCE(SUM(CASE WHEN tipe_tayangan = 'Anime Populer' THEN 1 ELSE 0 END), 0) AS jml_anime,
                COALESCE(ROUND(AVG(CASE WHEN tipe_tayangan = 'Film Populer' THEN skor_gabungan END), 2), 0.00) AS avg_film,
                COALESCE(ROUND(AVG(CASE WHEN tipe_tayangan = 'Anime Populer' THEN skor_gabungan END), 2), 0.00) AS avg_anime,
                COALESCE(ROUND(SUM(pendapatan_juta_usd), 2), 0.00) AS sum_box_office,
                COALESCE(SUM(jumlah_vote), 0) AS sum_vote
            FROM v_katalog_film_nilai_tambah
            """;

        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement()) {

            try (ResultSet rs = st.executeQuery(aggSql)) {
                if (rs.next()) {
                    summary.setTotalKatalog(rs.getInt("total_semua"));
                    summary.setTotalFilmPopuler(rs.getInt("jml_film"));
                    summary.setTotalAnimePopuler(rs.getInt("jml_anime"));
                    summary.setRataSkorFilm(rs.getDouble("avg_film"));
                    summary.setRataSkorAnime(rs.getDouble("avg_anime"));
                    summary.setTotalBoxOfficeGlobalJutaUsd(rs.getDouble("sum_box_office"));
                    summary.setTotalAkumulasiVote(rs.getLong("sum_vote"));
                }
            }

            try (ResultSet rsTopIdx = st.executeQuery(
                    "SELECT judul, indeks_popularitas FROM v_katalog_film_nilai_tambah ORDER BY indeks_popularitas DESC LIMIT 1")) {
                if (rsTopIdx.next()) {
                    summary.setJudulIndeksTertinggi(rsTopIdx.getString("judul"));
                    summary.setNilaiIndeksTertinggi(rsTopIdx.getDouble("indeks_popularitas"));
                } else {
                    summary.setJudulIndeksTertinggi("-");
                }
            }

            try (ResultSet rsTopBo = st.executeQuery(
                    "SELECT judul, pendapatan_juta_usd FROM v_katalog_film_nilai_tambah ORDER BY pendapatan_juta_usd DESC LIMIT 1")) {
                if (rsTopBo.next()) {
                    summary.setJudulBoxOfficeTertinggi(rsTopBo.getString("judul"));
                    summary.setNilaiBoxOfficeTertinggi(rsTopBo.getDouble("pendapatan_juta_usd"));
                } else {
                    summary.setJudulBoxOfficeTertinggi("-");
                }
            }
        }
        return summary;
    }

    private void fillStatement(PreparedStatement ps, Film f) throws SQLException {
        ps.setString(1, f.getKodeFilm());
        ps.setString(2, f.getJudul());
        ps.setString(3, f.getTipeTayangan());
        ps.setInt(4, f.getIdGenre());
        ps.setInt(5, f.getIdStudio());
        ps.setString(6, f.getSutradara());
        ps.setInt(7, f.getTahunRilis());
        ps.setInt(8, f.getDurasiMenit());
        ps.setDouble(9, f.getRatingKritikus());
        ps.setDouble(10, f.getRatingPenonton());
        ps.setInt(11, f.getJumlahVote());
        ps.setDouble(12, f.getPendapatanJutaUsd());
        ps.setString(13, f.getSinopsis());
        ps.setString(14, f.getPosterPath());
        ps.setBytes(15, f.getPosterData());
    }

    private Film mapViewRow(ResultSet rs) throws SQLException {
        Film f = new Film();
        f.setIdFilm(rs.getInt("id_film"));
        f.setKodeFilm(rs.getString("kode_film"));
        f.setJudul(rs.getString("judul"));
        f.setTipeTayangan(rs.getString("tipe_tayangan"));
        f.setIdGenre(rs.getInt("id_genre"));
        f.setKodeGenre(rs.getString("kode_genre"));
        f.setNamaGenre(rs.getString("nama_genre"));
        f.setBatasUsia(rs.getString("batas_usia"));
        f.setIdStudio(rs.getInt("id_studio"));
        f.setKodeStudio(rs.getString("kode_studio"));
        f.setNamaStudio(rs.getString("nama_studio"));
        f.setNegaraStudio(rs.getString("negara_asal"));
        f.setSutradara(rs.getString("sutradara"));
        f.setTahunRilis(rs.getInt("tahun_rilis"));
        f.setDurasiMenit(rs.getInt("durasi_menit"));
        f.setRatingKritikus(rs.getDouble("rating_kritikus"));
        f.setRatingPenonton(rs.getDouble("rating_penonton"));
        f.setJumlahVote(rs.getInt("jumlah_vote"));
        f.setPendapatanJutaUsd(rs.getDouble("pendapatan_juta_usd"));
        f.setSinopsis(rs.getString("sinopsis"));
        f.setPosterPath(rs.getString("poster_path"));
        f.setPosterData(rs.getBytes("poster_data"));
        f.setSkorGabungan(rs.getDouble("skor_gabungan"));
        f.setIndeksPopularitas(rs.getDouble("indeks_popularitas"));
        f.setPredikatRekomendasi(rs.getString("predikat_rekomendasi"));
        f.setTierBoxOffice(rs.getString("tier_box_office"));
        f.setFormatDurasi(rs.getString("format_durasi"));
        f.setUsiaTayanganTahun(rs.getInt("usia_tayangan_tahun"));
        return f;
    }
}
