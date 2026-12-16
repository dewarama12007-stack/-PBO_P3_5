package cineverse.katalog.model.dao;

import cineverse.katalog.config.DatabaseConfig;
import cineverse.katalog.model.KategoriGenre;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class KategoriGenreDAO implements CrudRepository<KategoriGenre> {

    @Override
    public List<KategoriGenre> findAll() throws SQLException {
        return search(null);
    }

    public List<KategoriGenre> search(String keyword) throws SQLException {
        List<KategoriGenre> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT
                g.id_genre,
                g.kode_genre,
                g.nama_genre,
                g.kategori_utama,
                g.batas_usia,
                g.deskripsi,
                COALESCE(v.total_judul, 0) AS total_judul,
                COALESCE(v.rata_skor_gabungan, 0.00) AS rata_skor_gabungan,
                COALESCE(v.skor_tertinggi, 0.00) AS skor_tertinggi,
                COALESCE(v.total_box_office_juta_usd, 0.00) AS total_box_office_juta_usd,
                COALESCE(v.total_vote_penonton, 0) AS total_vote_penonton
            FROM kategori_genre g
            LEFT JOIN v_statistik_genre v ON g.id_genre = v.id_genre
            """);

        boolean hasKw = keyword != null && !keyword.isBlank();
        if (hasKw) {
            sql.append("WHERE LOWER(g.kode_genre) LIKE ? OR LOWER(g.nama_genre) LIKE ? OR LOWER(g.kategori_utama) LIKE ? ");
        }
        sql.append("ORDER BY g.kategori_utama ASC, g.kode_genre ASC");

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (hasKw) {
                String kw = "%" + keyword.trim().toLowerCase() + "%";
                ps.setString(1, kw);
                ps.setString(2, kw);
                ps.setString(3, kw);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    @Override
    public KategoriGenre findById(int id) throws SQLException {
        String sql = """
            SELECT
                g.id_genre,
                g.kode_genre,
                g.nama_genre,
                g.kategori_utama,
                g.batas_usia,
                g.deskripsi,
                COALESCE(v.total_judul, 0) AS total_judul,
                COALESCE(v.rata_skor_gabungan, 0.00) AS rata_skor_gabungan,
                COALESCE(v.skor_tertinggi, 0.00) AS skor_tertinggi,
                COALESCE(v.total_box_office_juta_usd, 0.00) AS total_box_office_juta_usd,
                COALESCE(v.total_vote_penonton, 0) AS total_vote_penonton
            FROM kategori_genre g
            LEFT JOIN v_statistik_genre v ON g.id_genre = v.id_genre
            WHERE g.id_genre = ?
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    @Override
    public boolean insert(KategoriGenre g) throws SQLException {
        String sql = """
            INSERT INTO kategori_genre (kode_genre, nama_genre, kategori_utama, batas_usia, deskripsi)
            VALUES (?, ?, ?, ?, ?)
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, g.getKodeGenre());
            ps.setString(2, g.getNamaGenre());
            ps.setString(3, g.getKategoriUtama());
            ps.setString(4, g.getBatasUsia());
            ps.setString(5, g.getDeskripsi());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(KategoriGenre g) throws SQLException {
        String sqlGenre = """
            UPDATE kategori_genre
            SET kode_genre = ?, nama_genre = ?, kategori_utama = ?, batas_usia = ?, deskripsi = ?
            WHERE id_genre = ?
            """;
        String sqlSyncFilms = "UPDATE katalog_film SET tipe_tayangan = ? WHERE id_genre = ?";

        try (Connection conn = DatabaseConfig.getConnection()) {
            boolean origAuto = conn.getAutoCommit();
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(sqlGenre);
                 PreparedStatement ps2 = conn.prepareStatement(sqlSyncFilms)) {
                ps1.setString(1, g.getKodeGenre());
                ps1.setString(2, g.getNamaGenre());
                ps1.setString(3, g.getKategoriUtama());
                ps1.setString(4, g.getBatasUsia());
                ps1.setString(5, g.getDeskripsi());
                ps1.setInt(6, g.getIdGenre());
                int affected = ps1.executeUpdate();

                ps2.setString(1, g.getKategoriUtama());
                ps2.setInt(2, g.getIdGenre());
                ps2.executeUpdate();

                conn.commit();
                return affected > 0;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(origAuto);
            }
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM kategori_genre WHERE id_genre = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean existsByKode(String kode, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM kategori_genre WHERE UPPER(kode_genre) = UPPER(?) AND id_genre <> ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kode.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean existsByNama(String nama, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM kategori_genre WHERE LOWER(nama_genre) = LOWER(?) AND id_genre <> ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int countRelatedFilms(int idGenre) throws SQLException {
        String sql = "SELECT COUNT(*) FROM katalog_film WHERE id_genre = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idGenre);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public String generateNextKode(String kategoriUtama) throws SQLException {
        String prefix = (kategoriUtama != null && kategoriUtama.toLowerCase().contains("anime")) ? "ANM-" : "FLM-";
        int maxNum = 0;
        int countPrefix = 0;
        String sql = "SELECT kode_genre FROM kategori_genre WHERE UPPER(kode_genre) LIKE ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    countPrefix++;
                    String k = rs.getString(1);
                    if (k != null && k.length() > prefix.length()) {
                        try {
                            int num = Integer.parseInt(k.substring(prefix.length()).trim());
                            if (num > maxNum) {
                                maxNum = num;
                            }
                        } catch (NumberFormatException ignored) {
                        }
                    }
                }
            }
        }
        int seq = Math.max(maxNum, countPrefix) + 1;
        while (existsByKode(String.format("%s%02d", prefix, seq), 0)) {
            seq++;
        }
        return String.format("%s%02d", prefix, seq);
    }

    private KategoriGenre mapRow(ResultSet rs) throws SQLException {
        KategoriGenre g = new KategoriGenre(
                rs.getInt("id_genre"),
                rs.getString("kode_genre"),
                rs.getString("nama_genre"),
                rs.getString("kategori_utama"),
                rs.getString("batas_usia"),
                rs.getString("deskripsi")
        );
        g.setTotalJudulTerhubung(rs.getInt("total_judul"));
        g.setRataSkorGabungan(rs.getDouble("rata_skor_gabungan"));
        g.setSkorTertinggi(rs.getDouble("skor_tertinggi"));
        g.setTotalBoxOfficeJutaUsd(rs.getDouble("total_box_office_juta_usd"));
        g.setTotalVotePenonton(rs.getLong("total_vote_penonton"));
        return g;
    }
}
