/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;

import interfaces.AuthInterface;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.*;
import koneksi.KoneksiDB;
import model.Pengguna;

public class UserLoginController implements AuthInterface {

    public static String hashMD5(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] d = md.digest(input.getBytes(StandardCharsets.UTF_8));
            return String.format("%032x", new BigInteger(1, d)); // 32 hex huruf kecil
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public Pengguna login(String username, String password) throws SQLException {
        String sql = "SELECT id, nama, username, role FROM pengguna WHERE username = ? AND password = ?";
        try (Connection c = KoneksiDB.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hashMD5(password));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Pengguna p = new Pengguna();
                    p.setId(rs.getInt("id"));
                    p.setNama(rs.getString("nama"));
                    p.setUsername(rs.getString("username"));
                    p.setRole(rs.getString("role"));
                    return p;
                }
            }
        }
        return null;
    }

    @Override
    public boolean ubahPassword(int id, String passLama, String passBaru) throws SQLException {
        String cek = "SELECT COUNT(*) FROM pengguna WHERE id = ? AND password = ?";
        String upd = "UPDATE pengguna SET password = ? WHERE id = ?";
        try (Connection c = KoneksiDB.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement(cek)) {
                ps.setInt(1, id);
                ps.setString(2, hashMD5(passLama));
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    if (rs.getInt(1) == 0) return false;   // password lama salah
                }
            }
            try (PreparedStatement ps = c.prepareStatement(upd)) {
                ps.setString(1, hashMD5(passBaru));
                ps.setInt(2, id);
                return ps.executeUpdate() > 0;
            }
        }
    }
}