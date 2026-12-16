package cineverse.katalog.model.dao;

import cineverse.katalog.config.DatabaseConfig;
import cineverse.katalog.model.StudioProduksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class StudioProduksiDAO implements CrudRepository<StudioProduksi> {

    @Override
    public List<StudioProduksi> findAll() throws SQLException {
        return search(null);
    }

    public List<StudioProduksi> search(String keyword) throws SQLException {
        List<StudioProduksi> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT
                s.id_studio,
                s.kode_studio,
                s.nama_studio,
                s.negara_asal,
                s.tahun_berdiri,
                s.spesialisasi,
                COALESCE(v.total_produksi, 0) AS total_produksi,
                COALESCE(v.rata_skor_studio, 0.00) AS rata_skor_studio,
                COALESCE(v.total_pendapatan_juta_usd, 0.00) AS total_pendapatan_juta_usd,
                COALESCE(v.rata_pendapatan_per_film, 0.00) AS rata_pendapatan_per_film
            FROM studio_produksi s
            LEFT JOIN v_statistik_studio v ON s.id_studio = v.id_studio
            """);

        boolean hasKw = keyword != null && !keyword.isBlank();
        if (hasKw) {
            sql.append("WHERE LOWER(s.kode_studio) LIKE ? OR LOWER(s.nama_studio) LIKE ? OR LOWER(s.negara_asal) LIKE ? ");
        }
        sql.append("ORDER BY s.spesialisasi ASC, s.nama_studio ASC");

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
    public StudioProduksi findById(int id) throws SQLException {
        String sql = """
            SELECT
                s.id_studio,
                s.kode_studio,
                s.nama_studio,
                s.negara_asal,
                s.tahun_berdiri,
                s.spesialisasi,
                COALESCE(v.total_produksi, 0) AS total_produksi,
                COALESCE(v.rata_skor_studio, 0.00) AS rata_skor_studio,
                COALESCE(v.total_pendapatan_juta_usd, 0.00) AS total_pendapatan_juta_usd,
                COALESCE(v.rata_pendapatan_per_film, 0.00) AS rata_pendapatan_per_film
            FROM studio_produksi s
            LEFT JOIN v_statistik_studio v ON s.id_studio = v.id_studio
            WHERE s.id_studio = ?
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
    public boolean insert(StudioProduksi s) throws SQLException {
        String sql = """
            INSERT INTO studio_produksi (kode_studio, nama_studio, negara_asal, tahun_berdiri, spesialisasi)
            VALUES (?, ?, ?, ?, ?)
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getKodeStudio());
            ps.setString(2, s.getNamaStudio());
            ps.setString(3, s.getNegaraAsal());
            ps.setInt(4, s.getTahunBerdiri());
            ps.setString(5, s.getSpesialisasi());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean update(StudioProduksi s) throws SQLException {
        String sql = """
            UPDATE studio_produksi
            SET kode_studio = ?, nama_studio = ?, negara_asal = ?, tahun_berdiri = ?, spesialisasi = ?
            WHERE id_studio = ?
            """;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getKodeStudio());
            ps.setString(2, s.getNamaStudio());
            ps.setString(3, s.getNegaraAsal());
            ps.setInt(4, s.getTahunBerdiri());
            ps.setString(5, s.getSpesialisasi());
            ps.setInt(6, s.getIdStudio());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM studio_produksi WHERE id_studio = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean existsByKode(String kode, int excludeId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM studio_produksi WHERE UPPER(kode_studio) = UPPER(?) AND id_studio <> ?";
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
        String sql = "SELECT COUNT(*) FROM studio_produksi WHERE LOWER(nama_studio) = LOWER(?) AND id_studio <> ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nama.trim());
            ps.setInt(2, excludeId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public int countRelatedFilms(int idStudio) throws SQLException {
        String sql = "SELECT COUNT(*) FROM katalog_film WHERE id_studio = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idStudio);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public String generateNextKode() throws SQLException {
        int maxNum = 0;
        int totalCount = 0;
        String sql = "SELECT kode_studio FROM studio_produksi";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                totalCount++;
                String k = rs.getString(1);
                if (k != null && k.toUpperCase().startsWith("STD-") && k.length() > 4) {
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
        int seq = Math.max(maxNum, totalCount) + 1;
        while (existsByKode(String.format("STD-%02d", seq), 0)) {
            seq++;
        }
        return String.format("STD-%02d", seq);
    }

    private StudioProduksi mapRow(ResultSet rs) throws SQLException {
        StudioProduksi s = new StudioProduksi(
                rs.getInt("id_studio"),
                rs.getString("kode_studio"),
                rs.getString("nama_studio"),
                rs.getString("negara_asal"),
                rs.getInt("tahun_berdiri"),
                rs.getString("spesialisasi")
        );
        s.setTotalProduksi(rs.getInt("total_produksi"));
        s.setRataSkorStudio(rs.getDouble("rata_skor_studio"));
        s.setTotalPendapatanJutaUsd(rs.getDouble("total_pendapatan_juta_usd"));
        s.setRataPendapatanPerFilm(rs.getDouble("rata_pendapatan_per_film"));
        return s;
    }
}
