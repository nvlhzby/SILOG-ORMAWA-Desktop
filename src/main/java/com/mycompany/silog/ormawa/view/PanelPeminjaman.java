package com.mycompany.silog.ormawa.view;

import com.mycompany.silog.ormawa.dao.BarangLogistikDAO;
import com.mycompany.silog.ormawa.dao.InstansiMitraDAO;
import com.mycompany.silog.ormawa.dao.SirkulasiDAO;
import com.mycompany.silog.ormawa.model.BarangLogistik;
import com.mycompany.silog.ormawa.model.InstansiMitra;
import com.mycompany.silog.ormawa.model.SirkulasiDetail;
import com.mycompany.silog.ormawa.model.SirkulasiLogistik;
import com.mycompany.silog.ormawa.util.SessionManager;
import com.mycompany.silog.ormawa.util.UITheme;
import com.mycompany.silog.ormawa.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.Color;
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
 *
 * Mendukung pemilahan otomatis berdasarkan jenis sirkulasi:
 * - Pakai Internal : aset milik internal HIMA TI untuk kegiatan internal.
 * - Pinjam Masuk   : HIMA TI meminjam barang dari instansi eksternal (TU, Lab, Fakultas, dll.).
 * - Pinjam Keluar  : instansi/organisasi lain meminjam aset milik internal HIMA TI.
 */
public class PanelPeminjaman extends JPanel {

    private final BarangLogistikDAO barangDAO = new BarangLogistikDAO();
    private final InstansiMitraDAO instansiDAO = new InstansiMitraDAO();
    private final SirkulasiDAO sirkulasiDAO = new SirkulasiDAO();

    // Header Fields
    private JTextField txtKodeTransaksi;
    private JComboBox<String> cmbJenisSirkulasi;
    private JLabel lblKetJenis;
    private JTextField txtNamaEvent;
    private JTextField txtTglPinjam;
    private JTextField txtBatasKembali;
    private JTextField txtPetugas;

    // Add-Item Fields
    private JLabel lblInstansiFilter;
    private JComboBox<InstansiMitra> cmbFilterInstansi;
    private JButton btnTambahBarangCepat;
    private JComboBox<BarangLogistik> cmbBarang;
    private JLabel lblInfoStok;
    private JTextField txtJumlahUnit;
    private JComboBox<String> cmbKondisiAwal;

    // Detail Cart Table & Summary
    private JTable tableDetail;
    private DefaultTableModel detailModel;
    private final List<SirkulasiDetail> keranjang = new ArrayList<>();
    private JLabel lblRingkasanTotal;

    private String lastJenisSirkulasi = "Pakai Internal";
    private boolean updatingCombos = false;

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
        tableDetail.getColumnModel().getColumn(5).setMinWidth(105);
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
        g.insets = new Insets(3, 4, 3, 4);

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
        cmbJenisSirkulasi.addActionListener(e -> onJenisSirkulasiChanged());
        form.add(cmbJenisSirkulasi, g);

        // Keterangan dinamis jenis sirkulasi
        g.gridx = 0; g.gridy = 2; g.gridwidth = 2; g.insets = new Insets(0, 4, 6, 4);
        lblKetJenis = new JLabel("Mode: Pemakaian aset inventaris milik internal HIMA TI.");
        lblKetJenis.setFont(UITheme.FONT_SMALL);
        lblKetJenis.setForeground(UITheme.PRIMARY_DARK);
        form.add(lblKetJenis, g);

        // Row 3: Nama Event
        g.insets = new Insets(3, 4, 3, 4);
        g.gridx = 0; g.gridy = 3; g.gridwidth = 2;
        form.add(UITheme.createFieldLabel("Nama Event / Kepanitiaan *"), g);
        g.gridy = 4;
        txtNamaEvent = new JTextField();
        txtNamaEvent.putClientProperty("JTextField.placeholderText", "Misal: Seminar Nasional IT Fest 2026");
        form.add(txtNamaEvent, g);

        // Row 5: Tgl Pinjam & Batas Kembali
        g.gridwidth = 1;
        g.gridx = 0; g.gridy = 5;
        form.add(UITheme.createFieldLabel("Tanggal Pinjam * (YYYY-MM-DD)"), g);
        g.gridx = 1;
        form.add(UITheme.createFieldLabel("Batas Kembali (YYYY-MM-DD)"), g);

        g.gridx = 0; g.gridy = 6;
        txtTglPinjam = new JTextField();
        form.add(txtTglPinjam, g);

        g.gridx = 1;
        txtBatasKembali = new JTextField();
        form.add(txtBatasKembali, g);

        // Row 7: Petugas aktif
        g.gridx = 0; g.gridy = 7; g.gridwidth = 2;
        form.add(UITheme.createFieldLabel("Petugas Pencatat"), g);
        g.gridy = 8;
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

        JPanel cardTop = new JPanel(new BorderLayout(8, 0));
        cardTop.setOpaque(false);
        cardTop.add(UITheme.createSectionTitle("2. Tambah Rincian Barang"), BorderLayout.WEST);

        btnTambahBarangCepat = UITheme.createStyledButton("+ Barang Baru",
                new Color(239, 246, 255), UITheme.PRIMARY_DARK, new Color(191, 219, 254));
        btnTambahBarangCepat.setFont(UITheme.FONT_SMALL);
        btnTambahBarangCepat.addActionListener(e -> bukaDialogTambahBarangCepat());
        cardTop.add(btnTambahBarangCepat, BorderLayout.EAST);

        card.add(cardTop, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(3, 4, 3, 4);

        // Filter Instansi Pemilik (otomatis menyesuaikan Jenis Sirkulasi)
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; g.weightx = 1.0;
        lblInstansiFilter = UITheme.createFieldLabel("Filter Instansi Pemilik (Internal HIMA TI)");
        form.add(lblInstansiFilter, g);

        g.gridy = 1;
        cmbFilterInstansi = new JComboBox<>();
        cmbFilterInstansi.addActionListener(e -> {
            if (!updatingCombos) {
                loadBarangCombo(null);
            }
        });
        form.add(cmbFilterInstansi, g);

        // Pilihan Barang Logistik terfilter
        g.gridy = 2;
        form.add(UITheme.createFieldLabel("Pilih Barang Logistik *"), g);

        g.gridy = 3;
        cmbBarang = new JComboBox<>();
        cmbBarang.addActionListener(e -> {
            if (!updatingCombos) {
                updateInfoBarangTerpilih();
            }
        });
        form.add(cmbBarang, g);

        g.gridy = 4; g.insets = new Insets(2, 4, 6, 4);
        lblInfoStok = new JLabel("Info: Pilih barang untuk melihat pemilik dan ketersediaan stok.");
        lblInfoStok.setFont(UITheme.FONT_SMALL);
        lblInfoStok.setForeground(UITheme.TEXT_SECONDARY);
        form.add(lblInfoStok, g);

        g.insets = new Insets(3, 4, 3, 4);
        g.gridwidth = 1;
        g.gridx = 0; g.gridy = 5; g.weightx = 0.45;
        form.add(UITheme.createFieldLabel("Jumlah Unit * (minimal 1)"), g);
        g.gridx = 1; g.weightx = 0.55;
        form.add(UITheme.createFieldLabel("Kondisi Fisik Awal *"), g);

        g.gridx = 0; g.gridy = 6;
        txtJumlahUnit = new JTextField("1");
        form.add(txtJumlahUnit, g);

        g.gridx = 1;
        cmbKondisiAwal = new JComboBox<>(new String[]{"Baik", "Rusak Ringan"});
        form.add(cmbKondisiAwal, g);

        g.gridx = 0; g.gridy = 7; g.gridwidth = 2; g.insets = new Insets(12, 4, 4, 4);
        JButton btnTambah = UITheme.createSuccessButton("+ Tambah Barang ke Rincian");
        btnTambah.addActionListener(e -> tambahKeRincian());
        form.add(btnTambah, g);

        g.gridy = 8; g.weighty = 1.0; g.fill = GridBagConstraints.BOTH;
        form.add(new JPanel() {{ setOpaque(false); }}, g);

        card.add(form, BorderLayout.CENTER);
        return card;
    }

    /**
     * Menentukan jenis instansi pemilik barang berdasarkan jenis sirkulasi:
     * - Pinjam Masuk  -> 'Eksternal' (HIMA TI meminjam dari instansi luar)
     * - Lainnya       -> 'Internal'  (aset milik internal HIMA TI)
     */
    private String resolveJenisInstansiTarget() {
        String jenis = cmbJenisSirkulasi.getSelectedItem() != null
                ? cmbJenisSirkulasi.getSelectedItem().toString() : "Pakai Internal";
        return "Pinjam Masuk".equalsIgnoreCase(jenis) ? "Eksternal" : "Internal";
    }

    private void onJenisSirkulasiChanged() {
        if (updatingCombos) return;

        String selectedJenis = cmbJenisSirkulasi.getSelectedItem() != null
                ? cmbJenisSirkulasi.getSelectedItem().toString() : "Pakai Internal";
        boolean prevWasEksternal = "Pinjam Masuk".equalsIgnoreCase(lastJenisSirkulasi);
        boolean nowIsEksternal = "Pinjam Masuk".equalsIgnoreCase(selectedJenis);

        if (!keranjang.isEmpty() && prevWasEksternal != nowIsEksternal) {
            boolean ok = ValidationUtil.showConfirm(this, "Ubah Jenis Sirkulasi?",
                    "Mengubah jenis sirkulasi antara Internal dan Pinjam Masuk (Eksternal) akan mengosongkan daftar rincian barang saat ini.\nLanjutkan?");
            if (!ok) {
                updatingCombos = true;
                cmbJenisSirkulasi.setSelectedItem(lastJenisSirkulasi);
                updatingCombos = false;
                return;
            }
            keranjang.clear();
            refreshKeranjangTable();
        }

        lastJenisSirkulasi = selectedJenis;
        applyJenisSirkulasiMode();
        loadInstansiAndBarang(null);
    }

    private void applyJenisSirkulasiMode() {
        String jenis = cmbJenisSirkulasi.getSelectedItem() != null
                ? cmbJenisSirkulasi.getSelectedItem().toString() : "Pakai Internal";

        switch (jenis) {
            case "Pinjam Masuk" -> {
                lblKetJenis.setText("Mode Pinjam Masuk: HIMA TI meminjam barang dari instansi eksternal.");
                lblKetJenis.setForeground(UITheme.WARNING);
                lblInstansiFilter.setText("Asal Instansi Pemberi Pinjaman (Eksternal)");
                txtNamaEvent.putClientProperty("JTextField.placeholderText",
                        "Misal: Workshop Robotika HIMA TI 2026");
                btnTambahBarangCepat.setText("+ Barang Eksternal");
            }
            case "Pinjam Keluar" -> {
                lblKetJenis.setText("Mode Pinjam Keluar: Instansi/organisasi lain meminjam aset HIMA TI.");
                lblKetJenis.setForeground(UITheme.DANGER);
                lblInstansiFilter.setText("Filter Unit Pemilik Aset (Internal HIMA TI)");
                txtNamaEvent.putClientProperty("JTextField.placeholderText",
                        "Misal: Seminar Nasional — Peminjam: BEM FKOM");
                btnTambahBarangCepat.setText("+ Barang Internal");
            }
            default -> {
                lblKetJenis.setText("Mode Pakai Internal: Pemakaian aset inventaris milik internal HIMA TI.");
                lblKetJenis.setForeground(UITheme.PRIMARY_DARK);
                lblInstansiFilter.setText("Filter Unit Pemilik Aset (Internal HIMA TI)");
                txtNamaEvent.putClientProperty("JTextField.placeholderText",
                        "Misal: Musyawarah Mahasiswa HIMA TI 2026");
                btnTambahBarangCepat.setText("+ Barang Internal");
            }
        }

        // Hak akses pendaftaran barang baru hanya untuk Admin (KF-02)
        boolean isAdmin = SessionManager.isAdmin();
        btnTambahBarangCepat.setEnabled(isAdmin);
        btnTambahBarangCepat.setToolTipText(isAdmin
                ? "Daftarkan barang baru langsung ke Master Barang Logistik"
                : "Hanya Admin (Pengurus Inti) yang dapat mendaftarkan master barang baru");
    }

    public void refreshData() {
        applyJenisSirkulasiMode();
        loadInstansiAndBarang(null);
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

    private void loadInstansiAndBarang(String selectKodeBarang) {
        updatingCombos = true;
        try {
            String targetJenis = resolveJenisInstansiTarget();
            cmbFilterInstansi.removeAllItems();
            String labelSemua = "Eksternal".equalsIgnoreCase(targetJenis)
                    ? "Semua Instansi Eksternal"
                    : "Semua Unit Internal (HIMA TI)";
            cmbFilterInstansi.addItem(new InstansiMitra(0, labelSemua, "", ""));

            for (InstansiMitra inst : instansiDAO.findAll("", targetJenis)) {
                cmbFilterInstansi.addItem(inst);
            }
            cmbFilterInstansi.setSelectedIndex(0);
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Kesalahan Database",
                    "Gagal memuat daftar instansi: " + ex.getMessage());
        } finally {
            updatingCombos = false;
        }
        loadBarangCombo(selectKodeBarang);
    }

    private void loadBarangCombo(String selectKodeBarang) {
        updatingCombos = true;
        try {
            cmbBarang.removeAllItems();
            String targetJenis = resolveJenisInstansiTarget();
            InstansiMitra selectedInst = (InstansiMitra) cmbFilterInstansi.getSelectedItem();
            Integer instId = (selectedInst != null && selectedInst.getIdInstansi() > 0)
                    ? selectedInst.getIdInstansi() : null;

            List<BarangLogistik> list = barangDAO.findByJenisAndInstansi(targetJenis, instId);
            for (BarangLogistik b : list) {
                cmbBarang.addItem(b);
                if (selectKodeBarang != null && selectKodeBarang.equalsIgnoreCase(b.getKodeBarang())) {
                    cmbBarang.setSelectedItem(b);
                }
            }
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Kesalahan Database",
                    "Gagal memuat daftar barang: " + ex.getMessage());
        } finally {
            updatingCombos = false;
        }
        updateInfoBarangTerpilih();
    }

    private void bukaDialogTambahBarangCepat() {
        String targetJenis = resolveJenisInstansiTarget();
        InstansiMitra selectedInst = (InstansiMitra) cmbFilterInstansi.getSelectedItem();
        Integer preselectId = (selectedInst != null && selectedInst.getIdInstansi() > 0)
                ? selectedInst.getIdInstansi() : null;

        DialogTambahBarangCepat dlg = new DialogTambahBarangCepat(
                SwingUtilities.getWindowAncestor(this), targetJenis, preselectId);
        dlg.setVisible(true);

        BarangLogistik created = dlg.getCreatedBarang();
        if (created != null) {
            // Pilih instansi pemilik barang baru atau tampilkan semua, lalu auto-pilih barangnya
            loadInstansiAndBarang(created.getKodeBarang());
        }
    }

    private void updateInfoBarangTerpilih() {
        BarangLogistik b = (BarangLogistik) cmbBarang.getSelectedItem();
        if (b == null) {
            String targetJenis = resolveJenisInstansiTarget();
            lblInfoStok.setText("<html>Belum ada barang " + targetJenis + " terdaftar pada filter ini.<br>"
                    + (SessionManager.isAdmin()
                    ? "Klik tombol '+ Barang " + targetJenis + "' di kanan atas untuk mendaftarkan."
                    : "Hubungi Admin (Pengurus Inti) untuk mendaftarkan barang baru.") + "</html>");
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
            ValidationUtil.showWarning(this, "Barang Kosong",
                    "Belum ada barang yang dipilih pada instansi/jenis sirkulasi ini.");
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
            loadBarangCombo(null);
        }
    }

    private void resetForm() {
        updatingCombos = true;
        txtNamaEvent.setText("");
        cmbJenisSirkulasi.setSelectedIndex(0);
        lastJenisSirkulasi = "Pakai Internal";
        txtTglPinjam.setText(LocalDate.now().toString());
        txtBatasKembali.setText(LocalDate.now().plusDays(3).toString());
        txtJumlahUnit.setText("1");
        cmbKondisiAwal.setSelectedIndex(0);
        updatingCombos = false;
        keranjang.clear();
        refreshKeranjangTable();
        refreshData();
    }
}
