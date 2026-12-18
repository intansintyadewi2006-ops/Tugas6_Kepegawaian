package model;

import java.util.Objects;

public class JenjangPendidikan {
    private int id;
    private String namaJenjang;
    private int urutan;

    public JenjangPendidikan() {
    }

    public JenjangPendidikan(int id, String namaJenjang, int urutan) {
        this.id = id;
        this.namaJenjang = namaJenjang;
        this.urutan = urutan;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNamaJenjang() {
        return namaJenjang;
    }

    public void setNamaJenjang(String namaJenjang) {
        this.namaJenjang = namaJenjang;
    }

    public int getUrutan() {
        return urutan;
    }

    public void setUrutan(int urutan) {
        this.urutan = urutan;
    }

    @Override
    public String toString() {
        return namaJenjang != null ? namaJenjang : "";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        JenjangPendidikan other = (JenjangPendidikan) obj;
        return this.id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}