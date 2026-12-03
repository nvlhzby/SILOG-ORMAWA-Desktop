package com.mycompany.silog.ormawa.model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Model entitas header transaksi tabel sirkulasi_logistik.
 */
public class SirkulasiLogistik {

    private String kodeTransaksi;
    private int idPengguna;
    private String namaPengguna;
    private String jenisSirkulasi; // "Pakai Internal", "Pinjam Masuk", "Pinjam Keluar"
    private String namaEvent;
    private LocalDate tglPinjam;
    private LocalDate batasKembali;
    private String status; // "Dipinjam" atau "Selesai"

    // Ringkasan kalkulasi agregat untuk tampilan & laporan
    private int totalJenisBarang;
    private int totalUnit;
    private String ringkasanBarang;
    private List<SirkulasiDetail> details = new ArrayList<>();

    public SirkulasiLogistik() {
    }

    public String getKodeTransaksi() {
        return kodeTransaksi;
    }

    public void setKodeTransaksi(String kodeTransaksi) {
        this.kodeTransaksi = kodeTransaksi;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        this.idPengguna = idPengguna;
    }

    public String getNamaPengguna() {
        return namaPengguna;
    }

    public void setNamaPengguna(String namaPengguna) {
        this.namaPengguna = namaPengguna;
    }

    public String getJenisSirkulasi() {
        return jenisSirkulasi;
    }

    public void setJenisSirkulasi(String jenisSirkulasi) {
        this.jenisSirkulasi = jenisSirkulasi;
    }

    public String getNamaEvent() {
        return namaEvent;
    }

    public void setNamaEvent(String namaEvent) {
        this.namaEvent = namaEvent;
    }

    public LocalDate getTglPinjam() {
        return tglPinjam;
    }

    public void setTglPinjam(LocalDate tglPinjam) {
        this.tglPinjam = tglPinjam;
    }

    public LocalDate getBatasKembali() {
        return batasKembali;
    }

    public void setBatasKembali(LocalDate batasKembali) {
        this.batasKembali = batasKembali;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getTotalJenisBarang() {
        return totalJenisBarang;
    }

    public void setTotalJenisBarang(int totalJenisBarang) {
        this.totalJenisBarang = totalJenisBarang;
    }

    public int getTotalUnit() {
        return totalUnit;
    }

    public void setTotalUnit(int totalUnit) {
        this.totalUnit = totalUnit;
    }

    public String getRingkasanBarang() {
        return ringkasanBarang;
    }

    public void setRingkasanBarang(String ringkasanBarang) {
        this.ringkasanBarang = ringkasanBarang;
    }

    public List<SirkulasiDetail> getDetails() {
        return details;
    }

    public void setDetails(List<SirkulasiDetail> details) {
        this.details = details != null ? details : new ArrayList<>();
    }
}
