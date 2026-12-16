package cineverse.katalog.model;

public class KategoriGenre extends EntitasDasar {

    private String namaGenre;
    private String kategoriUtama;
    private String batasUsia;
    private String deskripsi;

    private int totalJudulTerhubung;
    private double rataSkorGabungan;
    private double skorTertinggi;
    private double totalBoxOfficeJutaUsd;
    private long totalVotePenonton;

    public KategoriGenre() {
    }

    public KategoriGenre(int idGenre, String kodeGenre, String namaGenre, String kategoriUtama, String batasUsia, String deskripsi) {
        super(idGenre, kodeGenre);
        this.namaGenre = namaGenre;
        this.kategoriUtama = kategoriUtama;
        this.batasUsia = batasUsia;
        this.deskripsi = deskripsi;
    }

    public int getIdGenre() {
        return id;
    }

    public void setIdGenre(int idGenre) {
        this.id = idGenre;
    }

    public String getKodeGenre() {
        return kode;
    }

    public void setKodeGenre(String kodeGenre) {
        this.kode = kodeGenre;
    }

    public String getNamaGenre() {
        return namaGenre;
    }

    public void setNamaGenre(String namaGenre) {
        this.namaGenre = namaGenre;
    }

    public String getKategoriUtama() {
        return kategoriUtama;
    }

    public void setKategoriUtama(String kategoriUtama) {
        this.kategoriUtama = kategoriUtama;
    }

    public String getBatasUsia() {
        return batasUsia;
    }

    public void setBatasUsia(String batasUsia) {
        this.batasUsia = batasUsia;
    }

    public String getDeskripsi() {
        return deskripsi;
    }

    public void setDeskripsi(String deskripsi) {
        this.deskripsi = deskripsi;
    }

    public int getTotalJudulTerhubung() {
        return totalJudulTerhubung;
    }

    public void setTotalJudulTerhubung(int totalJudulTerhubung) {
        this.totalJudulTerhubung = totalJudulTerhubung;
    }

    public double getRataSkorGabungan() {
        return rataSkorGabungan;
    }

    public void setRataSkorGabungan(double rataSkorGabungan) {
        this.rataSkorGabungan = rataSkorGabungan;
    }

    public double getSkorTertinggi() {
        return skorTertinggi;
    }

    public void setSkorTertinggi(double skorTertinggi) {
        this.skorTertinggi = skorTertinggi;
    }

    public double getTotalBoxOfficeJutaUsd() {
        return totalBoxOfficeJutaUsd;
    }

    public void setTotalBoxOfficeJutaUsd(double totalBoxOfficeJutaUsd) {
        this.totalBoxOfficeJutaUsd = totalBoxOfficeJutaUsd;
    }

    public long getTotalVotePenonton() {
        return totalVotePenonton;
    }

    public void setTotalVotePenonton(long totalVotePenonton) {
        this.totalVotePenonton = totalVotePenonton;
    }

    @Override
    public String getRingkasanEntitas() {
        return String.format("[%s] %s (%s • %s)", kode, namaGenre, kategoriUtama, batasUsia);
    }

    @Override
    public String toString() {
        return namaGenre + " (" + batasUsia + ")";
    }
}
