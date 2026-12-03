# SILOG-ORMAWA

**Sistem Informasi Manajemen Inventaris dan Peminjaman Logistik Kepanitiaan Himpunan Mahasiswa (HIMA TI — Fakultas Ilmu Komputer, Universitas Kuningan)**

Aplikasi desktop berbasis **Java Swing + FlatLaf** dan **MySQL/MariaDB** dengan arsitektur terpisah **Model–DAO–View** untuk mengelola inventaris aset sekretariat, sirkulasi peminjaman/pengembalian lintas instansi mitra secara luring (*offline*), serta pencetakan Bukti Sirkulasi LPJ dan Laporan Inventaris dalam format PDF.

## Arsitektur Paket (`com.mycompany.silog.ormawa`)

- `config` — `DatabaseConfig` (pembacaan koneksi database dari berkas eksternal `db.properties`)
- `model` — Entitas `Pengguna`, `KategoriBarang`, `InstansiMitra`, `BarangLogistik`, `SirkulasiLogistik`, `SirkulasiDetail`, `DashboardStats`
- `dao` — Operasi basis data 100% menggunakan `PreparedStatement` + transaksi atomik (`setAutoCommit(false)`, `commit()`, `rollback()`)
- `util` — `PasswordUtil` (SHA-256), `SessionManager`, `ValidationUtil`, `UITheme`, `PdfReportUtil`
- `view` — Antarmuka Java Swing (`FormLogin`, `FormUtama`, `PanelBeranda`, 4 Modul Master CRUD, `PanelPeminjaman`, `PanelPengembalian`, `PanelLaporan`, `DialogDetailSirkulasi`)

## Persiapan Basis Data

1. Aktifkan layanan **MySQL** di **XAMPP**.
2. Jalankan skrip DDL + data uji pada [`database/silog_ormawa.sql`](database/silog_ormawa.sql) melalui phpMyAdmin atau MySQL CLI.
3. Sesuaikan pengaturan koneksi pada berkas [`db.properties`](db.properties) di root proyek (dapat diubah tanpa perlu kompilasi ulang):
   ```properties
   db.host=localhost
   db.port=3306
   db.name=silog_ormawa
   db.username=root
   db.password=
   ```

## Akun Uji Default (Password Tersimpan dalam Hash SHA-256)

| Peran | Username | Password | Hak Akses |
| :--- | :--- | :--- | :--- |
| **Admin** (Pengurus Inti) | `admin` | `admin123` | Akses penuh (Beranda, 4 Data Master, Transaksi, Semua Laporan PDF) |
| **Admin** (Pengurus Inti) | `sekum` | `sekum123` | Akses penuh |
| **Petugas** (Koor. Logistik) | `petugas` | `petugas123` | Beranda, Transaksi Peminjaman/Pengembalian, Cetak Bukti Sirkulasi LPJ (menu Data Master & Laporan khusus Admin dinonaktifkan) |
| **Petugas** (Seksi Logistik) | `logistik` | `logistik123` | Sama seperti Petugas |

## Menjalankan Proyek

1. Buka folder `SILOG-ORMAWA` di **Apache NetBeans**.
2. Pastikan proyek menggunakan **JDK 25**.
3. Klik **Clean and Build**, lalu tekan **F6 (Run Project)**.
