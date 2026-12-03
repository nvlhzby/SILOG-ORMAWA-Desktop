package com.mycompany.silog.ormawa.view;

import com.mycompany.silog.ormawa.dao.BarangLogistikDAO;
import com.mycompany.silog.ormawa.dao.InstansiMitraDAO;
import com.mycompany.silog.ormawa.dao.KategoriBarangDAO;
import com.mycompany.silog.ormawa.model.BarangLogistik;
import com.mycompany.silog.ormawa.model.InstansiMitra;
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
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Modul CRUD Master Barang Logistik + Pencarian & Filter Kategori/Instansi (KF-06, KF-07).
 */
public class PanelBarangLogistik extends JPanel {

    private final BarangLogistikDAO barangDAO = new BarangLogistikDAO();
    private final KategoriBarangDAO kategoriDAO = new KategoriBarangDAO();
    private final InstansiMitraDAO instansiDAO = new InstansiMitraDAO();

    private JTextField txtKode;
    private JTextField txtNama;
    private JComboBox<KategoriBarang> cmbKategori;
    private JComboBox<InstansiMitra> cmbInstansi;
    private JTextField txtStok;
    private JComboBox<String> cmbKondisi;

    private JTextField txtCari;
    private JComboBox<KategoriBarang> cmbFilterKategori;
    private JButton btnSimpan;
    private JButton btnUbah;
    private JButton btnHapus;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblTotal;

    private List<BarangLogistik> currentList = new ArrayList<>();
    private boolean loadingCombos = false;

    public PanelBarangLogistik() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(16, 0));
        setBackground(UITheme.BG_CANVAS);
        setBorder(new EmptyBorder(20, 22, 20, 22));

        // Form Card Kiri
        JPanel formCard = UITheme.createCardPanel(18);
        formCard.setPreferredSize(new Dimension(350, 0));
        formCard.setLayout(new BorderLayout(0, 14));
        formCard.add(UITheme.createSectionTitle("Form Data Barang Logistik"), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;
        gbc.gridy = row++; gbc.insets = new Insets(3, 0, 3, 0);
        fields.add(UITheme.createFieldLabel("Kode Barang * (contoh: ELK-001)"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 9, 0);
        txtKode = new JTextField();
        txtKode.putClientProperty("JTextField.placeholderText", "Misal: ELK-001, AUD-002");
        fields.add(txtKode, gbc);

        gbc.gridy = row++; gbc.insets = new Insets(3, 0, 3, 0);
        fields.add(UITheme.createFieldLabel("Nama Barang *"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 9, 0);
        txtNama = new JTextField();
        txtNama.putClientProperty("JTextField.placeholderText", "Nama spesifik alat/barang");
        fields.add(txtNama, gbc);

        gbc.gridy = row++; gbc.insets = new Insets(3, 0, 3, 0);
        fields.add(UITheme.createFieldLabel("Kategori Barang *"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 9, 0);
        cmbKategori = new JComboBox<>();
        fields.add(cmbKategori, gbc);

        gbc.gridy = row++; gbc.insets = new Insets(3, 0, 3, 0);
        fields.add(UITheme.createFieldLabel("Instansi Pemilik *"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 9, 0);
        cmbInstansi = new JComboBox<>();
        fields.add(cmbInstansi, gbc);

        gbc.gridy = row++; gbc.insets = new Insets(3, 0, 3, 0);
        fields.add(UITheme.createFieldLabel("Jumlah Stok Tersedia * (minimal 0)"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 9, 0);
        txtStok = new JTextField();
        txtStok.putClientProperty("JTextField.placeholderText", "Angka bulat >= 0");
        fields.add(txtStok, gbc);

        gbc.gridy = row++; gbc.insets = new Insets(3, 0, 3, 0);
        fields.add(UITheme.createFieldLabel("Kondisi Fisik Terkini *"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 9, 0);
        cmbKondisi = new JComboBox<>(new String[]{"Baik", "Rusak Ringan", "Rusak Berat"});
        fields.add(cmbKondisi, gbc);

        gbc.gridy = row; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH;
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

        // Tabel Card Kanan
        JPanel tableCard = UITheme.createCardPanel(16);
        tableCard.setLayout(new BorderLayout(0, 12));

        JPanel topBar = new JPanel(new BorderLayout(0, 8));
        topBar.setOpaque(false);
        lblTotal = UITheme.createSectionTitle("Daftar Inventaris Barang Logistik");
        topBar.add(lblTotal, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        txtCari = new JTextField(18);
        txtCari.putClientProperty("JTextField.placeholderText", "Cari kode atau nama barang...");
        txtCari.addActionListener(e -> loadTable());

        cmbFilterKategori = new JComboBox<>();
        cmbFilterKategori.setPreferredSize(new Dimension(165, 30));
        cmbFilterKategori.addActionListener(e -> {
            if (!loadingCombos) {
                loadTable();
            }
        });

        JButton btnCari = UITheme.createPrimaryButton("Cari");
        btnCari.addActionListener(e -> loadTable());

        JButton btnRefresh = UITheme.createSecondaryButton("Reset");
        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            if (cmbFilterKategori.getItemCount() > 0) {
                cmbFilterKategori.setSelectedIndex(0);
            }
            refreshData();
        });

        searchPanel.add(txtCari);
        searchPanel.add(cmbFilterKategori);
        searchPanel.add(btnCari);
        searchPanel.add(btnRefresh);
        topBar.add(searchPanel, BorderLayout.SOUTH);

        tableModel = new DefaultTableModel(
                new String[]{"Kode", "Nama Barang", "Kategori", "Pemilik / Instansi", "Stok", "Kondisi"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMinWidth(75);
        table.getColumnModel().getColumn(0).setPreferredWidth(85);
        table.getColumnModel().getColumn(1).setPreferredWidth(215);
        table.getColumnModel().getColumn(2).setPreferredWidth(115);
        table.getColumnModel().getColumn(3).setPreferredWidth(145);
        table.getColumnModel().getColumn(4).setMinWidth(65);
        table.getColumnModel().getColumn(4).setPreferredWidth(70);
        table.getColumnModel().getColumn(5).setMinWidth(105);
        table.getColumnModel().getColumn(5).setPreferredWidth(115);
        table.getColumnModel().getColumn(5).setCellRenderer(new UITheme.BadgeCellRenderer());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int r = table.getSelectedRow();
                if (r < currentList.size()) {
                    populateForm(currentList.get(r));
                }
            }
        });

        tableCard.add(topBar, BorderLayout.NORTH);
        tableCard.add(UITheme.createStyledScrollPane(table), BorderLayout.CENTER);

        add(formCard, BorderLayout.WEST);
        add(tableCard, BorderLayout.CENTER);
        updateButtonState(false);
    }

    public void refreshData() {
        loadDropdowns();
        resetForm();
        loadTable();
    }

    private void loadDropdowns() {
        loadingCombos = true;
        try {
            KategoriBarang prevFilter = (KategoriBarang) cmbFilterKategori.getSelectedItem();
            cmbKategori.removeAllItems();
            cmbFilterKategori.removeAllItems();
            cmbFilterKategori.addItem(new KategoriBarang(0, "Semua Kategori"));

            for (KategoriBarang k : kategoriDAO.findAll("")) {
                cmbKategori.addItem(k);
                cmbFilterKategori.addItem(k);
            }
            if (prevFilter != null) {
                cmbFilterKategori.setSelectedItem(prevFilter);
            }

            cmbInstansi.removeAllItems();
            for (InstansiMitra i : instansiDAO.findAll("", "Semua")) {
                cmbInstansi.addItem(i);
            }
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Kesalahan Database",
                    "Gagal memuat daftar kategori/instansi: " + ex.getMessage());
        } finally {
            loadingCombos = false;
        }
    }

    private void loadTable() {
        tableModel.setRowCount(0);
        try {
            KategoriBarang selectedFilter = (KategoriBarang) cmbFilterKategori.getSelectedItem();
            Integer katId = (selectedFilter != null && selectedFilter.getIdKategori() > 0)
                    ? selectedFilter.getIdKategori() : null;

            currentList = barangDAO.findAll(txtCari.getText(), katId, null);
            int totalUnit = 0;
            for (BarangLogistik b : currentList) {
                totalUnit += b.getJumlahStok();
                tableModel.addRow(new Object[]{
                    b.getKodeBarang(),
                    b.getNamaBarang(),
                    b.getNamaKategori(),
                    b.getNamaInstansi(),
                    b.getJumlahStok() + " Unit",
                    b.getKondisiTerkini()
                });
            }
            lblTotal.setText(String.format("Daftar Barang Logistik (%d jenis | %d unit)",
                    currentList.size(), totalUnit));
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Kesalahan Database",
                    "Gagal memuat data barang: " + ex.getMessage());
        }
    }

    private void populateForm(BarangLogistik b) {
        txtKode.setText(b.getKodeBarang());
        txtKode.setEditable(false);
        txtNama.setText(b.getNamaBarang());
        cmbKategori.setSelectedItem(new KategoriBarang(b.getIdKategori(), b.getNamaKategori()));
        cmbInstansi.setSelectedItem(new InstansiMitra(b.getIdInstansi(), b.getNamaInstansi(), b.getJenisInstansi(), ""));
        txtStok.setText(String.valueOf(b.getJumlahStok()));
        cmbKondisi.setSelectedItem(b.getKondisiTerkini());
        updateButtonState(true);
    }

    private BarangLogistik validateAndBuild(boolean isCreate) {
        if (!ValidationUtil.validateKodeBarang(this, txtKode.getText())) {
            txtKode.requestFocus();
            return null;
        }
        if (!ValidationUtil.requireNotBlank(this, txtNama.getText(), "Nama Barang")) {
            txtNama.requestFocus();
            return null;
        }
        KategoriBarang kat = (KategoriBarang) cmbKategori.getSelectedItem();
        if (kat == null) {
            ValidationUtil.showError(this, "Validasi Gagal", "Silakan tambahkan Master Kategori Barang terlebih dahulu.");
            return null;
        }
        InstansiMitra inst = (InstansiMitra) cmbInstansi.getSelectedItem();
        if (inst == null) {
            ValidationUtil.showError(this, "Validasi Gagal", "Silakan tambahkan Master Instansi Mitra terlebih dahulu.");
            return null;
        }
        Integer stok = ValidationUtil.parseIntegerMin(this, txtStok.getText(), "Jumlah Stok", 0);
        if (stok == null) {
            txtStok.requestFocus();
            return null;
        }

        String kode = txtKode.getText().trim().toUpperCase();
        if (isCreate) {
            try {
                if (barangDAO.existsByKode(kode)) {
                    ValidationUtil.showError(this, "Kode Barang Duplikat",
                            "Kode barang \"" + kode + "\" sudah terdaftar. Gunakan kode unik lainnya.");
                    txtKode.requestFocus();
                    return null;
                }
            } catch (SQLException ex) {
                ValidationUtil.showError(this, "Kesalahan Database", ex.getMessage());
                return null;
            }
        }

        return new BarangLogistik(
                kode,
                txtNama.getText().trim(),
                kat.getIdKategori(),
                inst.getIdInstansi(),
                stok,
                cmbKondisi.getSelectedItem().toString()
        );
    }

    private void simpanData() {
        BarangLogistik barang = validateAndBuild(true);
        if (barang == null) return;
        try {
            barangDAO.insert(barang);
            ValidationUtil.showInfo(this, "Berhasil",
                    "Barang \"" + barang.getNamaBarang() + "\" berhasil ditambahkan.");
            resetForm();
            loadTable();
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Gagal Menyimpan", ex.getMessage());
        }
    }

    private void ubahData() {
        BarangLogistik barang = validateAndBuild(false);
        if (barang == null) return;
        try {
            barangDAO.update(barang);
            ValidationUtil.showInfo(this, "Berhasil",
                    "Data barang \"" + barang.getKodeBarang() + "\" berhasil diperbarui.");
            resetForm();
            loadTable();
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Gagal Mengubah", ex.getMessage());
        }
    }

    private void hapusData() {
        String kode = txtKode.getText().trim();
        if (kode.isEmpty()) return;
        if (!ValidationUtil.showConfirm(this, "Konfirmasi Hapus",
                "Yakin ingin menghapus barang \"" + txtNama.getText() + "\" (" + kode + ")?")) {
            return;
        }
        try {
            barangDAO.delete(kode);
            ValidationUtil.showInfo(this, "Berhasil", "Data barang berhasil dihapus.");
            resetForm();
            loadTable();
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Gagal Menghapus",
                    "Barang tidak dapat dihapus karena masih tercatat pada riwayat transaksi sirkulasi.\nDetail: " + ex.getMessage());
        }
    }

    private void resetForm() {
        txtKode.setText("");
        txtKode.setEditable(true);
        txtNama.setText("");
        if (cmbKategori.getItemCount() > 0) cmbKategori.setSelectedIndex(0);
        if (cmbInstansi.getItemCount() > 0) cmbInstansi.setSelectedIndex(0);
        txtStok.setText("");
        cmbKondisi.setSelectedIndex(0);
        table.clearSelection();
        updateButtonState(false);
    }

    private void updateButtonState(boolean editing) {
        btnSimpan.setEnabled(!editing);
        btnUbah.setEnabled(editing);
        btnHapus.setEnabled(editing);
    }
}
