package com.mycompany.silog.ormawa.util;

import java.awt.Component;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;
import javax.swing.JOptionPane;

/**
 * Kumpulan aturan validasi masukan untuk menolak input tidak valid dan
 * menampilkan dialog pesan kesalahan secara konsisten di seluruh form.
 */
public final class ValidationUtil {

    public static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final Pattern KODE_BARANG_PATTERN = Pattern.compile("^[A-Za-z0-9\\-_.]{3,20}$");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9._]{3,50}$");
    private static final Pattern KONTAK_PATTERN = Pattern.compile("^[0-9+\\-\\s()]{6,25}$");

    private ValidationUtil() {
    }

    /**
     * Aturan Validasi 1: Memastikan kolom wajib tidak kosong.
     */
    public static boolean requireNotBlank(Component parent, String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            showError(parent, "Validasi Masukan Gagal",
                    "Kolom \"" + fieldName + "\" wajib diisi dan tidak boleh kosong.");
            return false;
        }
        return true;
    }

    /**
     * Aturan Validasi 2: Memastikan bilangan bulat valid dan memenuhi nilai minimum
     * (misalnya menolak angka negatif atau nol).
     */
    public static Integer parseIntegerMin(Component parent, String rawValue, String fieldName, int minValue) {
        if (!requireNotBlank(parent, rawValue, fieldName)) {
            return null;
        }
        try {
            int parsed = Integer.parseInt(rawValue.trim());
            if (parsed < minValue) {
                String syarat = (minValue == 1)
                        ? "harus berupa bilangan bulat lebih dari 0 (minimal 1)."
                        : "tidak boleh kurang dari " + minValue + ".";
                showError(parent, "Validasi Angka Gagal",
                        "Kolom \"" + fieldName + "\" " + syarat);
                return null;
            }
            return parsed;
        } catch (NumberFormatException ex) {
            showError(parent, "Validasi Format Angka Gagal",
                    "Kolom \"" + fieldName + "\" harus diisi dengan angka bulat yang valid.");
            return null;
        }
    }

    /**
     * Aturan Validasi 3: Memastikan format tanggal valid (yyyy-MM-dd).
     */
    public static LocalDate parseDate(Component parent, String rawDate, String fieldName, boolean required) {
        String trimmed = (rawDate == null) ? "" : rawDate.trim();
        if (trimmed.isEmpty()) {
            if (required) {
                showError(parent, "Validasi Tanggal Gagal",
                        "Kolom \"" + fieldName + "\" wajib diisi dengan format YYYY-MM-DD (contoh: 2026-12-03).");
            }
            return null;
        }
        try {
            return LocalDate.parse(trimmed, DATE_FORMATTER);
        } catch (DateTimeParseException ex) {
            showError(parent, "Format Tanggal Tidak Sesuai",
                    "Kolom \"" + fieldName + "\" harus menggunakan format YYYY-MM-DD (contoh: 2026-12-03).");
            return null;
        }
    }

    /**
     * Aturan Validasi 4: Memastikan format Kode Barang sesuai (huruf, angka, tanda hubung, 3-20 karakter).
     */
    public static boolean validateKodeBarang(Component parent, String kode) {
        if (!requireNotBlank(parent, kode, "Kode Barang")) {
            return false;
        }
        if (!KODE_BARANG_PATTERN.matcher(kode.trim()).matches()) {
            showError(parent, "Format Kode Barang Tidak Valid",
                    "Kode Barang harus terdiri dari 3-20 karakter (huruf, angka, atau tanda '-', contoh: ELK-001) tanpa spasi.");
            return false;
        }
        return true;
    }

    /**
     * Aturan Validasi 5: Memastikan format Username valid tanpa spasi.
     */
    public static boolean validateUsername(Component parent, String username) {
        if (!requireNotBlank(parent, username, "Username")) {
            return false;
        }
        if (!USERNAME_PATTERN.matcher(username.trim()).matches()) {
            showError(parent, "Format Username Tidak Valid",
                    "Username harus terdiri dari 3-50 karakter (huruf, angka, titik, atau garis bawah) tanpa spasi.");
            return false;
        }
        return true;
    }

    /**
     * Aturan Validasi 6: Memastikan panjang kata sandi minimal 6 karakter.
     */
    public static boolean validatePasswordStrength(Component parent, String password) {
        if (password == null || password.length() < 6) {
            showError(parent, "Kata Sandi Terlalu Pendek",
                    "Kata sandi minimal harus terdiri dari 6 karakter.");
            return false;
        }
        return true;
    }

    /**
     * Aturan Validasi 7: Memastikan nomor kontak (jika diisi) memiliki format telepon yang sah.
     */
    public static boolean validateOptionalKontak(Component parent, String kontak) {
        if (kontak == null || kontak.trim().isEmpty()) {
            return true;
        }
        if (!KONTAK_PATTERN.matcher(kontak.trim()).matches()) {
            showError(parent, "Format Kontak Tidak Valid",
                    "Nomor kontak hanya boleh berisi angka, spasi, '+', '-', atau tanda kurung (6-25 karakter).");
            return false;
        }
        return true;
    }

    /**
     * Aturan Validasi 8: Memastikan tanggal batas kembali tidak mendahului tanggal pinjam.
     */
    public static boolean validateDateRange(Component parent, LocalDate tglPinjam, LocalDate batasKembali) {
        if (tglPinjam != null && batasKembali != null && batasKembali.isBefore(tglPinjam)) {
            showError(parent, "Rentang Tanggal Tidak Valid",
                    "Tanggal Batas Kembali tidak boleh lebih awal dari Tanggal Pinjam.");
            return false;
        }
        return true;
    }

    public static void showError(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.ERROR_MESSAGE);
    }

    public static void showWarning(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.WARNING_MESSAGE);
    }

    public static void showInfo(Component parent, String title, String message) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean showConfirm(Component parent, String title, String message) {
        return JOptionPane.showConfirmDialog(parent, message, title,
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }
}
