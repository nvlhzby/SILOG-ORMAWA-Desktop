package com.mycompany.silog.ormawa.dao;

import com.mycompany.silog.ormawa.config.DatabaseConfig;
import com.mycompany.silog.ormawa.model.KategoriBarang;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk tabel kategori_barang (KF-04).
 */
public class KategoriBarangDAO {

    public List<KategoriBarang> findAll(String keyword) throws SQLException {
        List<KategoriBarang> list = new ArrayList<>();
        String sql = "SELECT id_kategori, nama_kategori FROM kategori_barang "
                + "WHERE nama_kategori LIKE ? ORDER BY nama_kategori ASC";
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new KategoriBarang(
                            rs.getInt("id_kategori"),
                            rs.getString("nama_kategori")
                    ));
                }
            }
        }
        return list;
    }

    public boolean existsByName(String namaKategori, Integer excludeId) throws SQLException {
        String sql = (excludeId == null)
                ? "SELECT COUNT(*) FROM kategori_barang WHERE LOWER(nama_kategori) = LOWER(?)"
                : "SELECT COUNT(*) FROM kategori_barang WHERE LOWER(nama_kategori) = LOWER(?) AND id_kategori <> ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaKategori.trim());
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void insert(KategoriBarang kategori) throws SQLException {
        String sql = "INSERT INTO kategori_barang (nama_kategori) VALUES (?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kategori.getNamaKategori().trim());
            ps.executeUpdate();
        }
    }

    public void update(KategoriBarang kategori) throws SQLException {
        String sql = "UPDATE kategori_barang SET nama_kategori = ? WHERE id_kategori = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kategori.getNamaKategori().trim());
            ps.setInt(2, kategori.getIdKategori());
            ps.executeUpdate();
        }
    }

    public void delete(int idKategori) throws SQLException {
        String sql = "DELETE FROM kategori_barang WHERE id_kategori = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idKategori);
            ps.executeUpdate();
        }
    }
}
