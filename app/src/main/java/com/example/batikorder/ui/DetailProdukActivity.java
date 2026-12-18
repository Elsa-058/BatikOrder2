package com.example.batikorder.ui;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.batikorder.data.BatikRepository;
import com.example.batikorder.databinding.ActivityDetailProdukBinding;
import com.example.batikorder.model.Produk;
import com.example.batikorder.util.Tampilan;

public class DetailProdukActivity extends AppCompatActivity {

    public static final String EXTRA_ID_PRODUK = "id_produk";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        ActivityDetailProdukBinding b = ActivityDetailProdukBinding.inflate(getLayoutInflater());
        setContentView(b.getRoot());
        Tampilan.insetAtas(b.header);
        Tampilan.insetBawah(b.getRoot());
        b.btnKembali.setOnClickListener(v -> finish());

        Produk produk = new BatikRepository(this)
                .cariProduk(getIntent().getStringExtra(EXTRA_ID_PRODUK));
        if (produk == null) {
            finish();
            return;
        }

        b.tvMotif.setText(produk.getMotif());
        b.tvHarga.setText(Tampilan.rupiah(produk.getHarga()));
        b.tvJenis.setText(produk.getJenis());
        b.tvBahan.setText(produk.getBahan());
        b.tvKode.setText(produk.getId());
        Tampilan.pasangFoto(b.imgFoto, produk.getFoto());

        b.btnPesan.setOnClickListener(v -> {
            Intent i = new Intent(this, FormPesananActivity.class);
            i.putExtra(FormPesananActivity.EXTRA_ID_PRODUK, produk.getId());
            startActivity(i);
        });
    }
}
