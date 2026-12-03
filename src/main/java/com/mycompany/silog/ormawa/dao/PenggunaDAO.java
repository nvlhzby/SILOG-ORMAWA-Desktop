package com.mycompany.silog.ormawa.dao;

import com.mycompany.silog.ormawa.config.DatabaseConfig;
import com.mycompany.silog.ormawa.model.Pengguna;
import com.mycompany.silog.ormawa.util.PasswordUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk tabel pengguna (autentikasi SHA-256 & CRUD Master Pengguna).
 */
public class PenggunaDAO {

    /**
     * Memeriksa username dan kata sandi (SHA-256 hash) sebelum memberikan hak akses masuk (KF-01).
     */
    public Pengguna authenticate(String username, String plainPassword) throws SQLException {
        String sql = "SELECT id_pengguna, username, password_hash, nama_lengkap, peran "
                + "FROM pengguna WHERE username = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String storedHash = rs.getString("password_hash");
                    if (PasswordUtil.verifyPassword(plainPassword, storedHash)) {
                        return mapRow(rs);
                    }
                }
            }
        }
        return null;
    }

    public List<Pengguna> findAll(String keyword) throws SQLException {
        List<Pengguna> list = new ArrayList<>();
        String sql = "SELECT id_pengguna, username, password_hash, nama_lengkap, peran "
                + "FROM pengguna "
                + "WHERE username LIKE ? OR nama_lengkap LIKE ? OR peran LIKE ? "
                + "ORDER BY id_pengguna ASC";
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean existsByUsername(String username, Integer excludeId) throws SQLException {
        String sql = (excludeId == null)
                ? "SELECT COUNT(*) FROM pengguna WHERE username = ?"
                : "SELECT COUNT(*) FROM pengguna WHERE username = ? AND id_pengguna <> ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void insert(Pengguna p) throws SQLException {
        String sql = "INSERT INTO pengguna (username, password_hash, nama_lengkap, peran) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getUsername().trim());
            ps.setString(2, p.getPasswordHash());
            ps.setString(3, p.getNamaLengkap().trim());
            ps.setString(4, p.getPeran());
            ps.executeUpdate();
        }
    }

    public void update(Pengguna p, boolean updatePassword) throws SQLException {
        String sql = updatePassword
                ? "UPDATE pengguna SET username = ?, password_hash = ?, nama_lengkap = ?, peran = ? WHERE id_pengguna = ?"
                : "UPDATE pengguna SET username = ?, nama_lengkap = ?, peran = ? WHERE id_pengguna = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            ps.setString(idx++, p.getUsername().trim());
            if (updatePassword) {
                ps.setString(idx++, p.getPasswordHash());
            }
            ps.setString(idx++, p.getNamaLengkap().trim());
            ps.setString(idx++, p.getPeran());
            ps.setInt(idx, p.getIdPengguna());
            ps.executeUpdate();
        }
    }

    public void delete(int idPengguna) throws SQLException {
        String sql = "DELETE FROM pengguna WHERE id_pengguna = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idPengguna);
            ps.executeUpdate();
        }
    }

    private Pengguna mapRow(ResultSet rs) throws SQLException {
        return new Pengguna(
                rs.getInt("id_pengguna"),
                rs.getString("username"),
                rs.getString("password_hash"),
                rs.getString("nama_lengkap"),
                rs.getString("peran")
        );
    }
}
