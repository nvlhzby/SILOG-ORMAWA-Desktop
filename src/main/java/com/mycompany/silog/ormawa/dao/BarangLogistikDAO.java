package com.mycompany.silog.ormawa.dao;

import com.mycompany.silog.ormawa.config.DatabaseConfig;
import com.mycompany.silog.ormawa.model.BarangLogistik;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk tabel barang_logistik (KF-06, KF-07, KF-12).
 */
public class BarangLogistikDAO {

    private static final String BASE_SELECT =
            "SELECT b.kode_barang, b.nama_barang, b.id_kategori, k.nama_kategori, "
            + "b.id_instansi, i.nama_instansi, i.jenis_instansi, b.jumlah_stok, b.kondisi_terkini "
            + "FROM barang_logistik b "
            + "JOIN kategori_barang k ON b.id_kategori = k.id_kategori "
            + "JOIN instansi_mitra i ON b.id_instansi = i.id_instansi ";

    public List<BarangLogistik> findAll(String keyword, Integer idKategori, Integer idInstansi) throws SQLException {
        List<BarangLogistik> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        sql.append("WHERE (b.kode_barang LIKE ? OR b.nama_barang LIKE ? OR k.nama_kategori LIKE ? OR i.nama_instansi LIKE ?) ");

        if (idKategori != null && idKategori > 0) {
            sql.append("AND b.id_kategori = ? ");
        }
        if (idInstansi != null && idInstansi > 0) {
            sql.append("AND b.id_instansi = ? ");
        }
        sql.append("ORDER BY b.kode_barang ASC");

        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setString(idx++, pattern);
            ps.setString(idx++, pattern);
            ps.setString(idx++, pattern);
            ps.setString(idx++, pattern);
            if (idKategori != null && idKategori > 0) {
                ps.setInt(idx++, idKategori);
            }
            if (idInstansi != null && idInstansi > 0) {
                ps.setInt(idx, idInstansi);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Mengambil daftar aset inventaris murni milik internal HIMA TI (KF-12).
     */
    public List<BarangLogistik> findInventarisMurni() throws SQLException {
        return findByJenisAndInstansi("Internal", null);
    }

    /**
     * Mengambil daftar barang berdasarkan jenis instansi ('Internal' / 'Eksternal')
     * dan opsional filter id_instansi tertentu untuk form Transaksi Peminjaman.
     */
    public List<BarangLogistik> findByJenisAndInstansi(String jenisInstansi, Integer idInstansi) throws SQLException {
        List<BarangLogistik> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        sql.append("WHERE 1=1 ");
        boolean hasJenis = jenisInstansi != null && !jenisInstansi.isBlank() && !"Semua".equalsIgnoreCase(jenisInstansi);
        if (hasJenis) {
            sql.append("AND i.jenis_instansi = ? ");
        }
        if (idInstansi != null && idInstansi > 0) {
            sql.append("AND b.id_instansi = ? ");
        }
        sql.append("ORDER BY b.kode_barang ASC");

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (hasJenis) {
                ps.setString(idx++, jenisInstansi);
            }
            if (idInstansi != null && idInstansi > 0) {
                ps.setInt(idx, idInstansi);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public BarangLogistik findByKode(String kodeBarang) throws SQLException {
        String sql = BASE_SELECT + "WHERE b.kode_barang = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeBarang.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByKode(String kodeBarang) throws SQLException {
        String sql = "SELECT COUNT(*) FROM barang_logistik WHERE kode_barang = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeBarang.trim().toUpperCase());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void insert(BarangLogistik barang) throws SQLException {
        String sql = "INSERT INTO barang_logistik "
                + "(kode_barang, nama_barang, id_kategori, id_instansi, jumlah_stok, kondisi_terkini) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, barang.getKodeBarang().trim().toUpperCase());
            ps.setString(2, barang.getNamaBarang().trim());
            ps.setInt(3, barang.getIdKategori());
            ps.setInt(4, barang.getIdInstansi());
            ps.setInt(5, barang.getJumlahStok());
            ps.setString(6, barang.getKondisiTerkini().trim());
            ps.executeUpdate();
        }
    }

    public void update(BarangLogistik barang) throws SQLException {
        String sql = "UPDATE barang_logistik "
                + "SET nama_barang = ?, id_kategori = ?, id_instansi = ?, jumlah_stok = ?, kondisi_terkini = ? "
                + "WHERE kode_barang = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, barang.getNamaBarang().trim());
            ps.setInt(2, barang.getIdKategori());
            ps.setInt(3, barang.getIdInstansi());
            ps.setInt(4, barang.getJumlahStok());
            ps.setString(5, barang.getKondisiTerkini().trim());
            ps.setString(6, barang.getKodeBarang().trim().toUpperCase());
            ps.executeUpdate();
        }
    }

    public void delete(String kodeBarang) throws SQLException {
        String sql = "DELETE FROM barang_logistik WHERE kode_barang = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, kodeBarang.trim());
            ps.executeUpdate();
        }
    }

    private BarangLogistik mapRow(ResultSet rs) throws SQLException {
        BarangLogistik b = new BarangLogistik();
        b.setKodeBarang(rs.getString("kode_barang"));
        b.setNamaBarang(rs.getString("nama_barang"));
        b.setIdKategori(rs.getInt("id_kategori"));
        b.setNamaKategori(rs.getString("nama_kategori"));
        b.setIdInstansi(rs.getInt("id_instansi"));
        b.setNamaInstansi(rs.getString("nama_instansi"));
        b.setJenisInstansi(rs.getString("jenis_instansi"));
        b.setJumlahStok(rs.getInt("jumlah_stok"));
        b.setKondisiTerkini(rs.getString("kondisi_terkini"));
        return b;
    }
}
