package com.example.batikorder.model;

public class BarisRiwayat {
    public int idPesanan;
    public String judul;
    public String baris2;
    public String baris3;
    public String kanan;
    public String badge;
    public String warnaBadge;

    public BarisRiwayat(int idPesanan, String judul, String baris2, String baris3,
                        String kanan, String badge, String warnaBadge) {
        this.idPesanan = idPesanan;
        this.judul = judul;
        this.baris2 = baris2;
        this.baris3 = baris3;
        this.kanan = kanan;
        this.badge = badge;
        this.warnaBadge = warnaBadge;
    }
}
