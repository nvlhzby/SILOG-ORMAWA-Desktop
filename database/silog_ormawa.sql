-- ============================================================================
-- SILOG-ORMAWA
-- Sistem Informasi Manajemen Inventaris dan Peminjaman Logistik Kepanitiaan
-- Himpunan Mahasiswa Teknik Informatika (HIMA TI) - Universitas Kuningan
-- Skrip DDL (6 Tabel 3NF - Sesuai Laporan Tahap 1) + Data Uji Nyata (DML)
-- ============================================================================

DROP DATABASE IF EXISTS silog_ormawa;
CREATE DATABASE IF NOT EXISTS silog_ormawa
  DEFAULT CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE silog_ormawa;

-- 1. Tabel pengguna
CREATE TABLE pengguna (
    id_pengguna INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    nama_lengkap VARCHAR(100) NOT NULL,
    peran ENUM('Admin', 'Petugas') NOT NULL
) ENGINE=InnoDB;

-- 2. Tabel kategori_barang
CREATE TABLE kategori_barang (
    id_kategori INT AUTO_INCREMENT PRIMARY KEY,
    nama_kategori VARCHAR(50) NOT NULL
) ENGINE=InnoDB;

-- 3. Tabel instansi_mitra
CREATE TABLE instansi_mitra (
    id_instansi INT AUTO_INCREMENT PRIMARY KEY,
    nama_instansi VARCHAR(100) NOT NULL,
    jenis_instansi ENUM('Internal', 'Eksternal') NOT NULL,
    kontak VARCHAR(50) NULL
) ENGINE=InnoDB;

-- 4. Tabel barang_logistik
CREATE TABLE barang_logistik (
    kode_barang VARCHAR(20) PRIMARY KEY,
    nama_barang VARCHAR(100) NOT NULL,
    id_kategori INT NOT NULL,
    id_instansi INT NOT NULL,
    jumlah_stok INT NOT NULL,
    kondisi_terkini VARCHAR(50) NOT NULL,
    CONSTRAINT fk_brg_kategori FOREIGN KEY (id_kategori)
        REFERENCES kategori_barang(id_kategori) ON UPDATE CASCADE,
    CONSTRAINT fk_brg_instansi FOREIGN KEY (id_instansi)
        REFERENCES instansi_mitra(id_instansi) ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 5. Tabel sirkulasi_logistik (Header Transaksi)
CREATE TABLE sirkulasi_logistik (
    kode_transaksi VARCHAR(20) PRIMARY KEY,
    id_pengguna INT NOT NULL,
    jenis_sirkulasi ENUM('Pakai Internal', 'Pinjam Masuk', 'Pinjam Keluar') NOT NULL,
    nama_event VARCHAR(100) NOT NULL,
    tgl_pinjam DATE NOT NULL,
    batas_kembali DATE NULL,
    status ENUM('Dipinjam', 'Selesai') NOT NULL DEFAULT 'Dipinjam',
    CONSTRAINT fk_sir_pengguna FOREIGN KEY (id_pengguna)
        REFERENCES pengguna(id_pengguna) ON UPDATE CASCADE
) ENGINE=InnoDB;

-- 6. Tabel sirkulasi_detail (Detail Rincian Transaksi)
CREATE TABLE sirkulasi_detail (
    id_detail INT AUTO_INCREMENT PRIMARY KEY,
    kode_transaksi VARCHAR(20) NOT NULL,
    kode_barang VARCHAR(20) NOT NULL,
    jumlah_unit INT NOT NULL,
    kondisi_awal VARCHAR(50) NOT NULL,
    kondisi_kembali VARCHAR(50) NULL,
    catatan_lpj TEXT NULL,
    CONSTRAINT fk_det_transaksi FOREIGN KEY (kode_transaksi)
        REFERENCES sirkulasi_logistik(kode_transaksi) ON DELETE CASCADE,
    CONSTRAINT fk_det_barang FOREIGN KEY (kode_barang)
        REFERENCES barang_logistik(kode_barang) ON UPDATE CASCADE
) ENGINE=InnoDB;

-- ============================================================================
-- DATA UJI NYATA (SEED DATA)
-- Password di-hash menggunakan SHA-256 agar konsisten dengan PasswordUtil.java
-- Akun uji:
--   admin    / admin123    (Admin)
--   sekum    / sekum123    (Admin)
--   petugas  / petugas123  (Petugas)
--   logistik / logistik123 (Petugas)
-- ============================================================================

INSERT INTO pengguna (username, password_hash, nama_lengkap, peran) VALUES
('admin',    SHA2('admin123', 256),    'Muhammad Hazby Nouval Aqila', 'Admin'),
('sekum',    SHA2('sekum123', 256),    'Muhammad Raihan Dhenda',      'Admin'),
('petugas',  SHA2('petugas123', 256),  'Farel Bramantyo',             'Petugas'),
('logistik', SHA2('logistik123', 256), 'Nabila Putri Rahmawati',      'Petugas');

INSERT INTO kategori_barang (nama_kategori) VALUES
('Elektronik'),
('Audio & Sound'),
('Dokumentasi'),
('Kabel & Jaringan'),
('Kesekretariatan'),
('Perlengkapan Acara');

INSERT INTO instansi_mitra (nama_instansi, jenis_instansi, kontak) VALUES
('HIMA TI FKOM UNIKU',      'Internal',  '0812-2345-6701'),
('Divisi Medinfo HIMA TI',  'Internal',  '0813-2209-4412'),
('Tata Usaha FKOM UNIKU',   'Eksternal', '0232-875097'),
('Lab Jaringan FKOM UNIKU', 'Eksternal', '0852-9100-3321'),
('BEM FKOM UNIKU',          'Eksternal', '0857-2411-8890'),
('HIMA SI FKOM UNIKU',      'Eksternal', '0821-1988-5504');

INSERT INTO barang_logistik (kode_barang, nama_barang, id_kategori, id_instansi, jumlah_stok, kondisi_terkini) VALUES
('ELK-001', 'Proyektor Epson EB-X500',             1, 3, 3, 'Baik'),
('ELK-002', 'Pointer Presentasi Logitech R400',    1, 1, 4, 'Baik'),
('AUD-001', 'Sound Portable Yamaha StagePas',      2, 3, 2, 'Baik'),
('AUD-002', 'Mic Wireless Boya BY-M1 Dual',        2, 1, 4, 'Baik'),
('AUD-003', 'Megaphone TOA ZR-2015S',              2, 1, 2, 'Rusak Ringan'),
('DOK-001', 'Kamera Mirrorless Sony Alpha A7 III', 3, 2, 2, 'Baik'),
('DOK-002', 'Tripod Takara Hydro Carbon',          3, 2, 3, 'Baik'),
('JAR-001', 'Kabel HDMI 20M High Speed Braided',   4, 1, 6, 'Baik'),
('JAR-002', 'Roll Kabel UTP Cat6 50M',             4, 4, 3, 'Baik'),
('JAR-003', 'Switch Hub TP-Link 16-Port Gigabit',  4, 4, 2, 'Baik'),
('SEK-001', 'Papan Tulis Whiteboard Lipat',        5, 1, 2, 'Baik'),
('ACR-001', 'HT Baofeng UV-5R (Set + Charger)',    6, 1, 8, 'Baik');

INSERT INTO sirkulasi_logistik (kode_transaksi, id_pengguna, jenis_sirkulasi, nama_event, tgl_pinjam, batas_kembali, status) VALUES
('TRX-20261110-001', 3, 'Pakai Internal', 'Musyawarah Mahasiswa HIMA TI 2026', '2026-11-10', '2026-11-12', 'Selesai'),
('TRX-20261118-001', 4, 'Pinjam Masuk',   'Workshop Robotika & IoT FKOM',      '2026-11-18', '2026-11-20', 'Selesai'),
('TRX-20261124-001', 1, 'Pinjam Keluar',  'Seminar Nasional BEM FKOM 2026',    '2026-11-24', '2026-11-26', 'Selesai'),
('TRX-20261201-001', 3, 'Pakai Internal', 'Dies Natalis HIMA TI ke-18',        '2026-12-01', '2026-12-05', 'Dipinjam'),
('TRX-20261202-001', 4, 'Pinjam Masuk',   'Pelatihan Jaringan & Linux HIMA TI','2026-12-02', '2026-12-06', 'Dipinjam');

INSERT INTO sirkulasi_detail (kode_transaksi, kode_barang, jumlah_unit, kondisi_awal, kondisi_kembali, catatan_lpj) VALUES
('TRX-20261110-001', 'AUD-002', 2, 'Baik', 'Baik', 'Dikembalikan lengkap beserta receiver dan baterai.'),
('TRX-20261110-001', 'ACR-001', 4, 'Baik', 'Baik', 'Seluruh 4 unit HT dan dock charger berfungsi normal.'),
('TRX-20261118-001', 'ELK-001', 1, 'Baik', 'Baik', 'Kabel power dan remote proyektor lengkap kembali ke TU FKOM.'),
('TRX-20261118-001', 'JAR-001', 2, 'Baik', 'Baik', 'Kabel tergulung rapi tanpa kerusakan konektor.'),
('TRX-20261124-001', 'DOK-002', 1, 'Baik', 'Baik', 'Dipinjam BEM FKOM, kembali tepat waktu.'),
('TRX-20261124-001', 'AUD-003', 1, 'Baik', 'Rusak Ringan', 'Tutup baterai agak longgar, sudah dilaporkan ke pengurus inti.'),
('TRX-20261201-001', 'ELK-002', 1, 'Baik', NULL, NULL),
('TRX-20261201-001', 'DOK-001', 1, 'Baik', NULL, NULL),
('TRX-20261201-001', 'ACR-001', 2, 'Baik', NULL, NULL),
('TRX-20261202-001', 'JAR-002', 1, 'Baik', NULL, NULL),
('TRX-20261202-001', 'JAR-003', 1, 'Baik', NULL, NULL);
