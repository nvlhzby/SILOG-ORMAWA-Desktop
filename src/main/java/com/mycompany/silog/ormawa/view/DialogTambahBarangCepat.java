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
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Window;
import java.sql.SQLException;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;

/**
 * Dialog pendaftaran cepat Barang Logistik (khusus Admin) langsung dari
 * form Transaksi Peminjaman agar tidak perlu keluar dari halaman transaksi
 * ketika meminjam barang baru dari instansi eksternal.
 */
public class DialogTambahBarangCepat extends JDialog {

    private final BarangLogistikDAO barangDAO = new BarangLogistikDAO();
    private final KategoriBarangDAO kategoriDAO = new KategoriBarangDAO();
    private final InstansiMitraDAO instansiDAO = new InstansiMitraDAO();

    private final String jenisInstansiTarget;
    private final Integer preselectedInstansiId;

    private JTextField txtKode;
    private JTextField txtNama;
    private JComboBox<KategoriBarang> cmbKategori;
    private JComboBox<InstansiMitra> cmbInstansi;
    private JTextField txtStok;
    private JComboBox<String> cmbKondisi;

    private BarangLogistik createdBarang;

    public DialogTambahBarangCepat(Window owner, String jenisInstansiTarget, Integer preselectedInstansiId) {
        super(owner,
                "Eksternal".equalsIgnoreCase(jenisInstansiTarget)
                        ? "Daftarkan Barang Eksternal Baru"
                        : "Daftarkan Barang Internal Baru",
                ModalityType.APPLICATION_MODAL);
        this.jenisInstansiTarget = jenisInstansiTarget;
        this.preselectedInstansiId = preselectedInstansiId;
        initComponents();
        loadDropdowns();
        pack();
        setSize(510, 525);
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UITheme.BG_CANVAS);
        root.setBorder(new EmptyBorder(18, 18, 18, 18));

        JPanel card = UITheme.createCardPanel(18);
        card.setLayout(new BorderLayout(0, 12));

        JPanel header = new JPanel(new BorderLayout(0, 3));
        header.setOpaque(false);
        boolean isEksternal = "Eksternal".equalsIgnoreCase(jenisInstansiTarget);
        header.add(UITheme.createSectionTitle(isEksternal
                ? "Tambah Aset Instansi Eksternal"
                : "Tambah Aset Inventaris Internal"), BorderLayout.NORTH);
        JLabel sub = new JLabel(isEksternal
                ? "Daftarkan barang milik instansi luar untuk dipinjam masuk HIMA TI."
                : "Daftarkan barang baru milik internal sekretariat HIMA TI.");
        sub.setFont(UITheme.FONT_SMALL);
        sub.setForeground(UITheme.TEXT_SECONDARY);
        header.add(sub, BorderLayout.SOUTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1.0;

        int row = 0;
        g.gridy = row++; g.insets = new Insets(2, 0, 3, 0);
        form.add(UITheme.createFieldLabel("Kode Barang * (contoh: EKS-001 / ELK-003)"), g);
        g.gridy = row++; g.insets = new Insets(0, 0, 8, 0);
        txtKode = new JTextField();
        txtKode.putClientProperty("JTextField.placeholderText", isEksternal ? "Misal: EKS-001" : "Misal: ELK-003");
        form.add(txtKode, g);

        g.gridy = row++; g.insets = new Insets(2, 0, 3, 0);
        form.add(UITheme.createFieldLabel("Nama Barang *"), g);
        g.gridy = row++; g.insets = new Insets(0, 0, 8, 0);
        txtNama = new JTextField();
        txtNama.putClientProperty("JTextField.placeholderText", "Misal: Tenda Lipat 3x3m / Kursi Lipat");
        form.add(txtNama, g);

        g.gridy = row++; g.insets = new Insets(2, 0, 3, 0);
        form.add(UITheme.createFieldLabel("Kategori Barang *"), g);
        g.gridy = row++; g.insets = new Insets(0, 0, 8, 0);
        cmbKategori = new JComboBox<>();
        form.add(cmbKategori, g);

        g.gridy = row++; g.insets = new Insets(2, 0, 3, 0);
        form.add(UITheme.createFieldLabel("Instansi Pemilik (" + jenisInstansiTarget + ") *"), g);
        g.gridy = row++; g.insets = new Insets(0, 0, 8, 0);
        cmbInstansi = new JComboBox<>();
        form.add(cmbInstansi, g);

        // Baris Jumlah Stok & Kondisi berdampingan
        JPanel pairPanel = new JPanel(new GridBagLayout());
        pairPanel.setOpaque(false);
        GridBagConstraints p = new GridBagConstraints();
        p.fill = GridBagConstraints.HORIZONTAL;
        p.insets = new Insets(2, 0, 3, 8);
        p.gridx = 0; p.gridy = 0; p.weightx = 0.45;
        pairPanel.add(UITheme.createFieldLabel("Jumlah Stok * (>= 1)"), p);
        p.gridx = 1; p.weightx = 0.55; p.insets = new Insets(2, 8, 3, 0);
        pairPanel.add(UITheme.createFieldLabel("Kondisi Awal *"), p);

        p.gridx = 0; p.gridy = 1; p.insets = new Insets(0, 0, 0, 8);
        txtStok = new JTextField("1");
        pairPanel.add(txtStok, p);
        p.gridx = 1; p.insets = new Insets(0, 8, 0, 0);
        cmbKondisi = new JComboBox<>(new String[]{"Baik", "Rusak Ringan"});
        pairPanel.add(cmbKondisi, p);

        g.gridy = row; g.insets = new Insets(0, 0, 4, 0);
        form.add(pairPanel, g);

        card.add(header, BorderLayout.NORTH);
        card.add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        footer.setOpaque(false);
        JButton btnBatal = UITheme.createSecondaryButton("Batal");
        btnBatal.addActionListener(e -> dispose());
        JButton btnSimpan = UITheme.createPrimaryButton("Simpan & Pilih Barang");
        btnSimpan.addActionListener(e -> simpanBarang());
        getRootPane().setDefaultButton(btnSimpan);

        footer.add(btnBatal);
        footer.add(btnSimpan);

        root.add(card, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void loadDropdowns() {
        try {
            cmbKategori.removeAllItems();
            for (KategoriBarang k : kategoriDAO.findAll("")) {
                cmbKategori.addItem(k);
            }

            cmbInstansi.removeAllItems();
            List<InstansiMitra> instList = instansiDAO.findAll("", jenisInstansiTarget);
            for (InstansiMitra i : instList) {
                cmbInstansi.addItem(i);
                if (preselectedInstansiId != null && i.getIdInstansi() == preselectedInstansiId) {
                    cmbInstansi.setSelectedItem(i);
                }
            }
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Kesalahan Database", ex.getMessage());
        }
    }

    private void simpanBarang() {
        if (!ValidationUtil.validateKodeBarang(this, txtKode.getText())) {
            txtKode.requestFocus();
            return;
        }
        if (!ValidationUtil.requireNotBlank(this, txtNama.getText(), "Nama Barang")) {
            txtNama.requestFocus();
            return;
        }
        KategoriBarang kat = (KategoriBarang) cmbKategori.getSelectedItem();
        InstansiMitra inst = (InstansiMitra) cmbInstansi.getSelectedItem();
        if (kat == null || inst == null) {
            ValidationUtil.showError(this, "Data Master Kosong",
                    "Pastikan Master Kategori Barang dan Instansi Mitra (" + jenisInstansiTarget + ") sudah terisi.");
            return;
        }
        Integer stok = ValidationUtil.parseIntegerMin(this, txtStok.getText(), "Jumlah Stok", 1);
        if (stok == null) {
            txtStok.requestFocus();
            return;
        }

        String kode = txtKode.getText().trim().toUpperCase();
        try {
            if (barangDAO.existsByKode(kode)) {
                ValidationUtil.showError(this, "Kode Barang Duplikat",
                        "Kode barang \"" + kode + "\" sudah terdaftar. Gunakan kode lain.");
                txtKode.requestFocus();
                return;
            }
            BarangLogistik barang = new BarangLogistik(
                    kode,
                    txtNama.getText().trim(),
                    kat.getIdKategori(),
                    inst.getIdInstansi(),
                    stok,
                    cmbKondisi.getSelectedItem().toString()
            );
            barangDAO.insert(barang);
            createdBarang = barangDAO.findByKode(kode);
            ValidationUtil.showInfo(this, "Barang Terdaftar",
                    "Barang \"" + barang.getNamaBarang() + "\" (" + kode + ") berhasil ditambahkan dan langsung siap dipilih.");
            dispose();
        } catch (SQLException ex) {
            ValidationUtil.showError(this, "Gagal Menyimpan", ex.getMessage());
        }
    }

    public BarangLogistik getCreatedBarang() {
        return createdBarang;
    }
}
