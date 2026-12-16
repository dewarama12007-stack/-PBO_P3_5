CREATE DATABASE IF NOT EXISTS db_katalog_film
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE db_katalog_film;

CREATE TABLE IF NOT EXISTS kategori_genre (
    id_genre INT AUTO_INCREMENT PRIMARY KEY,
    kode_genre VARCHAR(15) NOT NULL UNIQUE,
    nama_genre VARCHAR(60) NOT NULL,
    kategori_utama ENUM('Film Populer', 'Anime Populer') NOT NULL DEFAULT 'Film Populer',
    batas_usia VARCHAR(10) NOT NULL DEFAULT '13+',
    deskripsi TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS studio_produksi (
    id_studio INT AUTO_INCREMENT PRIMARY KEY,
    kode_studio VARCHAR(15) NOT NULL UNIQUE,
    nama_studio VARCHAR(80) NOT NULL,
    negara_asal VARCHAR(50) NOT NULL,
    tahun_berdiri INT NOT NULL,
    spesialisasi ENUM('Live Action Global', 'Animasi & Anime Jepang') NOT NULL DEFAULT 'Live Action Global'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS katalog_film (
    id_film INT AUTO_INCREMENT PRIMARY KEY,
    kode_film VARCHAR(15) NOT NULL UNIQUE,
    judul VARCHAR(120) NOT NULL,
    tipe_tayangan ENUM('Film Populer', 'Anime Populer') NOT NULL DEFAULT 'Film Populer',
    id_genre INT NOT NULL,
    id_studio INT NOT NULL,
    sutradara VARCHAR(90) NOT NULL,
    tahun_rilis INT NOT NULL,
    durasi_menit INT NOT NULL,
    rating_kritikus DECIMAL(3,1) NOT NULL,
    rating_penonton DECIMAL(3,1) NOT NULL,
    jumlah_vote INT NOT NULL DEFAULT 1000,
    pendapatan_juta_usd DECIMAL(8,2) NOT NULL DEFAULT 0.00,
    sinopsis TEXT,
    poster_path VARCHAR(255),
    poster_data LONGBLOB,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_katalog_genre
        FOREIGN KEY (id_genre) REFERENCES kategori_genre(id_genre)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_katalog_studio
        FOREIGN KEY (id_studio) REFERENCES studio_produksi(id_studio)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE OR REPLACE VIEW v_katalog_film_nilai_tambah AS
SELECT
    f.id_film,
    f.kode_film,
    f.judul,
    f.tipe_tayangan,
    f.id_genre,
    g.kode_genre,
    g.nama_genre,
    g.batas_usia,
    f.id_studio,
    s.kode_studio,
    s.nama_studio,
    s.negara_asal,
    f.sutradara,
    f.tahun_rilis,
    f.durasi_menit,
    f.rating_kritikus,
    f.rating_penonton,
    f.jumlah_vote,
    f.pendapatan_juta_usd,
    f.sinopsis,
    f.poster_path,
    f.poster_data,
    ROUND((f.rating_kritikus * 0.45) + (f.rating_penonton * 0.55), 2) AS skor_gabungan,
    ROUND(
        ((f.rating_kritikus * 0.45) + (f.rating_penonton * 0.55))
        * LOG10(GREATEST(f.jumlah_vote, 10)),
        2
    ) AS indeks_popularitas,
    CASE
        WHEN ((f.rating_kritikus * 0.45) + (f.rating_penonton * 0.55)) >= 8.9 THEN 'Masterpiece (Wajib Tonton)'
        WHEN ((f.rating_kritikus * 0.45) + (f.rating_penonton * 0.55)) >= 8.4 THEN 'Sangat Direkomendasikan'
        WHEN ((f.rating_kritikus * 0.45) + (f.rating_penonton * 0.55)) >= 7.5 THEN 'Direkomendasikan'
        ELSE 'Tontonan Santai'
    END AS predikat_rekomendasi,
    CASE
        WHEN f.pendapatan_juta_usd >= 1000 THEN 'Mega Blockbuster (>= $1 Miliar)'
        WHEN f.pendapatan_juta_usd >= 500 THEN 'Global Box Office Hit ($500M+)'
        WHEN f.pendapatan_juta_usd >= 200 THEN 'Box Office Sukses ($200M+)'
        ELSE 'Rilis Teater / Spesial'
    END AS tier_box_office,
    CONCAT(FLOOR(f.durasi_menit / 60), ' Jam ', MOD(f.durasi_menit, 60), ' Menit') AS format_durasi,
    GREATEST(CAST(YEAR(CURDATE()) AS SIGNED) - CAST(f.tahun_rilis AS SIGNED), 0) AS usia_tayangan_tahun
FROM katalog_film f
INNER JOIN kategori_genre g ON f.id_genre = g.id_genre
INNER JOIN studio_produksi s ON f.id_studio = s.id_studio;

CREATE OR REPLACE VIEW v_statistik_genre AS
SELECT
    g.id_genre,
    g.kode_genre,
    g.nama_genre,
    g.kategori_utama,
    COUNT(f.id_film) AS total_judul,
    COALESCE(ROUND(AVG((f.rating_kritikus * 0.45) + (f.rating_penonton * 0.55)), 2), 0.00) AS rata_skor_gabungan,
    COALESCE(ROUND(MAX((f.rating_kritikus * 0.45) + (f.rating_penonton * 0.55)), 2), 0.00) AS skor_tertinggi,
    COALESCE(ROUND(SUM(f.pendapatan_juta_usd), 2), 0.00) AS total_box_office_juta_usd,
    COALESCE(SUM(f.jumlah_vote), 0) AS total_vote_penonton
FROM kategori_genre g
LEFT JOIN katalog_film f ON g.id_genre = f.id_genre
GROUP BY g.id_genre, g.kode_genre, g.nama_genre, g.kategori_utama;

CREATE OR REPLACE VIEW v_statistik_studio AS
SELECT
    s.id_studio,
    s.kode_studio,
    s.nama_studio,
    s.negara_asal,
    COUNT(f.id_film) AS total_produksi,
    COALESCE(ROUND(AVG((f.rating_kritikus * 0.45) + (f.rating_penonton * 0.55)), 2), 0.00) AS rata_skor_studio,
    COALESCE(ROUND(SUM(f.pendapatan_juta_usd), 2), 0.00) AS total_pendapatan_juta_usd,
    COALESCE(ROUND(AVG(f.pendapatan_juta_usd), 2), 0.00) AS rata_pendapatan_per_film
FROM studio_produksi s
LEFT JOIN katalog_film f ON s.id_studio = f.id_studio
GROUP BY s.id_studio, s.kode_studio, s.nama_studio, s.negara_asal;

INSERT IGNORE INTO kategori_genre (id_genre, kode_genre, nama_genre, kategori_utama, batas_usia, deskripsi) VALUES
(1, 'FLM-SCIFI', 'Sci-Fi & Adventure', 'Film Populer', '13+', 'Film fiksi ilmiah epik penjelajahan ruang angkasa, waktu, dan masa depan.'),
(2, 'FLM-ACT', 'Action Superhero & Blockbuster', 'Film Populer', '13+', 'Film aksi berintensitas tinggi, pahlawan super, dan pertarungan sinematik.'),
(3, 'FLM-BIO', 'Biography & Historical Drama', 'Film Populer', '17+', 'Drama biografi mendalam berdasarkan tokoh dan peristiwa sejarah dunia.'),
(4, 'FLM-THR', 'Thriller & Dark Mystery', 'Film Populer', '17+', 'Film ketegangan psikologis, misteri sosial, dan alur penuh kejutan.'),
(5, 'ANM-FNT', 'Anime Fantasy & Romance', 'Anime Populer', 'SU', 'Film anime Jepang bertema fantasi magis, perjalanan emosional, dan romansa.'),
(6, 'ANM-ACT', 'Anime Action Supernatural', 'Anime Populer', '13+', 'Film anime aksi pertarungan supranatural dengan animasi modern memukau.');

INSERT IGNORE INTO studio_produksi (id_studio, kode_studio, nama_studio, negara_asal, tahun_berdiri, spesialisasi) VALUES
(1, 'STD-PARM', 'Paramount Pictures', 'Amerika Serikat', 1912, 'Live Action Global'),
(2, 'STD-UNIV', 'Universal Pictures / Syncopy', 'Amerika Serikat', 1912, 'Live Action Global'),
(3, 'STD-MRVL', 'Marvel Studios', 'Amerika Serikat', 1993, 'Live Action Global'),
(4, 'STD-WB', 'Warner Bros. Pictures', 'Amerika Serikat', 1923, 'Live Action Global'),
(5, 'STD-CJEN', 'CJ Entertainment (Barunson)', 'Korea Selatan', 1995, 'Live Action Global'),
(6, 'STD-CWVF', 'CoMix Wave Films', 'Jepang', 2007, 'Animasi & Anime Jepang'),
(7, 'STD-GHBL', 'Studio Ghibli', 'Jepang', 1985, 'Animasi & Anime Jepang'),
(8, 'STD-ANMX', 'ufotable & MAPPA Studio', 'Jepang', 2000, 'Animasi & Anime Jepang'),
(9, 'STD-20TH', '20th Century Studios', 'Amerika Serikat', 1935, 'Live Action Global'),
(10, 'STD-TOEI', 'Toei Animation', 'Jepang', 1948, 'Animasi & Anime Jepang'),
(11, 'STD-KYOA', 'Kyoto Animation', 'Jepang', 1981, 'Animasi & Anime Jepang'),
(12, 'STD-LION', 'Lionsgate Films', 'Amerika Serikat', 1997, 'Live Action Global'),
(13, 'STD-TMSE', 'TMS Entertainment', 'Jepang', 1946, 'Animasi & Anime Jepang'),
(14, 'STD-SONY', 'Sony Pictures / Columbia', 'Amerika Serikat', 1924, 'Live Action Global'),
(15, 'STD-MADH', 'Madhouse Studio', 'Jepang', 1972, 'Animasi & Anime Jepang'),
(16, 'STD-PRIG', 'Production I.G', 'Jepang', 1987, 'Animasi & Anime Jepang'),
(17, 'STD-A1PC', 'A-1 Pictures & CloverWorks', 'Jepang', 2005, 'Animasi & Anime Jepang');

INSERT IGNORE INTO katalog_film
(id_film, kode_film, judul, tipe_tayangan, id_genre, id_studio, sutradara, tahun_rilis, durasi_menit, rating_kritikus, rating_penonton, jumlah_vote, pendapatan_juta_usd, sinopsis, poster_path)
VALUES
(1, 'CAT-001', 'Interstellar', 'Film Populer', 1, 1, 'Christopher Nolan', 2014, 169, 8.7, 9.3, 2150000, 733.20,
 'Tim penjelajah antariksa melewati lubang cacing dekat Saturnus demi mencari planet baru yang layak huni bagi kelangsungan umat manusia.', 'posters/interstellar.jpg'),
(2, 'CAT-002', 'Oppenheimer', 'Film Populer', 3, 2, 'Christopher Nolan', 2023, 180, 9.1, 8.9, 1120000, 976.10,
 'Kisah biografi fisikawan teoretis J. Robert Oppenheimer dan perannya memimpin Proyek Manhattan dalam pengembangan senjata atom pertama.', 'posters/oppenheimer.jpg'),
(3, 'CAT-003', 'Avengers: Endgame', 'Film Populer', 2, 3, 'Anthony & Joe Russo', 2019, 181, 8.5, 9.0, 1340000, 2799.40,
 'Para Avengers yang tersisa bersatu kembali menjelajahi ruang kuantum untuk memulihkan keseimbangan alam semesta setelah tindakan Thanos.', 'posters/avengers_endgame.jpg'),
(4, 'CAT-004', 'The Dark Knight', 'Film Populer', 2, 4, 'Christopher Nolan', 2008, 152, 9.2, 9.4, 2950000, 1008.50,
 'Batman bersama Komisaris Gordon dan Harvey Dent menghadapi kekacauan psikologis yang diciptakan oleh dalang kriminal jenius, Joker, di Gotham.', 'posters/the_dark_knight.jpg'),
(5, 'CAT-005', 'Dune: Part Two', 'Film Populer', 1, 4, 'Denis Villeneuve', 2024, 166, 8.9, 9.1, 690000, 714.40,
 'Paul Atreides bersatu dengan Chani dan kaum Fremen di padang pasir Arrakis untuk menuntut keadilan sekaligus mencegah masa depan kelam galaksi.', 'posters/dune_part_two.jpg'),
(6, 'CAT-006', 'Inception', 'Film Populer', 1, 4, 'Christopher Nolan', 2010, 148, 8.8, 9.1, 2620000, 839.00,
 'Seorang spesialis ekstraksi rahasia alam bawah sadar mendapat misi mustahil untuk menanamkan sebuah ide murni ke dalam lapisan mimpi terdalam.', 'posters/inception.jpg'),
(7, 'CAT-007', 'Parasite', 'Film Populer', 4, 5, 'Bong Joon-ho', 2019, 132, 9.3, 8.9, 1020000, 262.60,
 'Keluarga Ki-taek yang hidup serba kekurangan perlahan menyusup bekerja di rumah mewah keluarga Park hingga memicu rangkaian peristiwa tak terduga.', 'posters/parasite.jpg'),
(8, 'CAT-008', 'Spider-Man: No Way Home', 'Film Populer', 2, 3, 'Jon Watts', 2021, 148, 8.3, 9.1, 930000, 1921.80,
 'Setelah identitas Peter Parker terungkap, mantra Doctor Strange membuka celah multiverse yang mendatangkan musuh-musuh ikonik dari semesta lain.', 'posters/spiderman_no_way_home.jpg'),
(9, 'CAT-009', 'Your Name (Kimi no Na wa.)', 'Anime Populer', 5, 6, 'Makoto Shinkai', 2016, 106, 8.9, 9.2, 680000, 382.20,
 'Dua remaja SMA—Mitsuha di pedesaan pegunungan dan Taki di pusat kota Tokyo—secara misterius saling bertukar tubuh melintasi ruang dan waktu.', 'posters/your_name.jpg'),
(10, 'CAT-010', 'Spirited Away', 'Anime Populer', 5, 7, 'Hayao Miyazaki', 2001, 125, 9.4, 9.2, 890000, 395.80,
 'Chihiro yang berusia sepuluh tahun terjebak di dunia roh magis dan harus bekerja di pemandian milik penyihir Yubaba demi menyelamatkan orang tuanya.', 'posters/spirited_away.jpg'),
(11, 'CAT-011', 'Demon Slayer: Mugen Train', 'Anime Populer', 6, 8, 'Haruo Sotozaki', 2020, 117, 8.4, 8.9, 410000, 507.10,
 'Tanjiro Kamado dan rekan-rekan Pembasmi Iblis bergabung dengan Hashira Api Kyojuro Rengoku menyelidiki hilangnya penumpang di Kereta Mugen.', 'posters/demon_slayer_mugen_train.jpg'),
(12, 'CAT-012', 'Jujutsu Kaisen 0', 'Anime Populer', 6, 8, 'Sunghoo Park', 2021, 105, 8.2, 8.7, 295000, 196.30,
 'Yuta Okkotsu bergabung ke SMA Jujutsu Tokyo di bawah bimbingan Satoru Gojo untuk mengendalikan kutukan luar biasa kuat dari sahabat masa kecilnya.', 'posters/jujutsu_kaisen_0.jpg'),
(13, 'CAT-013', 'Avatar: The Way of Water', 'Film Populer', 1, 9, 'James Cameron', 2022, 192, 7.8, 8.5, 510000, 2320.20,
 'Jake Sully dan Neytiri membangun keluarga di Pandora, namun ancaman lama memaksa mereka berlindung bersama klan lautan Metkayina.', 'posters/avatar_way_of_water.jpg'),
(14, 'CAT-014', 'Titanic', 'Film Populer', 3, 1, 'James Cameron', 1997, 194, 8.8, 9.0, 1290000, 2264.70,
 'Kisah cinta abadi Jack dan Rose dari dua kelas sosial berbeda di atas pelayaran perdana kapal legendaris RMS Titanic pada tahun 1912.', 'posters/titanic.jpg'),
(15, 'CAT-015', 'Joker', 'Film Populer', 4, 4, 'Todd Phillips', 2019, 122, 8.4, 8.8, 1520000, 1078.90,
 'Arthur Fleck, seorang komedian yang terpinggirkan di Kota Gotham, perlahan terjatuh dalam kegelapan hingga menjelma menjadi simbol kekacauan, Joker.', 'posters/joker.jpg'),
(16, 'CAT-016', 'Top Gun: Maverick', 'Film Populer', 2, 1, 'Joseph Kosinski', 2022, 130, 8.9, 9.1, 740000, 1495.70,
 'Setelah lebih dari 30 tahun bertugas, Pete Maverick Mitchell kembali melatih lulusan terbaik Top Gun untuk misi udara berisiko tinggi.', 'posters/top_gun_maverick.jpg'),
(17, 'CAT-017', 'The Godfather', 'Film Populer', 4, 1, 'Francis Ford Coppola', 1972, 175, 9.6, 9.4, 2050000, 250.30,
 'Patriark keluarga mafia Corleone mewariskan kendali imperium keluarganya kepada putra bungsunya, Michael, di tengah intrik kekuasaan New York.', 'posters/the_godfather.jpg'),
(18, 'CAT-018', 'Suzume (Suzume no Tojimari)', 'Anime Populer', 5, 6, 'Makoto Shinkai', 2022, 122, 8.5, 8.6, 320000, 323.60,
 'Suzume memulai perjalanan melintasi seluruh Jepang bersama Souta untuk mengunci pintu-pintu misterius yang melepaskan bencana besar.', 'posters/suzume.jpg'),
(19, 'CAT-019', 'Weathering with You (Tenki no Ko)', 'Anime Populer', 5, 6, 'Makoto Shinkai', 2019, 112, 8.3, 8.6, 360000, 193.40,
 'Hodaka yang melarikan diri ke Tokyo yang terus diguyur hujan bertemu Hina, gadis yang memiliki kemampuan ajaib menghentikan hujan dengan doa.', 'posters/weathering_with_you.jpg'),
(20, 'CAT-020', 'One Piece Film: Red', 'Anime Populer', 6, 10, 'Goro Taniguchi', 2022, 115, 7.9, 8.4, 240000, 246.60,
 'Diva paling dicintai di dunia, Uta—yang ternyata putri Shanks—menggelar konser langsung perdana yang dihadiri kru Bajak Laut Topi Jerami.', 'posters/one_piece_red.jpg'),
(21, 'CAT-021', 'A Silent Voice (Koe no Katachi)', 'Anime Populer', 5, 11, 'Naoko Yamada', 2016, 130, 8.9, 9.2, 470000, 31.60,
 'Shoya Ishida berusaha menebus kesalahannya di masa kecil dengan kembali menemui Shoko Nishimiya, teman sekelasnya yang tunarungu.', 'posters/a_silent_voice.jpg'),
(22, 'CAT-022', 'Howl''s Moving Castle', 'Anime Populer', 5, 7, 'Hayao Miyazaki', 2004, 119, 8.9, 9.1, 460000, 237.50,
 'Sophie yang dikutuk menjadi wanita tua oleh penyihir menemukan harapan baru saat tinggal di kastel berjalan milik penyihir misterius, Howl.', 'posters/howls_moving_castle.jpg'),
(23, 'CAT-023', 'The Matrix', 'Film Populer', 1, 4, 'Lana & Lilly Wachowski', 1999, 136, 8.8, 9.0, 2080000, 467.20,
 'Seorang programmer bernama Neo menemukan bahwa realitas yang dikenal manusia hanyalah simulasi komputer buatan mesin, lalu bergabung dalam pemberontakan.', 'posters/the_matrix.jpg'),
(24, 'CAT-024', 'John Wick: Chapter 4', 'Film Populer', 2, 12, 'Chad Stahelski', 2023, 169, 8.6, 8.8, 360000, 440.10,
 'John Wick menempuh pertarungan global dari Osaka hingga Paris untuk meraih kebebasan permanen dari cengkeraman sindikat High Table.', 'posters/john_wick_4.jpg'),
(25, 'CAT-025', 'Blade Runner 2049', 'Film Populer', 1, 4, 'Denis Villeneuve', 2017, 164, 8.9, 8.7, 680000, 267.50,
 'Petugas K mengungkap rahasia lama tentang replikan yang berpotensi mengguncang tatanan dunia, membawanya mencari mantan Blade Runner Rick Deckard.', 'posters/blade_runner_2049.jpg'),
(26, 'CAT-026', 'Gladiator', 'Film Populer', 3, 2, 'Ridley Scott', 2000, 155, 8.7, 9.1, 1640000, 465.40,
 'Jenderal Romawi Maximus yang dikhianati kaisar baru bangkit dari perbudakan sebagai gladiator di Colosseum demi menuntut keadilan bagi keluarganya.', 'posters/gladiator.jpg'),
(27, 'CAT-027', 'The Shawshank Redemption', 'Film Populer', 3, 4, 'Frank Darabont', 1994, 142, 9.3, 9.5, 2920000, 58.80,
 'Bankir Andy Dufresne yang dipenjara atas tuduhan palsu membangun persahabatan erat dengan Red sembari merancang harapan kebebasan di Penjara Shawshank.', 'posters/shawshank_redemption.jpg'),
(28, 'CAT-028', 'Princess Mononoke (Mononoke-hime)', 'Anime Populer', 5, 7, 'Hayao Miyazaki', 1997, 134, 9.3, 9.1, 440000, 170.00,
 'Pangeran Ashitaka yang terkena kutukan terlibat dalam konflik besar antara para dewa penjaga hutan purba dan pemukiman penempa besi manusia.', 'posters/princess_mononoke.jpg'),
(29, 'CAT-029', 'Grave of the Fireflies', 'Anime Populer', 5, 7, 'Isao Takahata', 1988, 89, 9.5, 9.2, 330000, 51.60,
 'Kisah menyentuh perjuangan bertahan hidup kakak beradik Seita dan Setsuko di Jepang pada bulan-bulan terakhir Perang Dunia II.', 'posters/grave_of_the_fireflies.jpg'),
(30, 'CAT-030', 'The Boy and the Heron', 'Anime Populer', 5, 7, 'Hayao Miyazaki', 2023, 124, 8.8, 8.4, 145000, 294.20,
 'Mahito yang berduka mengikuti burung bangau abu-abu misterius menuju menara terbengkalai yang membuka gerbang ke dunia fantasi penuh keajaiban.', 'posters/boy_and_the_heron.jpg'),
(31, 'CAT-031', 'Akira', 'Anime Populer', 6, 13, 'Katsuhiro Otomo', 1988, 124, 9.0, 8.8, 215000, 49.00,
 'Di kota futuristik Neo-Tokyo tahun 2019, pemimpin geng motor Kaneda berjuang menyelamatkan sahabatnya Tetsuo yang membangkitkan kekuatan psikis tak terkendali.', 'posters/akira.jpg'),
(32, 'CAT-032', 'Dragon Ball Super: Broly', 'Anime Populer', 6, 10, 'Tatsuya Nagamine', 2018, 100, 8.3, 8.7, 160000, 124.50,
 'Goku dan Vegeta berhadapan dengan Broly, petarung Saiyan legendaris dengan kekuatan luar biasa yang dibawa Frieza ke Bumi.', 'posters/dragon_ball_super_broly.jpg'),
(33, 'CAT-033', 'Forrest Gump', 'Film Populer', 3, 1, 'Robert Zemeckis', 1994, 142, 8.6, 9.1, 2310000, 678.20,
 'Forrest Gump, pria berhati tulus asal Alabama, tanpa disadari menjadi saksi sekaligus bagian dari berbagai peristiwa bersejarah Amerika Serikat.', 'posters/forrest_gump.jpg'),
(34, 'CAT-034', 'Fight Club', 'Film Populer', 4, 9, 'David Fincher', 1999, 139, 8.7, 9.0, 2390000, 101.20,
 'Seorang pekerja kantoran penderita insomnia membentuk klub pertarungan bawah tanah bersama penjual sabun karismatik Tyler Durden yang kian lepas kendali.', 'posters/fight_club.jpg'),
(35, 'CAT-035', 'Pulp Fiction', 'Film Populer', 4, 1, 'Quentin Tarantino', 1994, 154, 9.3, 9.0, 2270000, 213.90,
 'Empat kisah kejahatan di Los Angeles yang saling berkelindan melalui pembunuh bayaran, petinju, dan bos mafia dalam narasi penuh ironi.', 'posters/pulp_fiction.jpg'),
(36, 'CAT-036', 'The Lord of the Rings: The Return of the King', 'Film Populer', 1, 4, 'Peter Jackson', 2003, 201, 9.4, 9.3, 2020000, 1156.20,
 'Aragorn memimpin pasukan terakhir dunia manusia di gerbang Mordor demi memberi waktu bagi Frodo dan Sam menghancurkan Cincin Utama di Gunung Doom.', 'posters/lotr_return_king.jpg'),
(37, 'CAT-037', 'Whiplash', 'Film Populer', 3, 14, 'Damien Chazelle', 2014, 106, 9.1, 8.9, 1030000, 49.40,
 'Drummer jazz muda berbakat Andrew Neiman didorong hingga batas mental dan fisiknya oleh instruktur konservatorium perfeksionis Terence Fletcher.', 'posters/whiplash.jpg'),
(38, 'CAT-038', 'Mad Max: Fury Road', 'Film Populer', 2, 4, 'George Miller', 2015, 120, 9.2, 8.6, 1130000, 380.40,
 'Di gurun pasca-apokaliptik, Max Rockatansky bergabung dengan Imperator Furiosa dalam pelarian berkecepatan tinggi melawan tirani Immortan Joe.', 'posters/mad_max_fury_road.jpg'),
(39, 'CAT-039', 'Shutter Island', 'Film Populer', 4, 1, 'Martin Scorsese', 2010, 138, 8.2, 8.8, 1500000, 294.80,
 'Dua marsekal federal menyelidiki hilangnya seorang pasien di rumah sakit jiwa terpencil di Pulau Shutter sambil menghadapi misteri kelam masa lalu.', 'posters/shutter_island.jpg'),
(40, 'CAT-040', 'Jurassic Park', 'Film Populer', 1, 2, 'Steven Spielberg', 1993, 127, 8.9, 8.8, 1090000, 1109.80,
 'Kunjungan uji coba taman hiburan dinosaurus hasil kloning di Isla Nublar berubah menjadi perjuangan bertahan hidup saat sistem keamanan padam.', 'posters/jurassic_park.jpg'),
(41, 'CAT-041', 'The Prestige', 'Film Populer', 4, 4, 'Christopher Nolan', 2006, 130, 8.6, 8.9, 1480000, 109.70,
 'Dua pesulap panggung di London era Victoria terjerumus dalam persaingan obsesif dan berbahaya demi menciptakan ilusi teleportasi paling sempurna.', 'posters/the_prestige.jpg'),
(42, 'CAT-042', 'Django Unchained', 'Film Populer', 2, 14, 'Quentin Tarantino', 2012, 165, 8.8, 8.9, 1730000, 426.10,
 'Bersama pemburu hadiah asal Jerman Dr. King Schultz, mantan budak Django menempuh perjalanan berbahaya melintasi Amerika demi membebaskan istrinya.', 'posters/django_unchained.jpg'),
(43, 'CAT-043', 'My Neighbor Totoro', 'Anime Populer', 5, 7, 'Hayao Miyazaki', 1988, 86, 9.2, 8.9, 410000, 45.10,
 'Dua saudari Satsuki dan Mei yang pindah ke pedesaan Jepang menemukan persahabatan ajaib dengan roh penjaga hutan raksasa bernama Totoro.', 'posters/my_neighbor_totoro.jpg'),
(44, 'CAT-044', 'Kiki''s Delivery Service', 'Anime Populer', 5, 7, 'Hayao Miyazaki', 1989, 103, 8.9, 8.7, 290000, 41.80,
 'Penyihir muda Kiki memulai tahun kemandiriannya di kota tepi laut dengan membuka jasa kurir sapu terbang ditemani kucing hitamnya, Jiji.', 'posters/kikis_delivery_service.jpg'),
(45, 'CAT-045', 'Wolf Children (Ookami Kodomo)', 'Anime Populer', 5, 15, 'Mamoru Hosoda', 2012, 117, 9.1, 9.0, 395000, 55.00,
 'Setelah kepergian suaminya, Hana membesarkan dua anaknya yang memiliki darah manusia serigala, Yuki dan Ame, di sebuah desa pegunungan yang tenang.', 'posters/wolf_children.jpg'),
(46, 'CAT-046', 'Perfect Blue', 'Anime Populer', 6, 15, 'Satoshi Kon', 1997, 81, 9.1, 8.9, 310000, 21.40,
 'Mantan idol pop Mima Kirigoe beralih menjadi aktris drama, namun serangkaian teror penguntit perlahan mengaburkan batas antara realitas dan ilusinya.', 'posters/perfect_blue.jpg'),
(47, 'CAT-047', 'Ghost in the Shell (1995)', 'Anime Populer', 6, 16, 'Mamoru Oshii', 1995, 83, 9.1, 8.7, 280000, 43.00,
 'Mayor Motoko Kusanagi dari Seksi 9 memburu peretas misterius Puppet Master di kota cyberpunk sembari mempertanyakan makna jiwa di era sibernetika.', 'posters/ghost_in_the_shell.jpg'),
(48, 'CAT-048', 'Violet Evergarden: The Movie', 'Anime Populer', 5, 11, 'Taichi Ishidate', 2020, 140, 9.0, 9.1, 265000, 22.80,
 'Violet yang kini dikenal sebagai penulis surat ternama menemukan jejak surat yang menghidupkan kembali harapannya untuk bertemu Mayor Gilbert.', 'posters/violet_evergarden_movie.jpg'),
(49, 'CAT-049', 'I Want to Eat Your Pancreas', 'Anime Populer', 5, 17, 'Shinichiro Ushijima', 2018, 108, 8.6, 8.9, 420000, 36.50,
 'Seorang pelajar pendiam tanpa sengaja membaca buku harian teman sekelasnya Sakura Yamauchi dan menemaninya menjalani hari-hari berharga terakhir.', 'posters/want_to_eat_your_pancreas.jpg'),
(50, 'CAT-050', 'The First Slam Dunk', 'Anime Populer', 6, 10, 'Takehiko Inoue', 2022, 124, 9.2, 9.0, 185000, 279.00,
 'Point guard Shohoku Ryota Miyagi bersama Hanamichi Sakuragi dan rekan setimnya menantang juara bertahan SMA Sannoh dalam laga nasional penuh ketegangan.', 'posters/first_slam_dunk.jpg'),
(51, 'CAT-051', 'Sword Art Online: Ordinal Scale', 'Anime Populer', 6, 17, 'Tomohiko Ito', 2017, 119, 7.9, 8.3, 340000, 43.10,
 'Kirito dan Asuna menyelidiki konspirasi di balik perangkat Augmented Reality terbaru Augma yang diam-diam mencuri ingatan para penyintas Aincrad.', 'posters/sao_ordinal_scale.jpg'),
(52, 'CAT-052', 'The Girl Who Leapt Through Time', 'Anime Populer', 5, 15, 'Mamoru Hosoda', 2006, 98, 8.8, 8.7, 380000, 31.20,
 'Makoto Konno memperoleh kemampuan melompati waktu secara tak terduga dan menyadari bahwa setiap perubahan masa lalu membawa konsekuensi bagi orang terdekatnya.', 'posters/girl_who_leapt_through_time.jpg');
