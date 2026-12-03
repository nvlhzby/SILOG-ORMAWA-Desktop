package com.mycompany.silog.ormawa.model;

/**
 * Model entitas detail transaksi tabel sirkulasi_detail.
 */
public class SirkulasiDetail {

    private int idDetail;
    private String kodeTransaksi;
    private String kodeBarang;
    private String namaBarang;
    private String namaInstansi;
    private int jumlahUnit;
    private String kondisiAwal;
    private String kondisiKembali;
    private String catatanLpj;

    public SirkulasiDetail() {
    }

    public SirkulasiDetail(String kodeBarang, String namaBarang, String namaInstansi,
            int jumlahUnit, String kondisiAwal) {
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.namaInstansi = namaInstansi;
        this.jumlahUnit = jumlahUnit;
        this.kondisiAwal = kondisiAwal;
    }

    public int getIdDetail() {
        return idDetail;
    }

    public void setIdDetail(int idDetail) {
        this.idDetail = idDetail;
    }

    public String getKodeTransaksi() {
        return kodeTransaksi;
    }

    public void setKodeTransaksi(String kodeTransaksi) {
        this.kodeTransaksi = kodeTransaksi;
    }

    public String getKodeBarang() {
        return kodeBarang;
    }

    public void setKodeBarang(String kodeBarang) {
        this.kodeBarang = kodeBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public void setNamaBarang(String namaBarang) {
        this.namaBarang = namaBarang;
    }

    public String getNamaInstansi() {
        return namaInstansi;
    }

    public void setNamaInstansi(String namaInstansi) {
        this.namaInstansi = namaInstansi;
    }

    public int getJumlahUnit() {
        return jumlahUnit;
    }

    public void setJumlahUnit(int jumlahUnit) {
        this.jumlahUnit = jumlahUnit;
    }

    public String getKondisiAwal() {
        return kondisiAwal;
    }

    public void setKondisiAwal(String kondisiAwal) {
        this.kondisiAwal = kondisiAwal;
    }

    public String getKondisiKembali() {
        return kondisiKembali;
    }

    public void setKondisiKembali(String kondisiKembali) {
        this.kondisiKembali = kondisiKembali;
    }

    public String getCatatanLpj() {
        return catatanLpj;
    }

    public void setCatatanLpj(String catatanLpj) {
        this.catatanLpj = catatanLpj;
    }
}
