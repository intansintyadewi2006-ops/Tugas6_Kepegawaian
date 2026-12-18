package interfaces;

import java.util.List;
import model.Agama;
import model.Pegawai;

public interface PegawaiInterface {
    boolean tambah(Pegawai pegawai);
    boolean ubah(Pegawai pegawai);
    boolean hapus(int idPegawai);
    List<Pegawai> tampilSemua();
    List<Pegawai> cari(String keyword);
    List<Agama> loadAgama();
    boolean isNipExists(String nip, int excludeId);
    int hitungRiwayatPendidikan(int idPegawai);
}