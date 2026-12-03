package com.mycompany.silog.ormawa.util;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

/**
 * Tema visual modern berbasis FlatLaf untuk aplikasi desktop SILOG-ORMAWA.
 */
public final class UITheme {

    // Palet Warna Utama (Modern Slate & Royal Cobalt)
    public static final Color BG_CANVAS = new Color(244, 247, 251);
    public static final Color BG_CARD = Color.WHITE;
    public static final Color BG_SIDEBAR = new Color(15, 23, 42);
    public static final Color BG_SIDEBAR_HOVER = new Color(30, 41, 59);
    public static final Color BG_SIDEBAR_ACTIVE = new Color(37, 99, 235);

    public static final Color PRIMARY = new Color(37, 99, 235);
    public static final Color PRIMARY_DARK = new Color(29, 78, 216);
    public static final Color ACCENT_TEAL = new Color(13, 148, 136);
    public static final Color SUCCESS = new Color(22, 163, 74);
    public static final Color WARNING = new Color(217, 119, 6);
    public static final Color DANGER = new Color(220, 38, 38);

    public static final Color TEXT_PRIMARY = new Color(15, 23, 42);
    public static final Color TEXT_SECONDARY = new Color(100, 116, 139);
    public static final Color TEXT_MUTED = new Color(148, 163, 184);
    public static final Color BORDER_LIGHT = new Color(226, 232, 240);
    public static final Color ROW_ALT = new Color(248, 250, 252);
    public static final Color ROW_SELECTED = new Color(219, 234, 254);

    // Tipografi
    public static final String FONT_FAMILY = "Segoe UI";
    public static final Font FONT_TITLE = new Font(FONT_FAMILY, Font.BOLD, 21);
    public static final Font FONT_SUBTITLE = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_SECTION = new Font(FONT_FAMILY, Font.BOLD, 14);
    public static final Font FONT_LABEL = new Font(FONT_FAMILY, Font.BOLD, 12);
    public static final Font FONT_BODY = new Font(FONT_FAMILY, Font.PLAIN, 13);
    public static final Font FONT_SMALL = new Font(FONT_FAMILY, Font.PLAIN, 11);
    public static final Font FONT_STAT_NUM = new Font(FONT_FAMILY, Font.BOLD, 26);

    private UITheme() {
    }

    public static void setupLookAndFeel() {
        try {
            FlatLightLaf.setup();
            UIManager.put("defaultFont", FONT_BODY);
            UIManager.put("Button.arc", 10);
            UIManager.put("Component.arc", 10);
            UIManager.put("TextComponent.arc", 10);
            UIManager.put("ProgressBar.arc", 10);
            UIManager.put("ScrollBar.thumbArc", 999);
            UIManager.put("ScrollBar.width", 10);
            UIManager.put("Component.focusWidth", 1);
            UIManager.put("Component.focusColor", PRIMARY);
            UIManager.put("Table.showHorizontalLines", true);
            UIManager.put("Table.showVerticalLines", false);
            UIManager.put("Table.gridColor", BORDER_LIGHT);
            UIManager.put("TableHeader.background", new Color(241, 245, 249));
            UIManager.put("TableHeader.foreground", TEXT_PRIMARY);
            UIManager.put("TableHeader.font", FONT_LABEL);
            UIManager.put("TableHeader.height", 36);
        } catch (Exception ex) {
            System.err.println("Gagal inisialisasi FlatLaf: " + ex.getMessage());
        }
    }

    /**
     * Panel kartu modern dengan sudut membulat dan garis tepi halus.
     */
    public static JPanel createCardPanel(int padding) {
        JPanel panel = new RoundedPanel(14, BG_CARD, BORDER_LIGHT);
        panel.setBorder(new EmptyBorder(padding, padding, padding, padding));
        return panel;
    }

    public static JButton createPrimaryButton(String text) {
        return createStyledButton(text, PRIMARY, Color.WHITE, null);
    }

    public static JButton createSuccessButton(String text) {
        return createStyledButton(text, SUCCESS, Color.WHITE, null);
    }

    public static JButton createDangerButton(String text) {
        return createStyledButton(text, DANGER, Color.WHITE, null);
    }

    public static JButton createWarningButton(String text) {
        return createStyledButton(text, WARNING, Color.WHITE, null);
    }

    public static JButton createSecondaryButton(String text) {
        return createStyledButton(text, new Color(241, 245, 249), TEXT_PRIMARY, BORDER_LIGHT);
    }

    public static JButton createStyledButton(String text, Color bg, Color fg, Color border) {
        JButton btn = new JButton(text);
        btn.setFont(new Font(FONT_FAMILY, Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (border != null) {
            btn.putClientProperty("JButton.buttonType", "roundRect");
            btn.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(border, 1, true),
                    new EmptyBorder(7, 13, 7, 13)));
        } else {
            btn.setMargin(new Insets(7, 14, 7, 14));
        }
        return btn;
    }

    public static JLabel createFieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    public static JLabel createSectionTitle(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_SECTION);
        lbl.setForeground(TEXT_PRIMARY);
        return lbl;
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(34);
        table.setFont(FONT_BODY);
        table.setForeground(TEXT_PRIMARY);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(ROW_SELECTED);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER_LIGHT);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_LABEL);
        header.setBackground(new Color(241, 245, 249));
        header.setForeground(TEXT_SECONDARY);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));

        DefaultTableCellRenderer defaultRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    setBackground(row % 2 == 0 ? Color.WHITE : ROW_ALT);
                    setForeground(TEXT_PRIMARY);
                } else {
                    setBackground(ROW_SELECTED);
                    setForeground(TEXT_PRIMARY);
                }
                return this;
            }
        };
        table.setDefaultRenderer(Object.class, defaultRenderer);
        table.setDefaultRenderer(Integer.class, defaultRenderer);
    }

    public static JScrollPane createStyledScrollPane(Component view) {
        JScrollPane scroll = new JScrollPane(view);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER_LIGHT, 1, true));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    /**
     * Membuat kartu ringkasan KPI untuk Dashboard / Laporan dengan aksen warna yang
     * mengikuti sudut membulat kartu secara presisi.
     */
    public static JPanel createStatCard(String title, JLabel valueLabel, String subtitle, Color accentColor) {
        JPanel card = new RoundedPanel(14, BG_CARD, BORDER_LIGHT) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(accentColor);
                g2.fill(new RoundRectangle2D.Double(10, 12, 4, getHeight() - 24, 4, 4));
                g2.dispose();
            }
        };
        card.setLayout(new BorderLayout(0, 6));
        card.setBorder(new EmptyBorder(14, 24, 14, 16));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(FONT_LABEL);
        lblTitle.setForeground(TEXT_SECONDARY);

        valueLabel.setFont(FONT_STAT_NUM);
        valueLabel.setForeground(TEXT_PRIMARY);

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(FONT_SMALL);
        lblSub.setForeground(TEXT_MUTED);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(lblSub, BorderLayout.SOUTH);
        return card;
    }

    /**
     * Renderer lencana (badge) berwarna untuk kolom status/peran/kondisi pada JTable.
     */
    public static class BadgeCellRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            String text = value == null ? "-" : value.toString();
            JPanel wrapper = new JPanel(new BorderLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    Color[] colors = resolveBadgeColors(text);
                    Font badgeFont = new Font(FONT_FAMILY, Font.BOLD, 11);
                    g2.setFont(badgeFont);
                    FontMetrics fm = g2.getFontMetrics();
                    int textW = fm.stringWidth(text);
                    int pillW = Math.min(getWidth() - 12, textW + 14);
                    int pillH = 22;
                    int x = 6;
                    int y = (getHeight() - pillH) / 2;

                    g2.setColor(colors[0]);
                    g2.fill(new RoundRectangle2D.Double(x, y, pillW, pillH, 11, 11));
                    g2.setColor(colors[1]);
                    g2.drawString(text, x + 7, y + ((pillH - fm.getHeight()) / 2) + fm.getAscent());
                    g2.dispose();
                }
            };
            wrapper.setOpaque(true);
            wrapper.setBackground(isSelected ? ROW_SELECTED : (row % 2 == 0 ? Color.WHITE : ROW_ALT));
            return wrapper;
        }

        private Color[] resolveBadgeColors(String text) {
            String lower = text.toLowerCase();
            if (lower.contains("selesai") || lower.equals("baik") || lower.equals("internal")) {
                return new Color[]{new Color(220, 252, 231), new Color(21, 128, 61)};
            }
            if (lower.contains("dipinjam") || lower.equals("admin") || lower.contains("pakai")) {
                return new Color[]{new Color(219, 234, 254), new Color(29, 78, 216)};
            }
            if (lower.contains("ringan") || lower.equals("eksternal") || lower.contains("masuk")) {
                return new Color[]{new Color(254, 243, 199), new Color(180, 83, 9)};
            }
            if (lower.contains("berat") || lower.contains("hilang") || lower.contains("keluar")) {
                return new Color[]{new Color(254, 226, 226), new Color(185, 28, 28)};
            }
            if (lower.equals("petugas")) {
                return new Color[]{new Color(204, 251, 241), new Color(15, 118, 110)};
            }
            return new Color[]{new Color(241, 245, 249), new Color(71, 85, 105)};
        }
    }

    /**
     * Panel dengan sudut membulat bersih.
     */
    public static class RoundedPanel extends JPanel {

        private final int radius;
        private final Color fillColor;
        private final Color borderColor;

        public RoundedPanel(int radius, Color fillColor, Color borderColor) {
            this.radius = radius;
            this.fillColor = fillColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth() - 1;
            int h = getHeight() - 1;
            g2.setColor(fillColor);
            g2.fill(new RoundRectangle2D.Double(0, 0, w, h, radius, radius));
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.setStroke(new BasicStroke(1f));
                g2.draw(new RoundRectangle2D.Double(0, 0, w, h, radius, radius));
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    private static final String[] LOGO_RESOURCE_PATHS = {
        "/images/logo-hima.png",
        "/images/logo-hima.jpg",
        "/images/logo-hima.jpeg"
    };

    private static final String[] LOGO_FILE_PATHS = {
        "src/main/resources/images/logo-hima.png",
        "src/main/resources/images/logo-hima.jpg",
        "images/logo-hima.png",
        "images/logo-hima.jpg"
    };

    /**
     * Memuat gambar logo HIMA TI dari classpath (/images/logo-hima.png) atau
     * folder proyek. Mengembalikan null jika berkas logo belum ditambahkan.
     */
    public static BufferedImage loadHimaLogo() {
        for (String resPath : LOGO_RESOURCE_PATHS) {
            try (InputStream in = UITheme.class.getResourceAsStream(resPath)) {
                if (in != null) {
                    BufferedImage img = ImageIO.read(in);
                    if (img != null) {
                        return img;
                    }
                }
            } catch (IOException ignored) {
            }
        }
        for (String filePath : LOGO_FILE_PATHS) {
            File f = new File(filePath);
            if (f.exists() && f.isFile()) {
                try {
                    BufferedImage img = ImageIO.read(f);
                    if (img != null) {
                        return img;
                    }
                } catch (IOException ignored) {
                }
            }
        }
        return null;
    }

    /**
     * Mengembalikan ikon jendela (title bar & taskbar) jika logo HIMA tersedia.
     */
    public static Image getAppWindowIcon() {
        BufferedImage logo = loadHimaLogo();
        if (logo == null) {
            return null;
        }
        return scaleImageSmooth(logo, 64, 64);
    }

    /**
     * Multi-step progressive downscaling agar pengecilan gambar resolusi tinggi
     * di Java2D tetap halus dan tajam (tidak pecah/aliasing).
     */
    private static BufferedImage scaleImageSmooth(BufferedImage src, int targetW, int targetH) {
        double scale = Math.min((double) targetW / src.getWidth(), (double) targetH / src.getHeight());
        int finalW = Math.max(1, (int) Math.round(src.getWidth() * scale));
        int finalH = Math.max(1, (int) Math.round(src.getHeight() * scale));

        BufferedImage current = src;
        int curW = src.getWidth();
        int curH = src.getHeight();

        // Perkecil bertahap maksimal 50% per langkah hingga mendekati ukuran akhir
        while (curW / 2 >= finalW && curH / 2 >= finalH) {
            curW = Math.max(finalW, curW / 2);
            curH = Math.max(finalH, curH / 2);
            BufferedImage step = new BufferedImage(curW, curH, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = step.createGraphics();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.drawImage(current, 0, 0, curW, curH, null);
            g2.dispose();
            current = step;
        }

        if (curW == finalW && curH == finalH) {
            return current;
        }

        BufferedImage dst = new BufferedImage(finalW, finalH, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = dst.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.drawImage(current, 0, 0, finalW, finalH, null);
        g2.dispose();
        return dst;
    }

    /**
     * Ikon brand SILOG-ORMAWA: otomatis menampilkan logo HIMA TI jika file
     * src/main/resources/images/logo-hima.png tersedia, atau fallback ke ikon vektor bawaan.
     * Dirender pada resolusi 2x agar tetap tajam pada layar Windows HiDPI.
     */
    public static Icon createBrandIcon(int size, Color bgColor, Color strokeColor) {
        BufferedImage logoImg = loadHimaLogo();
        if (logoImg != null) {
            int pad = Math.max(4, size / 12);
            int maxLogical = size - (pad * 2);
            double ratio = Math.min((double) maxLogical / logoImg.getWidth(), (double) maxLogical / logoImg.getHeight());
            int drawW = Math.max(1, (int) Math.round(logoImg.getWidth() * ratio));
            int drawH = Math.max(1, (int) Math.round(logoImg.getHeight() * ratio));
            // Siapkan versi 2x HiDPI agar tajam saat digambar pada DPI 125%-200%
            BufferedImage scaled2x = scaleImageSmooth(logoImg, drawW * 2, drawH * 2);
            return new Icon() {
                @Override
                public void paintIcon(Component c, Graphics g, int x, int y) {
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
                    g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                    g2.setColor(new Color(255, 255, 255, 240));
                    g2.fill(new RoundRectangle2D.Double(x, y, size, size, size * 0.24, size * 0.24));
                    int imgX = x + (size - drawW) / 2;
                    int imgY = y + (size - drawH) / 2;
                    g2.drawImage(scaled2x, imgX, imgY, drawW, drawH, null);
                    g2.dispose();
                }

                @Override
                public int getIconWidth() {
                    return size;
                }

                @Override
                public int getIconHeight() {
                    return size;
                }
            };
        }

        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bgColor);
                g2.fill(new RoundRectangle2D.Double(x, y, size, size, size * 0.28, size * 0.28));

                g2.setColor(strokeColor);
                g2.setStroke(new BasicStroke(Math.max(1.8f, size / 18f), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int m = size / 4;
                int w = size - (m * 2);
                int topY = y + m + 2;
                int boxH = w - 2;

                // Kotak logistik + garis tutup
                g2.drawRoundRect(x + m, topY + boxH / 4, w, (boxH * 3) / 4, 4, 4);
                g2.drawLine(x + m - 2, topY + boxH / 4, x + m + w + 2, topY + boxH / 4);
                g2.drawRoundRect(x + m + w / 4, topY, w / 2, boxH / 4, 3, 3);
                g2.drawLine(x + m + w / 3, topY + (boxH * 5) / 8, x + m + (w * 2) / 3, topY + (boxH * 5) / 8);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    public static JLabel createHeaderBadge(String text, Color bg, Color fg) {
        JLabel lbl = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        lbl.setFont(new Font(FONT_FAMILY, Font.BOLD, 11));
        lbl.setForeground(fg);
        lbl.setOpaque(false);
        lbl.setBorder(new EmptyBorder(4, 10, 4, 10));
        return lbl;
    }
}
