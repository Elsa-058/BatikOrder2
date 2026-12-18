package com.example.batikorder.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.batikorder.data.BatikRepository;
import com.example.batikorder.databinding.ActivityCatatPembayaranBinding;
import com.example.batikorder.model.Pembayaran;
import com.example.batikorder.model.Pesanan;
import com.example.batikorder.util.Tampilan;

import java.util.List;

public class CatatPembayaranActivity extends AppCompatActivity {

    public static final String EXTRA_ID = "id_pesanan";

    private ActivityCatatPembayaranBinding b;
    private BatikRepository repo;
    private int idPesanan;
    private int sisa;
    private String jenis = "DP";
    private String tanggalBayar = Tampilan.hariIni();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        b = ActivityCatatPembayaranBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        Tampilan.insetAtas(b.header);
        Tampilan.insetBawah(b.getRoot());

        repo = new BatikRepository(this);
        idPesanan = getIntent().getIntExtra(EXTRA_ID, -1);
        b.btnKembali.setOnClickListener(v -> finish());

        Pesanan p = repo.pesananById(idPesanan);
        if (p == null) {
            finish();
            return;
        }
        int dibayar = repo.totalDibayar(p.id);
        sisa = p.totalBiaya - dibayar;

        b.tvNama.setText(p.namaPelanggan);
        b.tvProduk.setText(p.namaProduk + ", " + p.jumlah + " pcs");
        b.tvTotal.setText(Tampilan.rupiah(p.totalBiaya));
        b.tvDibayar.setText(Tampilan.rupiah(dibayar));
        b.tvSisa.setText(Tampilan.rupiah(Math.max(sisa, 0)));

        b.chipDp.setOnClickListener(v -> pilihJenis("DP"));
        b.chipCicilan.setOnClickListener(v -> pilihJenis("Cicilan"));
        b.chipPelunasan.setOnClickListener(v -> pilihJenis("Pelunasan"));
        pilihJenis(dibayar == 0 ? "DP" : "Pelunasan");

        b.tvTanggal.setOnClickListener(v ->
                Tampilan.pilihTanggal(this, tanggalBayar, iso -> {
                    tanggalBayar = iso;
                    b.tvTanggal.setText(Tampilan.tanggal(tanggalBayar));
                }));
        b.tvTanggal.setText(Tampilan.tanggal(tanggalBayar));

        b.etJumlah.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                perbaruiInfo();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        b.btnSimpan.setOnClickListener(v -> simpan());
        b.btnSimpan.setEnabled(sisa > 0);
        b.btnSimpan.setAlpha(sisa > 0 ? 1f : 0.4f);
        tampilkanRiwayat();
        perbaruiInfo();
    }

    private void pilihJenis(String baru) {
        jenis = baru;
        Tampilan.chip(b.chipDp, "DP".equals(baru));
        Tampilan.chip(b.chipCicilan, "Cicilan".equals(baru));
        Tampilan.chip(b.chipPelunasan, "Pelunasan".equals(baru));
        if ("Pelunasan".equals(baru) && sisa > 0) {
            b.etJumlah.setText(String.valueOf(sisa));
        }
    }

    private int ambilJumlah() {
        String teks = b.etJumlah.getText().toString().trim();
        if (teks.isEmpty()) return 0;
        try {
            return Integer.parseInt(teks);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void perbaruiInfo() {
        if (sisa <= 0) {
            b.tvInfo.setText("Pesanan ini sudah lunas");
            return;
        }
        int jumlah = ambilJumlah();
        int setelah = sisa - jumlah;
        if (jumlah <= 0) {
            b.tvInfo.setText("Isi jumlah pembayaran");
        } else if (setelah < 0) {
            b.tvInfo.setText("Jumlah melebihi sisa pembayaran");
        } else if (setelah == 0) {
            b.tvInfo.setText("Setelah ini sisa Rp 0, status menjadi lunas");
        } else {
            b.tvInfo.setText("Setelah ini sisa " + Tampilan.rupiah(setelah));
        }
    }

    private void tampilkanRiwayat() {
        b.llRiwayat.removeAllViews();
        List<Pembayaran> daftar = repo.pembayaranDari(idPesanan);
        if (daftar.isEmpty()) {
            tambahBaris("Belum ada pembayaran");
            return;
        }
        for (Pembayaran x : daftar) {
            tambahBaris(x.jenis + ", " + Tampilan.tanggal(x.tanggalBayar)
                    + "   " + Tampilan.rupiah(x.jumlahBayar));
        }
    }

    private void tambahBaris(String teks) {
        TextView tv = new TextView(this);
        tv.setText(teks);
        tv.setTextSize(13);
        tv.setPadding(0, Tampilan.dp(this, 4), 0, Tampilan.dp(this, 4));
        b.llRiwayat.addView(tv);
    }

    private void simpan() {
        int jumlah = ambilJumlah();
        if (jumlah <= 0) {
            b.etJumlah.setError("Isi jumlah pembayaran");
            return;
        }
        if (jumlah > sisa) {
            b.etJumlah.setError("Jumlah melebihi sisa pembayaran");
            return;
        }
        repo.catatPembayaran(idPesanan, jumlah, jenis, tanggalBayar);
        Toast.makeText(this, "Pembayaran disimpan", Toast.LENGTH_SHORT).show();
        finish();
    }
}
