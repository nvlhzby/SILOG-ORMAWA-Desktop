package com.mycompany.silog.ormawa.view;

import com.mycompany.silog.ormawa.dao.PenggunaDAO;
import com.mycompany.silog.ormawa.model.Pengguna;
import com.mycompany.silog.ormawa.util.PasswordUtil;
import com.mycompany.silog.ormawa.util.SessionManager;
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
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Modul CRUD Master Pengguna dengan hashing kata sandi SHA-256 (KF-03, KNF-01).
 */
public class PanelPengguna extends JPanel {

    private final PenggunaDAO dao = new PenggunaDAO();

    private JTextField txtId;
    private JTextField txtUsername;
    private JTextField txtNamaLengkap;
    private JComboBox<String> cmbPeran;
    private JPasswordField txtPassword;
    private JLabel lblPassHint;

    private JTextField txtCari;
    private JButton btnSimpan;
    private JButton btnUbah;
    private JButton btnHapus;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel lblTotal;

    public PanelPengguna() {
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
        formCard.add(UITheme.createSectionTitle("Form Data Pengguna"), BorderLayout.NORTH);

        JPanel fields = new JPanel(new GridBagLayout());
        fields.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        int row = 0;
        gbc.gridy = row++; gbc.insets = new Insets(3, 0, 3, 0);
        fields.add(UITheme.createFieldLabel("ID Pengguna (Otomatis)"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 9, 0);
        txtId = new JTextField();
        txtId.setEditable(false);
        txtId.setEnabled(false);
        txtId.putClientProperty("JTextField.placeholderText", "Auto Increment");
        fields.add(txtId, gbc);

        gbc.gridy = row++; gbc.insets = new Insets(3, 0, 3, 0);
        fields.add(UITheme.createFieldLabel("Username * (tanpa spasi)"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 9, 0);
        txtUsername = new JTextField();
        txtUsername.putClientProperty("JTextField.placeholderText", "Misal: koor_logistik");
        fields.add(txtUsername, gbc);

        gbc.gridy = row++; gbc.insets = new Insets(3, 0, 3, 0);
        fields.add(UITheme.createFieldLabel("Nama Lengkap Pengurus *"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 9, 0);
        txtNamaLengkap = new JTextField();
        txtNamaLengkap.putClientProperty("JTextField.placeholderText", "Nama asli pengurus HIMA TI");
        fields.add(txtNamaLengkap, gbc);

        gbc.gridy = row++; gbc.insets = new Insets(3, 0, 3, 0);
        fields.add(UITheme.createFieldLabel("Peran / Hak Akses *"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 9, 0);
        cmbPeran = new JComboBox<>(new String[]{"Admin", "Petugas"});
        fields.add(cmbPeran, gbc);

        gbc.gridy = row++; gbc.insets = new Insets(3, 0, 3, 0);
        fields.add(UITheme.createFieldLabel("Kata Sandi (disimpan sebagai SHA-256)"), gbc);
        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 4, 0);
        txtPassword = new JPasswordField();
        txtPassword.putClientProperty("JTextField.placeholderText", "Minimal 6 karakter");
        fields.add(txtPassword, gbc);

        gbc.gridy = row++; gbc.insets = new Insets(0, 0, 10, 0);
        lblPassHint = new JLabel("Wajib diisi saat menambah pengguna baru.");
        lblPassHint.setFont(UITheme.FONT_SMALL);
        lblPassHint.setForeground(UITheme.TEXT_MUTED);
        fields.add(lblPassHint, gbc);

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
        lblTotal = UITheme.createSectionTitle("Daftar Pengguna Sistem");
        topBar.add(lblTotal, BorderLayout.NORTH);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        txtCari = new JTextField(22);
        txtCari.putClientProperty("JTextField.placeholderText", "Cari username, nama, atau peran...");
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

        tableModel = new DefaultTableModel(
                new String[]{"ID", "Username", "Nama Lengkap", "Peran", "Status Hash Sandi"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UITheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(2).setPreferredWidth(195);
        table.getColumnModel().getColumn(3).setCellRenderer(new UITheme.BadgeCellRenderer());
        table.getColumnModel().getColumn(3).setMinWidth(90);
        table.getColumnModel().getColumn(3).setPreferredWidth(95);
        table.getColumnModel().getColumn(4).setPreferredWidth(175);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int r = table.getSelectedRow();
                txtId.setText(tableModel.getValueAt(r, 0).toString());
                txtUsername.setText(tableModel.getValueAt(r, 1).toString());
                txtNamaLengkap.setText(tableModel.getValueAt(r, 2).toString());
                cmbPeran.setSelectedItem(tableModel.getValueAt(r, 3).toString());
                txtPassword.setText("");
                lblPassHint.setText("Kosongkan jika tidak ingin mengubah kata sandi.");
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
            List<Pengguna> list = dao.findAll(txtCari.getText());
            for (Pengguna p : list) {
                String hashPreview = (p.getPasswordHash() != null && p.getPasswordHash().length() >= 12)
                        ? "SHA-256 (" + p.getPasswordHash().substring(0, 12) + "...)"
                        : "Terenkripsi";
                tableModel.addRow(new Object[]{
                    p.getIdPengguna(),
                    p.getUsername(),
                    p.getNamaLengkap(),
                    p.getPeran(),
                    hashPreview
                });
            }
            lblTotal.setText("Daftar Pengguna Sistem (" + list.size() + " akun)");
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Kesalahan Database", ex.getMessage());
        }
    }

    private void simpanData() {
        String username = txtUsername.getText();
        String nama = txtNamaLengkap.getText();
        String pass = new String(txtPassword.getPassword());

        if (!ValidationUtil.validateUsername(this, username)) {
            txtUsername.requestFocus();
            return;
        }
        if (!ValidationUtil.requireNotBlank(this, nama, "Nama Lengkap")) {
            txtNamaLengkap.requestFocus();
            return;
        }
        if (!ValidationUtil.validatePasswordStrength(this, pass)) {
            txtPassword.requestFocus();
            return;
        }

        try {
            if (dao.existsByUsername(username, null)) {
                ValidationUtil.showError(this, "Username Sudah Digunakan",
                        "Username \"" + username.trim() + "\" sudah terdaftar.");
                return;
            }
            Pengguna p = new Pengguna(0, username.trim(), PasswordUtil.hashSha256(pass),
                    nama.trim(), cmbPeran.getSelectedItem().toString());
            dao.insert(p);
            ValidationUtil.showInfo(this, "Berhasil", "Akun pengguna baru berhasil ditambahkan.");
            resetForm();
            refreshData();
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Gagal Menyimpan", ex.getMessage());
        }
    }

    private void ubahData() {
        if (txtId.getText().isBlank()) return;
        int id = Integer.parseInt(txtId.getText());
        String username = txtUsername.getText();
        String nama = txtNamaLengkap.getText();
        String pass = new String(txtPassword.getPassword());

        if (!ValidationUtil.validateUsername(this, username)) return;
        if (!ValidationUtil.requireNotBlank(this, nama, "Nama Lengkap")) return;
        boolean changePass = !pass.isEmpty();
        if (changePass && !ValidationUtil.validatePasswordStrength(this, pass)) return;

        String peranBaru = cmbPeran.getSelectedItem().toString();
        boolean isSelf = SessionManager.isLoggedIn() && SessionManager.getCurrentUser().getIdPengguna() == id;
        if (isSelf && !"Admin".equalsIgnoreCase(peranBaru)) {
            ValidationUtil.showError(this, "Tidak Diizinkan",
                    "Anda tidak dapat menurunkan peran akun Admin Anda sendiri yang sedang aktif.");
            cmbPeran.setSelectedItem("Admin");
            return;
        }

        try {
            if (dao.existsByUsername(username, id)) {
                ValidationUtil.showError(this, "Username Sudah Digunakan",
                        "Username \"" + username.trim() + "\" sudah dipakai oleh akun lain.");
                return;
            }
            String hash = changePass ? PasswordUtil.hashSha256(pass) : null;
            Pengguna p = new Pengguna(id, username.trim(), hash, nama.trim(), peranBaru);
            dao.update(p, changePass);
            if (isSelf) {
                SessionManager.getCurrentUser().setUsername(p.getUsername());
                SessionManager.getCurrentUser().setNamaLengkap(p.getNamaLengkap());
            }
            ValidationUtil.showInfo(this, "Berhasil", "Data pengguna berhasil diperbarui.");
            resetForm();
            refreshData();
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Gagal Mengubah", ex.getMessage());
        }
    }

    private void hapusData() {
        if (txtId.getText().isBlank()) return;
        int id = Integer.parseInt(txtId.getText());
        if (SessionManager.isLoggedIn() && SessionManager.getCurrentUser().getIdPengguna() == id) {
            ValidationUtil.showError(this, "Tidak Diizinkan",
                    "Anda tidak dapat menghapus akun yang sedang digunakan untuk login saat ini.");
            return;
        }
        if (!ValidationUtil.showConfirm(this, "Konfirmasi Hapus",
                "Yakin ingin menghapus akun pengguna \"" + txtUsername.getText() + "\"?")) {
            return;
        }
        try {
            dao.delete(id);
            ValidationUtil.showInfo(this, "Berhasil", "Data pengguna berhasil dihapus.");
            resetForm();
            refreshData();
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Gagal Menghapus",
                    "Pengguna tidak dapat dihapus karena masih tercatat sebagai pencatat transaksi sirkulasi.\nDetail: " + ex.getMessage());
        }
    }

    private void resetForm() {
        txtId.setText("");
        txtUsername.setText("");
        txtNamaLengkap.setText("");
        cmbPeran.setSelectedIndex(0);
        txtPassword.setText("");
        lblPassHint.setText("Wajib diisi saat menambah pengguna baru.");
        table.clearSelection();
        updateButtonState(false);
    }

    private void updateButtonState(boolean editing) {
        btnSimpan.setEnabled(!editing);
        btnUbah.setEnabled(editing);
        btnHapus.setEnabled(editing);
    }
}
