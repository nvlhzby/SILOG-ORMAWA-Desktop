package com.mycompany.silog.ormawa.view;

import com.mycompany.silog.ormawa.dao.BarangLogistikDAO;
import com.mycompany.silog.ormawa.dao.SirkulasiDAO;
import com.mycompany.silog.ormawa.model.BarangLogistik;
import com.mycompany.silog.ormawa.model.SirkulasiDetail;
import com.mycompany.silog.ormawa.model.SirkulasiLogistik;
import com.mycompany.silog.ormawa.util.SessionManager;
import com.mycompany.silog.ormawa.util.UITheme;
import com.mycompany.silog.ormawa.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Modul Transaksi Master-Detail Peminjaman / Sirkulasi Logistik (KF-08, KF-09, KNF-04).
 * Menyimpan header (sirkulasi_logistik), detail (sirkulasi_detail), serta pengurangan
 * stok (barang_logistik) sekaligus menggunakan transaksi commit & rollback.
 */
public class PanelPeminjaman extends JPanel {

    private final BarangLogistikDAO barangDAO = new BarangLogistikDAO();
    private final SirkulasiDAO sirkulasiDAO = new SirkulasiDAO();

    // Header Fields
    private JTextField txtKodeTransaksi;
    private JComboBox<String> cmbJenisSirkulasi;
    private JTextField txtNamaEvent;
    private JTextField txtTglPinjam;
    private JTextField txtBatasKembali;
    private JTextField txtPetugas;

    // Add-Item Fields
    private JComboBox<BarangLogistik> cmbBarang;
    private JLabel lblInfoStok;
    private JTextField txtJumlahUnit;
    private JComboBox<String> cmbKondisiAwal;

    // Detail Cart Table & Summary
    private JTable tableDetail;
    private DefaultTableModel detailModel;
    private final List<SirkulasiDetail> keranjang = new ArrayList<>();
    private JLabel lblRingkasanTotal;

    public PanelPeminjaman() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 14));
        setBackground(UITheme.BG_CANVAS);
        setBorder(new EmptyBorder(20, 22, 20, 22));

        // Bagian Atas: 2 Kartu Berdampingan (Header + Tambah Barang)
        JPanel topGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        topGrid.setOpaque(false);
        topGrid.add(buildHeaderCard());
        topGrid.add(buildAddItemCard());

        // Bagian Tengah: Tabel Rincian Barang yang Dipinjam
        JPanel cartCard = UITheme.createCardPanel(16);
        cartCard.setLayout(new BorderLayout(0, 10));

        JPanel cartHeader = new JPanel(new BorderLayout());
        cartHeader.setOpaque(false);
        cartHeader.add(UITheme.createSectionTitle("Daftar Rincian Barang yang Dipinjam"), BorderLayout.WEST);

        JButton btnHapusBaris = UITheme.createDangerButton("Hapus Baris Terpilih");
        btnHapusBaris.addActionListener(e -> hapusItemTerpilih());
        cartHeader.add(btnHapusBaris, BorderLayout.EAST);

        detailModel = new DefaultTableModel(
                new String[]{"No", "Kode Barang", "Nama Barang", "Pemilik / Instansi", "Jumlah Unit", "Kondisi Awal"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableDetail = new JTable(detailModel);
        UITheme.styleTable(tableDetail);
        tableDetail.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableDetail.getColumnModel().getColumn(0).setMaxWidth(55);
        tableDetail.getColumnModel().getColumn(1).setPreferredWidth(100);
        tableDetail.getColumnModel().getColumn(2).setPreferredWidth(230);
        tableDetail.getColumnModel().getColumn(4).setPreferredWidth(100);
        tableDetail.getColumnModel().getColumn(5).setCellRenderer(new UITheme.BadgeCellRenderer());

        // Footer Kalkulasi Total & Tombol Simpan Transaksi
        JPanel footerBar = new JPanel(new BorderLayout(12, 0));
        footerBar.setOpaque(false);
        footerBar.setBorder(new EmptyBorder(8, 0, 0, 0));

        lblRingkasanTotal = new JLabel("Total Rincian: 0 Jenis Barang  |  Total Unit Fisik: 0 Unit");
        lblRingkasanTotal.setFont(UITheme.FONT_SECTION);
        lblRingkasanTotal.setForeground(UITheme.PRIMARY_DARK);
        footerBar.add(lblRingkasanTotal, BorderLayout.WEST);

        JPanel actionBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBtns.setOpaque(false);
        JButton btnReset = UITheme.createSecondaryButton("Batal / Reset Form");
        btnReset.addActionListener(e -> resetForm());

        JButton btnSimpan = UITheme.createPrimaryButton("Simpan Transaksi (Commit)");
        btnSimpan.addActionListener(e -> simpanTransaksi());

        actionBtns.add(btnReset);
        actionBtns.add(btnSimpan);
        footerBar.add(actionBtns, BorderLayout.EAST);

        cartCard.add(cartHeader, BorderLayout.NORTH);
        cartCard.add(UITheme.createStyledScrollPane(tableDetail), BorderLayout.CENTER);
        cartCard.add(footerBar, BorderLayout.SOUTH);

        add(topGrid, BorderLayout.NORTH);
        add(cartCard, BorderLayout.CENTER);
    }

    private JPanel buildHeaderCard() {
        JPanel card = UITheme.createCardPanel(16);
        card.setLayout(new BorderLayout(0, 10));
        card.add(UITheme.createSectionTitle("1. Data Header Sirkulasi & Acara"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 4, 4, 4);

        // Row 0: Kode Transaksi & Jenis Sirkulasi
        g.gridx = 0; g.gridy = 0; g.weightx = 0.5;
        form.add(UITheme.createFieldLabel("Kode Transaksi (Otomatis)"), g);
        g.gridx = 1;
        form.add(UITheme.createFieldLabel("Jenis Sirkulasi *"), g);

        g.gridx = 0; g.gridy = 1;
        txtKodeTransaksi = new JTextField();
        txtKodeTransaksi.setEditable(false);
        form.add(txtKodeTransaksi, g);

        g.gridx = 1;
        cmbJenisSirkulasi = new JComboBox<>(new String[]{"Pakai Internal", "Pinjam Masuk", "Pinjam Keluar"});
        form.add(cmbJenisSirkulasi, g);

        // Row 2: Nama Event
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2;
        form.add(UITheme.createFieldLabel("Nama Event / Kepanitiaan *"), g);
        g.gridy = 3;
        txtNamaEvent = new JTextField();
        txtNamaEvent.putClientProperty("JTextField.placeholderText", "Misal: Seminar Nasional IT Fest 2026");
        form.add(txtNamaEvent, g);

        // Row 4: Tgl Pinjam & Batas Kembali
        g.gridwidth = 1;
        g.gridx = 0; g.gridy = 4;
        form.add(UITheme.createFieldLabel("Tanggal Pinjam * (YYYY-MM-DD)"), g);
        g.gridx = 1;
        form.add(UITheme.createFieldLabel("Batas Kembali (YYYY-MM-DD)"), g);

        g.gridx = 0; g.gridy = 5;
        txtTglPinjam = new JTextField();
        form.add(txtTglPinjam, g);

        g.gridx = 1;
        txtBatasKembali = new JTextField();
        form.add(txtBatasKembali, g);

        // Row 6: Petugas aktif
        g.gridx = 0; g.gridy = 6; g.gridwidth = 2;
        form.add(UITheme.createFieldLabel("Petugas Pencatat"), g);
        g.gridy = 7;
        txtPetugas = new JTextField();
        txtPetugas.setEditable(false);
        txtPetugas.setEnabled(false);
        form.add(txtPetugas, g);

        card.add(form, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildAddItemCard() {
        JPanel card = UITheme.createCardPanel(16);
        card.setLayout(new BorderLayout(0, 10));
        card.add(UITheme.createSectionTitle("2. Tambah Rincian Barang"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 4, 4, 4);

        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; g.weightx = 1.0;
        form.add(UITheme.createFieldLabel("Pilih Barang Logistik *"), g);

        g.gridy = 1;
        cmbBarang = new JComboBox<>();
        cmbBarang.addActionListener(e -> updateInfoBarangTerpilih());
        form.add(cmbBarang, g);

        g.gridy = 2;
        lblInfoStok = new JLabel("Info: Pilih barang untuk melihat pemilik dan ketersediaan stok.");
        lblInfoStok.setFont(UITheme.FONT_SMALL);
        lblInfoStok.setForeground(UITheme.TEXT_SECONDARY);
        form.add(lblInfoStok, g);

        g.gridwidth = 1;
        g.gridx = 0; g.gridy = 3; g.weightx = 0.45;
        form.add(UITheme.createFieldLabel("Jumlah Unit * (minimal 1)"), g);
        g.gridx = 1; g.weightx = 0.55;
        form.add(UITheme.createFieldLabel("Kondisi Fisik Awal *"), g);

        g.gridx = 0; g.gridy = 4;
        txtJumlahUnit = new JTextField("1");
        form.add(txtJumlahUnit, g);

        g.gridx = 1;
        cmbKondisiAwal = new JComboBox<>(new String[]{"Baik", "Rusak Ringan"});
        form.add(cmbKondisiAwal, g);

        g.gridx = 0; g.gridy = 5; g.gridwidth = 2; g.insets = new Insets(14, 4, 4, 4);
        JButton btnTambah = UITheme.createSuccessButton("+ Tambah Barang ke Rincian");
        btnTambah.addActionListener(e -> tambahKeRincian());
        form.add(btnTambah, g);

        g.gridy = 6; g.weighty = 1.0; g.fill = GridBagConstraints.BOTH;
        form.add(new JPanel() {{ setOpaque(false); }}, g);

        card.add(form, BorderLayout.CENTER);
        return card;
    }

    public void refreshData() {
        loadBarangCombo();
        if (txtTglPinjam.getText().isBlank()) {
            txtTglPinjam.setText(LocalDate.now().toString());
        }
        if (txtBatasKembali.getText().isBlank()) {
            txtBatasKembali.setText(LocalDate.now().plusDays(3).toString());
        }
        if (SessionManager.isLoggedIn()) {
            txtPetugas.setText(SessionManager.getCurrentUser().toString());
        }
        refreshKodeTransaksi();
    }

    private void refreshKodeTransaksi() {
        try {
            LocalDate tgl = LocalDate.now();
            try {
                if (!txtTglPinjam.getText().isBlank()) {
                    tgl = LocalDate.parse(txtTglPinjam.getText().trim(), ValidationUtil.DATE_FORMATTER);
                }
            } catch (Exception ignored) {
            }
            txtKodeTransaksi.setText(sirkulasiDAO.generateKodeTransaksi(tgl));
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Kesalahan Database",
                    "Gagal membuat kode transaksi otomatis: " + ex.getMessage());
        }
    }

    private void loadBarangCombo() {
        cmbBarang.removeAllItems();
        try {
            List<BarangLogistik> list = barangDAO.findAll("", null, null);
            for (BarangLogistik b : list) {
                cmbBarang.addItem(b);
            }
            updateInfoBarangTerpilih();
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Kesalahan Database",
                    "Gagal memuat daftar barang: " + ex.getMessage());
        }
    }

    private void updateInfoBarangTerpilih() {
        BarangLogistik b = (BarangLogistik) cmbBarang.getSelectedItem();
        if (b == null) {
            lblInfoStok.setText("Belum ada data barang logistik.");
            return;
        }
        int sudahDiKeranjang = getJumlahDiKeranjang(b.getKodeBarang());
        int sisa = Math.max(0, b.getJumlahStok() - sudahDiKeranjang);
        lblInfoStok.setText(String.format(
                "<html>Pemilik: %s (%s)<br>Stok DB: %d  •  Sisa dapat dipilih: %d  •  Kondisi: %s</html>",
                b.getNamaInstansi(), b.getJenisInstansi(), b.getJumlahStok(), sisa, b.getKondisiTerkini()));
    }

    private int getJumlahDiKeranjang(String kodeBarang) {
        return keranjang.stream()
                .filter(d -> d.getKodeBarang().equals(kodeBarang))
                .mapToInt(SirkulasiDetail::getJumlahUnit)
                .sum();
    }

    private void tambahKeRincian() {
        BarangLogistik selected = (BarangLogistik) cmbBarang.getSelectedItem();
        if (selected == null) {
            ValidationUtil.showWarning(this, "Barang Kosong", "Pilih barang logistik terlebih dahulu.");
            return;
        }
        Integer qty = ValidationUtil.parseIntegerMin(this, txtJumlahUnit.getText(), "Jumlah Unit", 1);
        if (qty == null) {
            txtJumlahUnit.requestFocus();
            return;
        }

        int totalDiminta = getJumlahDiKeranjang(selected.getKodeBarang()) + qty;
        if (totalDiminta > selected.getJumlahStok()) {
            ValidationUtil.showError(this, "Stok Tidak Mencukupi",
                    String.format("Stok tersedia untuk \"%s\" hanya %d unit (sudah di rincian: %d, diminta tambahan: %d).",
                            selected.getNamaBarang(), selected.getJumlahStok(),
                            getJumlahDiKeranjang(selected.getKodeBarang()), qty));
            return;
        }

        String kondisiAwal = cmbKondisiAwal.getSelectedItem().toString();
        // Gabungkan jika barang dan kondisi awal sudah ada di keranjang
        boolean merged = false;
        for (SirkulasiDetail d : keranjang) {
            if (d.getKodeBarang().equals(selected.getKodeBarang())
                    && d.getKondisiAwal().equals(kondisiAwal)) {
                d.setJumlahUnit(d.getJumlahUnit() + qty);
                merged = true;
                break;
            }
        }
        if (!merged) {
            keranjang.add(new SirkulasiDetail(
                    selected.getKodeBarang(),
                    selected.getNamaBarang(),
                    selected.getNamaInstansi(),
                    qty,
                    kondisiAwal
            ));
        }

        txtJumlahUnit.setText("1");
        refreshKeranjangTable();
        updateInfoBarangTerpilih();
    }

    private void hapusItemTerpilih() {
        int row = tableDetail.getSelectedRow();
        if (row < 0) {
            ValidationUtil.showWarning(this, "Pilih Baris", "Pilih barang pada tabel rincian yang akan dihapus.");
            return;
        }
        keranjang.remove(row);
        refreshKeranjangTable();
        updateInfoBarangTerpilih();
    }

    private void refreshKeranjangTable() {
        detailModel.setRowCount(0);
        int no = 1;
        int totalUnit = 0;
        for (SirkulasiDetail d : keranjang) {
            detailModel.addRow(new Object[]{
                no++,
                d.getKodeBarang(),
                d.getNamaBarang(),
                d.getNamaInstansi(),
                d.getJumlahUnit() + " Unit",
                d.getKondisiAwal()
            });
            totalUnit += d.getJumlahUnit();
        }
        lblRingkasanTotal.setText(String.format(
                "Total Rincian: %d Jenis Barang  |  Total Unit Fisik: %d Unit",
                keranjang.size(), totalUnit));
    }

    private void simpanTransaksi() {
        if (!ValidationUtil.requireNotBlank(this, txtNamaEvent.getText(), "Nama Event / Kepanitiaan")) {
            txtNamaEvent.requestFocus();
            return;
        }
        LocalDate tglPinjam = ValidationUtil.parseDate(this, txtTglPinjam.getText(), "Tanggal Pinjam", true);
        if (tglPinjam == null) {
            txtTglPinjam.requestFocus();
            return;
        }
        LocalDate batasKembali = null;
        if (!txtBatasKembali.getText().trim().isEmpty()) {
            batasKembali = ValidationUtil.parseDate(this, txtBatasKembali.getText(), "Batas Kembali", false);
            if (batasKembali == null) {
                txtBatasKembali.requestFocus();
                return;
            }
        }
        if (!ValidationUtil.validateDateRange(this, tglPinjam, batasKembali)) {
            txtBatasKembali.requestFocus();
            return;
        }
        if (keranjang.isEmpty()) {
            ValidationUtil.showError(this, "Rincian Barang Kosong",
                    "Tabel rincian barang masih kosong. Tambahkan minimal 1 barang sebelum menyimpan transaksi.");
            return;
        }

        try {
            String kodeTrx = sirkulasiDAO.generateKodeTransaksi(tglPinjam);
            txtKodeTransaksi.setText(kodeTrx);

            SirkulasiLogistik header = new SirkulasiLogistik();
            header.setKodeTransaksi(kodeTrx);
            header.setIdPengguna(SessionManager.getCurrentUser().getIdPengguna());
            header.setJenisSirkulasi(cmbJenisSirkulasi.getSelectedItem().toString());
            header.setNamaEvent(txtNamaEvent.getText().trim());
            header.setTglPinjam(tglPinjam);
            header.setBatasKembali(batasKembali);
            header.setStatus("Dipinjam");

            sirkulasiDAO.simpanTransaksiPeminjaman(header, keranjang);

            boolean cetak = ValidationUtil.showConfirm(this, "Transaksi Berhasil Disimpan",
                    "Transaksi " + kodeTrx + " berhasil disimpan dan stok barang telah dikurangi otomatis.\n\n"
                    + "Apakah Anda ingin membuka Detail & Cetak Bukti Sirkulasi LPJ (PDF) sekarang?");
            resetForm();
            if (cetak) {
                SirkulasiLogistik saved = sirkulasiDAO.findByKodeWithDetails(kodeTrx);
                if (saved != null) {
                    new DialogDetailSirkulasi(SwingUtilities.getWindowAncestor(this), saved).setVisible(true);
                }
            }
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Transaksi Dibatalkan (Rollback)",
                    "Gagal menyimpan transaksi sirkulasi. Seluruh perubahan dibatalkan secara otomatis:\n" + ex.getMessage());
            loadBarangCombo();
        }
    }

    private void resetForm() {
        txtNamaEvent.setText("");
        cmbJenisSirkulasi.setSelectedIndex(0);
        txtTglPinjam.setText(LocalDate.now().toString());
        txtBatasKembali.setText(LocalDate.now().plusDays(3).toString());
        txtJumlahUnit.setText("1");
        cmbKondisiAwal.setSelectedIndex(0);
        keranjang.clear();
        refreshKeranjangTable();
        refreshData();
    }
}
