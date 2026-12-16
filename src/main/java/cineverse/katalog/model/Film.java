package cineverse.katalog.model;

public class Film extends EntitasDasar {

    private String judul;
    private String tipeTayangan;
    private int idGenre;
    private int idStudio;
    private String sutradara;
    private int tahunRilis;
    private int durasiMenit;
    private double ratingKritikus;
    private double ratingPenonton;
    private int jumlahVote;
    private double pendapatanJutaUsd;
    private String sinopsis;
    private String posterPath;
    private byte[] posterData;

    private String kodeGenre;
    private String namaGenre;
    private String batasUsia;
    private String kodeStudio;
    private String namaStudio;
    private String negaraStudio;

    private double skorGabungan;
    private double indeksPopularitas;
    private String predikatRekomendasi;
    private String tierBoxOffice;
    private String formatDurasi;
    private int usiaTayanganTahun;

    public Film() {
    }

    public int getIdFilm() {
        return id;
    }

    public void setIdFilm(int idFilm) {
        this.id = idFilm;
    }

    public String getKodeFilm() {
        return kode;
    }

    public void setKodeFilm(String kodeFilm) {
        this.kode = kodeFilm;
    }

    public String getJudul() {
        return judul;
    }

    public void setJudul(String judul) {
        this.judul = judul;
    }

    public String getTipeTayangan() {
        return tipeTayangan;
    }

    public void setTipeTayangan(String tipeTayangan) {
        this.tipeTayangan = tipeTayangan;
    }

    public int getIdGenre() {
        return idGenre;
    }

    public void setIdGenre(int idGenre) {
        this.idGenre = idGenre;
    }

    public int getIdStudio() {
        return idStudio;
    }

    public void setIdStudio(int idStudio) {
        this.idStudio = idStudio;
    }

    public String getSutradara() {
        return sutradara;
    }

    public void setSutradara(String sutradara) {
        this.sutradara = sutradara;
    }

    public int getTahunRilis() {
        return tahunRilis;
    }

    public void setTahunRilis(int tahunRilis) {
        this.tahunRilis = tahunRilis;
    }

    public int getDurasiMenit() {
        return durasiMenit;
    }

    public void setDurasiMenit(int durasiMenit) {
        this.durasiMenit = durasiMenit;
    }

    public double getRatingKritikus() {
        return ratingKritikus;
    }

    public void setRatingKritikus(double ratingKritikus) {
        this.ratingKritikus = ratingKritikus;
    }

    public double getRatingPenonton() {
        return ratingPenonton;
    }

    public void setRatingPenonton(double ratingPenonton) {
        this.ratingPenonton = ratingPenonton;
    }

    public int getJumlahVote() {
        return jumlahVote;
    }

    public void setJumlahVote(int jumlahVote) {
        this.jumlahVote = jumlahVote;
    }

    public double getPendapatanJutaUsd() {
        return pendapatanJutaUsd;
    }

    public void setPendapatanJutaUsd(double pendapatanJutaUsd) {
        this.pendapatanJutaUsd = pendapatanJutaUsd;
    }

    public String getSinopsis() {
        return sinopsis;
    }

    public void setSinopsis(String sinopsis) {
        this.sinopsis = sinopsis;
    }

    public String getPosterPath() {
        return posterPath;
    }

    public void setPosterPath(String posterPath) {
        this.posterPath = posterPath;
    }

    public byte[] getPosterData() {
        return posterData;
    }

    public void setPosterData(byte[] posterData) {
        this.posterData = posterData;
    }

    public String getKodeGenre() {
        return kodeGenre;
    }

    public void setKodeGenre(String kodeGenre) {
        this.kodeGenre = kodeGenre;
    }

    public String getNamaGenre() {
        return namaGenre;
    }

    public void setNamaGenre(String namaGenre) {
        this.namaGenre = namaGenre;
    }

    public String getBatasUsia() {
        return batasUsia;
    }

    public void setBatasUsia(String batasUsia) {
        this.batasUsia = batasUsia;
    }

    public String getKodeStudio() {
        return kodeStudio;
    }

    public void setKodeStudio(String kodeStudio) {
        this.kodeStudio = kodeStudio;
    }

    public String getNamaStudio() {
        return namaStudio;
    }

    public void setNamaStudio(String namaStudio) {
        this.namaStudio = namaStudio;
    }

    public String getNegaraStudio() {
        return negaraStudio;
    }

    public void setNegaraStudio(String negaraStudio) {
        this.negaraStudio = negaraStudio;
    }

    public double getSkorGabungan() {
        return skorGabungan;
    }

    public void setSkorGabungan(double skorGabungan) {
        this.skorGabungan = skorGabungan;
    }

    public double getIndeksPopularitas() {
        return indeksPopularitas;
    }

    public void setIndeksPopularitas(double indeksPopularitas) {
        this.indeksPopularitas = indeksPopularitas;
    }

    public String getPredikatRekomendasi() {
        return predikatRekomendasi;
    }

    public void setPredikatRekomendasi(String predikatRekomendasi) {
        this.predikatRekomendasi = predikatRekomendasi;
    }

    public String getTierBoxOffice() {
        return tierBoxOffice;
    }

    public void setTierBoxOffice(String tierBoxOffice) {
        this.tierBoxOffice = tierBoxOffice;
    }

    public String getFormatDurasi() {
        return formatDurasi;
    }

    public void setFormatDurasi(String formatDurasi) {
        this.formatDurasi = formatDurasi;
    }

    public int getUsiaTayanganTahun() {
        return usiaTayanganTahun;
    }

    public void setUsiaTayanganTahun(int usiaTayanganTahun) {
        this.usiaTayanganTahun = usiaTayanganTahun;
    }

    public boolean isAnime() {
        return tipeTayangan != null && tipeTayangan.toLowerCase().contains("anime");
    }

    @Override
    public String getRingkasanEntitas() {
        return String.format("[%s] %s (%d) • %s • Skor %.2f", kode, judul, tahunRilis, tipeTayangan, skorGabungan);
    }

    @Override
    public String toString() {
        return judul + " (" + tahunRilis + ")";
    }
}
