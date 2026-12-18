package controller;

import interfaces.RiwayatPendidikanInterface;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JOptionPane;
import koneksi.KoneksiDB;
import model.JenjangPendidikan;
import model.Pegawai;
import model.RiwayatPendidikan;

public class RiwayatPendidikanController implements RiwayatPendidikanInterface {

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

    private Integer ambilTahun(ResultSet rs, String column) throws SQLException {
        Object val = rs.getObject(column);
        if (val == null) return null;
        String s = val.toString().trim();
        if (s.isEmpty()) return null;
        int tahun = s.length() >= 4 ? Integer.parseInt(s.substring(0, 4)) : Integer.parseInt(s);
        return tahun == 0 ? null : tahun;
    }

    @Override
    public boolean tambah(RiwayatPendidikan riwayat) {
        String sql = "INSERT INTO riwayat_pendidikan (id_pegawai, id_jenjang, nama_institusi, jurusan, tahun_masuk, tahun_lulus) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = KoneksiDB.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, riwayat.getIdPegawai());
            ps.setInt(2, riwayat.getIdJenjang());
            ps.setString(3, riwayat.getNamaInstitusi());
            setStringAtauNull(ps, 4, riwayat.getJurusan());

            if (riwayat.getTahunMasuk() != null) {
                ps.setInt(5, riwayat.getTahunMasuk());
            } else {
                ps.setNull(5, Types.INTEGER);
            }

            if (riwayat.getTahunLulus() != null) {
                ps.setInt(6, riwayat.getTahunLulus());
            } else {
                ps.setNull(6, Types.INTEGER);
            }

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal menambah riwayat pendidikan: " + e.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            tutupResource(null, ps, conn);
        }
    }

    @Override
    public boolean ubah(RiwayatPendidikan riwayat) {
        String sql = "UPDATE riwayat_pendidikan SET id_pegawai = ?, id_jenjang = ?, nama_institusi = ?, "
                   + "jurusan = ?, tahun_masuk = ?, tahun_lulus = ? WHERE id_riwayat = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = KoneksiDB.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, riwayat.getIdPegawai());
            ps.setInt(2, riwayat.getIdJenjang());
            ps.setString(3, riwayat.getNamaInstitusi());
            setStringAtauNull(ps, 4, riwayat.getJurusan());

            if (riwayat.getTahunMasuk() != null) {
                ps.setInt(5, riwayat.getTahunMasuk());
            } else {
                ps.setNull(5, Types.INTEGER);
            }

            if (riwayat.getTahunLulus() != null) {
                ps.setInt(6, riwayat.getTahunLulus());
            } else {
                ps.setNull(6, Types.INTEGER);
            }

            ps.setInt(7, riwayat.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal mengubah riwayat pendidikan: " + e.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            tutupResource(null, ps, conn);
        }
    }

    @Override
    public boolean hapus(int idRiwayat) {
        String sql = "DELETE FROM riwayat_pendidikan WHERE id_riwayat = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = KoneksiDB.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, idRiwayat);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal menghapus riwayat pendidikan: " + e.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
            return false;
        } finally {
            tutupResource(null, ps, conn);
        }
    }

    @Override
    public List<RiwayatPendidikan> tampilByPegawai(int idPegawai) {
        List<RiwayatPendidikan> list = new ArrayList<>();
        String sql = "SELECT rp.*, p.nip, p.nama AS nama_pegawai, jp.nama_jenjang "
                   + "FROM riwayat_pendidikan rp "
                   + "JOIN pegawai p ON rp.id_pegawai = p.id_pegawai "
                   + "JOIN jenjang_pendidikan jp ON rp.id_jenjang = jp.id_jenjang "
                   + "WHERE rp.id_pegawai = ? "
                   + "ORDER BY jp.urutan ASC, rp.tahun_masuk ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = KoneksiDB.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setInt(1, idPegawai);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToRiwayat(rs));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal memuat riwayat pendidikan: " + e.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        } finally {
            tutupResource(rs, ps, conn);
        }
        return list;
    }

    @Override
    public List<RiwayatPendidikan> cari(String keyword) {
        List<RiwayatPendidikan> list = new ArrayList<>();
        String sql = "SELECT rp.*, p.nip, p.nama AS nama_pegawai, jp.nama_jenjang "
                   + "FROM riwayat_pendidikan rp "
                   + "JOIN pegawai p ON rp.id_pegawai = p.id_pegawai "
                   + "JOIN jenjang_pendidikan jp ON rp.id_jenjang = jp.id_jenjang "
                   + "WHERE p.nip LIKE ? OR p.nama LIKE ? OR rp.nama_institusi LIKE ? "
                   + "ORDER BY p.nama ASC, jp.urutan ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = KoneksiDB.getConnection();
            ps = conn.prepareStatement(sql);
            String param = "%" + keyword + "%";
            ps.setString(1, param);
            ps.setString(2, param);
            ps.setString(3, param);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToRiwayat(rs));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal mencari riwayat pendidikan: " + e.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        } finally {
            tutupResource(rs, ps, conn);
        }
        return list;
    }

    @Override
    public List<Pegawai> loadPegawai() {
        List<Pegawai> list = new ArrayList<>();
        String sql = "SELECT id_pegawai, nip, nama FROM pegawai ORDER BY nama ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = KoneksiDB.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                Pegawai p = new Pegawai();
                p.setId(rs.getInt("id_pegawai"));
                p.setNip(rs.getString("nip"));
                p.setNama(rs.getString("nama"));
                list.add(p);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal memuat daftar pegawai: " + e.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        } finally {
            tutupResource(rs, ps, conn);
        }
        return list;
    }

    @Override
    public List<JenjangPendidikan> loadJenjang() {
        List<JenjangPendidikan> list = new ArrayList<>();
        String sql = "SELECT id_jenjang, nama_jenjang, urutan FROM jenjang_pendidikan ORDER BY urutan ASC";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = KoneksiDB.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new JenjangPendidikan(
                        rs.getInt("id_jenjang"),
                        rs.getString("nama_jenjang"),
                        rs.getInt("urutan")
                ));
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Gagal memuat daftar jenjang: " + e.getMessage(),
                    "Error Database", JOptionPane.ERROR_MESSAGE);
        } finally {
            tutupResource(rs, ps, conn);
        }
        return list;
    }

    private RiwayatPendidikan mapResultSetToRiwayat(ResultSet rs) throws SQLException {
        RiwayatPendidikan r = new RiwayatPendidikan();
        r.setId(rs.getInt("id_riwayat"));
        r.setIdPegawai(rs.getInt("id_pegawai"));
        r.setIdJenjang(rs.getInt("id_jenjang"));
        r.setNamaInstitusi(rs.getString("nama_institusi"));
        r.setJurusan(rs.getString("jurusan"));
        r.setTahunMasuk(ambilTahun(rs, "tahun_masuk"));
        r.setTahunLulus(ambilTahun(rs, "tahun_lulus"));
        r.setNipPegawai(rs.getString("nip"));
        r.setNamaPegawai(rs.getString("nama_pegawai"));
        r.setNamaJenjang(rs.getString("nama_jenjang"));
        return r;
    }
}