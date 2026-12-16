# CineVerse — Katalog Film & Anime Populer

Aplikasi desktop **Java Swing + MySQL (JDBC)** berbasis **Maven** yang dibangun dengan arsitektur **MVC (Model-View-Controller) + DAO (Data Access Object)** dan menerapkan prinsip **Pemrograman Berorientasi Objek (PBO / OOP)**.

## Fitur Utama

- **Galeri Katalog Interaktif (`KatalogGalleryPanel`)**: Kartu poster modern dengan filter tipe (*Semua*, *Film Populer*, *Anime Populer*), filter genre, pencarian *debounced*, pengurutan, dan jendela detail film (`DetailFilmDialog`).
- **CRUD Katalog Film & Anime (`FilmCrudPanel`)**: Tambah, ubah, hapus, unggah/pratinjau poster (`LONGBLOB` & file path), serta deteksi perubahan form yang belum tersimpan.
- **CRUD Master Genre & Studio (`GenreCrudPanel`, `StudioCrudPanel`)**: Pengelolaan data relasional `kategori_genre` dan `studio_produksi` lengkap dengan proteksi relasi *foreign key*.
- **Dashboard Analitik Nilai Tambah (`AnalitikNilaiTambahPanel`)**: Visualisasi KPI *sparkline*, grafik batang interaktif Top 8 Indeks Popularitas, dan perhitungan skor gabungan melalui MySQL View `v_katalog_film_nilai_tambah`.
- **Auto-Setup & Pengaturan Database (`DatabaseSeeder`, `DatabaseSettingDialog`)**: Otomatis membuat database `db_katalog_film`, tabel, view, serta 52 data awal film & anime beserta posternya saat pertama kali dijalankan.

## Struktur Proyek

```text
.
├── pom.xml
├── .gitignore
├── README.md
└── src/main/java/cineverse/
    ├── database/
    │   └── db_katalog_film.sql          # Skema SQL & data awal (52 katalog)
    ├── posters/                         # 52 poster bawaan Film & Anime Populer
    └── katalog/
        ├── MainApp.java                 # Entry point aplikasi
        ├── config/
        │   ├── DatabaseConfig.java      # Koneksi JDBC & konfigurasi runtime
        │   └── DatabaseSeeder.java      # Inisialisasi skema & seeding otomatis
        ├── model/
        │   ├── EntitasDasar.java        # Abstract class induk entitas (OOP)
        │   ├── Film.java
        │   ├── KategoriGenre.java
        │   ├── StudioProduksi.java
        │   ├── RingkasanAnalitik.java
        │   └── dao/
        │       ├── CrudRepository.java  # Generic interface DAO
        │       ├── FilmDAO.java
        │       ├── KategoriGenreDAO.java
        │       └── StudioProduksiDAO.java
        ├── controller/
        │   ├── ActionResult.java
        │   ├── FilmController.java
        │   ├── KategoriGenreController.java
        │   └── StudioProduksiController.java
        ├── util/
        │   └── ImageUtil.java           # Loader, cache, & render poster
        └── view/
            ├── MainFrame.java
            ├── ModernUI.java            # Design system & custom Java2D widgets
            ├── KatalogGalleryPanel.java
            ├── FilmCrudPanel.java
            ├── GenreCrudPanel.java
            ├── StudioCrudPanel.java
            ├── AnalitikNilaiTambahPanel.java
            ├── DetailFilmDialog.java
            └── DatabaseSettingDialog.java
```

## Prasyarat & Cara Menjalankan

1. **Siapkan Lingkungan**
   - Java JDK (sesuaikan `<maven.compiler.release>` di `pom.xml` jika menggunakan versi JDK berbeda, mis. 17/21/25/26).
   - Apache NetBeans (atau IDE Java dengan dukungan Maven).
   - MySQL / MariaDB (mis. melalui **XAMPP**).
2. **Aktifkan MySQL**
   - Jalankan layanan **MySQL** di XAMPP (default `localhost:3306`, user `root`, password kosong).
   - Aplikasi akan otomatis membuat database `db_katalog_film` beserta isinya saat pertama kali dibuka (atau bisa impor manual dari `src/main/java/cineverse/database/db_katalog_film.sql`).
3. **Buka & Jalankan di NetBeans**
   - Pilih **File -> Open Project...**, lalu arahkan ke folder root repositori ini.
   - Tunggu Maven mengunduh dependensi `mysql-connector-j`.
   - Klik **Run Project** (atau jalankan `cineverse.katalog.MainApp`).
   - Jika host/port/password MySQL berbeda, gunakan menu **Pengaturan Database** di dalam aplikasi (tersimpan secara lokal di `db_config.properties` yang tidak ikut di-commit ke git).
