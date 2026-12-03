package com.mycompany.silog.ormawa.model;

import java.util.Objects;

/**
 * Model entitas tabel barang_logistik beserta atribut hasil JOIN untuk tampilan.
 */
public class BarangLogistik {

    private String kodeBarang;
    private String namaBarang;
    private int idKategori;
    private String namaKategori;
    private int idInstansi;
    private String namaInstansi;
    private String jenisInstansi;
    private int jumlahStok;
    private String kondisiTerkini;

    public BarangLogistik() {
    }

    public BarangLogistik(String kodeBarang, String namaBarang, int idKategori,
            int idInstansi, int jumlahStok, String kondisiTerkini) {
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.idKategori = idKategori;
        this.idInstansi = idInstansi;
        this.jumlahStok = jumlahStok;
        this.kondisiTerkini = kondisiTerkini;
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

    public int getIdKategori() {
        return idKategori;
    }

    public void setIdKategori(int idKategori) {
        this.idKategori = idKategori;
    }

    public String getNamaKategori() {
        return namaKategori;
    }

    public void setNamaKategori(String namaKategori) {
        this.namaKategori = namaKategori;
    }

    public int getIdInstansi() {
        return idInstansi;
    }

    public void setIdInstansi(int idInstansi) {
        this.idInstansi = idInstansi;
    }

    public String getNamaInstansi() {
        return namaInstansi;
    }

    public void setNamaInstansi(String namaInstansi) {
        this.namaInstansi = namaInstansi;
    }

    public String getJenisInstansi() {
        return jenisInstansi;
    }

    public void setJenisInstansi(String jenisInstansi) {
        this.jenisInstansi = jenisInstansi;
    }

    public int getJumlahStok() {
        return jumlahStok;
    }

    public void setJumlahStok(int jumlahStok) {
        this.jumlahStok = jumlahStok;
    }

    public String getKondisiTerkini() {
        return kondisiTerkini;
    }

    public void setKondisiTerkini(String kondisiTerkini) {
        this.kondisiTerkini = kondisiTerkini;
    }

    @Override
    public String toString() {
        return kodeBarang + " — " + namaBarang + " (Stok: " + jumlahStok + ")";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof BarangLogistik other)) return false;
        return Objects.equals(this.kodeBarang, other.kodeBarang);
    }

    @Override
    public int hashCode() {
        return Objects.hash(kodeBarang);
    }
}
