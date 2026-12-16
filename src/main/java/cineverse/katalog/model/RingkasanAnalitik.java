package cineverse.katalog.model;

public class RingkasanAnalitik {

    private int totalKatalog;
    private int totalFilmPopuler;
    private int totalAnimePopuler;
    private double rataSkorFilm;
    private double rataSkorAnime;
    private double totalBoxOfficeGlobalJutaUsd;
    private long totalAkumulasiVote;
    private String judulIndeksTertinggi = "-";
    private double nilaiIndeksTertinggi;
    private String judulBoxOfficeTertinggi = "-";
    private double nilaiBoxOfficeTertinggi;

    public int getTotalKatalog() {
        return totalKatalog;
    }

    public void setTotalKatalog(int totalKatalog) {
        this.totalKatalog = totalKatalog;
    }

    public int getTotalFilmPopuler() {
        return totalFilmPopuler;
    }

    public void setTotalFilmPopuler(int totalFilmPopuler) {
        this.totalFilmPopuler = totalFilmPopuler;
    }

    public int getTotalAnimePopuler() {
        return totalAnimePopuler;
    }

    public void setTotalAnimePopuler(int totalAnimePopuler) {
        this.totalAnimePopuler = totalAnimePopuler;
    }

    public double getRataSkorFilm() {
        return rataSkorFilm;
    }

    public void setRataSkorFilm(double rataSkorFilm) {
        this.rataSkorFilm = rataSkorFilm;
    }

    public double getRataSkorAnime() {
        return rataSkorAnime;
    }

    public void setRataSkorAnime(double rataSkorAnime) {
        this.rataSkorAnime = rataSkorAnime;
    }

    public double getTotalBoxOfficeGlobalJutaUsd() {
        return totalBoxOfficeGlobalJutaUsd;
    }

    public void setTotalBoxOfficeGlobalJutaUsd(double totalBoxOfficeGlobalJutaUsd) {
        this.totalBoxOfficeGlobalJutaUsd = totalBoxOfficeGlobalJutaUsd;
    }

    public long getTotalAkumulasiVote() {
        return totalAkumulasiVote;
    }

    public void setTotalAkumulasiVote(long totalAkumulasiVote) {
        this.totalAkumulasiVote = totalAkumulasiVote;
    }

    public String getJudulIndeksTertinggi() {
        return judulIndeksTertinggi;
    }

    public void setJudulIndeksTertinggi(String judulIndeksTertinggi) {
        this.judulIndeksTertinggi = judulIndeksTertinggi;
    }

    public double getNilaiIndeksTertinggi() {
        return nilaiIndeksTertinggi;
    }

    public void setNilaiIndeksTertinggi(double nilaiIndeksTertinggi) {
        this.nilaiIndeksTertinggi = nilaiIndeksTertinggi;
    }

    public String getJudulBoxOfficeTertinggi() {
        return judulBoxOfficeTertinggi;
    }

    public void setJudulBoxOfficeTertinggi(String judulBoxOfficeTertinggi) {
        this.judulBoxOfficeTertinggi = judulBoxOfficeTertinggi;
    }

    public double getNilaiBoxOfficeTertinggi() {
        return nilaiBoxOfficeTertinggi;
    }

    public void setNilaiBoxOfficeTertinggi(double nilaiBoxOfficeTertinggi) {
        this.nilaiBoxOfficeTertinggi = nilaiBoxOfficeTertinggi;
    }
}
