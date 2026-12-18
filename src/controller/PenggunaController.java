/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import interfaces.PenggunaInterface;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import koneksi.KoneksiDB;
import model.Pengguna;

public class PenggunaController implements PenggunaInterface {

    private Pengguna map(ResultSet rs) throws SQLException {
        Pengguna p = new Pengguna();
        p.setId(rs.getInt("id"));
        p.setNama(rs.getString("nama"));
        p.setUsername(rs.getString("username"));
        p.setRole(rs.getString("role"));
        return p;
    }

    @Override
    public List<Pengguna> tampil() throws SQLException {
        String sql = "SELECT id, nama, username, role FROM pengguna ORDER BY nama";
        List<Pengguna> list = new ArrayList<>();
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(map(rs));
        }
        return list;
    }

    @Override
    public List<Pengguna> cari(String kata) throws SQLException {
        String sql = "SELECT id, nama, username, role FROM pengguna "
                   + "WHERE username LIKE ? OR nama LIKE ? ORDER BY nama";
        List<Pengguna> list = new ArrayList<>();
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, "%" + kata + "%");
            ps.setString(2, "%" + kata + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        }
        return list;
    }

    @Override
    public boolean tambah(Pengguna p) throws SQLException {
        String sql = "INSERT INTO pengguna (nama, username, password, role) VALUES (?,?,?,?)";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getUsername());
            ps.setString(3, UserLoginController.hashMD5(p.getPassword()));
            ps.setString(4, p.getRole());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean ubah(Pengguna p) throws SQLException {
        boolean gantiPass = p.getPassword() != null && !p.getPassword().isEmpty();
        String sql = gantiPass
            ? "UPDATE pengguna SET nama=?, username=?, role=?, password=? WHERE id=?"
            : "UPDATE pengguna SET nama=?, username=?, role=? WHERE id=?";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getUsername());
            ps.setString(3, p.getRole());
            if (gantiPass) {
                ps.setString(4, UserLoginController.hashMD5(p.getPassword()));
                ps.setInt(5, p.getId());
            } else {
                ps.setInt(4, p.getId());
            }
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean hapus(int id) throws SQLException {
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM pengguna WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean usernameAda(String username, int kecualiId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM pengguna WHERE username = ? AND id <> ?";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setInt(2, kecualiId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }
}
