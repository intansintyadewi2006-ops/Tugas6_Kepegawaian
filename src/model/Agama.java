package model;

import java.util.Objects;

public class Agama {
    private int id;
    private String namaAgama;

    public Agama() {
    }

    public Agama(int id, String namaAgama) {
        this.id = id;
        this.namaAgama = namaAgama;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNamaAgama() {
        return namaAgama;
    }

    public void setNamaAgama(String namaAgama) {
        this.namaAgama = namaAgama;
    }

    @Override
    public String toString() {
        return namaAgama != null ? namaAgama : "";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Agama other = (Agama) obj;
        return this.id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}