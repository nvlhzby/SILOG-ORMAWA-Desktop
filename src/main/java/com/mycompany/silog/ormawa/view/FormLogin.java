package com.mycompany.silog.ormawa.view;

import com.mycompany.silog.ormawa.config.DatabaseConfig;
import com.mycompany.silog.ormawa.dao.PenggunaDAO;
import com.mycompany.silog.ormawa.model.Pengguna;
import com.mycompany.silog.ormawa.util.SessionManager;
import com.mycompany.silog.ormawa.util.UITheme;
import com.mycompany.silog.ormawa.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.sql.SQLException;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/**
 * Form Login split-screen dengan autentikasi SHA-256 dan pemisahan 2 peran
 * pengguna (Admin & Petugas) sesuai KF-01, KF-02, dan KNF-01.
 */
public class FormLogin extends JFrame {

    private final PenggunaDAO penggunaDAO = new PenggunaDAO();

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JCheckBox chkShowPass;
    private JLabel lblDbStatus;

    public FormLogin() {
        setTitle("Masuk — SILOG-ORMAWA (HIMA TI UNIKU)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(860, 520);
        setLocationRelativeTo(null);
        java.awt.Image appIcon = UITheme.getAppWindowIcon();
        if (appIcon != null) {
            setIconImage(appIcon);
        }

        initComponents();
        checkDbStatus();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());

        // Panel Kiri: Identitas Aplikasi (Gradient Cobalt-Navy)
        JPanel brandPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, new Color(15, 23, 42),
                        getWidth(), getHeight(), new Color(37, 99, 235));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        brandPanel.setPreferredSize(new Dimension(380, 0));
        brandPanel.setLayout(new BorderLayout());
        brandPanel.setBorder(new EmptyBorder(42, 36, 32, 36));

        JPanel brandCenter = new JPanel();
        brandCenter.setOpaque(false);
        brandCenter.setLayout(new BoxLayout(brandCenter, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel(UITheme.createBrandIcon(56, new Color(255, 255, 255, 35), Color.WHITE));
        logo.setAlignmentX(LEFT_ALIGNMENT);

        JLabel title = new JLabel("SILOG-ORMAWA");
        title.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 28));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("<html>Sistem Informasi Manajemen Inventaris &<br>Peminjaman Logistik Kepanitiaan HIMA TI</html>");
        subtitle.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 13));
        subtitle.setForeground(new Color(219, 234, 254));
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel desc = new JLabel("<html><br>Mendukung tata kelola aset organisasi yang<br>akuntabel, transparan, dan berkelanjutan<br>(SDG 12 &amp; SDG 16) secara luring (offline).</html>");
        desc.setFont(UITheme.FONT_SMALL);
        desc.setForeground(new Color(191, 219, 254));
        desc.setAlignmentX(LEFT_ALIGNMENT);

        brandCenter.add(Box.createVerticalStrut(40));
        brandCenter.add(logo);
        brandCenter.add(Box.createVerticalStrut(18));
        brandCenter.add(title);
        brandCenter.add(Box.createVerticalStrut(8));
        brandCenter.add(subtitle);
        brandCenter.add(Box.createVerticalStrut(10));
        brandCenter.add(desc);

        JLabel footerOrg = new JLabel("HIMA TI — Fakultas Ilmu Komputer, Universitas Kuningan");
        footerOrg.setFont(UITheme.FONT_SMALL);
        footerOrg.setForeground(new Color(147, 197, 253));

        brandPanel.add(brandCenter, BorderLayout.CENTER);
        brandPanel.add(footerOrg, BorderLayout.SOUTH);

        // Panel Kanan: Formulir Autentikasi
        JPanel formPanel = new JPanel(new BorderLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(42, 46, 28, 46));

        JPanel centerForm = new JPanel(new GridBagLayout());
        centerForm.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;

        int row = 0;
        JLabel lblHeading = new JLabel("Masuk ke Sistem");
        lblHeading.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 24));
        lblHeading.setForeground(UITheme.TEXT_PRIMARY);
        g.gridy = row++; g.insets = new Insets(0, 0, 4, 0);
        centerForm.add(lblHeading, g);

        JLabel lblSub = new JLabel("Silakan masuk menggunakan akun Admin atau Petugas Logistik.");
        lblSub.setFont(UITheme.FONT_SUBTITLE);
        lblSub.setForeground(UITheme.TEXT_SECONDARY);
        g.gridy = row++; g.insets = new Insets(0, 0, 26, 0);
        centerForm.add(lblSub, g);

        g.gridy = row++; g.insets = new Insets(0, 0, 6, 0);
        centerForm.add(UITheme.createFieldLabel("Username"), g);

        txtUsername = new JTextField();
        txtUsername.setPreferredSize(new Dimension(0, 38));
        txtUsername.putClientProperty("JTextField.placeholderText", "Masukkan username (misal: admin atau petugas)");
        txtUsername.addActionListener(e -> txtPassword.requestFocusInWindow());
        g.gridy = row++; g.insets = new Insets(0, 0, 16, 0);
        centerForm.add(txtUsername, g);

        g.gridy = row++; g.insets = new Insets(0, 0, 6, 0);
        centerForm.add(UITheme.createFieldLabel("Kata Sandi"), g);

        txtPassword = new JPasswordField();
        txtPassword.setPreferredSize(new Dimension(0, 38));
        txtPassword.putClientProperty("JTextField.placeholderText", "Masukkan kata sandi");
        g.gridy = row++; g.insets = new Insets(0, 0, 8, 0);
        centerForm.add(txtPassword, g);

        chkShowPass = new JCheckBox("Tampilkan kata sandi");
        chkShowPass.setOpaque(false);
        chkShowPass.setFont(UITheme.FONT_SMALL);
        chkShowPass.setForeground(UITheme.TEXT_SECONDARY);
        char defaultEcho = txtPassword.getEchoChar();
        chkShowPass.addActionListener(e -> txtPassword.setEchoChar(chkShowPass.isSelected() ? (char) 0 : defaultEcho));
        g.gridy = row++; g.insets = new Insets(0, 0, 20, 0);
        centerForm.add(chkShowPass, g);

        JButton btnLogin = UITheme.createPrimaryButton("Masuk");
        btnLogin.setPreferredSize(new Dimension(0, 42));
        btnLogin.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 14));
        btnLogin.addActionListener(e -> prosesLogin());
        getRootPane().setDefaultButton(btnLogin);
        g.gridy = row++; g.insets = new Insets(0, 0, 12, 0);
        centerForm.add(btnLogin, g);

        // Bottom Database Status Strip
        JPanel dbBar = new JPanel(new BorderLayout(8, 0));
        dbBar.setOpaque(false);
        lblDbStatus = new JLabel("Memeriksa koneksi database...");
        lblDbStatus.setFont(UITheme.FONT_SMALL);
        lblDbStatus.setForeground(UITheme.TEXT_SECONDARY);

        JButton btnTestDb = UITheme.createSecondaryButton("Uji Koneksi DB");
        btnTestDb.setFont(UITheme.FONT_SMALL);
        btnTestDb.addActionListener(e -> {
            DatabaseConfig.reloadConfig();
            checkDbStatus();
            if (DatabaseConfig.testConnection()) {
                ValidationUtil.showInfo(this, "Koneksi Berhasil",
                        "Terhubung ke database:\n" + DatabaseConfig.getDatabaseInfo()
                        + "\nSumber konfigurasi: " + DatabaseConfig.getActiveConfigSource());
            } else {
                ValidationUtil.showError(this, "Koneksi Gagal",
                        "Tidak dapat terhubung ke " + DatabaseConfig.getDatabaseInfo()
                        + "\nPastikan MySQL (XAMPP) aktif dan periksa berkas db.properties.");
            }
        });

        JPanel rightTest = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        rightTest.setOpaque(false);
        rightTest.add(btnTestDb);

        dbBar.add(lblDbStatus, BorderLayout.CENTER);
        dbBar.add(rightTest, BorderLayout.EAST);

        formPanel.add(centerForm, BorderLayout.CENTER);
        formPanel.add(dbBar, BorderLayout.SOUTH);

        root.add(brandPanel, BorderLayout.WEST);
        root.add(formPanel, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void checkDbStatus() {
        boolean ok = DatabaseConfig.testConnection();
        if (ok) {
            lblDbStatus.setText("Terhubung: " + DatabaseConfig.getDatabaseInfo().replaceAll("\\s*\\(user:.*\\)", ""));
            lblDbStatus.setToolTipText(DatabaseConfig.getDatabaseInfo());
            lblDbStatus.setForeground(UITheme.SUCCESS);
        } else {
            lblDbStatus.setText("DB Terputus — pastikan MySQL XAMPP aktif");
            lblDbStatus.setForeground(UITheme.DANGER);
        }
    }

    private void prosesLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());

        if (!ValidationUtil.requireNotBlank(this, username, "Username")) {
            txtUsername.requestFocus();
            return;
        }
        if (!ValidationUtil.requireNotBlank(this, password, "Kata Sandi")) {
            txtPassword.requestFocus();
            return;
        }

        try {
            Pengguna user = penggunaDAO.authenticate(username, password);
            if (user == null) {
                ValidationUtil.showError(this, "Autentikasi Gagal",
                        "Username atau kata sandi salah. Silakan periksa kembali kredensial Anda.");
                txtPassword.setText("");
                txtPassword.requestFocus();
                return;
            }

            SessionManager.setCurrentUser(user);
            dispose();
            new FormUtama().setVisible(true);
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Kesalahan Koneksi Database",
                    "Gagal menghubungi server basis data:\n" + ex.getMessage()
                    + "\n\nPastikan layanan MySQL pada XAMPP sedang berjalan dan konfigurasi db.properties sudah benar.");
        }
    }
}
