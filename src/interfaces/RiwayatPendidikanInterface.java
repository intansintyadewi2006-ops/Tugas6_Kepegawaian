package interfaces;

import java.util.List;
import model.JenjangPendidikan;
import model.Pegawai;
import model.RiwayatPendidikan;

public interface RiwayatPendidikanInterface {
    boolean tambah(RiwayatPendidikan riwayat);
    boolean ubah(RiwayatPendidikan riwayat);
    boolean hapus(int idRiwayat);
    List<RiwayatPendidikan> tampilByPegawai(int idPegawai);
    List<RiwayatPendidikan> cari(String keyword);
    List<Pegawai> loadPegawai();
    List<JenjangPendidikan> loadJenjang();
}