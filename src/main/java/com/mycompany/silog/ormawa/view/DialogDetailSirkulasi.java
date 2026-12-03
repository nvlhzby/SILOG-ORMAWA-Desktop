package com.mycompany.silog.ormawa.view;

import com.mycompany.silog.ormawa.model.SirkulasiDetail;
import com.mycompany.silog.ormawa.model.SirkulasiLogistik;
import com.mycompany.silog.ormawa.util.PdfReportUtil;
import com.mycompany.silog.ormawa.util.UITheme;
import com.mycompany.silog.ormawa.util.ValidationUtil;
import java.awt.BorderLayout;
import java.awt.Desktop;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Window;
import java.io.File;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;

/**
 * Dialog modal untuk menampilkan rincian lengkap satu transaksi sirkulasi
 * sekaligus mengekspor Bukti Sirkulasi LPJ ke PDF (KF-11, KF-13).
 */
public class DialogDetailSirkulasi extends JDialog {

    private final SirkulasiLogistik transaksi;

    public DialogDetailSirkulasi(Window owner, SirkulasiLogistik transaksi) {
        super(owner, "Detail Transaksi Sirkulasi — " + transaksi.getKodeTransaksi(), ModalityType.APPLICATION_MODAL);
        this.transaksi = transaksi;
        initComponents();
        setSize(940, 540);
        setLocationRelativeTo(owner);
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UITheme.BG_CANVAS);
        root.setBorder(new EmptyBorder(18, 18, 18, 18));

        // Header Info Card
        JPanel infoCard = UITheme.createCardPanel(16);
        infoCard.setLayout(new GridLayout(3, 2, 16, 8));
        infoCard.add(createInfoPair("Kode Transaksi", transaksi.getKodeTransaksi()));
        infoCard.add(createInfoPair("Status", transaksi.getStatus()));
        infoCard.add(createInfoPair("Nama Event / Acara", transaksi.getNamaEvent()));
        infoCard.add(createInfoPair("Jenis Sirkulasi", transaksi.getJenisSirkulasi()));
        infoCard.add(createInfoPair("Tanggal Pinjam / Batas Kembali",
                (transaksi.getTglPinjam() != null ? transaksi.getTglPinjam() : "-")
                + "  s/d  "
                + (transaksi.getBatasKembali() != null ? transaksi.getBatasKembali() : "-")));
        infoCard.add(createInfoPair("Petugas Pencatat", transaksi.getNamaPengguna()));

        // Detail Table Card
        JPanel tableCard = UITheme.createCardPanel(14);
        tableCard.setLayout(new BorderLayout(0, 10));
        tableCard.add(UITheme.createSectionTitle("Rincian Barang Disirkulasikan"), BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Kode", "Nama Barang", "Pemilik / Instansi", "Unit", "Kondisi Awal", "Kondisi Kembali", "Catatan LPJ"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (SirkulasiDetail d : transaksi.getDetails()) {
            model.addRow(new Object[]{
                d.getKodeBarang(),
                d.getNamaBarang(),
                d.getNamaInstansi(),
                d.getJumlahUnit() + " Unit",
                d.getKondisiAwal(),
                d.getKondisiKembali() != null ? d.getKondisiKembali() : "-",
                d.getCatatanLpj() != null ? d.getCatatanLpj() : "-"
            });
        }

        JTable table = new JTable(model);
        UITheme.styleTable(table);
        table.getColumnModel().getColumn(0).setMinWidth(85);
        table.getColumnModel().getColumn(0).setPreferredWidth(90);
        table.getColumnModel().getColumn(1).setPreferredWidth(185);
        table.getColumnModel().getColumn(2).setPreferredWidth(145);
        table.getColumnModel().getColumn(3).setPreferredWidth(60);
        table.getColumnModel().getColumn(4).setMinWidth(85);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setCellRenderer(new UITheme.BadgeCellRenderer());
        table.getColumnModel().getColumn(5).setMinWidth(105);
        table.getColumnModel().getColumn(5).setPreferredWidth(115);
        table.getColumnModel().getColumn(5).setCellRenderer(new UITheme.BadgeCellRenderer());
        table.getColumnModel().getColumn(6).setPreferredWidth(230);
        tableCard.add(UITheme.createStyledScrollPane(table), BorderLayout.CENTER);

        JLabel lblSummary = new JLabel(String.format(
                "Total Rincian: %d Jenis Barang   |   Total Unit Fisik: %d Unit",
                transaksi.getTotalJenisBarang(), transaksi.getTotalUnit()));
        lblSummary.setFont(UITheme.FONT_LABEL);
        lblSummary.setForeground(UITheme.PRIMARY_DARK);
        tableCard.add(lblSummary, BorderLayout.SOUTH);

        // Footer Buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);

        JButton btnExportPdf = UITheme.createPrimaryButton("Ekspor Bukti Sirkulasi (PDF)");
        btnExportPdf.addActionListener(e -> exportBuktiPdf());

        JButton btnClose = UITheme.createSecondaryButton("Tutup");
        btnClose.addActionListener(e -> dispose());

        footer.add(btnExportPdf);
        footer.add(btnClose);

        root.add(infoCard, BorderLayout.NORTH);
        root.add(tableCard, BorderLayout.CENTER);
        root.add(footer, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JPanel createInfoPair(String label, String value) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        JLabel l = new JLabel(label);
        l.setFont(UITheme.FONT_SMALL);
        l.setForeground(UITheme.TEXT_SECONDARY);
        JLabel v = new JLabel(value != null ? value : "-");
        v.setFont(UITheme.FONT_LABEL);
        v.setForeground(UITheme.TEXT_PRIMARY);
        p.add(l, BorderLayout.NORTH);
        p.add(v, BorderLayout.CENTER);
        return p;
    }

    private void exportBuktiPdf() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Simpan Bukti Sirkulasi LPJ (PDF)");
        chooser.setSelectedFile(new File("Bukti_Sirkulasi_" + transaksi.getKodeTransaksi() + ".pdf"));
        chooser.setFileFilter(new FileNameExtensionFilter("Dokumen PDF (*.pdf)", "pdf"));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            if (!file.getName().toLowerCase().endsWith(".pdf")) {
                file = new File(file.getAbsolutePath() + ".pdf");
            }
            try {
                PdfReportUtil.exportBuktiSirkulasi(transaksi, file);
                if (ValidationUtil.showConfirm(this, "Ekspor PDF Berhasil",
                        "Bukti Sirkulasi berhasil disimpan ke:\n" + file.getAbsolutePath()
                        + "\n\nApakah Anda ingin membuka berkas PDF sekarang?")) {
                    if (Desktop.isDesktopSupported()) {
                        Desktop.getDesktop().open(file);
                    }
                }
            } catch (Exception ex) {
                ValidationUtil.showError(this, "Gagal Ekspor PDF",
                        "Terjadi kesalahan saat membuat dokumen PDF:\n" + ex.getMessage());
            }
        }
    }
}
