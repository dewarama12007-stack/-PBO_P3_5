package cineverse.katalog.model;

public class StudioProduksi extends EntitasDasar {

    private String namaStudio;
    private String negaraAsal;
    private int tahunBerdiri;
    private String spesialisasi;

    private int totalProduksi;
    private double rataSkorStudio;
    private double totalPendapatanJutaUsd;
    private double rataPendapatanPerFilm;

    public StudioProduksi() {
    }

    public StudioProduksi(int idStudio, String kodeStudio, String namaStudio, String negaraAsal, int tahunBerdiri, String spesialisasi) {
        super(idStudio, kodeStudio);
        this.namaStudio = namaStudio;
        this.negaraAsal = negaraAsal;
        this.tahunBerdiri = tahunBerdiri;
        this.spesialisasi = spesialisasi;
    }

    public int getIdStudio() {
        return id;
    }

    public void setIdStudio(int idStudio) {
        this.id = idStudio;
    }

    public String getKodeStudio() {
        return kode;
    }

    public void setKodeStudio(String kodeStudio) {
        this.kode = kodeStudio;
    }

    public String getNamaStudio() {
        return namaStudio;
    }

    public void setNamaStudio(String namaStudio) {
        this.namaStudio = namaStudio;
    }

    public String getNegaraAsal() {
        return negaraAsal;
    }

    public void setNegaraAsal(String negaraAsal) {
        this.negaraAsal = negaraAsal;
    }

    public int getTahunBerdiri() {
        return tahunBerdiri;
    }

    public void setTahunBerdiri(int tahunBerdiri) {
        this.tahunBerdiri = tahunBerdiri;
    }

    public String getSpesialisasi() {
        return spesialisasi;
    }

    public void setSpesialisasi(String spesialisasi) {
        this.spesialisasi = spesialisasi;
    }

    public int getTotalProduksi() {
        return totalProduksi;
    }

    public void setTotalProduksi(int totalProduksi) {
        this.totalProduksi = totalProduksi;
    }

    public double getRataSkorStudio() {
        return rataSkorStudio;
    }

    public void setRataSkorStudio(double rataSkorStudio) {
        this.rataSkorStudio = rataSkorStudio;
    }

    public double getTotalPendapatanJutaUsd() {
        return totalPendapatanJutaUsd;
    }

    public void setTotalPendapatanJutaUsd(double totalPendapatanJutaUsd) {
        this.totalPendapatanJutaUsd = totalPendapatanJutaUsd;
    }

    public double getRataPendapatanPerFilm() {
        return rataPendapatanPerFilm;
    }

    public void setRataPendapatanPerFilm(double rataPendapatanPerFilm) {
        this.rataPendapatanPerFilm = rataPendapatanPerFilm;
    }

    @Override
    public String getRingkasanEntitas() {
        return String.format("[%s] %s - %s (Est. %d)", kode, namaStudio, negaraAsal, tahunBerdiri);
    }

    @Override
    public String toString() {
        return namaStudio + " (" + negaraAsal + ")";
    }
}
