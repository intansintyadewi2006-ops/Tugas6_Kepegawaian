package model;

import java.util.Objects;

public class Pegawai {
    private int id;
    private String nip;
    private String nama;
    private String jenisKelamin;
    private int idAgama;
    private String namaAgama;
    private String email;
    private String noHp;
    private double gajiPokok;
    private String statusPegawai;

    public Pegawai() {
    }

    public Pegawai(int id, String nip, String nama, String jenisKelamin,
                   int idAgama, String namaAgama, String email, String noHp,
                   double gajiPokok, String statusPegawai) {
        this.id = id;
        this.nip = nip;
        this.nama = nama;
        this.jenisKelamin = jenisKelamin;
        this.idAgama = idAgama;
        this.namaAgama = namaAgama;
        this.email = email;
        this.noHp = noHp;
        this.gajiPokok = gajiPokok;
        this.statusPegawai = statusPegawai;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNip() {
        return nip;
    }

    public void setNip(String nip) {
        this.nip = nip;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getJenisKelamin() {
        return jenisKelamin;
    }

    public void setJenisKelamin(String jenisKelamin) {
        this.jenisKelamin = jenisKelamin;
    }

    public int getIdAgama() {
        return idAgama;
    }

    public void setIdAgama(int idAgama) {
        this.idAgama = idAgama;
    }

    public String getNamaAgama() {
        return namaAgama;
    }

    public void setNamaAgama(String namaAgama) {
        this.namaAgama = namaAgama;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNoHp() {
        return noHp;
    }

    public void setNoHp(String noHp) {
        this.noHp = noHp;
    }

    public double getGajiPokok() {
        return gajiPokok;
    }

    public void setGajiPokok(double gajiPokok) {
        this.gajiPokok = gajiPokok;
    }

    public String getStatusPegawai() {
        return statusPegawai;
    }

    public void setStatusPegawai(String statusPegawai) {
        this.statusPegawai = statusPegawai;
    }

    @Override
    public String toString() {
        if (nip == null && nama == null) return "";
        return (nip != null ? nip : "") + " - " + (nama != null ? nama : "");
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Pegawai other = (Pegawai) obj;
        return this.id == other.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}