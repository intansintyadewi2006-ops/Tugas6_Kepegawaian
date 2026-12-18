package model;

public class RiwayatPendidikan {
    private int id;
    private int idPegawai;
    private int idJenjang;
    private String namaInstitusi;
    private String jurusan;
    private Integer tahunMasuk;
    private Integer tahunLulus;

    // Atribut bantu hasil JOIN tabel pegawai dan jenjang_pendidikan
    private String nipPegawai;
    private String namaPegawai;
    private String namaJenjang;

    public RiwayatPendidikan() {
    }

    public RiwayatPendidikan(int id, int idPegawai, int idJenjang,
                             String namaInstitusi, String jurusan,
                             Integer tahunMasuk, Integer tahunLulus) {
        this.id = id;
        this.idPegawai = idPegawai;
        this.idJenjang = idJenjang;
        this.namaInstitusi = namaInstitusi;
        this.jurusan = jurusan;
        this.tahunMasuk = tahunMasuk;
        this.tahunLulus = tahunLulus;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdPegawai() {
        return idPegawai;
    }

    public void setIdPegawai(int idPegawai) {
        this.idPegawai = idPegawai;
    }

    public int getIdJenjang() {
        return idJenjang;
    }

    public void setIdJenjang(int idJenjang) {
        this.idJenjang = idJenjang;
    }

    public String getNamaInstitusi() {
        return namaInstitusi;
    }

    public void setNamaInstitusi(String namaInstitusi) {
        this.namaInstitusi = namaInstitusi;
    }

    public String getJurusan() {
        return jurusan;
    }

    public void setJurusan(String jurusan) {
        this.jurusan = jurusan;
    }

    public Integer getTahunMasuk() {
        return tahunMasuk;
    }

    public void setTahunMasuk(Integer tahunMasuk) {
        this.tahunMasuk = tahunMasuk;
    }

    public Integer getTahunLulus() {
        return tahunLulus;
    }

    public void setTahunLulus(Integer tahunLulus) {
        this.tahunLulus = tahunLulus;
    }

    public String getNipPegawai() {
        return nipPegawai;
    }

    public void setNipPegawai(String nipPegawai) {
        this.nipPegawai = nipPegawai;
    }

    public String getNamaPegawai() {
        return namaPegawai;
    }

    public void setNamaPegawai(String namaPegawai) {
        this.namaPegawai = namaPegawai;
    }

    public String getNamaJenjang() {
        return namaJenjang;
    }

    public void setNamaJenjang(String namaJenjang) {
        this.namaJenjang = namaJenjang;
    }
}