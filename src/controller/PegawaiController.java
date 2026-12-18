package controller;

import interfaces.PegawaiInterface;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import koneksi.KoneksiDB;
import model.Agama;
import model.Pegawai;

public class PegawaiController implements PegawaiInterface {

    private void tutupResource(ResultSet rs, PreparedStatement ps, Connection conn) {
        try {
            if (rs != null) rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        try {
            if (ps != null) ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        try {
            if (conn != null) conn.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean tambah(Pegawai pegawai) {
        String sql = "INSERT INTO pegawai (nip, nama, jns_kelamin, id_agama, email, no_hp, gaji_pokok, status_pegawai) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = KoneksiDB.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, pegawai.getNip());
            ps.setString(2, pegawai.getNama());
            ps.setString(3, pegawai.getJenisKelamin());
            ps.setInt(4, pegawai.getIdAgama());
            ps.setString(5, pegawai.getEmail());
            ps.setString(6, pegawai.getNoHp());
            ps.setDouble(7, pegawai.getGajiPokok());
            ps.setString(8, pegawai.getStatusPegawai());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal menambah data pegawai: " + e.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            tutupResource(null, ps, conn);
        }
    }

    @Override
    public boolean ubah(Pegawai pegawai) {
        String sql = "UPDATE pegawai SET nip = ?, nama = ?, jns_kelamin = ?, id_agama = ?, "
                   + "email = ?, no_hp = ?, gaji_pokok = ?, status_pegawai = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = KoneksiDB.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, pegawai.getNip());
            ps.setString(2, pegawai.getNama());
            ps.setString(3, pegawai.getJenisKelamin());
            ps.setInt(4, pegawai.getIdAgama());
            ps.setString(5, pegawai.getEmail());
            ps.setString(6, pegawai.getNoHp());
            ps.setDouble(7, pegawai.getGajiPokok());
            ps.setString(8, pegawai.getStatusPegawai());
            ps.setInt(9, pegawai.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal mengubah data pegawai: " + e.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            tutupResource(null, ps, conn);
        }
    }

    @Override
    public boolean hapus(int idPegawai) {
        String sql = "DELETE FROM pegawai WHERE id = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = KoneksiDB.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, idPegawai);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal menghapus data pegawai: " + e.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            tutupResource(null, ps, conn);
        }
    }

    @Override
    public List<Pegawai> tampilSemua() {
        List<Pegawai> list = new ArrayList<>();
        String sql = "SELECT p.*, a.nama_agama "
                   + "FROM pegawai p "
                   + "JOIN agama a ON p.id_agama = a.id "
                   + "ORDER BY p.nama ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = KoneksiDB.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToPegawai(rs));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal memuat data pegawai: " + e.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        } finally {
            tutupResource(rs, ps, conn);
        }
        return list;
    }

    @Override
    public List<Pegawai> cari(String keyword) {
        List<Pegawai> list = new ArrayList<>();
        String sql = "SELECT p.*, a.nama_agama "
                   + "FROM pegawai p "
                   + "JOIN agama a ON p.id_agama = a.id "
                   + "WHERE p.nip LIKE ? OR p.nama LIKE ? "
                   + "ORDER BY p.nama ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = KoneksiDB.getConnection();
            ps = conn.prepareStatement(sql);
            String param = "%" + keyword + "%";
            ps.setString(1, param);
            ps.setString(2, param);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToPegawai(rs));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal mencari data pegawai: " + e.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        } finally {
            tutupResource(rs, ps, conn);
        }
        return list;
    }

    @Override
    public List<Agama> loadAgama() {
        List<Agama> list = new ArrayList<>();
        String sql = "SELECT id, nama_agama FROM agama ORDER BY id ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = KoneksiDB.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Agama(rs.getInt("id"), rs.getString("nama_agama")));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal memuat daftar agama: " + e.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        } finally {
            tutupResource(rs, ps, conn);
        }
        return list;
    }

    @Override
    public boolean isNipExists(String nip, int excludeId) {
        String sql = "SELECT COUNT(*) FROM pegawai WHERE nip = ? AND id <> ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = KoneksiDB.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, nip);
            ps.setInt(2, excludeId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal memeriksa NIP: " + e.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        } finally {
            tutupResource(rs, ps, conn);
        }
        return false;
    }

    @Override
    public int hitungRiwayatPendidikan(int idPegawai) {
        String sql = "SELECT COUNT(*) FROM riwayat_pendidikan WHERE id_pegawai = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = KoneksiDB.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, idPegawai);
            rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal memeriksa relasi riwayat pendidikan: " + e.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        } finally {
            tutupResource(rs, ps, conn);
        }
        return 0;
    }

    private Pegawai mapResultSetToPegawai(ResultSet rs) throws SQLException {
        Pegawai p = new Pegawai();
        p.setId(rs.getInt("id"));
        p.setNip(rs.getString("nip"));
        p.setNama(rs.getString("nama"));
        p.setJenisKelamin(rs.getString("jns_kelamin"));
        p.setIdAgama(rs.getInt("id_agama"));
        p.setNamaAgama(rs.getString("nama_agama"));
        p.setEmail(rs.getString("email"));
        p.setNoHp(rs.getString("no_hp"));
        p.setGajiPokok(rs.getDouble("gaji_pokok"));
        p.setStatusPegawai(rs.getString("status_pegawai"));
        return p;
    }
}