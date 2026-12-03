package com.mycompany.silog.ormawa.view;

import com.mycompany.silog.ormawa.dao.BarangLogistikDAO;
import com.mycompany.silog.ormawa.dao.SirkulasiDAO;
import com.mycompany.silog.ormawa.model.BarangLogistik;
import com.mycompany.silog.ormawa.model.SirkulasiLogistik;
import com.mycompany.silog.ormawa.util.PdfReportUtil;
import com.mycompany.silog.ormawa.util.SessionManager;
import com.mycompany.silog.ormawa.util.UITheme;
import com.mycompany.silog.ormawa.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 * Modul Laporan Logistik & Ekspor PDF (KF-11, KF-12, KF-13, KF-02).
 * - Admin: akses penuh (Bukti Sirkulasi, Laporan Inventaris Murni, Laporan Riwayat).
 * - Petugas: hanya Cetak Bukti Sirkulasi LPJ; tombol laporan khusus Admin dinonaktifkan (setEnabled(false)).
 */
public class PanelLaporan extends JPanel {

    private final SirkulasiDAO sirkulasiDAO = new SirkulasiDAO();
    private final BarangLogistikDAO barangDAO = new BarangLogistikDAO();

    private JTextField txtCari;
    private JComboBox<String> cmbJenis;
    private JComboBox<String> cmbStatus;
    private JTextField txtDariTgl;
    private JTextField txtSampaiTgl;

    private final JLabel lblKpiTotal = new JLabel("0");
    private final JLabel lblKpiDipinjam = new JLabel("0");
    private final JLabel lblKpiSelesai = new JLabel("0");
    private final JLabel lblKpiUnit = new JLabel("0");

    private JTable table;
    private DefaultTableModel tableModel;
    private List<SirkulasiLogistik> currentList = new ArrayList<>();

    private JButton btnBuktiSirkulasi;
    private JButton btnInventarisMurni;
    private JButton btnRiwayatPdf;

    public PanelLaporan() {
        initComponents();
        applyRolePermissions();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 14));
        setBackground(UITheme.BG_CANVAS);
        setBorder(new EmptyBorder(20, 22, 20, 22));

        // Filter & Action Card (3 baris terstruktur rapi agar tidak terpotong di ukuran 1180px)
        JPanel filterCard = UITheme.createCardPanel(14);
        filterCard.setLayout(new GridLayout(3, 1, 0, 8));

        JPanel filterRow1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterRow1.setOpaque(false);

        txtCari = new JTextField(20);
        txtCari.putClientProperty("JTextField.placeholderText", "Cari kode / event / petugas...");
        txtCari.addActionListener(e -> loadData());

        cmbJenis = new JComboBox<>(new String[]{"Semua", "Pakai Internal", "Pinjam Masuk", "Pinjam Keluar"});
        cmbStatus = new JComboBox<>(new String[]{"Semua", "Dipinjam", "Selesai"});

        filterRow1.add(UITheme.createFieldLabel("Cari:"));
        filterRow1.add(txtCari);
        filterRow1.add(UITheme.createFieldLabel("Jenis:"));
        filterRow1.add(cmbJenis);
        filterRow1.add(UITheme.createFieldLabel("Status:"));
        filterRow1.add(cmbStatus);

        JPanel filterRow2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterRow2.setOpaque(false);

        txtDariTgl = new JTextField(10);
        txtDariTgl.putClientProperty("JTextField.placeholderText", "YYYY-MM-DD");
        txtSampaiTgl = new JTextField(10);
        txtSampaiTgl.putClientProperty("JTextField.placeholderText", "YYYY-MM-DD");

        JButton btnFilter = UITheme.createPrimaryButton("Terapkan Filter");
        btnFilter.addActionListener(e -> loadData());

        JButton btnReset = UITheme.createSecondaryButton("Reset Filter");
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            cmbJenis.setSelectedIndex(0);
            cmbStatus.setSelectedIndex(0);
            txtDariTgl.setText("");
            txtSampaiTgl.setText("");
            loadData();
        });

        filterRow2.add(UITheme.createFieldLabel("Periode Dari:"));
        filterRow2.add(txtDariTgl);
        filterRow2.add(UITheme.createFieldLabel("s/d:"));
        filterRow2.add(txtSampaiTgl);
        filterRow2.add(btnFilter);
        filterRow2.add(btnReset);

        // Export PDF Action Bar
        JPanel exportRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        exportRow.setOpaque(false);

        btnBuktiSirkulasi = UITheme.createPrimaryButton("Bukti Sirkulasi LPJ (PDF)");
        btnBuktiSirkulasi.addActionListener(e -> exportBuktiTerpilih());

        btnInventarisMurni = UITheme.createSuccessButton("Inventaris Murni (PDF)");
        btnInventarisMurni.addActionListener(e -> exportInventarisMurni());

        btnRiwayatPdf = UITheme.createWarningButton("Riwayat Sirkulasi (PDF)");
        btnRiwayatPdf.addActionListener(e -> exportRiwayatPdf());

        JButton btnDetail = UITheme.createSecondaryButton("Lihat Rincian");
        btnDetail.addActionListener(e -> bukaDetailTerpilih());

        exportRow.add(btnBuktiSirkulasi);
        exportRow.add(btnInventarisMurni);
        exportRow.add(btnRiwayatPdf);
        exportRow.add(btnDetail);

        filterCard.add(filterRow1);
        filterCard.add(filterRow2);
        filterCard.add(exportRow);

        // KPI Strip
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.add(UITheme.createStatCard("Total Transaksi", lblKpiTotal, "Sesuai filter aktif", UITheme.PRIMARY));
        kpiGrid.add(UITheme.createStatCard("Sedang Dipinjam", lblKpiDipinjam, "Belum dikembalikan", UITheme.WARNING));
        kpiGrid.add(UITheme.createStatCard("Selesai", lblKpiSelesai, "Sudah tuntas & kembali", UITheme.SUCCESS));
        kpiGrid.add(UITheme.createStatCard("Total Unit Disirkulasi", lblKpiUnit, "Akumulasi unit logistik", UITheme.ACCENT_TEAL));

        JPanel topStack = new JPanel(new BorderLayout(0, 14));
        topStack.setOpaque(false);
        topStack.add(filterCard, BorderLayout.NORTH);
        topStack.add(kpiGrid, BorderLayout.SOUTH);

        // Table Card
        JPanel tableCard = UITheme.createCardPanel(16);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.add(UITheme.createSectionTitle("Tabel Riwayat Sirkulasi Logistik"), BorderLayout.NORTH);

        tableModel = new DefaultTableModel(
                new String[]{"Kode Transaksi", "Tanggal", "Jenis", "Nama Event / Kegiatan", "Petugas", "Ringkasan Barang", "Unit", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMinWidth(130);
        table.getColumnModel().getColumn(0).setPreferredWidth(138);
        table.getColumnModel().getColumn(1).setMinWidth(88);
        table.getColumnModel().getColumn(1).setPreferredWidth(92);
        table.getColumnModel().getColumn(2).setMinWidth(108);
        table.getColumnModel().getColumn(2).setPreferredWidth(112);
        table.getColumnModel().getColumn(2).setCellRenderer(new UITheme.BadgeCellRenderer());
        table.getColumnModel().getColumn(3).setPreferredWidth(185);
        table.getColumnModel().getColumn(4).setPreferredWidth(115);
        table.getColumnModel().getColumn(5).setPreferredWidth(185);
        table.getColumnModel().getColumn(6).setMinWidth(48);
        table.getColumnModel().getColumn(6).setMaxWidth(58);
        table.getColumnModel().getColumn(7).setMinWidth(86);
        table.getColumnModel().getColumn(7).setPreferredWidth(90);
        table.getColumnModel().getColumn(7).setCellRenderer(new UITheme.BadgeCellRenderer());

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    bukaDetailTerpilih();
                }
            }
        });

        tableCard.add(UITheme.createStyledScrollPane(table), BorderLayout.CENTER);

        add(topStack, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    /**
     * Menerapkan pembatasan hak akses fitur laporan berdasarkan peran pengguna (KF-02).
     */
    private void applyRolePermissions() {
        boolean isAdmin = SessionManager.isAdmin();
        btnInventarisMurni.setEnabled(isAdmin);
        btnRiwayatPdf.setEnabled(isAdmin);
        if (!isAdmin) {
            btnInventarisMurni.setToolTipText("Hanya dapat diakses oleh Admin (Pengurus Inti)");
            btnRiwayatPdf.setToolTipText("Hanya dapat diakses oleh Admin (Pengurus Inti)");
        }
    }

    public void refreshData() {
        applyRolePermissions();
        loadData();
    }

    private void loadData() {
        LocalDate dari = null;
        LocalDate sampai = null;

        if (!txtDariTgl.getText().trim().isEmpty()) {
            dari = ValidationUtil.parseDate(this, txtDariTgl.getText(), "Tanggal Dari", false);
            if (dari == null) return;
        }
        if (!txtSampaiTgl.getText().trim().isEmpty()) {
            sampai = ValidationUtil.parseDate(this, txtSampaiTgl.getText(), "Tanggal Sampai", false);
            if (sampai == null) return;
        }
        if (!ValidationUtil.validateDateRange(this, dari, sampai)) {
            return;
        }

        tableModel.setRowCount(0);
        try {
            currentList = sirkulasiDAO.findAll(
                    txtCari.getText(),
                    cmbJenis.getSelectedItem().toString(),
                    cmbStatus.getSelectedItem().toString(),
                    dari,
                    sampai);

            int dipinjam = 0;
            int selesai = 0;
            int totalUnit = 0;
            for (SirkulasiLogistik s : currentList) {
                if ("Dipinjam".equalsIgnoreCase(s.getStatus())) dipinjam++;
                else selesai++;
                totalUnit += s.getTotalUnit();

                tableModel.addRow(new Object[]{
                    s.getKodeTransaksi(),
                    s.getTglPinjam() != null ? s.getTglPinjam().toString() : "-",
                    s.getJenisSirkulasi(),
                    s.getNamaEvent(),
                    s.getNamaPengguna(),
                    s.getRingkasanBarang() != null ? s.getRingkasanBarang() : "-",
                    s.getTotalUnit(),
                    s.getStatus()
                });
            }

            lblKpiTotal.setText(String.valueOf(currentList.size()));
            lblKpiDipinjam.setText(String.valueOf(dipinjam));
            lblKpiSelesai.setText(String.valueOf(selesai));
            lblKpiUnit.setText(String.valueOf(totalUnit));
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Kesalahan Database", ex.getMessage());
        }
    }

    private void bukaDetailTerpilih() {
        int row = table.getSelectedRow();
        if (row < 0) {
            ValidationUtil.showWarning(this, "Pilih Transaksi",
                    "Pilih salah satu transaksi pada tabel terlebih dahulu.");
            return;
        }
        String kode = tableModel.getValueAt(row, 0).toString();
        try {
            SirkulasiLogistik trx = sirkulasiDAO.findByKodeWithDetails(kode);
            if (trx != null) {
                new DialogDetailSirkulasi(SwingUtilities.getWindowAncestor(this), trx).setVisible(true);
            }
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Kesalahan Database", ex.getMessage());
        }
    }

    private void exportBuktiTerpilih() {
        int row = table.getSelectedRow();
        if (row < 0) {
            ValidationUtil.showWarning(this, "Pilih Transaksi",
                    "Pilih satu baris transaksi di tabel untuk mencetak Bukti Sirkulasi LPJ.");
            return;
        }
        String kode = tableModel.getValueAt(row, 0).toString();
        try {
            SirkulasiLogistik trx = sirkulasiDAO.findByKodeWithDetails(kode);
            if (trx == null) return;
            File target = choosePdfFile("Bukti_Sirkulasi_" + kode + ".pdf");
            if (target == null) return;
            PdfReportUtil.exportBuktiSirkulasi(trx, target);
            offerOpenPdf(target);
        } catch (Exception ex) {
            ValidationUtil.showError(this, "Gagal Ekspor PDF", ex.getMessage());
        }
    }

    private void exportInventarisMurni() {
        try {
            List<BarangLogistik> murni = barangDAO.findInventarisMurni();
            if (murni.isEmpty()) {
                ValidationUtil.showWarning(this, "Data Kosong",
                        "Belum ada aset inventaris murni (instansi Internal) yang terdaftar.");
                return;
            }
            File target = choosePdfFile("Laporan_Inventaris_Murni_HIMATI_" + LocalDate.now() + ".pdf");
            if (target == null) return;
            PdfReportUtil.exportDaftarInventarisMurni(murni, target);
            offerOpenPdf(target);
        } catch (Exception ex) {
            ValidationUtil.showError(this, "Gagal Ekspor PDF", ex.getMessage());
        }
    }

    private void exportRiwayatPdf() {
        if (currentList.isEmpty()) {
            ValidationUtil.showWarning(this, "Data Kosong",
                    "Tidak ada data riwayat sirkulasi pada filter saat ini untuk diekspor.");
            return;
        }
        try {
            String filterInfo = String.format("Jenis=%s, Status=%s, Periode=%s s/d %s",
                    cmbJenis.getSelectedItem(),
                    cmbStatus.getSelectedItem(),
                    txtDariTgl.getText().isBlank() ? "Awal" : txtDariTgl.getText().trim(),
                    txtSampaiTgl.getText().isBlank() ? "Sekarang" : txtSampaiTgl.getText().trim());
            File target = choosePdfFile("Laporan_Riwayat_Sirkulasi_" + LocalDate.now() + ".pdf");
            if (target == null) return;
            PdfReportUtil.exportRiwayatPeminjaman(currentList, filterInfo, target);
            offerOpenPdf(target);
        } catch (Exception ex) {
            ValidationUtil.showError(this, "Gagal Ekspor PDF", ex.getMessage());
        }
    }

    private File choosePdfFile(String defaultName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Laporan PDF");
        chooser.setSelectedFile(new File(defaultName));
        chooser.setFileFilter(new FileNameExtensionFilter("Dokumen PDF (*.pdf)", "pdf"));
        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getAbsolutePath() + ".pdf");
        }
        return file;
    }

    private void offerOpenPdf(File file) {
        if (ValidationUtil.showConfirm(this, "Laporan PDF Berhasil Dibuat",
                "Berkas PDF berhasil disimpan ke:\n" + file.getAbsolutePath()
                + "\n\nApakah Anda ingin membuka berkas PDF sekarang?")) {
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(file);
                }
            } catch (Exception ex) {
                ValidationUtil.showWarning(this, "Info",
                        "File berhasil disimpan, namun aplikasi PDF viewer gagal dibuka otomatis: " + ex.getMessage());
            }
        }
    }
}
