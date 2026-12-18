package com.example.batikorder.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.batikorder.data.BatikRepository;
import com.example.batikorder.databinding.FragmentRiwayatBinding;
import com.example.batikorder.model.BarisRiwayat;
import com.example.batikorder.model.Pembayaran;
import com.example.batikorder.model.Pesanan;
import com.example.batikorder.util.Tampilan;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class RiwayatFragment extends Fragment {

    private FragmentRiwayatBinding binding;
    private BatikRepository repo;
    private RiwayatAdapter adapter;
    private boolean tabPesanan = true;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRiwayatBinding.inflate(inflater, container, false);
        Tampilan.insetAtas(binding.header);
        repo = new BatikRepository(requireContext());

        adapter = new RiwayatAdapter(baris -> {
            Intent i = new Intent(requireContext(), DetailPesananActivity.class);
            i.putExtra(DetailPesananActivity.EXTRA_ID, baris.idPesanan);
            startActivity(i);
        });
        binding.rvRiwayat.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRiwayat.setAdapter(adapter);

        binding.chipPesanan.setOnClickListener(v -> pilihTab(true));
        binding.chipPembayaran.setOnClickListener(v -> pilihTab(false));
        pilihTab(true);
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        tampilkan();
    }

    private void pilihTab(boolean pesanan) {
        tabPesanan = pesanan;
        if (binding == null) return;
        Tampilan.chip(binding.chipPesanan, pesanan);
        Tampilan.chip(binding.chipPembayaran, !pesanan);
        tampilkan();
    }

    private void tampilkan() {
        if (binding == null) return;
        List<BarisRiwayat> baris = new ArrayList<>();
        List<Pesanan> semuaPesanan = repo.semuaPesanan();

        if (tabPesanan) {
            for (Pesanan p : semuaPesanan) {
                if (!"Selesai".equals(p.status)) continue;
                int sisa = repo.sisa(p);
                baris.add(new BarisRiwayat(
                        p.id,
                        p.namaPelanggan,
                        p.namaProduk + ", " + p.jumlah + " pcs",
                        "Selesai " + Tampilan.tanggal(p.tanggalSelesai),
                        Tampilan.rupiah(p.totalBiaya),
                        sisa > 0 ? "Belum lunas" : "Lunas",
                        sisa > 0 ? "merah" : "hijau"));
            }
        } else {
            Map<Integer, Pesanan> peta = new HashMap<>();
            for (Pesanan p : semuaPesanan) {
                peta.put(p.id, p);
            }
            for (Pembayaran b : repo.semuaPembayaran()) {
                Pesanan p = peta.get(b.idPesanan);
                if (p == null) continue;
                baris.add(new BarisRiwayat(
                        p.id,
                        p.namaPelanggan,
                        p.namaProduk + ", " + p.jumlah + " pcs",
                        Tampilan.tanggal(b.tanggalBayar),
                        Tampilan.rupiah(b.jumlahBayar),
                        b.jenis,
                        "abu"));
            }
        }
        adapter.setData(baris);
        binding.tvKosong.setVisibility(baris.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
