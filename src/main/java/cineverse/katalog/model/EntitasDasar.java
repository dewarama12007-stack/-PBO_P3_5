package cineverse.katalog.model;

import java.util.Objects;

public abstract class EntitasDasar {

    protected int id;
    protected String kode;

    protected EntitasDasar() {
    }

    protected EntitasDasar(int id, String kode) {
        this.id = id;
        this.kode = kode;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = kode;
    }

    public abstract String getRingkasanEntitas();

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj == null || getClass() != obj.getClass()) {
            return false;
        }
        EntitasDasar other = (EntitasDasar) obj;
        if (this.id > 0 && other.id > 0) {
            return this.id == other.id;
        }
        return Objects.equals(this.kode, other.kode);
    }

    @Override
    public int hashCode() {
        return id > 0 ? Objects.hash(getClass(), id) : Objects.hash(getClass(), kode);
    }
}
