package cineverse.katalog.controller;

import cineverse.katalog.config.DatabaseConfig;
import cineverse.katalog.model.KategoriGenre;
import cineverse.katalog.model.dao.KategoriGenreDAO;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;

public class KategoriGenreController {

    private final KategoriGenreDAO genreDAO;

    public KategoriGenreController() {
        this.genreDAO = new KategoriGenreDAO();
    }

    public List<KategoriGenre> ambilSemuaGenre() {
        return cariGenre(null);
    }

    public List<KategoriGenre> cariGenre(String keyword) {
        try {
            return genreDAO.search(keyword);
        } catch (SQLException e) {
            DatabaseConfig.markUnhealthy(e.getMessage());
            return Collections.emptyList();
        }
    }

    public String buatKodeOtomatis(String kategoriUtama) {
        try {
            return genreDAO.generateNextKode(kategoriUtama);
        } catch (SQLException e) {
            DatabaseConfig.markUnhealthy(e.getMessage());
            return (kategoriUtama != null && kategoriUtama.toLowerCase().contains("anime")) ? "ANM-NEW" : "FLM-NEW";
        }
    }

    public int hitungTayanganTerhubung(int idGenre) {
        if (idGenre <= 0) {
            return 0;
        }
        try {
            return genreDAO.countRelatedFilms(idGenre);
        } catch (SQLException e) {
            return 0;
        }
    }

    public ActionResult tambahGenre(String kode, String nama, String kategoriUtama, String batasUsia, String deskripsi) {
        ActionResult err = validasiInput(kode, nama, deskripsi);
        if (err != null) {
            return err;
        }

        String normalizedKode = kode.trim().toUpperCase();
        String normalizedNama = normalizeSpaces(nama);
        try {
            if (genreDAO.existsByKode(normalizedKode, 0)) {
                return ActionResult.fail("Kode Genre '" + normalizedKode + "' sudah digunakan. Gunakan kode unik lain.", "kode");
            }
            if (genreDAO.existsByNama(normalizedNama, 0)) {
                return ActionResult.fail("Nama Genre '" + normalizedNama + "' sudah terdaftar di database.", "nama");
            }
            KategoriGenre g = new KategoriGenre(
                    0,
                    normalizedKode,
                    normalizedNama,
                    kategoriUtama,
                    batasUsia,
                    deskripsi == null ? "" : deskripsi.trim()
            );
            boolean saved = genreDAO.insert(g);
            return saved
                    ? ActionResult.ok("Kategori Genre '" + g.getNamaGenre() + "' berhasil ditambahkan.")
                    : ActionResult.fail("Gagal menyimpan data kategori genre.");
        } catch (SQLException e) {
            return ActionResult.fail("Kesalahan database: " + e.getMessage());
        }
    }

    public ActionResult ubahGenre(int idGenre, String kode, String nama, String kategoriUtama, String batasUsia, String deskripsi) {
        if (idGenre <= 0) {
            return ActionResult.fail("Pilih baris Kategori Genre pada tabel terlebih dahulu.");
        }
        ActionResult err = validasiInput(kode, nama, deskripsi);
        if (err != null) {
            return err;
        }

        String normalizedKode = kode.trim().toUpperCase();
        String normalizedNama = normalizeSpaces(nama);
        try {
            if (genreDAO.existsByKode(normalizedKode, idGenre)) {
                return ActionResult.fail("Kode Genre '" + normalizedKode + "' sudah digunakan oleh genre lain.", "kode");
            }
            if (genreDAO.existsByNama(normalizedNama, idGenre)) {
                return ActionResult.fail("Nama Genre '" + normalizedNama + "' sudah dipakai oleh genre lain.", "nama");
            }
            KategoriGenre g = new KategoriGenre(
                    idGenre,
                    normalizedKode,
                    normalizedNama,
                    kategoriUtama,
                    batasUsia,
                    deskripsi == null ? "" : deskripsi.trim()
            );
            boolean updated = genreDAO.update(g);
            return updated
                    ? ActionResult.ok("Kategori Genre '" + g.getNamaGenre() + "' berhasil diperbarui.")
                    : ActionResult.fail("Data Kategori Genre tidak ditemukan.");
        } catch (SQLException e) {
            return ActionResult.fail("Gagal memperbarui genre: " + e.getMessage());
        }
    }

    public ActionResult hapusGenre(int idGenre, String namaGenre) {
        if (idGenre <= 0) {
            return ActionResult.fail("Pilih baris Kategori Genre yang ingin dihapus terlebih dahulu.");
        }
        try {
            int relCount = genreDAO.countRelatedFilms(idGenre);
            if (relCount > 0) {
                return ActionResult.fail(
                        "Tidak dapat menghapus genre '" + namaGenre + "' karena masih digunakan oleh "
                        + relCount + " tayangan pada katalog."
                );
            }
            boolean deleted = genreDAO.delete(idGenre);
            return deleted
                    ? ActionResult.ok("Kategori Genre '" + namaGenre + "' berhasil dihapus.")
                    : ActionResult.fail("Gagal menghapus kategori genre.");
        } catch (SQLException e) {
            return ActionResult.fail("Gagal menghapus genre: " + e.getMessage());
        }
    }

    private ActionResult validasiInput(String kode, String nama, String deskripsi) {
        if (kode == null || kode.trim().isEmpty()) {
            return ActionResult.fail("Kode Genre wajib diisi (contoh: FLM-05 atau ANM-03).", "kode");
        }
        if (kode.trim().length() > 15) {
            return ActionResult.fail("Kode Genre maksimal 15 karakter.", "kode");
        }
        if (!kode.trim().matches("[A-Za-z0-9_-]+")) {
            return ActionResult.fail("Kode Genre hanya boleh berisi huruf, angka, tanda hubung (-), atau garis bawah (_).", "kode");
        }
        if (nama == null || nama.trim().isEmpty()) {
            return ActionResult.fail("Nama Genre wajib diisi.", "nama");
        }
        if (normalizeSpaces(nama).length() > 60) {
            return ActionResult.fail("Nama Genre maksimal 60 karakter.", "nama");
        }
        if (deskripsi != null && deskripsi.trim().length() > 1000) {
            return ActionResult.fail("Deskripsi Genre maksimal 1000 karakter.", "deskripsi");
        }
        return null;
    }

    private static String normalizeSpaces(String raw) {
        return raw == null ? "" : raw.trim().replaceAll("\\s+", " ");
    }
}
