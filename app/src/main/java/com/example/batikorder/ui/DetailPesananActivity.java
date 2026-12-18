package com.example.batikorder.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.batikorder.data.BatikRepository;
import com.example.batikorder.databinding.ActivityDetailPesananBinding;
import com.example.batikorder.model.Pesanan;
import com.example.batikorder.util.Tampilan;

public class DetailPesananActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id_pesanan";

    private ActivityDetailPesananBinding b;
    private BatikRepository repo;
    private int idPesanan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        b = ActivityDetailPesananBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        Tampilan.insetAtas(b.header);
        Tampilan.insetBawah(b.getRoot());

        repo = new BatikRepository(this);
        idPesanan = getIntent().getIntExtra(EXTRA_ID, -1);

        b.btnKembali.setOnClickListener(v -> finish());
        b.chipMenunggu.setOnClickListener(v -> gantiStatus("Menunggu"));
        b.chipDiproses.setOnClickListener(v -> gantiStatus("Diproses"));
        b.chipSelesai.setOnClickListener(v -> gantiStatus("Selesai"));

        b.btnCatat.setOnClickListener(v -> {
            Intent i = new Intent(this, CatatPembayaranActivity.class);
            i.putExtra(CatatPembayaranActivity.EXTRA_ID, idPesanan);
            startActivity(i);
        });
        b.btnUbah.setOnClickListener(v -> {
            Intent i = new Intent(this, FormPesananActivity.class);
            i.putExtra(FormPesananActivity.EXTRA_ID_PESANAN, idPesanan);
            startActivity(i);
        });
        b.btnHapus.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Hapus pesanan?")
                .setMessage("Pesanan dan riwayat pembayarannya akan ikut terhapus.")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    Pesanan p = repo.pesananById(idPesanan);
                    if (p != null) {
                        repo.hapusPesanan(p);
                    }
                    finish();
                })
                .setNegativeButton("Batal", null)
                .show());
    }

    @Override
    protected void onResume() {
        super.onResume();
        muat();
    }

    private void gantiStatus(String status) {
        repo.ubahStatus(idPesanan, status);
        muat();
    }

    private void muat() {
        Pesanan p = repo.pesananById(idPesanan);
        if (p == null) {
            finish();
            return;
        }
        int dibayar = repo.totalDibayar(p.id);
        int sisa = p.totalBiaya - dibayar;

        b.tvPelanggan.setText(p.namaPelanggan);
        b.tvProduk.setText(p.namaProduk + ", " + (p.jenisProduk == null ? "" : p.jenisProduk));
        b.tvJumlah.setText(p.jumlah + " meter");
        b.tvCatatan.setText(p.catatanUkuran == null || p.catatanUkuran.isEmpty() ? "-" : p.catatanUkuran);
        b.tvTanggalAmbil.setText(Tampilan.tanggal(p.tanggalSelesai));

        Tampilan.chip(b.chipMenunggu, "Menunggu".equals(p.status));
        Tampilan.chip(b.chipDiproses, "Diproses".equals(p.status));
        Tampilan.chip(b.chipSelesai, "Selesai".equals(p.status));

        b.tvTotal.setText(Tampilan.rupiah(p.totalBiaya));
        b.tvDibayar.setText(Tampilan.rupiah(dibayar));
        b.tvSisa.setText(Tampilan.rupiah(Math.max(sisa, 0)));
        Tampilan.badge(b.tvBadgeBayar, sisa > 0 ? "Belum lunas" : "Lunas", sisa > 0 ? "merah" : "hijau");
        b.btnCatat.setEnabled(sisa > 0);
        b.btnCatat.setAlpha(sisa > 0 ? 1f : 0.4f);
    }
}
