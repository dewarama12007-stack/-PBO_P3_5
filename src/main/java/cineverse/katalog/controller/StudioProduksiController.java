package cineverse.katalog.controller;

import cineverse.katalog.config.DatabaseConfig;
import cineverse.katalog.model.StudioProduksi;
import cineverse.katalog.model.dao.StudioProduksiDAO;
import java.sql.SQLException;
import java.time.Year;
import java.util.Collections;
import java.util.List;

public class StudioProduksiController {

    private final StudioProduksiDAO studioDAO;

    public StudioProduksiController() {
        this.studioDAO = new StudioProduksiDAO();
    }

    public List<StudioProduksi> ambilSemuaStudio() {
        return cariStudio(null);
    }

    public List<StudioProduksi> cariStudio(String keyword) {
        try {
            return studioDAO.search(keyword);
        } catch (SQLException e) {
            DatabaseConfig.markUnhealthy(e.getMessage());
            return Collections.emptyList();
        }
    }

    public String buatKodeOtomatis() {
        try {
            return studioDAO.generateNextKode();
        } catch (SQLException e) {
            DatabaseConfig.markUnhealthy(e.getMessage());
            return "STD-NEW";
        }
    }

    public ActionResult tambahStudio(String kode, String nama, String negara, String tahunStr, String spesialisasi) {
        ActionResult err = validasiInput(kode, nama, negara);
        if (err != null) {
            return err;
        }
        int maxYear = Year.now().getValue();
        Integer tahun = parseTahun(tahunStr, maxYear);
        if (tahun == null) {
            return ActionResult.fail("Tahun berdiri harus berupa angka valid (1888 - " + maxYear + ").", "tahun");
        }

        String normalizedKode = kode.trim().toUpperCase();
        String normalizedNama = normalizeSpaces(nama);
        String normalizedNegara = normalizeSpaces(negara);
        try {
            if (studioDAO.existsByKode(normalizedKode, 0)) {
                return ActionResult.fail("Kode Studio '" + normalizedKode + "' sudah terdaftar.", "kode");
            }
            if (studioDAO.existsByNama(normalizedNama, 0)) {
                return ActionResult.fail("Nama Studio '" + normalizedNama + "' sudah terdaftar di database.", "nama");
            }
            StudioProduksi s = new StudioProduksi(
                    0,
                    normalizedKode,
                    normalizedNama,
                    normalizedNegara,
                    tahun,
                    spesialisasi
            );
            boolean saved = studioDAO.insert(s);
            return saved
                    ? ActionResult.ok("Studio Produksi '" + s.getNamaStudio() + "' berhasil ditambahkan.")
                    : ActionResult.fail("Gagal menyimpan data studio produksi.");
        } catch (SQLException e) {
            return ActionResult.fail("Kesalahan database: " + e.getMessage());
        }
    }

    public ActionResult ubahStudio(int idStudio, String kode, String nama, String negara, String tahunStr, String spesialisasi) {
        if (idStudio <= 0) {
            return ActionResult.fail("Pilih baris Studio Produksi pada tabel terlebih dahulu.");
        }
        ActionResult err = validasiInput(kode, nama, negara);
        if (err != null) {
            return err;
        }
        int maxYear = Year.now().getValue();
        Integer tahun = parseTahun(tahunStr, maxYear);
        if (tahun == null) {
            return ActionResult.fail("Tahun berdiri harus berupa angka valid (1888 - " + maxYear + ").", "tahun");
        }

        String normalizedKode = kode.trim().toUpperCase();
        String normalizedNama = normalizeSpaces(nama);
        String normalizedNegara = normalizeSpaces(negara);
        try {
            if (studioDAO.existsByKode(normalizedKode, idStudio)) {
                return ActionResult.fail("Kode Studio '" + normalizedKode + "' sudah dipakai oleh studio lain.", "kode");
            }
            if (studioDAO.existsByNama(normalizedNama, idStudio)) {
                return ActionResult.fail("Nama Studio '" + normalizedNama + "' sudah dipakai oleh studio lain.", "nama");
            }
            StudioProduksi s = new StudioProduksi(
                    idStudio,
                    normalizedKode,
                    normalizedNama,
                    normalizedNegara,
                    tahun,
                    spesialisasi
            );
            boolean updated = studioDAO.update(s);
            return updated
                    ? ActionResult.ok("Studio Produksi '" + s.getNamaStudio() + "' berhasil diperbarui.")
                    : ActionResult.fail("Data Studio Produksi tidak ditemukan.");
        } catch (SQLException e) {
            return ActionResult.fail("Gagal memperbarui studio: " + e.getMessage());
        }
    }

    public ActionResult hapusStudio(int idStudio, String namaStudio) {
        if (idStudio <= 0) {
            return ActionResult.fail("Pilih baris Studio Produksi yang ingin dihapus terlebih dahulu.");
        }
        try {
            int relCount = studioDAO.countRelatedFilms(idStudio);
            if (relCount > 0) {
                return ActionResult.fail(
                        "Tidak dapat menghapus studio '" + namaStudio + "' karena masih digunakan oleh "
                        + relCount + " tayangan pada katalog."
                );
            }
            boolean deleted = studioDAO.delete(idStudio);
            return deleted
                    ? ActionResult.ok("Studio Produksi '" + namaStudio + "' berhasil dihapus.")
                    : ActionResult.fail("Gagal menghapus studio produksi.");
        } catch (SQLException e) {
            return ActionResult.fail("Gagal menghapus studio: " + e.getMessage());
        }
    }

    private Integer parseTahun(String tahunStr, int maxYear) {
        if (tahunStr == null || tahunStr.trim().isEmpty()) {
            return null;
        }
        try {
            int y = Integer.parseInt(tahunStr.trim());
            return (y >= 1888 && y <= maxYear) ? y : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private ActionResult validasiInput(String kode, String nama, String negara) {
        if (kode == null || kode.trim().isEmpty()) {
            return ActionResult.fail("Kode Studio wajib diisi (contoh: STD-18 atau STD-TOHO).", "kode");
        }
        if (kode.trim().length() > 15) {
            return ActionResult.fail("Kode Studio maksimal 15 karakter.", "kode");
        }
        if (!kode.trim().matches("[A-Za-z0-9_-]+")) {
            return ActionResult.fail("Kode Studio hanya boleh berisi huruf, angka, tanda hubung (-), atau garis bawah (_).", "kode");
        }
        if (nama == null || nama.trim().isEmpty()) {
            return ActionResult.fail("Nama Studio Produksi wajib diisi.", "nama");
        }
        if (normalizeSpaces(nama).length() > 80) {
            return ActionResult.fail("Nama Studio maksimal 80 karakter.", "nama");
        }
        if (negara == null || negara.trim().isEmpty()) {
            return ActionResult.fail("Negara Asal studio wajib diisi.", "negara");
        }
        if (normalizeSpaces(negara).length() > 50) {
            return ActionResult.fail("Negara Asal maksimal 50 karakter.", "negara");
        }
        return null;
    }

    private static String normalizeSpaces(String raw) {
        return raw == null ? "" : raw.trim().replaceAll("\\s+", " ");
    }
}
