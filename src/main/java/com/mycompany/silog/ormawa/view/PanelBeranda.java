package com.mycompany.silog.ormawa.view;

import com.mycompany.silog.ormawa.dao.SirkulasiDAO;
import com.mycompany.silog.ormawa.model.DashboardStats;
import com.mycompany.silog.ormawa.model.SirkulasiLogistik;
import com.mycompany.silog.ormawa.util.SessionManager;
import com.mycompany.silog.ormawa.util.UITheme;
import com.mycompany.silog.ormawa.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Halaman Beranda (Dashboard) menampilkan ringkasan statistik inventaris,
 * pintasan cepat, serta daftar transaksi sirkulasi terakhir dengan pencarian (KF-07).
 */
public class PanelBeranda extends JPanel {

    private final SirkulasiDAO sirkulasiDAO = new SirkulasiDAO();
    private final Consumer<String> navigator;

    private final JLabel lblValJenis = new JLabel("0");
    private final JLabel lblValUnit = new JLabel("0");
    private final JLabel lblValDipinjam = new JLabel("0");
    private final JLabel lblValSelesai = new JLabel("0");
    private final JLabel lblInfoAlert = new JLabel("Memuat ringkasan kondisi logistik...");

    private JTextField txtCari;
    private JTable tableTransaksi;
    private DefaultTableModel tableModel;

    public PanelBeranda(Consumer<String> navigator) {
        this.navigator = navigator;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 16));
        setBackground(UITheme.BG_CANVAS);
        setBorder(new EmptyBorder(20, 22, 20, 22));

        // Baris atas: 4 KPI Stat Cards
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        statsGrid.setOpaque(false);
        statsGrid.add(UITheme.createStatCard("Total Jenis Aset", lblValJenis,
                "Item terdaftar di inventaris", UITheme.PRIMARY));
        statsGrid.add(UITheme.createStatCard("Unit Tersedia", lblValUnit,
                "Total stok siap digunakan", UITheme.ACCENT_TEAL));
        statsGrid.add(UITheme.createStatCard("Sedang Dipinjam", lblValDipinjam,
                "Transaksi aktif belum kembali", UITheme.WARNING));
        statsGrid.add(UITheme.createStatCard("Transaksi Selesai", lblValSelesai,
                "Riwayat sirkulasi tuntas", UITheme.SUCCESS));

        // Baris Quick Actions + Status Alert
        JPanel midStrip = UITheme.createCardPanel(14);
        midStrip.setLayout(new BorderLayout(12, 0));

        lblInfoAlert.setFont(UITheme.FONT_BODY);
        lblInfoAlert.setForeground(UITheme.TEXT_SECONDARY);
        midStrip.add(lblInfoAlert, BorderLayout.CENTER);

        JPanel quickBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        quickBtns.setOpaque(false);

        JButton btnPinjam = UITheme.createPrimaryButton("+ Peminjaman Baru");
        btnPinjam.addActionListener(e -> navigator.accept(FormUtama.CARD_PEMINJAMAN));

        JButton btnKembali = UITheme.createSuccessButton("Proses Pengembalian");
        btnKembali.addActionListener(e -> navigator.accept(FormUtama.CARD_PENGEMBALIAN));

        JButton btnBarang = UITheme.createSecondaryButton("Kelola Barang");
        btnBarang.setEnabled(SessionManager.isAdmin());
        if (!SessionManager.isAdmin()) {
            btnBarang.setToolTipText("Hanya dapat diakses oleh Admin (Pengurus Inti)");
        }
        btnBarang.addActionListener(e -> navigator.accept(FormUtama.CARD_BARANG));

        quickBtns.add(btnPinjam);
        quickBtns.add(btnKembali);
        quickBtns.add(btnBarang);
        midStrip.add(quickBtns, BorderLayout.EAST);

        JPanel topStack = new JPanel(new BorderLayout(0, 14));
        topStack.setOpaque(false);
        topStack.add(statsGrid, BorderLayout.NORTH);
        topStack.add(midStrip, BorderLayout.SOUTH);

        // Tabel Transaksi Terakhir
        JPanel tableCard = UITheme.createCardPanel(16);
        tableCard.setLayout(new BorderLayout(0, 12));

        JPanel tableHeader = new JPanel(new BorderLayout(12, 0));
        tableHeader.setOpaque(false);
        tableHeader.add(UITheme.createSectionTitle("Daftar Transaksi Sirkulasi Terakhir"), BorderLayout.WEST);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchBar.setOpaque(false);
        txtCari = new JTextField(22);
        txtCari.putClientProperty("JTextField.placeholderText", "Cari kode transaksi, event, atau petugas...");
        txtCari.addActionListener(e -> loadTransaksi());

        JButton btnCari = UITheme.createPrimaryButton("Cari");
        btnCari.addActionListener(e -> loadTransaksi());

        JButton btnDetail = UITheme.createSecondaryButton("Lihat Detail");
        btnDetail.addActionListener(e -> bukaDetailTerpilih());

        JButton btnRefresh = UITheme.createSecondaryButton("Muat Ulang");
        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            refreshData();
        });

        searchBar.add(txtCari);
        searchBar.add(btnCari);
        searchBar.add(btnDetail);
        searchBar.add(btnRefresh);
        tableHeader.add(searchBar, BorderLayout.EAST);

        tableModel = new DefaultTableModel(
                new String[]{"Kode Transaksi", "Nama Acara / Event", "Jenis", "Petugas", "Tgl Pinjam", "Total Unit", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableTransaksi = new JTable(tableModel);
        UITheme.styleTable(tableTransaksi);
        tableTransaksi.getColumnModel().getColumn(2).setCellRenderer(new UITheme.BadgeCellRenderer());
        tableTransaksi.getColumnModel().getColumn(6).setCellRenderer(new UITheme.BadgeCellRenderer());
        tableTransaksi.getColumnModel().getColumn(0).setPreferredWidth(145);
        tableTransaksi.getColumnModel().getColumn(1).setPreferredWidth(230);
        tableTransaksi.getColumnModel().getColumn(2).setPreferredWidth(120);
        tableTransaksi.getColumnModel().getColumn(5).setPreferredWidth(90);
        tableTransaksi.getColumnModel().getColumn(6).setPreferredWidth(100);

        tableTransaksi.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    bukaDetailTerpilih();
                }
            }
        });

        tableCard.add(tableHeader, BorderLayout.NORTH);
        tableCard.add(UITheme.createStyledScrollPane(tableTransaksi), BorderLayout.CENTER);

        JLabel lblHint = new JLabel("Tip: Klik ganda pada baris transaksi untuk melihat rincian barang dan mencetak Bukti Sirkulasi LPJ.");
        lblHint.setFont(UITheme.FONT_SMALL);
        lblHint.setForeground(UITheme.TEXT_MUTED);
        tableCard.add(lblHint, BorderLayout.SOUTH);

        add(topStack, BorderLayout.NORTH);
        add(tableCard, BorderLayout.CENTER);
    }

    public void refreshData() {
        try {
            DashboardStats stats = sirkulasiDAO.getDashboardStats();
            lblValJenis.setText(String.valueOf(stats.getTotalJenisBarang()));
            lblValUnit.setText(String.valueOf(stats.getTotalUnitTersedia()));
            lblValDipinjam.setText(String.valueOf(stats.getTransaksiDipinjam()));
            lblValSelesai.setText(String.valueOf(stats.getTransaksiSelesai()));
            lblInfoAlert.setText(String.format(
                    "Ringkasan Operasional: %d unit sedang beredar pada %d transaksi aktif  |  %d jenis barang berstatus tidak 'Baik'.",
                    stats.getTotalUnitSedangDipinjam(),
                    stats.getTransaksiDipinjam(),
                    stats.getBarangKondisiRusak()));
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Kesalahan Database",
                    "Gagal memuat statistik beranda: " + ex.getMessage());
        }
        loadTransaksi();
    }

    private void loadTransaksi() {
        tableModel.setRowCount(0);
        try {
            List<SirkulasiLogistik> list = sirkulasiDAO.findAll(txtCari.getText(), null, null, null, null);
            for (SirkulasiLogistik s : list) {
                tableModel.addRow(new Object[]{
                    s.getKodeTransaksi(),
                    s.getNamaEvent(),
                    s.getJenisSirkulasi(),
                    s.getNamaPengguna(),
                    s.getTglPinjam() != null ? s.getTglPinjam().toString() : "-",
                    s.getTotalUnit() + " Unit",
                    s.getStatus()
                });
            }
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Kesalahan Database",
                    "Gagal memuat daftar transaksi: " + ex.getMessage());
        }
    }

    private void bukaDetailTerpilih() {
        int row = tableTransaksi.getSelectedRow();
        if (row < 0) {
            ValidationUtil.showWarning(this, "Pilih Transaksi",
                    "Silakan pilih salah satu baris transaksi terlebih dahulu.");
            return;
        }
        String kode = tableModel.getValueAt(row, 0).toString();
        try {
            SirkulasiLogistik trx = sirkulasiDAO.findByKodeWithDetails(kode);
            if (trx != null) {
                new DialogDetailSirkulasi(SwingUtilities.getWindowAncestor(this), trx).setVisible(true);
            }
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Kesalahan Database",
                    "Gagal memuat detail transaksi: " + ex.getMessage());
        }
    }
}
