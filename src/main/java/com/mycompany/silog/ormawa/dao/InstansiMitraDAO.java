package com.mycompany.silog.ormawa.dao;

import com.mycompany.silog.ormawa.config.DatabaseConfig;
import com.mycompany.silog.ormawa.model.InstansiMitra;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk tabel instansi_mitra (KF-05).
 */
public class InstansiMitraDAO {

    public List<InstansiMitra> findAll(String keyword, String jenisFilter) throws SQLException {
        List<InstansiMitra> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id_instansi, nama_instansi, jenis_instansi, kontak FROM instansi_mitra "
                + "WHERE (nama_instansi LIKE ? OR COALESCE(kontak, '') LIKE ?)");
        boolean hasJenis = jenisFilter != null && !jenisFilter.isBlank() && !"Semua".equalsIgnoreCase(jenisFilter);
        if (hasJenis) {
            sql.append(" AND jenis_instansi = ?");
        }
        sql.append(" ORDER BY jenis_instansi ASC, nama_instansi ASC");

        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            if (hasJenis) {
                ps.setString(3, jenisFilter);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new InstansiMitra(
                            rs.getInt("id_instansi"),
                            rs.getString("nama_instansi"),
                            rs.getString("jenis_instansi"),
                            rs.getString("kontak")
                    ));
                }
            }
        }
        return list;
    }

    public boolean existsByName(String namaInstansi, Integer excludeId) throws SQLException {
        String sql = (excludeId == null)
                ? "SELECT COUNT(*) FROM instansi_mitra WHERE LOWER(nama_instansi) = LOWER(?)"
                : "SELECT COUNT(*) FROM instansi_mitra WHERE LOWER(nama_instansi) = LOWER(?) AND id_instansi <> ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, namaInstansi.trim());
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void insert(InstansiMitra instansi) throws SQLException {
        String sql = "INSERT INTO instansi_mitra (nama_instansi, jenis_instansi, kontak) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, instansi.getNamaInstansi().trim());
            ps.setString(2, instansi.getJenisInstansi());
            String kontak = instansi.getKontak();
            if (kontak == null || kontak.trim().isEmpty()) {
                ps.setNull(3, java.sql.Types.VARCHAR);
            } else {
                ps.setString(3, kontak.trim());
            }
            ps.executeUpdate();
        }
    }

    public void update(InstansiMitra instansi) throws SQLException {
        String sql = "UPDATE instansi_mitra SET nama_instansi = ?, jenis_instansi = ?, kontak = ? "
                + "WHERE id_instansi = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, instansi.getNamaInstansi().trim());
            ps.setString(2, instansi.getJenisInstansi());
            String kontak = instansi.getKontak();
            if (kontak == null || kontak.trim().isEmpty()) {
                ps.setNull(3, java.sql.Types.VARCHAR);
            } else {
                ps.setString(3, kontak.trim());
            }
            ps.setInt(4, instansi.getIdInstansi());
            ps.executeUpdate();
        }
    }

    public void delete(int idInstansi) throws SQLException {
        String sql = "DELETE FROM instansi_mitra WHERE id_instansi = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idInstansi);
            ps.executeUpdate();
        }
    }
}
