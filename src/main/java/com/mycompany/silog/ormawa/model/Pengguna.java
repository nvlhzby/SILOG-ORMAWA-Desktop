package com.mycompany.silog.ormawa.model;

/**
 * Model entitas tabel pengguna.
 */
public class Pengguna {

    private int idPengguna;
    private String username;
    private String passwordHash;
    private String namaLengkap;
    private String peran; // "Admin" atau "Petugas"

    public Pengguna() {
    }

    public Pengguna(int idPengguna, String username, String passwordHash, String namaLengkap, String peran) {
        this.idPengguna = idPengguna;
        this.username = username;
        this.passwordHash = passwordHash;
        this.namaLengkap = namaLengkap;
        this.peran = peran;
    }

    public int getIdPengguna() {
        return idPengguna;
    }

    public void setIdPengguna(int idPengguna) {
        this.idPengguna = idPengguna;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public String getPeran() {
        return peran;
    }

    public void setPeran(String peran) {
        this.peran = peran;
    }

    @Override
    public String toString() {
        return namaLengkap + " (" + peran + ")";
    }
}
