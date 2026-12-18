package controller;

import interfaces.PegawaiInterface;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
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

    private void setStringAtauNull(PreparedStatement ps, int index, String value) throws SQLException {
        if (value == null || value.trim().isEmpty()) {
            ps.setNull(index, Types.VARCHAR);
        } else {
            ps.setString(index, value.trim());
        }
    }

    @Override
    public boolean tambah(Pegawai pegawai) {
        String sql = "INSERT INTO pegawai "
                   + "(nip, nama, tgl_lahir, jns_kelamin, no_hp, email, alamat, id_agama, status_pegawai, tgl_masuk, gaji_pokok) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = KoneksiDB.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, pegawai.getNip());
            ps.setString(2, pegawai.getNama());
            if (pegawai.getTglLahir() != null) {
                ps.setDate(3, pegawai.getTglLahir());
            } else {
                ps.setNull(3, Types.DATE);
            }
            ps.setString(4, pegawai.getJenisKelamin());
            setStringAtauNull(ps, 5, pegawai.getNoHp());
            setStringAtauNull(ps, 6, pegawai.getEmail());
            setStringAtauNull(ps, 7, pegawai.getAlamat());
            ps.setInt(8, pegawai.getIdAgama());
            ps.setString(9, pegawai.getStatusPegawai());
            if (pegawai.getTglMasuk() != null) {
                ps.setDate(10, pegawai.getTglMasuk());
            } else {
                ps.setNull(10, Types.DATE);
            }
            ps.setBigDecimal(11, BigDecimal.valueOf(pegawai.getGajiPokok()));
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
        String sql = "UPDATE pegawai SET "
                   + "nip = ?, nama = ?, tgl_lahir = ?, jns_kelamin = ?, no_hp = ?, "
                   + "email = ?, alamat = ?, id_agama = ?, status_pegawai = ?, tgl_masuk = ?, gaji_pokok = ? "
                   + "WHERE id_pegawai = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = KoneksiDB.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, pegawai.getNip());
            ps.setString(2, pegawai.getNama());
            if (pegawai.getTglLahir() != null) {
                ps.setDate(3, pegawai.getTglLahir());
            } else {
                ps.setNull(3, Types.DATE);
            }
            ps.setString(4, pegawai.getJenisKelamin());
            setStringAtauNull(ps, 5, pegawai.getNoHp());
            setStringAtauNull(ps, 6, pegawai.getEmail());
            setStringAtauNull(ps, 7, pegawai.getAlamat());
            ps.setInt(8, pegawai.getIdAgama());
            ps.setString(9, pegawai.getStatusPegawai());
            if (pegawai.getTglMasuk() != null) {
                ps.setDate(10, pegawai.getTglMasuk());
            } else {
                ps.setNull(10, Types.DATE);
            }
            ps.setBigDecimal(11, BigDecimal.valueOf(pegawai.getGajiPokok()));
            ps.setInt(12, pegawai.getId());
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
        String sql = "DELETE FROM pegawai WHERE id_pegawai = ?";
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
                   + "LEFT JOIN agama a ON p.id_agama = a.id_agama "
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
                   + "LEFT JOIN agama a ON p.id_agama = a.id_agama "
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
        String sql = "SELECT id_agama, nama_agama FROM agama ORDER BY id_agama ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = KoneksiDB.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Agama(rs.getInt("id_agama"), rs.getString("nama_agama")));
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
        String sql = "SELECT COUNT(*) FROM pegawai WHERE nip = ? AND id_pegawai <> ?";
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
        p.setId(rs.getInt("id_pegawai"));
        p.setNip(rs.getString("nip"));
        p.setNama(rs.getString("nama"));
        p.setTglLahir(rs.getDate("tgl_lahir"));
        p.setJenisKelamin(rs.getString("jns_kelamin"));
        p.setNoHp(rs.getString("no_hp"));
        p.setEmail(rs.getString("email"));
        p.setAlamat(rs.getString("alamat"));
        p.setIdAgama(rs.getInt("id_agama"));
        p.setNamaAgama(rs.getString("nama_agama"));
        p.setStatusPegawai(rs.getString("status_pegawai"));
        p.setTglMasuk(rs.getDate("tgl_masuk"));
        p.setGajiPokok(rs.getDouble("gaji_pokok"));
        return p;
    }
}