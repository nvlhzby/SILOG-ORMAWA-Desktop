package com.mycompany.silog.ormawa.model;

import java.util.Objects;

/**
 * Model entitas tabel kategori_barang.
 */
public class KategoriBarang {

    private int idKategori;
    private String namaKategori;

    public KategoriBarang() {
    }

    public KategoriBarang(int idKategori, String namaKategori) {
        this.idKategori = idKategori;
        this.namaKategori = namaKategori;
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

    @Override
    public String toString() {
        return namaKategori != null ? namaKategori : "";
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof KategoriBarang other)) return false;
        return this.idKategori == other.idKategori;
    }

    @Override
    public int hashCode() {
        return Objects.hash(idKategori);
    }
}
