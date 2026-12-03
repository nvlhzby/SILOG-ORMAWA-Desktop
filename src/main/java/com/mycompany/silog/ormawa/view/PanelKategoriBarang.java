package com.mycompany.silog.ormawa.view;

import com.mycompany.silog.ormawa.dao.KategoriBarangDAO;
import com.mycompany.silog.ormawa.model.KategoriBarang;
import com.mycompany.silog.ormawa.util.UITheme;
import com.mycompany.silog.ormawa.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Modul CRUD Master Kategori Barang + Pencarian (KF-04, hanya Admin).
 */
public class PanelKategoriBarang extends JPanel {

    private final KategoriBarangDAO dao = new KategoriBarangDAO();

    private JTextField txtId;
    private JTextField txtNamaKategori;
    private JTextField txtCari;
    private JButton btnSimpan;
    private JButton btnUbah;
    private JButton btnHapus;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblTotal;

    public PanelKategoriBarang() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(16, 0));
        setBackground(UITheme.BG_CANVAS);
        setBorder(new EmptyBorder(20, 22, 20, 22));

        // Panel Form Kiri
        JPanel formCard = UITheme.createCardPanel(18);
        formCard.setPreferredSize(new Dimension(330, 0));
        formCard.setLayout(new BorderLayout(0, 14));
        formCard.add(UITheme.createSectionTitle("Form Kategori Barang"), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(4, 0, 4, 0);

        gbc.gridy = 0;
        fields.add(UITheme.createFieldLabel("ID Kategori (Otomatis)"), gbc);
        gbc.gridy = 1;
        txtId = new JTextField();
        txtId.setEditable(false);
        txtId.setEnabled(false);
        txtId.putClientProperty("JTextField.placeholderText", "Auto Increment");
        fields.add(txtId, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(12, 0, 4, 0);
        fields.add(UITheme.createFieldLabel("Nama Kategori *"), gbc);
        gbc.gridy = 3;
        gbc.insets = new Insets(4, 0, 4, 0);
        txtNamaKategori = new JTextField();
        txtNamaKategori.putClientProperty("JTextField.placeholderText", "Misal: Elektronik, Audio, Dokumentasi");
        fields.add(txtNamaKategori, gbc);

        gbc.gridy = 4;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        fields.add(new JPanel() {{ setOpaque(false); }}, gbc);

        formCard.add(fields, BorderLayout.CENTER);

        JPanel btnGrid = new JPanel(new GridBagLayout());
        btnGrid.setOpaque(false);
        GridBagConstraints bg = new GridBagConstraints();
        bg.fill = GridBagConstraints.HORIZONTAL;
        bg.weightx = 1.0;
        bg.insets = new Insets(4, 4, 4, 4);

        btnSimpan = UITheme.createPrimaryButton("Simpan Baru");
        btnUbah = UITheme.createWarningButton("Ubah Data");
        btnHapus = UITheme.createDangerButton("Hapus");
        JButton btnReset = UITheme.createSecondaryButton("Bersihkan");

        btnSimpan.addActionListener(e -> simpanData());
        btnUbah.addActionListener(e -> ubahData());
        btnHapus.addActionListener(e -> hapusData());
        btnReset.addActionListener(e -> resetForm());

        bg.gridx = 0; bg.gridy = 0; btnGrid.add(btnSimpan, bg);
        bg.gridx = 1; bg.gridy = 0; btnGrid.add(btnUbah, bg);
        bg.gridx = 0; bg.gridy = 1; btnGrid.add(btnHapus, bg);
        bg.gridx = 1; bg.gridy = 1; btnGrid.add(btnReset, bg);

        formCard.add(btnGrid, BorderLayout.SOUTH);

        // Panel Tabel Kanan
        JPanel tableCard = UITheme.createCardPanel(16);
        tableCard.setLayout(new BorderLayout(0, 12));

        JPanel topBar = new JPanel(new BorderLayout(0, 8));
        topBar.setOpaque(false);
        lblTotal = UITheme.createSectionTitle("Daftar Kategori Barang");
        topBar.add(lblTotal, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        txtCari = new JTextField(22);
        txtCari.putClientProperty("JTextField.placeholderText", "Cari nama kategori...");
        txtCari.addActionListener(e -> refreshData());

        JButton btnCari = UITheme.createPrimaryButton("Cari");
        btnCari.addActionListener(e -> refreshData());

        JButton btnRefresh = UITheme.createSecondaryButton("Reset");
        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            refreshData();
        });

        searchPanel.add(txtCari);
        searchPanel.add(btnCari);
        searchPanel.add(btnRefresh);
        topBar.add(searchPanel, BorderLayout.SOUTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Nama Kategori"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(90);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int r = table.getSelectedRow();
                txtId.setText(tableModel.getValueAt(r, 0).toString());
                txtNamaKategori.setText(tableModel.getValueAt(r, 1).toString());
                updateButtonState(true);
            }
        });

        tableCard.add(topBar, BorderLayout.NORTH);
        tableCard.add(UITheme.createStyledScrollPane(table), BorderLayout.CENTER);

        add(formCard, BorderLayout.WEST);
        add(tableCard, BorderLayout.CENTER);
        updateButtonState(false);
    }

    public void refreshData() {
        tableModel.setRowCount(0);
        try {
            List<KategoriBarang> list = dao.findAll(txtCari.getText());
            for (KategoriBarang k : list) {
                tableModel.addRow(new Object[]{k.getIdKategori(), k.getNamaKategori()});
            }
            lblTotal.setText("Daftar Kategori Barang (" + list.size() + " data)");
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Kesalahan Database",
                    "Gagal memuat data kategori: " + ex.getMessage());
        }
    }

    private void simpanData() {
        String nama = txtNamaKategori.getText();
        if (!ValidationUtil.requireNotBlank(this, nama, "Nama Kategori")) {
            txtNamaKategori.requestFocus();
            return;
        }
        try {
            if (dao.existsByName(nama, null)) {
                ValidationUtil.showError(this, "Data Duplikat",
                        "Kategori \"" + nama.trim() + "\" sudah terdaftar.");
                return;
            }
            dao.insert(new KategoriBarang(0, nama.trim()));
            ValidationUtil.showInfo(this, "Berhasil", "Kategori barang baru berhasil ditambahkan.");
            resetForm();
            refreshData();
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Gagal Menyimpan", ex.getMessage());
        }
    }

    private void ubahData() {
        if (txtId.getText().isBlank()) {
            ValidationUtil.showWarning(this, "Pilih Data", "Pilih kategori pada tabel yang ingin diubah.");
            return;
        }
        String nama = txtNamaKategori.getText();
        if (!ValidationUtil.requireNotBlank(this, nama, "Nama Kategori")) {
            return;
        }
        int id = Integer.parseInt(txtId.getText());
        try {
            if (dao.existsByName(nama, id)) {
                ValidationUtil.showError(this, "Data Duplikat",
                        "Nama kategori \"" + nama.trim() + "\" sudah digunakan.");
                return;
            }
            dao.update(new KategoriBarang(id, nama.trim()));
            ValidationUtil.showInfo(this, "Berhasil", "Data kategori berhasil diperbarui.");
            resetForm();
            refreshData();
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Gagal Mengubah", ex.getMessage());
        }
    }

    private void hapusData() {
        if (txtId.getText().isBlank()) {
            ValidationUtil.showWarning(this, "Pilih Data", "Pilih kategori pada tabel yang ingin dihapus.");
            return;
        }
        if (!ValidationUtil.showConfirm(this, "Konfirmasi Hapus",
                "Yakin ingin menghapus kategori \"" + txtNamaKategori.getText() + "\"?")) {
            return;
        }
        try {
            dao.delete(Integer.parseInt(txtId.getText()));
            ValidationUtil.showInfo(this, "Berhasil", "Kategori berhasil dihapus.");
            resetForm();
            refreshData();
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Gagal Menghapus",
                    "Kategori tidak dapat dihapus karena masih digunakan oleh data Barang Logistik.\nDetail: " + ex.getMessage());
        }
    }

    private void resetForm() {
        txtId.setText("");
        txtNamaKategori.setText("");
        table.clearSelection();
        updateButtonState(false);
    }

    private void updateButtonState(boolean editing) {
        btnSimpan.setEnabled(!editing);
        btnUbah.setEnabled(editing);
        btnHapus.setEnabled(editing);
    }
}
