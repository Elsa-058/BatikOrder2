package com.example.batikorder.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "pesanan")
public class Pesanan {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public String namaPelanggan;
    public String idProduk;
    public String namaProduk;
    public String jenisProduk;
    public int hargaSatuan;
    public int jumlah;
    public String catatanUkuran;
    public int totalBiaya;
    public String status;
    public String tanggalPesan;
    public String tanggalSelesai;
}
