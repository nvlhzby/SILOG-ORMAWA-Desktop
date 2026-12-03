package com.mycompany.silog.ormawa.util;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.Image;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.mycompany.silog.ormawa.model.BarangLogistik;
import com.mycompany.silog.ormawa.model.SirkulasiDetail;
import com.mycompany.silog.ormawa.model.SirkulasiLogistik;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.imageio.ImageIO;

/**
 * Generator laporan PDF untuk KF-11 (Bukti Sirkulasi LPJ),
 * KF-12 (Laporan Daftar Inventaris Murni Sekretariat), dan KF-13 (Ekspor PDF).
 */
public final class PdfReportUtil {

    private static final Font FONT_KOP_TITLE = new Font(Font.HELVETICA, 13, Font.BOLD, new Color(15, 23, 42));
    private static final Font FONT_KOP_SUB = new Font(Font.HELVETICA, 9, Font.NORMAL, new Color(71, 85, 105));
    private static final Font FONT_DOC_TITLE = new Font(Font.HELVETICA, 12, Font.BOLD, new Color(37, 99, 235));
    private static final Font FONT_LABEL = new Font(Font.HELVETICA, 9, Font.BOLD, new Color(30, 41, 59));
    private static final Font FONT_BODY = new Font(Font.HELVETICA, 9, Font.NORMAL, new Color(30, 41, 59));
    private static final Font FONT_TH = new Font(Font.HELVETICA, 9, Font.BOLD, Color.WHITE);
    private static final Font FONT_FOOTER = new Font(Font.HELVETICA, 8, Font.ITALIC, new Color(100, 116, 139));

    private static final Color HEADER_BG = new Color(30, 58, 138);
    private static final Color STRIPE_BG = new Color(248, 250, 252);
    private static final Color BORDER_COLOR = new Color(203, 213, 225);

    private PdfReportUtil() {
    }

    /**
     * KF-11 & KF-13: Mencetak / mengekspor Bukti Sirkulasi Peminjaman untuk Lampiran LPJ.
     */
    public static void exportBuktiSirkulasi(SirkulasiLogistik trx, File outputFile)
            throws IOException, DocumentException {
        Document doc = new Document(PageSize.A4, 42, 42, 36, 36);
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            PdfWriter.getInstance(doc, fos);
            doc.open();

            addKopSurat(doc, "BUKTI SIRKULASI LOGISTIK (LAMPIRAN LPJ)");

            PdfPTable meta = new PdfPTable(4);
            meta.setWidthPercentage(100);
            meta.setWidths(new float[]{22f, 28f, 22f, 28f});
            meta.setSpacingAfter(12);

            addMetaRow(meta, "Kode Transaksi", trx.getKodeTransaksi(), "Status", trx.getStatus());
            addMetaRow(meta, "Nama Acara / Event", trx.getNamaEvent(), "Jenis Sirkulasi", trx.getJenisSirkulasi());
            addMetaRow(meta, "Tanggal Pinjam",
                    trx.getTglPinjam() != null ? trx.getTglPinjam().toString() : "-",
                    "Batas Kembali",
                    trx.getBatasKembali() != null ? trx.getBatasKembali().toString() : "-");
            addMetaRow(meta, "Petugas Pencatat",
                    trx.getNamaPengguna() != null ? trx.getNamaPengguna() : "-",
                    "Dicetak Pada",
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")));
            doc.add(meta);

            PdfPTable table = new PdfPTable(7);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{6f, 13f, 23f, 16f, 8f, 14f, 20f});
            table.setSpacingAfter(10);

            String[] headers = {"No", "Kode", "Nama Barang", "Pemilik/Instansi", "Unit", "Kondisi Awal/Akhir", "Catatan LPJ"};
            for (String h : headers) {
                table.addCell(createHeaderCell(h));
            }

            int no = 1;
            int totalUnit = 0;
            for (SirkulasiDetail d : trx.getDetails()) {
                Color rowBg = (no % 2 == 0) ? STRIPE_BG : Color.WHITE;
                String kondisi = d.getKondisiAwal()
                        + (d.getKondisiKembali() != null && !d.getKondisiKembali().isBlank()
                        ? " -> " + d.getKondisiKembali() : "");
                table.addCell(createBodyCell(String.valueOf(no), Element.ALIGN_CENTER, rowBg));
                table.addCell(createBodyCell(d.getKodeBarang(), Element.ALIGN_LEFT, rowBg));
                table.addCell(createBodyCell(d.getNamaBarang(), Element.ALIGN_LEFT, rowBg));
                table.addCell(createBodyCell(d.getNamaInstansi() != null ? d.getNamaInstansi() : "-", Element.ALIGN_LEFT, rowBg));
                table.addCell(createBodyCell(String.valueOf(d.getJumlahUnit()), Element.ALIGN_CENTER, rowBg));
                table.addCell(createBodyCell(kondisi, Element.ALIGN_LEFT, rowBg));
                table.addCell(createBodyCell(d.getCatatanLpj() != null ? d.getCatatanLpj() : "-", Element.ALIGN_LEFT, rowBg));
                totalUnit += d.getJumlahUnit();
                no++;
            }
            doc.add(table);

            Paragraph ringkasan = new Paragraph(
                    String.format("Total Rincian: %d Jenis Barang  |  Total Unit Fisik: %d Unit",
                            trx.getDetails().size(), totalUnit),
                    FONT_LABEL);
            ringkasan.setSpacingAfter(24);
            doc.add(ringkasan);

            addSignatureBlock(doc, "Koordinator Seksi Logistik",
                    trx.getNamaPengguna() != null ? trx.getNamaPengguna() : "( ...................... )",
                    "Pengurus Inti / Sekretaris Umum", "HIMA TI FKOM UNIKU");

            addFooter(doc);
            doc.close();
        }
    }

    /**
     * KF-12 & KF-13: Laporan Daftar Inventaris Murni Sekretariat HIMA TI (khusus Admin).
     */
    public static void exportDaftarInventarisMurni(List<BarangLogistik> items, File outputFile)
            throws IOException, DocumentException {
        Document doc = new Document(PageSize.A4, 40, 40, 36, 36);
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            PdfWriter.getInstance(doc, fos);
            doc.open();

            addKopSurat(doc, "LAPORAN DAFTAR INVENTARIS MURNI SEKRETARIAT");

            int totalUnit = items.stream().mapToInt(BarangLogistik::getJumlahStok).sum();
            long kondisiBaik = items.stream().filter(b -> "Baik".equalsIgnoreCase(b.getKondisiTerkini())).count();
            Paragraph info = new Paragraph(
                    String.format("Tanggal Cetak: %s   |   Total Jenis Aset: %d   |   Total Unit Tersedia: %d   |   Kondisi Baik: %d",
                            LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                            items.size(), totalUnit, kondisiBaik),
                    FONT_BODY);
            info.setSpacingAfter(10);
            doc.add(info);

            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{6f, 14f, 30f, 18f, 14f, 18f});
            table.setSpacingAfter(18);

            String[] headers = {"No", "Kode Barang", "Nama Barang", "Kategori", "Stok", "Kondisi Terkini"};
            for (String h : headers) {
                table.addCell(createHeaderCell(h));
            }

            int no = 1;
            for (BarangLogistik b : items) {
                Color rowBg = (no % 2 == 0) ? STRIPE_BG : Color.WHITE;
                table.addCell(createBodyCell(String.valueOf(no), Element.ALIGN_CENTER, rowBg));
                table.addCell(createBodyCell(b.getKodeBarang(), Element.ALIGN_LEFT, rowBg));
                table.addCell(createBodyCell(b.getNamaBarang(), Element.ALIGN_LEFT, rowBg));
                table.addCell(createBodyCell(b.getNamaKategori(), Element.ALIGN_LEFT, rowBg));
                table.addCell(createBodyCell(b.getJumlahStok() + " Unit", Element.ALIGN_CENTER, rowBg));
                table.addCell(createBodyCell(b.getKondisiTerkini(), Element.ALIGN_CENTER, rowBg));
                no++;
            }
            doc.add(table);

            addSignatureBlock(doc, "Mengetahui, Ketua Himpunan", "HIMA TI FKOM UNIKU",
                    "Sekretaris Umum / Penanggung Jawab",
                    SessionManager.isLoggedIn() ? SessionManager.getCurrentUser().getNamaLengkap() : "Admin HIMA TI");

            addFooter(doc);
            doc.close();
        }
    }

    /**
     * KF-13: Laporan Riwayat Peminjaman & Sirkulasi ber-parameter (khusus Admin).
     */
    public static void exportRiwayatPeminjaman(List<SirkulasiLogistik> list, String filterInfo, File outputFile)
            throws IOException, DocumentException {
        Document doc = new Document(PageSize.A4.rotate(), 36, 36, 32, 32);
        try (FileOutputStream fos = new FileOutputStream(outputFile)) {
            PdfWriter.getInstance(doc, fos);
            doc.open();

            addKopSurat(doc, "LAPORAN RIWAYAT SIRKULASI & PEMINJAMAN LOGISTIK");

            Paragraph filterPara = new Paragraph("Parameter Filter: " + filterInfo
                    + "   |   Total Transaksi: " + list.size()
                    + "   |   Dicetak: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")),
                    FONT_BODY);
            filterPara.setSpacingAfter(10);
            doc.add(filterPara);

            PdfPTable table = new PdfPTable(8);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{5f, 15f, 12f, 20f, 13f, 10f, 15f, 10f});
            table.setSpacingAfter(16);

            String[] headers = {"No", "Kode Transaksi", "Jenis", "Nama Event / Kegiatan", "Petugas", "Tgl Pinjam", "Ringkasan Barang", "Status"};
            for (String h : headers) {
                table.addCell(createHeaderCell(h));
            }

            int no = 1;
            for (SirkulasiLogistik s : list) {
                Color rowBg = (no % 2 == 0) ? STRIPE_BG : Color.WHITE;
                table.addCell(createBodyCell(String.valueOf(no), Element.ALIGN_CENTER, rowBg));
                table.addCell(createBodyCell(s.getKodeTransaksi(), Element.ALIGN_LEFT, rowBg));
                table.addCell(createBodyCell(s.getJenisSirkulasi(), Element.ALIGN_LEFT, rowBg));
                table.addCell(createBodyCell(s.getNamaEvent(), Element.ALIGN_LEFT, rowBg));
                table.addCell(createBodyCell(s.getNamaPengguna(), Element.ALIGN_LEFT, rowBg));
                table.addCell(createBodyCell(s.getTglPinjam() != null ? s.getTglPinjam().toString() : "-", Element.ALIGN_CENTER, rowBg));
                table.addCell(createBodyCell(s.getRingkasanBarang() != null ? s.getRingkasanBarang()
                        : s.getTotalJenisBarang() + " jenis (" + s.getTotalUnit() + " unit)", Element.ALIGN_LEFT, rowBg));
                table.addCell(createBodyCell(s.getStatus(), Element.ALIGN_CENTER, rowBg));
                no++;
            }
            doc.add(table);

            addFooter(doc);
            doc.close();
        }
    }

    private static void addKopSurat(Document doc, String judulDokumen) throws DocumentException {
        BufferedImage logoBuf = UITheme.loadHimaLogo();
        if (logoBuf != null) {
            try {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                ImageIO.write(logoBuf, "png", baos);
                Image pdfLogo = Image.getInstance(baos.toByteArray());
                pdfLogo.scaleToFit(46, 46);

                PdfPTable kop = new PdfPTable(3);
                kop.setWidthPercentage(100);
                kop.setWidths(new float[]{12f, 76f, 12f});
                kop.setSpacingAfter(6);

                PdfPCell logoCell = new PdfPCell(pdfLogo);
                logoCell.setBorder(Rectangle.NO_BORDER);
                logoCell.setHorizontalAlignment(Element.ALIGN_CENTER);
                logoCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                kop.addCell(logoCell);

                PdfPCell textCell = new PdfPCell();
                textCell.setBorder(Rectangle.NO_BORDER);
                textCell.setVerticalAlignment(Element.ALIGN_MIDDLE);
                Paragraph org = new Paragraph("HIMPUNAN MAHASISWA TEKNIK INFORMATIKA (HIMA TI)", FONT_KOP_TITLE);
                org.setAlignment(Element.ALIGN_CENTER);
                Paragraph fak = new Paragraph(
                        "FAKULTAS ILMU KOMPUTER — UNIVERSITAS KUNINGAN\n"
                        + "Kampus 2 Jl. Pramuka No. 67, Purwawinangun, Kabupaten Kuningan, Jawa Barat",
                        FONT_KOP_SUB);
                fak.setAlignment(Element.ALIGN_CENTER);
                textCell.addElement(org);
                textCell.addElement(fak);
                kop.addCell(textCell);

                PdfPCell spacer = new PdfPCell(new Phrase(""));
                spacer.setBorder(Rectangle.NO_BORDER);
                kop.addCell(spacer);

                doc.add(kop);
            } catch (IOException ex) {
                addKopTextOnly(doc);
            }
        } else {
            addKopTextOnly(doc);
        }

        PdfPTable line = new PdfPTable(1);
        line.setWidthPercentage(100);
        PdfPCell cell = new PdfPCell(new Phrase(""));
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderWidthBottom(1.5f);
        cell.setBorderColorBottom(HEADER_BG);
        cell.setFixedHeight(2f);
        line.addCell(cell);
        line.setSpacingAfter(10);
        doc.add(line);

        Paragraph title = new Paragraph(judulDokumen, FONT_DOC_TITLE);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(12);
        doc.add(title);
    }

    private static void addKopTextOnly(Document doc) throws DocumentException {
        Paragraph org = new Paragraph("HIMPUNAN MAHASISWA TEKNIK INFORMATIKA (HIMA TI)", FONT_KOP_TITLE);
        org.setAlignment(Element.ALIGN_CENTER);
        doc.add(org);

        Paragraph fak = new Paragraph(
                "FAKULTAS ILMU KOMPUTER — UNIVERSITAS KUNINGAN\n"
                + "Kampus 2 Jl. Pramuka No. 67, Purwawinangun, Kabupaten Kuningan, Jawa Barat",
                FONT_KOP_SUB);
        fak.setAlignment(Element.ALIGN_CENTER);
        fak.setSpacingAfter(8);
        doc.add(fak);
    }

    private static void addMetaRow(PdfPTable table, String k1, String v1, String k2, String v2) {
        table.addCell(createMetaCell(k1, true));
        table.addCell(createMetaCell(": " + (v1 != null ? v1 : "-"), false));
        table.addCell(createMetaCell(k2, true));
        table.addCell(createMetaCell(": " + (v2 != null ? v2 : "-"), false));
    }

    private static PdfPCell createMetaCell(String text, boolean bold) {
        PdfPCell cell = new PdfPCell(new Phrase(text, bold ? FONT_LABEL : FONT_BODY));
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setPadding(4);
        return cell;
    }

    private static PdfPCell createHeaderCell(String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FONT_TH));
        cell.setBackgroundColor(HEADER_BG);
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(6);
        cell.setBorderColor(HEADER_BG);
        return cell;
    }

    private static PdfPCell createBodyCell(String text, int align, Color bg) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "-", FONT_BODY));
        cell.setBackgroundColor(bg);
        cell.setHorizontalAlignment(align);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(5);
        cell.setBorderColor(BORDER_COLOR);
        return cell;
    }

    private static void addSignatureBlock(Document doc, String leftRole, String leftName,
            String rightRole, String rightName) throws DocumentException {
        PdfPTable sig = new PdfPTable(2);
        sig.setWidthPercentage(100);
        sig.setSpacingBefore(12);

        PdfPCell left = new PdfPCell();
        left.setBorder(Rectangle.NO_BORDER);
        left.setHorizontalAlignment(Element.ALIGN_CENTER);
        Paragraph lp = new Paragraph(leftRole + "\n\n\n\n" + leftName, FONT_BODY);
        lp.setAlignment(Element.ALIGN_CENTER);
        left.addElement(lp);

        PdfPCell right = new PdfPCell();
        right.setBorder(Rectangle.NO_BORDER);
        right.setHorizontalAlignment(Element.ALIGN_CENTER);
        Paragraph rp = new Paragraph(rightRole + "\n\n\n\n" + rightName, FONT_BODY);
        rp.setAlignment(Element.ALIGN_CENTER);
        right.addElement(rp);

        sig.addCell(left);
        sig.addCell(right);
        doc.add(sig);
    }

    private static void addFooter(Document doc) throws DocumentException {
        Paragraph foot = new Paragraph(
                "\nDokumen ini dihasilkan secara otomatis oleh aplikasi desktop SILOG-ORMAWA (HIMA TI UNIKU).",
                FONT_FOOTER);
        foot.setAlignment(Element.ALIGN_RIGHT);
        doc.add(foot);
    }
}
