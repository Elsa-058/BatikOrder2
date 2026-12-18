package com.example.batikorder.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.batikorder.model.Pembayaran;
import com.example.batikorder.model.Pesanan;
import com.example.batikorder.model.Produk;

import java.time.LocalDate;
import java.util.List;

public class BatikRepository {

    private final Context context;
    private final PesananDao pesananDao;
    private final PembayaranDao pembayaranDao;

    public BatikRepository(Context context) {
        this.context = context.getApplicationContext();
        AppDatabase db = AppDatabase.getInstance(this.context);
        this.pesananDao = db.pesananDao();
        this.pembayaranDao = db.pembayaranDao();
    }

    // ----- produk (dari JSON) -----
    public List<Produk> semuaProduk() {
        return new ProdukRepository(context).ambilSemuaProduk();
    }

    public Produk cariProduk(String id) {
        if (id == null) return null;
        for (Produk p : semuaProduk()) {
            if (id.equals(p.getId())) return p;
        }
        return null;
    }

    // ----- pesanan (dari database) -----
    public List<Pesanan> semuaPesanan() {
        return pesananDao.semua();
    }

    public Pesanan pesananById(int id) {
        return pesananDao.cariId(id);
    }

    public long tambahPesanan(Pesanan pesanan) {
        return pesananDao.tambah(pesanan);
    }

    public void ubahPesanan(Pesanan pesanan) {
        pesananDao.ubah(pesanan);
    }

    public void hapusPesanan(Pesanan pesanan) {
        pesananDao.hapus(pesanan);
    }

    public void ubahStatus(int id, String status) {
        Pesanan p = pesananDao.cariId(id);
        if (p != null) {
            p.status = status;
            pesananDao.ubah(p);
        }
    }

    // ----- pembayaran -----
    public List<Pembayaran> pembayaranDari(int idPesanan) {
        return pembayaranDao.dariPesanan(idPesanan);
    }

    public List<Pembayaran> semuaPembayaran() {
        return pembayaranDao.semua();
    }

    public int totalDibayar(int idPesanan) {
        return pembayaranDao.totalDibayar(idPesanan);
    }

    public int sisa(Pesanan pesanan) {
        return pesanan.totalBiaya - totalDibayar(pesanan.id);
    }

    public void catatPembayaran(int idPesanan, int jumlah, String jenis, String tanggal) {
        Pembayaran b = new Pembayaran();
        b.idPesanan = idPesanan;
        b.jumlahBayar = jumlah;
        b.jenis = jenis;
        b.tanggalBayar = tanggal;
        pembayaranDao.tambah(b);
    }

    // ----- data contoh (hanya sekali, saat pertama kali dibuka) -----
    public void isiDataContohJikaPerlu() {
        SharedPreferences sp = context.getSharedPreferences("batikorder", Context.MODE_PRIVATE);
        if (sp.getBoolean("data_contoh", false)) return;
        sp.edit().putBoolean("data_contoh", true).apply();
        if (!pesananDao.semua().isEmpty()) return;

        LocalDate hari = LocalDate.now();
        contoh("Bu Rina", "BTK-001", "Parang", "Batik tulis", 350000, 3,
                "Ukuran L, lengan panjang", "Diproses", hari.minusDays(5), hari.plusDays(2), 500000, false);
        contoh("Pak Anwar", "BTK-002", "Kawung", "Batik cap", 185000, 10,
                "Seragam kantor, ukuran campur", "Diproses", hari.minusDays(4), hari.plusDays(3), 500000, false);
        contoh("Ibu Sari", "BTK-003", "Mega mendung", "Batik kombinasi", 520000, 2,
                "Ukuran M", "Menunggu", hari.minusDays(2), hari.plusDays(7), 140000, false);
        contoh("Pak Dedi", "BTK-005", "Truntum", "Batik cap", 175000, 5,
                "Untuk acara keluarga", "Menunggu", hari.minusDays(1), hari.plusDays(11), 225000, false);
        contoh("Pak Hendra", "BTK-004", "Sidomukti", "Batik tulis", 650000, 2,
                "Ukuran XL", "Selesai", hari.minusDays(15), hari.minusDays(8), 400000, true);
        contoh("Bu Wati", "BTK-002", "Kawung", "Batik cap", 185000, 6,
                "Ukuran S dan M", "Selesai", hari.minusDays(17), hari.minusDays(10), 300000, true);
        contoh("Pak Joko", "BTK-001", "Parang", "Batik tulis", 350000, 1,
                "Ukuran L", "Selesai", hari.minusDays(20), hari.minusDays(13), 150000, true);
    }

    private void contoh(String nama, String idProduk, String motif, String jenis, int harga,
                        int jumlah, String catatan, String status, LocalDate tglPesan,
                        LocalDate tglSelesai, int dp, boolean lunas) {
        Pesanan p = new Pesanan();
        p.namaPelanggan = nama;
        p.idProduk = idProduk;
        p.namaProduk = motif;
        p.jenisProduk = jenis;
        p.hargaSatuan = harga;
        p.jumlah = jumlah;
        p.catatanUkuran = catatan;
        p.totalBiaya = harga * jumlah;
        p.status = status;
        p.tanggalPesan = tglPesan.toString();
        p.tanggalSelesai = tglSelesai.toString();
        int id = (int) pesananDao.tambah(p);
        catatPembayaran(id, dp, "DP", tglPesan.toString());
        if (lunas) {
            catatPembayaran(id, p.totalBiaya - dp, "Pelunasan", tglSelesai.toString());
        }
    }
}
