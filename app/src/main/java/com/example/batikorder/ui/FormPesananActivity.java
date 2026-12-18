package com.example.batikorder.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.batikorder.data.BatikRepository;
import com.example.batikorder.databinding.ActivityFormPesananBinding;
import com.example.batikorder.model.Pesanan;
import com.example.batikorder.model.Produk;
import com.example.batikorder.util.Tampilan;

import java.util.ArrayList;
import java.util.List;

public class FormPesananActivity extends AppCompatActivity {

    public static final String EXTRA_ID_PESANAN = "id_pesanan";
    public static final String EXTRA_ID_PRODUK = "id_produk";

    private ActivityFormPesananBinding b;
    private BatikRepository repo;
    private List<Produk> daftarProduk = new ArrayList<>();
    private Pesanan dataLama;
    private String tanggalSelesai = "";
    private int jumlah = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        b = ActivityFormPesananBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        Tampilan.insetAtas(b.header);
        Tampilan.insetBawah(b.getRoot());
        b.btnKembali.setOnClickListener(v -> finish());

        repo = new BatikRepository(this);
        daftarProduk = repo.semuaProduk();

        List<String> namaProduk = new ArrayList<>();
        for (Produk p : daftarProduk) {
            namaProduk.add(p.getMotif() + ", " + p.getJenis());
        }
        b.spProduk.setAdapter(new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, namaProduk));

        int idPesanan = getIntent().getIntExtra(EXTRA_ID_PESANAN, -1);
        if (idPesanan != -1) {
            dataLama = repo.pesananById(idPesanan);
        }

        if (dataLama != null) {
            b.tvJudul.setText("Ubah pesanan");
            b.etNama.setText(dataLama.namaPelanggan);
            b.etCatatan.setText(dataLama.catatanUkuran);
            jumlah = dataLama.jumlah;
            tanggalSelesai = dataLama.tanggalSelesai;
            pilihProduk(dataLama.idProduk);
        } else {
            pilihProduk(getIntent().getStringExtra(EXTRA_ID_PRODUK));
        }

        b.spProduk.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                perbaruiTotal();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) { }
        });

        b.btnKurang.setOnClickListener(v -> {
            if (jumlah > 1) {
                jumlah--;
                perbaruiTampilan();
            }
        });
        b.btnTambah.setOnClickListener(v -> {
            jumlah++;
            perbaruiTampilan();
        });
        b.tvTanggal.setOnClickListener(v ->
                Tampilan.pilihTanggal(this, tanggalSelesai, iso -> {
                    tanggalSelesai = iso;
                    perbaruiTampilan();
                }));
        b.btnSimpan.setOnClickListener(v -> simpan());

        perbaruiTampilan();
    }

    private void pilihProduk(String idProduk) {
        if (idProduk == null) return;
        for (int i = 0; i < daftarProduk.size(); i++) {
            if (idProduk.equals(daftarProduk.get(i).getId())) {
                b.spProduk.setSelection(i);
                return;
            }
        }
    }

    private void perbaruiTampilan() {
        b.tvJumlah.setText(String.valueOf(jumlah));
        b.tvTanggal.setText(tanggalSelesai.isEmpty() ? "Pilih tanggal" : Tampilan.tanggal(tanggalSelesai));
        perbaruiTotal();
    }

    private void perbaruiTotal() {
        int pos = b.spProduk.getSelectedItemPosition();
        if (pos < 0 || pos >= daftarProduk.size()) return;
        Produk p = daftarProduk.get(pos);
        b.tvTotal.setText(Tampilan.rupiah(p.getHarga() * jumlah));
        b.tvRincian.setText(jumlah + " meter x " + Tampilan.rupiah(p.getHarga()));
    }

    private void simpan() {
        String nama = b.etNama.getText().toString().trim();
        if (nama.isEmpty()) {
            b.etNama.setError("Nama pelanggan wajib diisi");
            return;
        }
        int pos = b.spProduk.getSelectedItemPosition();
        if (pos < 0 || pos >= daftarProduk.size()) {
            Toast.makeText(this, "Produk belum dipilih", Toast.LENGTH_SHORT).show();
            return;
        }
        if (tanggalSelesai.isEmpty()) {
            Toast.makeText(this, "Pilih tanggal selesai dulu", Toast.LENGTH_SHORT).show();
            return;
        }

        Produk produk = daftarProduk.get(pos);
        Pesanan p = dataLama != null ? dataLama : new Pesanan();
        p.namaPelanggan = nama;
        p.idProduk = produk.getId();
        p.namaProduk = produk.getMotif();
        p.jenisProduk = produk.getJenis();
        p.hargaSatuan = produk.getHarga();
        p.jumlah = jumlah;
        p.catatanUkuran = b.etCatatan.getText().toString().trim();
        p.totalBiaya = produk.getHarga() * jumlah;
        p.tanggalSelesai = tanggalSelesai;

        if (dataLama == null) {
            p.status = "Menunggu";
            p.tanggalPesan = Tampilan.hariIni();
            repo.tambahPesanan(p);
            Toast.makeText(this, "Pesanan disimpan", Toast.LENGTH_SHORT).show();
        } else {
            repo.ubahPesanan(p);
            Toast.makeText(this, "Pesanan diperbarui", Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
