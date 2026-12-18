/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package interfaces;

import java.sql.SQLException;
import java.util.List;
import model.Pengguna;

public interface PenggunaInterface {
    List<Pengguna> tampil() throws SQLException;
    List<Pengguna> cari(String kata) throws SQLException;
    boolean tambah(Pengguna p) throws SQLException;
    boolean ubah(Pengguna p) throws SQLException;   // password kosong = tidak diganti
    boolean hapus(int id) throws SQLException;
    boolean usernameAda(String username, int kecualiId) throws SQLException;
}
