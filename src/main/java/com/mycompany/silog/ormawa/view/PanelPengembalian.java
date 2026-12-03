package com.mycompany.silog.ormawa.view;

import com.mycompany.silog.ormawa.dao.SirkulasiDAO;
import com.mycompany.silog.ormawa.model.SirkulasiDetail;
import com.mycompany.silog.ormawa.model.SirkulasiLogistik;
import com.mycompany.silog.ormawa.util.UITheme;
import com.mycompany.silog.ormawa.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Modul Transaksi Pengembalian Barang & Pembaruan Kondisi Fisik Akhir (KF-10).
 */
public class PanelPengembalian extends JPanel {

    private final SirkulasiDAO sirkulasiDAO = new SirkulasiDAO();

    private JTextField txtCari;
    private JTable tableAktif;
    private DefaultTableModel modelAktif;

    private JLabel lblSelectedHeader;
    private JTable tableDetail;
    private DefaultTableModel modelDetail;
    private JButton btnProses;

    private SirkulasiLogistik selectedTrx;
    private List<SirkulasiDetail> activeDetails = new ArrayList<>();

    public PanelPengembalian() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 14));
        setBackground(UITheme.BG_CANVAS);
        setBorder(new EmptyBorder(20, 22, 20, 22));

        // Bagian Atas: Daftar Peminjaman Aktif (status = Dipinjam)
        JPanel topCard = UITheme.createCardPanel(16);
        topCard.setLayout(new BorderLayout(0, 10));

        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setOpaque(false);
        topBar.add(UITheme.createSectionTitle("1. Pilih Transaksi Peminjaman Aktif (Status: Dipinjam)"), BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        searchPanel.setOpaque(false);
        txtCari = new JTextField(18);
        txtCari.putClientProperty("JTextField.placeholderText", "Cari kode transaksi atau nama event...");
        txtCari.addActionListener(e -> loadActiveTransactions());

        JButton btnCari = UITheme.createPrimaryButton("Cari");
        btnCari.addActionListener(e -> loadActiveTransactions());

        JButton btnRefresh = UITheme.createSecondaryButton("Muat Ulang");
        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            refreshData();
        });

        searchPanel.add(txtCari);
        searchPanel.add(btnCari);
        searchPanel.add(btnRefresh);
        topBar.add(searchPanel, BorderLayout.EAST);

        modelAktif = new DefaultTableModel(
                new String[]{"Kode Transaksi", "Nama Event", "Jenis", "Petugas", "Tgl Pinjam", "Batas Kembali", "Total Unit", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableAktif = new JTable(modelAktif);
        UITheme.styleTable(tableAktif);
        tableAktif.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableAktif.getColumnModel().getColumn(0).setMinWidth(135);
        tableAktif.getColumnModel().getColumn(0).setPreferredWidth(145);
        tableAktif.getColumnModel().getColumn(1).setPreferredWidth(190);
        tableAktif.getColumnModel().getColumn(2).setMinWidth(112);
        tableAktif.getColumnModel().getColumn(2).setPreferredWidth(115);
        tableAktif.getColumnModel().getColumn(2).setCellRenderer(new UITheme.BadgeCellRenderer());
        tableAktif.getColumnModel().getColumn(4).setMinWidth(90);
        tableAktif.getColumnModel().getColumn(5).setMinWidth(90);
        tableAktif.getColumnModel().getColumn(6).setPreferredWidth(75);
        tableAktif.getColumnModel().getColumn(7).setMinWidth(90);
        tableAktif.getColumnModel().getColumn(7).setPreferredWidth(95);
        tableAktif.getColumnModel().getColumn(7).setCellRenderer(new UITheme.BadgeCellRenderer());

        tableAktif.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tableAktif.getSelectedRow() >= 0) {
                String kode = modelAktif.getValueAt(tableAktif.getSelectedRow(), 0).toString();
                loadDetailTransaksi(kode);
            }
        });

        topCard.add(topBar, BorderLayout.NORTH);
        topCard.add(UITheme.createStyledScrollPane(tableAktif), BorderLayout.CENTER);
        topCard.setPreferredSize(new Dimension(0, 230));

        // Bagian Bawah: Pemeriksaan Kondisi Kembali & Catatan LPJ
        JPanel bottomCard = UITheme.createCardPanel(16);
        bottomCard.setLayout(new BorderLayout(0, 10));

        lblSelectedHeader = UITheme.createSectionTitle("2. Pemeriksaan Kondisi Akhir Barang (Pilih transaksi di atas)");
        bottomCard.add(lblSelectedHeader, BorderLayout.NORTH);

        modelDetail = new DefaultTableModel(
                new String[]{"ID", "Kode Barang", "Nama Barang", "Unit", "Kondisi Awal", "Kondisi Kembali (Edit)", "Catatan LPJ (Edit)"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 5 || column == 6;
            }
        };
        tableDetail = new JTable(modelDetail);
        UITheme.styleTable(tableDetail);
        tableDetail.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);
        tableDetail.getColumnModel().getColumn(0).setMaxWidth(55);
        tableDetail.getColumnModel().getColumn(1).setPreferredWidth(95);
        tableDetail.getColumnModel().getColumn(2).setPreferredWidth(200);
        tableDetail.getColumnModel().getColumn(3).setMaxWidth(65);
        tableDetail.getColumnModel().getColumn(4).setMinWidth(105);
        tableDetail.getColumnModel().getColumn(4).setCellRenderer(new UITheme.BadgeCellRenderer());

        JComboBox<String> cmbKondisiEditor = new JComboBox<>(new String[]{"Baik", "Rusak Ringan", "Rusak Berat", "Hilang"});
        tableDetail.getColumnModel().getColumn(5).setCellEditor(new DefaultCellEditor(cmbKondisiEditor));
        tableDetail.getColumnModel().getColumn(5).setMinWidth(145);
        tableDetail.getColumnModel().getColumn(5).setPreferredWidth(150);
        tableDetail.getColumnModel().getColumn(6).setPreferredWidth(250);

        bottomCard.add(UITheme.createStyledScrollPane(tableDetail), BorderLayout.CENTER);

        JPanel footer = new JPanel(new BorderLayout(16, 0));
        footer.setOpaque(false);
        JLabel lblNote = new JLabel("<html>Catatan: Klik kolom Kondisi Kembali atau Catatan LPJ untuk mengubah.<br>Unit selain 'Hilang' otomatis dikembalikan ke stok master.</html>");
        lblNote.setFont(UITheme.FONT_SMALL);
        lblNote.setForeground(UITheme.TEXT_SECONDARY);
        footer.add(lblNote, BorderLayout.CENTER);

        btnProses = UITheme.createSuccessButton("Proses Pengembalian & Selesaikan");
        btnProses.setEnabled(false);
        btnProses.addActionListener(e -> prosesPengembalian());
        JPanel btnWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 2));
        btnWrap.setOpaque(false);
        btnWrap.add(btnProses);
        footer.add(btnWrap, BorderLayout.EAST);

        bottomCard.add(footer, BorderLayout.SOUTH);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topCard, bottomCard);
        split.setResizeWeight(0.45);
        split.setDividerSize(8);
        split.setBorder(null);
        split.setOpaque(false);

        add(split, BorderLayout.CENTER);
    }

    public void refreshData() {
        if (tableDetail.isEditing()) {
            tableDetail.getCellEditor().cancelCellEditing();
        }
        selectedTrx = null;
        activeDetails.clear();
        modelDetail.setRowCount(0);
        lblSelectedHeader.setText("2. Pemeriksaan Kondisi Akhir Barang (Pilih transaksi di atas)");
        btnProses.setEnabled(false);
        loadActiveTransactions();
    }

    private void loadActiveTransactions() {
        modelAktif.setRowCount(0);
        try {
            List<SirkulasiLogistik> list = sirkulasiDAO.findActivePeminjaman(txtCari.getText());
            for (SirkulasiLogistik s : list) {
                modelAktif.addRow(new Object[]{
                    s.getKodeTransaksi(),
                    s.getNamaEvent(),
                    s.getJenisSirkulasi(),
                    s.getNamaPengguna(),
                    s.getTglPinjam() != null ? s.getTglPinjam().toString() : "-",
                    s.getBatasKembali() != null ? s.getBatasKembali().toString() : "-",
                    s.getTotalUnit() + " Unit",
                    s.getStatus()
                });
            }
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Kesalahan Database",
                    "Gagal memuat transaksi aktif: " + ex.getMessage());
        }
    }

    private void loadDetailTransaksi(String kodeTransaksi) {
        if (tableDetail.isEditing()) {
            tableDetail.getCellEditor().cancelCellEditing();
        }
        modelDetail.setRowCount(0);
        try {
            selectedTrx = sirkulasiDAO.findByKodeWithDetails(kodeTransaksi);
            if (selectedTrx == null) {
                btnProses.setEnabled(false);
                return;
            }
            activeDetails = selectedTrx.getDetails();
            lblSelectedHeader.setText(String.format(
                    "2. Pemeriksaan Kondisi Akhir — %s (%s)",
                    selectedTrx.getKodeTransaksi(), selectedTrx.getNamaEvent()));
            for (SirkulasiDetail d : activeDetails) {
                modelDetail.addRow(new Object[]{
                    d.getIdDetail(),
                    d.getKodeBarang(),
                    d.getNamaBarang(),
                    d.getJumlahUnit(),
                    d.getKondisiAwal(),
                    d.getKondisiAwal(), // default kondisi kembali = kondisi awal
                    ""
                });
            }
            btnProses.setEnabled(!activeDetails.isEmpty());
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Kesalahan Database", ex.getMessage());
        }
    }

    private void prosesPengembalian() {
        if (selectedTrx == null || activeDetails.isEmpty()) return;

        if (tableDetail.isEditing()) {
            tableDetail.getCellEditor().stopCellEditing();
        }

        // Validasi: jika ada barang Rusak Berat / Hilang, catatan LPJ wajib diisi
        for (int i = 0; i < activeDetails.size(); i++) {
            String kondisiAkhir = String.valueOf(modelDetail.getValueAt(i, 5)).trim();
            String catatan = modelDetail.getValueAt(i, 6) == null
                    ? "" : modelDetail.getValueAt(i, 6).toString().trim();

            if (("Rusak Berat".equalsIgnoreCase(kondisiAkhir) || "Hilang".equalsIgnoreCase(kondisiAkhir))
                    && catatan.isEmpty()) {
                ValidationUtil.showError(this, "Catatan LPJ Wajib Diisi",
                        "Barang \"" + activeDetails.get(i).getNamaBarang()
                        + "\" berstatus \"" + kondisiAkhir
                        + "\". Mohon isi kolom Catatan LPJ sebagai pertanggungjawaban.");
                return;
            }
            activeDetails.get(i).setKondisiKembali(kondisiAkhir);
            activeDetails.get(i).setCatatanLpj(catatan);
        }

        if (!ValidationUtil.showConfirm(this, "Konfirmasi Pengembalian",
                "Selesaikan pengembalian untuk transaksi " + selectedTrx.getKodeTransaksi()
                + " (" + selectedTrx.getNamaEvent() + ")?\nStok dan kondisi barang akan diperbarui otomatis.")) {
            return;
        }

        try {
            sirkulasiDAO.prosesPengembalian(selectedTrx.getKodeTransaksi(), activeDetails);
            ValidationUtil.showInfo(this, "Pengembalian Berhasil",
                    "Transaksi " + selectedTrx.getKodeTransaksi()
                    + " telah berstatus Selesai. Stok & kondisi barang berhasil diperbarui.");
            refreshData();
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Pengembalian Dibatalkan (Rollback)",
                    "Gagal memproses pengembalian:\n" + ex.getMessage());
        }
    }
}
