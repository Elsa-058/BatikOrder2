package com.example.batikorder.data;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.batikorder.model.Pesanan;

import java.util.List;

@Dao
public interface PesananDao {

    @Insert
    long tambah(Pesanan pesanan);

    @Update
    void ubah(Pesanan pesanan);

    @Delete
    void hapus(Pesanan pesanan);

    @Query("SELECT * FROM pesanan ORDER BY id DESC")
    List<Pesanan> semua();

    @Query("SELECT * FROM pesanan WHERE id = :id")
    Pesanan cariId(int id);
}
