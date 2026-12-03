package com.mycompany.silog.ormawa.view;

import com.mycompany.silog.ormawa.model.Pengguna;
import com.mycompany.silog.ormawa.util.SessionManager;
import com.mycompany.silog.ormawa.util.UITheme;
import com.mycompany.silog.ormawa.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

/**
 * Form Utama aplikasi SILOG-ORMAWA dengan navigasi sidebar kiri dan
 * pembatasan hak akses menu berbasis peran (KF-02: setEnabled(false)).
 */
public class FormUtama extends JFrame {

    public static final String CARD_BERANDA = "BERANDA";
    public static final String CARD_BARANG = "BARANG";
    public static final String CARD_KATEGORI = "KATEGORI";
    public static final String CARD_INSTANSI = "INSTANSI";
    public static final String CARD_PENGGUNA = "PENGGUNA";
    public static final String CARD_PEMINJAMAN = "PEMINJAMAN";
    public static final String CARD_PENGEMBALIAN = "PENGEMBALIAN";
    public static final String CARD_LAPORAN = "LAPORAN";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private JLabel lblPageTitle;
    private JLabel lblPageSubtitle;

    // Tombol menu sidebar (disimpan sebagai field untuk pengaturan hak akses peran)
    private JButton btnBeranda;
    private JButton btnMasterBarang;
    private JButton btnMasterKategori;
    private JButton btnMasterInstansi;
    private JButton btnMasterPengguna;
    private JButton btnPeminjaman;
    private JButton btnPengembalian;
    private JButton btnLaporan;

    // Panel modul
    private PanelBeranda panelBeranda;
    private PanelBarangLogistik panelBarang;
    private PanelKategoriBarang panelKategori;
    private PanelInstansiMitra panelInstansi;
    private PanelPengguna panelPengguna;
    private PanelPeminjaman panelPeminjaman;
    private PanelPengembalian panelPengembalian;
    private PanelLaporan panelLaporan;

    public FormUtama() {
        setTitle("SILOG-ORMAWA — Sistem Informasi Manajemen Inventaris & Logistik HIMA TI");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1180, 720));
        setSize(1280, 780);
        setLocationRelativeTo(null);
        java.awt.Image appIcon = UITheme.getAppWindowIcon();
        if (appIcon != null) {
            setIconImage(appIcon);
        }

        initComponents();
        applyRolePermissions();
        navigateTo(CARD_BERANDA);
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG_CANVAS);

        root.add(buildSidebar(), BorderLayout.WEST);

        JPanel mainArea = new JPanel(new BorderLayout());
        mainArea.setBackground(UITheme.BG_CANVAS);
        mainArea.add(buildTopHeader(), BorderLayout.NORTH);

        // Inisialisasi semua modul panel
        panelBeranda = new PanelBeranda(this::navigateTo);
        panelBarang = new PanelBarangLogistik();
        panelKategori = new PanelKategoriBarang();
        panelInstansi = new PanelInstansiMitra();
        panelPengguna = new PanelPengguna();
        panelPeminjaman = new PanelPeminjaman();
        panelPengembalian = new PanelPengembalian();
        panelLaporan = new PanelLaporan();

        contentPanel.setBackground(UITheme.BG_CANVAS);
        contentPanel.add(panelBeranda, CARD_BERANDA);
        contentPanel.add(panelBarang, CARD_BARANG);
        contentPanel.add(panelKategori, CARD_KATEGORI);
        contentPanel.add(panelInstansi, CARD_INSTANSI);
        contentPanel.add(panelPengguna, CARD_PENGGUNA);
        contentPanel.add(panelPeminjaman, CARD_PEMINJAMAN);
        contentPanel.add(panelPengembalian, CARD_PENGEMBALIAN);
        contentPanel.add(panelLaporan, CARD_LAPORAN);

        mainArea.add(contentPanel, BorderLayout.CENTER);
        root.add(mainArea, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(256, 0));
        sidebar.setBackground(UITheme.BG_SIDEBAR);

        // Brand Header
        JPanel brand = new JPanel(new BorderLayout(12, 0));
        brand.setBackground(UITheme.BG_SIDEBAR);
        brand.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(30, 41, 59)),
                new EmptyBorder(16, 16, 16, 12)));

        JLabel iconLbl = new JLabel(UITheme.createBrandIcon(38, UITheme.PRIMARY, Color.WHITE));
        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));

        JLabel appTitle = new JLabel("SILOG-ORMAWA");
        appTitle.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 16));
        appTitle.setForeground(Color.WHITE);

        JLabel appSub = new JLabel("Logistik HIMA TI UNIKU  ");
        appSub.setFont(UITheme.FONT_SMALL);
        appSub.setForeground(UITheme.TEXT_MUTED);

        brandText.add(appTitle);
        brandText.add(Box.createVerticalStrut(2));
        brandText.add(appSub);
        brand.add(iconLbl, BorderLayout.WEST);
        brand.add(brandText, BorderLayout.CENTER);

        // Navigation Menu List
        JPanel navList = new JPanel();
        navList.setBackground(UITheme.BG_SIDEBAR);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setBorder(new EmptyBorder(14, 12, 14, 12));

        navList.add(createNavSectionLabel("UTAMA"));
        btnBeranda = addNavButton(navList, CARD_BERANDA, "Beranda / Dashboard");

        navList.add(Box.createVerticalStrut(12));
        navList.add(createNavSectionLabel("DATA MASTER (ADMIN)"));
        btnMasterBarang = addNavButton(navList, CARD_BARANG, "Data Barang Logistik");
        btnMasterKategori = addNavButton(navList, CARD_KATEGORI, "Data Kategori Barang");
        btnMasterInstansi = addNavButton(navList, CARD_INSTANSI, "Data Instansi Mitra");
        btnMasterPengguna = addNavButton(navList, CARD_PENGGUNA, "Data Pengguna");

        navList.add(Box.createVerticalStrut(12));
        navList.add(createNavSectionLabel("TRANSAKSI SIRKULASI"));
        btnPeminjaman = addNavButton(navList, CARD_PEMINJAMAN, "Peminjaman (Master-Detail)");
        btnPengembalian = addNavButton(navList, CARD_PENGEMBALIAN, "Pengembalian Barang");

        navList.add(Box.createVerticalStrut(12));
        navList.add(createNavSectionLabel("PELAPORAN"));
        btnLaporan = addNavButton(navList, CARD_LAPORAN, "Laporan & Ekspor PDF");
        navList.add(Box.createVerticalGlue());

        // Footer Profil Pengguna + Tombol Keluar
        JPanel userFooter = new JPanel(new BorderLayout(0, 10));
        userFooter.setBackground(new Color(10, 16, 30));
        userFooter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(30, 41, 59)),
                new EmptyBorder(14, 14, 14, 14)));

        Pengguna user = SessionManager.getCurrentUser();
        JPanel profileInfo = new JPanel(new BorderLayout(0, 3));
        profileInfo.setOpaque(false);

        JLabel lblNama = new JLabel(user != null ? user.getNamaLengkap() : "Pengguna");
        lblNama.setFont(UITheme.FONT_LABEL);
        lblNama.setForeground(Color.WHITE);

        JLabel lblRole = new JLabel(user != null ? user.getPeran() + "  •  @" + user.getUsername() : "-");
        lblRole.setFont(UITheme.FONT_SMALL);
        lblRole.setForeground(UITheme.TEXT_MUTED);

        profileInfo.add(lblNama, BorderLayout.NORTH);
        profileInfo.add(lblRole, BorderLayout.SOUTH);

        JButton btnLogout = UITheme.createStyledButton("Keluar (Logout)",
                new Color(51, 65, 85), Color.WHITE, null);
        btnLogout.addActionListener(e -> logout());

        userFooter.add(profileInfo, BorderLayout.CENTER);
        userFooter.add(btnLogout, BorderLayout.SOUTH);

        sidebar.add(brand, BorderLayout.NORTH);
        sidebar.add(navList, BorderLayout.CENTER);
        sidebar.add(userFooter, BorderLayout.SOUTH);
        return sidebar;
    }

    private JPanel buildTopHeader() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.BORDER_LIGHT),
                new EmptyBorder(14, 24, 14, 24)));

        JPanel titleBox = new JPanel();
        titleBox.setOpaque(false);
        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));

        lblPageTitle = new JLabel("Beranda");
        lblPageTitle.setFont(UITheme.FONT_TITLE);
        lblPageTitle.setForeground(UITheme.TEXT_PRIMARY);

        lblPageSubtitle = new JLabel("Ringkasan statistik inventaris & sirkulasi logistik HIMA TI");
        lblPageSubtitle.setFont(UITheme.FONT_SUBTITLE);
        lblPageSubtitle.setForeground(UITheme.TEXT_SECONDARY);

        titleBox.add(lblPageTitle);
        titleBox.add(lblPageSubtitle);

        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 4));
        rightBox.setOpaque(false);

        String tanggal = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.forLanguageTag("id-ID")));
        JLabel lblDate = new JLabel(tanggal + "  ");
        lblDate.setFont(UITheme.FONT_SMALL);
        lblDate.setForeground(UITheme.TEXT_SECONDARY);

        Pengguna user = SessionManager.getCurrentUser();
        boolean isAdmin = SessionManager.isAdmin();
        JLabel rolePill = UITheme.createHeaderBadge(
                user != null ? user.getPeran().toUpperCase() : "USER",
                isAdmin ? new Color(219, 234, 254) : new Color(204, 251, 241),
                isAdmin ? new Color(29, 78, 216) : new Color(15, 118, 110));

        rightBox.add(lblDate);
        rightBox.add(rolePill);

        header.add(titleBox, BorderLayout.CENTER);
        header.add(rightBox, BorderLayout.EAST);
        return header;
    }

    private JLabel createNavSectionLabel(String title) {
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font(UITheme.FONT_FAMILY, Font.BOLD, 10));
        lbl.setForeground(new Color(100, 116, 139));
        lbl.setBorder(new EmptyBorder(4, 10, 4, 10));
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        return lbl;
    }

    private JButton addNavButton(JPanel parent, String cardName, String text) {
        JButton btn = new JButton(text);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setPreferredSize(new Dimension(232, 38));
        btn.setFont(new Font(UITheme.FONT_FAMILY, Font.PLAIN, 13));
        btn.setForeground(new Color(226, 232, 240));
        btn.setBackground(UITheme.BG_SIDEBAR);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(true);
        btn.putClientProperty("FlatLaf.style",
                "arc: 8; borderWidth: 0; focusWidth: 0; hoverBackground: #1E293B; "
                + "disabledBackground: #0F172A; disabledText: #475569;");
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 12, 8, 12));
        btn.setAlignmentX(LEFT_ALIGNMENT);

        btn.addActionListener(e -> navigateTo(cardName));
        navButtons.put(cardName, btn);
        parent.add(btn);
        parent.add(Box.createVerticalStrut(3));
        return btn;
    }

    /**
     * Pembatasan hak akses menu berdasarkan peran pengguna (KF-02).
     * Peran Petugas tidak dapat mengakses seluruh menu Data Master (setEnabled(false)).
     */
    private void applyRolePermissions() {
        boolean isAdmin = SessionManager.isAdmin();

        btnMasterBarang.setEnabled(isAdmin);
        btnMasterKategori.setEnabled(isAdmin);
        btnMasterInstansi.setEnabled(isAdmin);
        btnMasterPengguna.setEnabled(isAdmin);

        if (!isAdmin) {
            String tooltip = "Akses dibatasi: hanya untuk peran Admin (Pengurus Inti)";
            JButton[] restricted = {btnMasterBarang, btnMasterKategori, btnMasterInstansi, btnMasterPengguna};
            for (JButton b : restricted) {
                b.setToolTipText(tooltip);
                b.setCursor(Cursor.getDefaultCursor());
                b.setText(b.getText() + " (Admin)");
            }
        }
    }

    public void navigateTo(String cardName) {
        // Pengamanan lapis kedua apabila Petugas mencoba membuka modul Master
        if (!SessionManager.isAdmin() && (CARD_BARANG.equals(cardName) || CARD_KATEGORI.equals(cardName)
                || CARD_INSTANSI.equals(cardName) || CARD_PENGGUNA.equals(cardName))) {
            ValidationUtil.showWarning(this, "Akses Ditolak",
                    "Menu Data Master hanya dapat diakses oleh pengguna dengan peran Admin.");
            return;
        }

        cardLayout.show(contentPanel, cardName);

        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            JButton btn = entry.getValue();
            if (!btn.isEnabled()) {
                btn.setBackground(UITheme.BG_SIDEBAR);
                continue;
            }
            boolean active = entry.getKey().equals(cardName);
            btn.setBackground(active ? UITheme.BG_SIDEBAR_ACTIVE : UITheme.BG_SIDEBAR);
            btn.setForeground(active ? Color.WHITE : new Color(203, 213, 225));
            btn.setFont(new Font(UITheme.FONT_FAMILY, active ? Font.BOLD : Font.PLAIN, 13));
        }

        switch (cardName) {
            case CARD_BERANDA -> {
                lblPageTitle.setText("Beranda");
                lblPageSubtitle.setText("Ringkasan statistik aset & riwayat transaksi logistik terkini");
                panelBeranda.refreshData();
            }
            case CARD_BARANG -> {
                lblPageTitle.setText("Master Barang Logistik");
                lblPageSubtitle.setText("Kelola daftar inventaris internal HIMA TI maupun aset mitra eksternal");
                panelBarang.refreshData();
            }
            case CARD_KATEGORI -> {
                lblPageTitle.setText("Master Kategori Barang");
                lblPageSubtitle.setText("Kelola pengelompokan kategori aset logistik");
                panelKategori.refreshData();
            }
            case CARD_INSTANSI -> {
                lblPageTitle.setText("Master Instansi Mitra");
                lblPageSubtitle.setText("Kelola data unit internal maupun instansi mitra peminjam/pemilik barang");
                panelInstansi.refreshData();
            }
            case CARD_PENGGUNA -> {
                lblPageTitle.setText("Master Pengguna");
                lblPageSubtitle.setText("Kelola akun Admin (Pengurus Inti) dan Petugas (Koor. Seksi Logistik)");
                panelPengguna.refreshData();
            }
            case CARD_PEMINJAMAN -> {
                lblPageTitle.setText("Transaksi Peminjaman Logistik (Master-Detail)");
                lblPageSubtitle.setText("Catat sirkulasi multi-barang secara atomik dengan pengurangan stok otomatis");
                panelPeminjaman.refreshData();
            }
            case CARD_PENGEMBALIAN -> {
                lblPageTitle.setText("Transaksi Pengembalian Barang");
                lblPageSubtitle.setText("Verifikasi kondisi fisik akhir, catatan LPJ, dan pemulihan stok otomatis");
                panelPengembalian.refreshData();
            }
            case CARD_LAPORAN -> {
                lblPageTitle.setText("Laporan Logistik & Ekspor PDF");
                lblPageSubtitle.setText("Saring riwayat sirkulasi, cetak Bukti Sirkulasi LPJ, dan Daftar Inventaris Murni");
                panelLaporan.refreshData();
            }
            default -> {
            }
        }
    }

    private void logout() {
        if (ValidationUtil.showConfirm(this, "Konfirmasi Keluar",
                "Apakah Anda yakin ingin keluar dari sesi saat ini?")) {
            SessionManager.clearSession();
            dispose();
            new FormLogin().setVisible(true);
        }
    }
}
