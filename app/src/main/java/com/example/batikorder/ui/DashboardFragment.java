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
import com.example.batikorder.databinding.FragmentDashboardBinding;
import com.example.batikorder.model.Pesanan;
import com.example.batikorder.util.Tampilan;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private BatikRepository repo;
    private JadwalAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        Tampilan.insetAtas(binding.header);
        repo = new BatikRepository(requireContext());

        adapter = new JadwalAdapter(p -> {
            Intent i = new Intent(requireContext(), DetailPesananActivity.class);
            i.putExtra(DetailPesananActivity.EXTRA_ID, p.id);
            startActivity(i);
        });
        binding.rvJadwal.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvJadwal.setAdapter(adapter);
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        muat();
    }

    private void muat() {
        if (binding == null) return;
        List<Pesanan> semua = repo.semuaPesanan();
        int menunggu = 0;
        int diproses = 0;
        int selesai = 0;
        int sisaTotal = 0;
        List<Pesanan> terdekat = new ArrayList<>();

        for (Pesanan p : semua) {
            if ("Menunggu".equals(p.status)) menunggu++;
            else if ("Diproses".equals(p.status)) diproses++;
            else if ("Selesai".equals(p.status)) selesai++;

            int sisa = repo.sisa(p);
            if (sisa > 0) sisaTotal += sisa;
            if (!"Selesai".equals(p.status)) terdekat.add(p);
        }

        terdekat.sort(Comparator.comparing(p -> p.tanggalSelesai));
        if (terdekat.size() > 3) {
            terdekat = new ArrayList<>(terdekat.subList(0, 3));
        }

        binding.tvTotal.setText(String.valueOf(semua.size()));
        binding.tvMenunggu.setText(String.valueOf(menunggu));
        binding.tvDiproses.setText(String.valueOf(diproses));
        binding.tvSelesai.setText(String.valueOf(selesai));
        binding.tvSisaTotal.setText(Tampilan.rupiah(sisaTotal));
        adapter.setData(terdekat);
        binding.tvKosong.setVisibility(terdekat.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
