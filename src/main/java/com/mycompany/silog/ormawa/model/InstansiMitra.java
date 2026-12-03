package com.mycompany.silog.ormawa.model;

import java.util.Objects;

/**
 * Model entitas tabel instansi_mitra.
 */
public class InstansiMitra {

    private int idInstansi;
    private String namaInstansi;
    private String jenisInstansi; // "Internal" atau "Eksternal"
    private String kontak;

    public InstansiMitra() {
    }

    public InstansiMitra(int idInstansi, String namaInstansi, String jenisInstansi, String kontak) {
        this.idInstansi = idInstansi;
        this.namaInstansi = namaInstansi;
        this.jenisInstansi = jenisInstansi;
        this.kontak = kontak;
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

    public String getKontak() {
        return kontak;
    }

    public void setKontak(String kontak) {
        this.kontak = kontak;
    }

    @Override
    public String toString() {
        if (namaInstansi == null) return "";
        if (jenisInstansi == null || jenisInstansi.isBlank()) return namaInstansi;
        return namaInstansi + " [" + jenisInstansi + "]";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof InstansiMitra other)) return false;
        return this.idInstansi == other.idInstansi;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idInstansi);
    }
}
