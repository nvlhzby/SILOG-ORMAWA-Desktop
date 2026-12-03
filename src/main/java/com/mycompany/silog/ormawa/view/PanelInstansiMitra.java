package com.mycompany.silog.ormawa.view;

import com.mycompany.silog.ormawa.dao.InstansiMitraDAO;
import com.mycompany.silog.ormawa.model.InstansiMitra;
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
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Modul CRUD Master Instansi Mitra + Pencarian & Filter Jenis (KF-05, hanya Admin).
 */
public class PanelInstansiMitra extends JPanel {

    private final InstansiMitraDAO dao = new InstansiMitraDAO();

    private JTextField txtId;
    private JTextField txtNama;
    private JComboBox<String> cmbJenis;
    private JTextField txtKontak;
    private JTextField txtCari;
    private JComboBox<String> cmbFilterJenis;

    private JButton btnSimpan;
    private JButton btnUbah;
    private JButton btnHapus;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblTotal;

    public PanelInstansiMitra() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout(16, 0));
        setBackground(UITheme.BG_CANVAS);
        setBorder(new EmptyBorder(20, 22, 20, 22));

        // Form Card Kiri
        JPanel formCard = UITheme.createCardPanel(18);
        formCard.setPreferredSize(new Dimension(340, 0));
        formCard.setLayout(new BorderLayout(0, 14));
        formCard.add(UITheme.createSectionTitle("Form Instansi Mitra"), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;
        gbc.gridy = row++; gbc.insets = new Insets(4, 0, 3, 0);
        fields.add(UITheme.createFieldLabel("ID Instansi (Otomatis)"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 10, 0);
        txtId = new JTextField();
        txtId.setEditable(false);
        txtId.setEnabled(false);
        txtId.putClientProperty("JTextField.placeholderText", "Auto Increment");
        fields.add(txtId, gbc);

        gbc.gridy = row++; gbc.insets = new Insets(4, 0, 3, 0);
        fields.add(UITheme.createFieldLabel("Nama Instansi / Unit *"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 10, 0);
        txtNama = new JTextField();
        txtNama.putClientProperty("JTextField.placeholderText", "Misal: TU FKOM UNIKU, HIMA SI");
        fields.add(txtNama, gbc);

        gbc.gridy = row++; gbc.insets = new Insets(4, 0, 3, 0);
        fields.add(UITheme.createFieldLabel("Jenis Instansi *"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 10, 0);
        cmbJenis = new JComboBox<>(new String[]{"Internal", "Eksternal"});
        fields.add(cmbJenis, gbc);

        gbc.gridy = row++; gbc.insets = new Insets(4, 0, 3, 0);
        fields.add(UITheme.createFieldLabel("Kontak / Telepon (Opsional)"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 10, 0);
        txtKontak = new JTextField();
        txtKontak.putClientProperty("JTextField.placeholderText", "Misal: 0812-3456-7890");
        fields.add(txtKontak, gbc);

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
        lblTotal = UITheme.createSectionTitle("Daftar Instansi Mitra");
        topBar.add(lblTotal, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        txtCari = new JTextField(18);
        txtCari.putClientProperty("JTextField.placeholderText", "Cari nama atau kontak...");
        txtCari.addActionListener(e -> refreshData());

        cmbFilterJenis = new JComboBox<>(new String[]{"Semua", "Internal", "Eksternal"});
        cmbFilterJenis.addActionListener(e -> refreshData());

        JButton btnCari = UITheme.createPrimaryButton("Cari");
        btnCari.addActionListener(e -> refreshData());

        JButton btnRefresh = UITheme.createSecondaryButton("Reset");
        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            cmbFilterJenis.setSelectedIndex(0);
            refreshData();
        });

        searchPanel.add(txtCari);
        searchPanel.add(cmbFilterJenis);
        searchPanel.add(btnCari);
        searchPanel.add(btnRefresh);
        topBar.add(searchPanel, BorderLayout.SOUTH);

        tableModel = new DefaultTableModel(new String[]{"ID", "Nama Instansi", "Jenis", "Kontak"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(70);
        table.getColumnModel().getColumn(2).setCellRenderer(new UITheme.BadgeCellRenderer());
        table.getColumnModel().getColumn(2).setPreferredWidth(110);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int r = table.getSelectedRow();
                txtId.setText(tableModel.getValueAt(r, 0).toString());
                txtNama.setText(tableModel.getValueAt(r, 1).toString());
                cmbJenis.setSelectedItem(tableModel.getValueAt(r, 2).toString());
                Object kontakVal = tableModel.getValueAt(r, 3);
                txtKontak.setText(kontakVal == null || "-".equals(kontakVal.toString()) ? "" : kontakVal.toString());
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
            String jenis = cmbFilterJenis.getSelectedItem() != null
                    ? cmbFilterJenis.getSelectedItem().toString() : "Semua";
            List<InstansiMitra> list = dao.findAll(txtCari.getText(), jenis);
            for (InstansiMitra i : list) {
                tableModel.addRow(new Object[]{
                    i.getIdInstansi(),
                    i.getNamaInstansi(),
                    i.getJenisInstansi(),
                    i.getKontak() != null && !i.getKontak().isBlank() ? i.getKontak() : "-"
                });
            }
            lblTotal.setText("Daftar Instansi Mitra (" + list.size() + " data)");
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Kesalahan Database", ex.getMessage());
        }
    }

    private boolean validateInputs() {
        if (!ValidationUtil.requireNotBlank(this, txtNama.getText(), "Nama Instansi")) {
            txtNama.requestFocus();
            return false;
        }
        if (!ValidationUtil.validateOptionalKontak(this, txtKontak.getText())) {
            txtKontak.requestFocus();
            return false;
        }
        return true;
    }

    private void simpanData() {
        if (!validateInputs()) return;
        try {
            if (dao.existsByName(txtNama.getText(), null)) {
                ValidationUtil.showError(this, "Data Duplikat",
                        "Instansi \"" + txtNama.getText().trim() + "\" sudah terdaftar.");
                return;
            }
            InstansiMitra m = new InstansiMitra(0, txtNama.getText().trim(),
                    cmbJenis.getSelectedItem().toString(), txtKontak.getText().trim());
            dao.insert(m);
            ValidationUtil.showInfo(this, "Berhasil", "Data instansi mitra berhasil ditambahkan.");
            resetForm();
            refreshData();
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Gagal Menyimpan", ex.getMessage());
        }
    }

    private void ubahData() {
        if (txtId.getText().isBlank() || !validateInputs()) return;
        int id = Integer.parseInt(txtId.getText());
        try {
            if (dao.existsByName(txtNama.getText(), id)) {
                ValidationUtil.showError(this, "Data Duplikat",
                        "Nama instansi \"" + txtNama.getText().trim() + "\" sudah digunakan.");
                return;
            }
            InstansiMitra m = new InstansiMitra(id,
                    txtNama.getText().trim(), cmbJenis.getSelectedItem().toString(), txtKontak.getText().trim());
            dao.update(m);
            ValidationUtil.showInfo(this, "Berhasil", "Data instansi mitra berhasil diperbarui.");
            resetForm();
            refreshData();
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Gagal Mengubah", ex.getMessage());
        }
    }

    private void hapusData() {
        if (txtId.getText().isBlank()) return;
        if (!ValidationUtil.showConfirm(this, "Konfirmasi Hapus",
                "Yakin ingin menghapus instansi \"" + txtNama.getText() + "\"?")) {
            return;
        }
        try {
            dao.delete(Integer.parseInt(txtId.getText()));
            ValidationUtil.showInfo(this, "Berhasil", "Data instansi berhasil dihapus.");
            resetForm();
            refreshData();
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Gagal Menghapus",
                    "Instansi tidak dapat dihapus karena masih menjadi pemilik data Barang Logistik.\nDetail: " + ex.getMessage());
        }
    }

    private void resetForm() {
        txtId.setText("");
        txtNama.setText("");
        cmbJenis.setSelectedIndex(0);
        txtKontak.setText("");
        table.clearSelection();
        updateButtonState(false);
    }

    private void updateButtonState(boolean editing) {
        btnSimpan.setEnabled(!editing);
        btnUbah.setEnabled(editing);
        btnHapus.setEnabled(editing);
    }
}
