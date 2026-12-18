package com.example.batikorder.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "pembayaran",
        foreignKeys = @ForeignKey(
                entity = Pesanan.class,
                parentColumns = "id",
                childColumns = "idPesanan",
                onDelete = ForeignKey.CASCADE),
        indices = {@Index("idPesanan")})
public class Pembayaran {
    @PrimaryKey(autoGenerate = true)
    public int id;
    public int idPesanan;
    public int jumlahBayar;
    public String jenis;
    public String tanggalBayar;
}
