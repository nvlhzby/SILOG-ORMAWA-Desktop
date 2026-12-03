package com.mycompany.silog.ormawa.dao;

import com.mycompany.silog.ormawa.config.DatabaseConfig;
import com.mycompany.silog.ormawa.model.DashboardStats;
import com.mycompany.silog.ormawa.model.SirkulasiDetail;
import com.mycompany.silog.ormawa.model.SirkulasiLogistik;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object untuk modul transaksi master-detail sirkulasi_logistik &
 * sirkulasi_detail (KF-08, KF-09, KF-10, KNF-04).
 */
public class SirkulasiDAO {

    private static final DateTimeFormatter KODE_DATE_FMT = DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * Menghasilkan kode transaksi otomatis berformat TRX-YYYYMMDD-NNN.
     */
    public String generateKodeTransaksi(LocalDate tanggal) throws SQLException {
        LocalDate tgl = (tanggal != null) ? tanggal : LocalDate.now();
        String prefix = "TRX-" + tgl.format(KODE_DATE_FMT) + "-";
        String sql = "SELECT MAX(kode_transaksi) FROM sirkulasi_logistik WHERE kode_transaksi LIKE ?";

        int nextSeq = 1;
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getString(1) != null) {
                    String lastKode = rs.getString(1);
                    String seqPart = lastKode.substring(prefix.length());
                    nextSeq = Integer.parseInt(seqPart) + 1;
                }
            }
        } catch (NumberFormatException | IndexOutOfBoundsException ignored) {
            nextSeq = 1;
        }
        return String.format("%s%03d", prefix, nextSeq);
    }

    /**
     * Menyimpan transaksi peminjaman master-detail secara atomik (KF-08, KF-09, KNF-04).
     * Menerapkan setAutoCommit(false), commit(), dan rollback() jika terjadi kegagalan
     * di tengah proses (termasuk ketika stok tidak mencukupi).
     */
    public void simpanTransaksiPeminjaman(SirkulasiLogistik header, List<SirkulasiDetail> details)
            throws SQLException {
        if (details == null || details.isEmpty()) {
            throw new IllegalArgumentException("Rincian barang transaksi tidak boleh kosong.");
        }

        String sqlInsertHeader = "INSERT INTO sirkulasi_logistik "
                + "(kode_transaksi, id_pengguna, jenis_sirkulasi, nama_event, tgl_pinjam, batas_kembali, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        String sqlCekStok = "SELECT nama_barang, jumlah_stok FROM barang_logistik WHERE kode_barang = ? FOR UPDATE";
        String sqlInsertDetail = "INSERT INTO sirkulasi_detail "
                + "(kode_transaksi, kode_barang, jumlah_unit, kondisi_awal) VALUES (?, ?, ?, ?)";
        String sqlKurangiStok = "UPDATE barang_logistik SET jumlah_stok = jumlah_stok - ? WHERE kode_barang = ?";

        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            // 1. Simpan Header (sirkulasi_logistik)
            try (PreparedStatement psHeader = conn.prepareStatement(sqlInsertHeader)) {
                psHeader.setString(1, header.getKodeTransaksi());
                psHeader.setInt(2, header.getIdPengguna());
                psHeader.setString(3, header.getJenisSirkulasi());
                psHeader.setString(4, header.getNamaEvent().trim());
                psHeader.setDate(5, Date.valueOf(header.getTglPinjam()));
                if (header.getBatasKembali() != null) {
                    psHeader.setDate(6, Date.valueOf(header.getBatasKembali()));
                } else {
                    psHeader.setNull(6, Types.DATE);
                }
                psHeader.setString(7, "Dipinjam");
                psHeader.executeUpdate();
            }

            // 2. Validasi stok, simpan setiap baris detail, dan kurangi stok master barang
            try (PreparedStatement psCekStok = conn.prepareStatement(sqlCekStok);
                 PreparedStatement psDetail = conn.prepareStatement(sqlInsertDetail);
                 PreparedStatement psUpdateStok = conn.prepareStatement(sqlKurangiStok)) {

                for (SirkulasiDetail item : details) {
                    if (item.getJumlahUnit() <= 0) {
                        throw new SQLException("Jumlah unit untuk barang " + item.getKodeBarang()
                                + " harus lebih dari 0.");
                    }

                    // Kunci dan cek stok terkini dari database
                    psCekStok.setString(1, item.getKodeBarang());
                    try (ResultSet rs = psCekStok.executeQuery()) {
                        if (!rs.next()) {
                            throw new SQLException("Barang dengan kode " + item.getKodeBarang()
                                    + " tidak ditemukan di database.");
                        }
                        int stokTersedia = rs.getInt("jumlah_stok");
                        String namaBrg = rs.getString("nama_barang");
                        if (item.getJumlahUnit() > stokTersedia) {
                            throw new SQLException("Stok tidak mencukupi untuk " + namaBrg
                                    + " (" + item.getKodeBarang() + "). Tersedia: " + stokTersedia
                                    + ", diminta: " + item.getJumlahUnit() + ".");
                        }
                    }

                    // Simpan baris detail
                    psDetail.setString(1, header.getKodeTransaksi());
                    psDetail.setString(2, item.getKodeBarang());
                    psDetail.setInt(3, item.getJumlahUnit());
                    psDetail.setString(4, item.getKondisiAwal());
                    psDetail.executeUpdate();

                    // Kurangi stok barang logistik secara otomatis
                    psUpdateStok.setInt(1, item.getJumlahUnit());
                    psUpdateStok.setString(2, item.getKodeBarang());
                    psUpdateStok.executeUpdate();
                }
            }

            conn.commit();
        } catch (SQLException | RuntimeException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
            }
            if (ex instanceof SQLException sqlEx) {
                throw sqlEx;
            }
            throw new SQLException("Transaksi dibatalkan (rollback): " + ex.getMessage(), ex);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    /**
     * Memproses pengembalian barang secara atomik (KF-10):
     * memperbarui kondisi_kembali & catatan_lpj pada sirkulasi_detail,
     * mengembalikan stok & memperbarui kondisi_terkini pada barang_logistik,
     * lalu mengubah status header menjadi 'Selesai'.
     */
    public void prosesPengembalian(String kodeTransaksi, List<SirkulasiDetail> details) throws SQLException {
        String sqlCekHeader = "SELECT status FROM sirkulasi_logistik WHERE kode_transaksi = ? FOR UPDATE";
        String sqlUpdateDetail = "UPDATE sirkulasi_detail SET kondisi_kembali = ?, catatan_lpj = ? WHERE id_detail = ?";
        String sqlKembalikanStok = "UPDATE barang_logistik SET jumlah_stok = jumlah_stok + ?, kondisi_terkini = ? "
                + "WHERE kode_barang = ?";
        String sqlUpdateHeader = "UPDATE sirkulasi_logistik SET status = 'Selesai' WHERE kode_transaksi = ?";

        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psCek = conn.prepareStatement(sqlCekHeader)) {
                psCek.setString(1, kodeTransaksi);
                try (ResultSet rs = psCek.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Transaksi " + kodeTransaksi + " tidak ditemukan.");
                    }
                    if ("Selesai".equalsIgnoreCase(rs.getString("status"))) {
                        throw new SQLException("Transaksi " + kodeTransaksi + " sudah berstatus Selesai.");
                    }
                }
            }

            try (PreparedStatement psDetail = conn.prepareStatement(sqlUpdateDetail);
                 PreparedStatement psBarang = conn.prepareStatement(sqlKembalikanStok)) {

                for (SirkulasiDetail d : details) {
                    String kondisiAkhir = (d.getKondisiKembali() == null || d.getKondisiKembali().isBlank())
                            ? "Baik" : d.getKondisiKembali().trim();
                    String catatan = (d.getCatatanLpj() == null || d.getCatatanLpj().trim().isEmpty())
                            ? null : d.getCatatanLpj().trim();

                    psDetail.setString(1, kondisiAkhir);
                    if (catatan == null) {
                        psDetail.setNull(2, Types.VARCHAR);
                    } else {
                        psDetail.setString(2, catatan);
                    }
                    psDetail.setInt(3, d.getIdDetail());
                    psDetail.executeUpdate();

                    // Jika barang tidak hilang, kembalikan unit ke stok dan perbarui kondisi terkini
                    if (!"Hilang".equalsIgnoreCase(kondisiAkhir)) {
                        psBarang.setInt(1, d.getJumlahUnit());
                        psBarang.setString(2, kondisiAkhir);
                        psBarang.setString(3, d.getKodeBarang());
                        psBarang.executeUpdate();
                    }
                }
            }

            try (PreparedStatement psHeader = conn.prepareStatement(sqlUpdateHeader)) {
                psHeader.setString(1, kodeTransaksi);
                psHeader.executeUpdate();
            }

            conn.commit();
        } catch (SQLException | RuntimeException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    ex.addSuppressed(rollbackEx);
                }
            }
            if (ex instanceof SQLException sqlEx) {
                throw sqlEx;
            }
            throw new SQLException("Pengembalian dibatalkan (rollback): " + ex.getMessage(), ex);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignored) {
                }
            }
        }
    }

    public List<SirkulasiLogistik> findAll(String keyword, String jenisFilter, String statusFilter,
            LocalDate dariTanggal, LocalDate sampaiTanggal) throws SQLException {
        List<SirkulasiLogistik> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT s.kode_transaksi, s.id_pengguna, p.nama_lengkap, s.jenis_sirkulasi, "
                + "s.nama_event, s.tgl_pinjam, s.batas_kembali, s.status, "
                + "COUNT(d.id_detail) AS total_jenis, "
                + "COALESCE(SUM(d.jumlah_unit), 0) AS total_unit, "
                + "GROUP_CONCAT(CONCAT(b.nama_barang, ' (', d.jumlah_unit, ')') SEPARATOR ', ') AS ringkasan_barang "
                + "FROM sirkulasi_logistik s "
                + "JOIN pengguna p ON s.id_pengguna = p.id_pengguna "
                + "LEFT JOIN sirkulasi_detail d ON s.kode_transaksi = d.kode_transaksi "
                + "LEFT JOIN barang_logistik b ON d.kode_barang = b.kode_barang "
                + "WHERE (s.kode_transaksi LIKE ? OR s.nama_event LIKE ? OR p.nama_lengkap LIKE ?) ");

        boolean hasJenis = jenisFilter != null && !jenisFilter.isBlank() && !"Semua".equalsIgnoreCase(jenisFilter);
        boolean hasStatus = statusFilter != null && !statusFilter.isBlank() && !"Semua".equalsIgnoreCase(statusFilter);

        if (hasJenis) {
            sql.append("AND s.jenis_sirkulasi = ? ");
        }
        if (hasStatus) {
            sql.append("AND s.status = ? ");
        }
        if (dariTanggal != null) {
            sql.append("AND s.tgl_pinjam >= ? ");
        }
        if (sampaiTanggal != null) {
            sql.append("AND s.tgl_pinjam <= ? ");
        }

        sql.append("GROUP BY s.kode_transaksi, s.id_pengguna, p.nama_lengkap, s.jenis_sirkulasi, "
                + "s.nama_event, s.tgl_pinjam, s.batas_kembali, s.status "
                + "ORDER BY s.tgl_pinjam DESC, s.kode_transaksi DESC");

        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            ps.setString(idx++, pattern);
            ps.setString(idx++, pattern);
            ps.setString(idx++, pattern);
            if (hasJenis) {
                ps.setString(idx++, jenisFilter);
            }
            if (hasStatus) {
                ps.setString(idx++, statusFilter);
            }
            if (dariTanggal != null) {
                ps.setDate(idx++, Date.valueOf(dariTanggal));
            }
            if (sampaiTanggal != null) {
                ps.setDate(idx, Date.valueOf(sampaiTanggal));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapHeaderSummary(rs));
                }
            }
        }
        return list;
    }

    public List<SirkulasiLogistik> findActivePeminjaman(String keyword) throws SQLException {
        return findAll(keyword, null, "Dipinjam", null, null);
    }

    public SirkulasiLogistik findByKodeWithDetails(String kodeTransaksi) throws SQLException {
        String sqlHeader = "SELECT s.kode_transaksi, s.id_pengguna, p.nama_lengkap, s.jenis_sirkulasi, "
                + "s.nama_event, s.tgl_pinjam, s.batas_kembali, s.status "
                + "FROM sirkulasi_logistik s "
                + "JOIN pengguna p ON s.id_pengguna = p.id_pengguna "
                + "WHERE s.kode_transaksi = ?";
        String sqlDetails = "SELECT d.id_detail, d.kode_transaksi, d.kode_barang, b.nama_barang, "
                + "i.nama_instansi, d.jumlah_unit, d.kondisi_awal, d.kondisi_kembali, d.catatan_lpj "
                + "FROM sirkulasi_detail d "
                + "JOIN barang_logistik b ON d.kode_barang = b.kode_barang "
                + "JOIN instansi_mitra i ON b.id_instansi = i.id_instansi "
                + "WHERE d.kode_transaksi = ? ORDER BY d.id_detail ASC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement psH = conn.prepareStatement(sqlHeader)) {
            psH.setString(1, kodeTransaksi);
            try (ResultSet rsH = psH.executeQuery()) {
                if (!rsH.next()) {
                    return null;
                }
                SirkulasiLogistik trx = new SirkulasiLogistik();
                trx.setKodeTransaksi(rsH.getString("kode_transaksi"));
                trx.setIdPengguna(rsH.getInt("id_pengguna"));
                trx.setNamaPengguna(rsH.getString("nama_lengkap"));
                trx.setJenisSirkulasi(rsH.getString("jenis_sirkulasi"));
                trx.setNamaEvent(rsH.getString("nama_event"));
                Date tglPinjam = rsH.getDate("tgl_pinjam");
                trx.setTglPinjam(tglPinjam != null ? tglPinjam.toLocalDate() : null);
                Date batas = rsH.getDate("batas_kembali");
                trx.setBatasKembali(batas != null ? batas.toLocalDate() : null);
                trx.setStatus(rsH.getString("status"));

                List<SirkulasiDetail> details = new ArrayList<>();
                int totalUnit = 0;
                try (PreparedStatement psD = conn.prepareStatement(sqlDetails)) {
                    psD.setString(1, kodeTransaksi);
                    try (ResultSet rsD = psD.executeQuery()) {
                        while (rsD.next()) {
                            SirkulasiDetail d = new SirkulasiDetail();
                            d.setIdDetail(rsD.getInt("id_detail"));
                            d.setKodeTransaksi(rsD.getString("kode_transaksi"));
                            d.setKodeBarang(rsD.getString("kode_barang"));
                            d.setNamaBarang(rsD.getString("nama_barang"));
                            d.setNamaInstansi(rsD.getString("nama_instansi"));
                            d.setJumlahUnit(rsD.getInt("jumlah_unit"));
                            d.setKondisiAwal(rsD.getString("kondisi_awal"));
                            d.setKondisiKembali(rsD.getString("kondisi_kembali"));
                            d.setCatatanLpj(rsD.getString("catatan_lpj"));
                            totalUnit += d.getJumlahUnit();
                            details.add(d);
                        }
                    }
                }
                trx.setDetails(details);
                trx.setTotalJenisBarang(details.size());
                trx.setTotalUnit(totalUnit);
                return trx;
            }
        }
    }

    public DashboardStats getDashboardStats() throws SQLException {
        DashboardStats stats = new DashboardStats();
        String sqlBarang = "SELECT COUNT(*) AS jenis, COALESCE(SUM(jumlah_stok), 0) AS unit, "
                + "SUM(CASE WHEN LOWER(kondisi_terkini) <> 'baik' THEN 1 ELSE 0 END) AS rusak "
                + "FROM barang_logistik";
        String sqlTrx = "SELECT "
                + "SUM(CASE WHEN status = 'Dipinjam' THEN 1 ELSE 0 END) AS dipinjam, "
                + "SUM(CASE WHEN status = 'Selesai' THEN 1 ELSE 0 END) AS selesai "
                + "FROM sirkulasi_logistik";
        String sqlUnitDipinjam = "SELECT COALESCE(SUM(d.jumlah_unit), 0) AS unit_dipinjam "
                + "FROM sirkulasi_detail d "
                + "JOIN sirkulasi_logistik s ON d.kode_transaksi = s.kode_transaksi "
                + "WHERE s.status = 'Dipinjam'";

        try (Connection conn = DatabaseConfig.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(sqlBarang);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.setTotalJenisBarang(rs.getInt("jenis"));
                    stats.setTotalUnitTersedia(rs.getInt("unit"));
                    stats.setBarangKondisiRusak(rs.getInt("rusak"));
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlTrx);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.setTransaksiDipinjam(rs.getInt("dipinjam"));
                    stats.setTransaksiSelesai(rs.getInt("selesai"));
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(sqlUnitDipinjam);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    stats.setTotalUnitSedangDipinjam(rs.getInt("unit_dipinjam"));
                }
            }
        }
        return stats;
    }

    private SirkulasiLogistik mapHeaderSummary(ResultSet rs) throws SQLException {
        SirkulasiLogistik s = new SirkulasiLogistik();
        s.setKodeTransaksi(rs.getString("kode_transaksi"));
        s.setIdPengguna(rs.getInt("id_pengguna"));
        s.setNamaPengguna(rs.getString("nama_lengkap"));
        s.setJenisSirkulasi(rs.getString("jenis_sirkulasi"));
        s.setNamaEvent(rs.getString("nama_event"));
        Date tglPinjam = rs.getDate("tgl_pinjam");
        s.setTglPinjam(tglPinjam != null ? tglPinjam.toLocalDate() : null);
        Date batas = rs.getDate("batas_kembali");
        s.setBatasKembali(batas != null ? batas.toLocalDate() : null);
        s.setStatus(rs.getString("status"));
        s.setTotalJenisBarang(rs.getInt("total_jenis"));
        s.setTotalUnit(rs.getInt("total_unit"));
        s.setRingkasanBarang(rs.getString("ringkasan_barang"));
        return s;
    }
}
