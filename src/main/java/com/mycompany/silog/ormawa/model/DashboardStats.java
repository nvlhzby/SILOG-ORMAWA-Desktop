package com.mycompany.silog.ormawa.model;

/**
 * Ringkasan metrik statistik untuk halaman Beranda (Dashboard).
 */
public class DashboardStats {

    private int totalJenisBarang;
    private int totalUnitTersedia;
    private int transaksiDipinjam;
    private int transaksiSelesai;
    private int totalUnitSedangDipinjam;
    private int barangKondisiRusak;

    public int getTotalJenisBarang() {
        return totalJenisBarang;
    }

    public void setTotalJenisBarang(int totalJenisBarang) {
        this.totalJenisBarang = totalJenisBarang;
    }

    public int getTotalUnitTersedia() {
        return totalUnitTersedia;
    }

    public void setTotalUnitTersedia(int totalUnitTersedia) {
        this.totalUnitTersedia = totalUnitTersedia;
    }

    public int getTransaksiDipinjam() {
        return transaksiDipinjam;
    }

    public void setTransaksiDipinjam(int transaksiDipinjam) {
        this.transaksiDipinjam = transaksiDipinjam;
    }

    public int getTransaksiSelesai() {
        return transaksiSelesai;
    }

    public void setTransaksiSelesai(int transaksiSelesai) {
        this.transaksiSelesai = transaksiSelesai;
    }

    public int getTotalUnitSedangDipinjam() {
        return totalUnitSedangDipinjam;
    }

    public void setTotalUnitSedangDipinjam(int totalUnitSedangDipinjam) {
        this.totalUnitSedangDipinjam = totalUnitSedangDipinjam;
    }

    public int getBarangKondisiRusak() {
        return barangKondisiRusak;
    }

    public void setBarangKondisiRusak(int barangKondisiRusak) {
        this.barangKondisiRusak = barangKondisiRusak;
    }
}
