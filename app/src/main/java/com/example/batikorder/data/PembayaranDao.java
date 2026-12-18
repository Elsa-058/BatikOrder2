package com.example.batikorder.data;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

import com.example.batikorder.model.Pembayaran;

import java.util.List;

@Dao
public interface PembayaranDao {

    @Insert
    void tambah(Pembayaran pembayaran);

    @Query("SELECT * FROM pembayaran WHERE idPesanan = :idPesanan ORDER BY id")
    List<Pembayaran> dariPesanan(int idPesanan);

    @Query("SELECT * FROM pembayaran ORDER BY id DESC")
    List<Pembayaran> semua();

    @Query("SELECT COALESCE(SUM(jumlahBayar), 0) FROM pembayaran WHERE idPesanan = :idPesanan")
    int totalDibayar(int idPesanan);
}
