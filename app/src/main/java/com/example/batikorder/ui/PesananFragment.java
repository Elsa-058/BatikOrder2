package com.example.batikorder.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.batikorder.data.BatikRepository;
import com.example.batikorder.databinding.FragmentPesananBinding;
import com.example.batikorder.model.Pesanan;
import com.example.batikorder.util.Tampilan;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class PesananFragment extends Fragment {

    private FragmentPesananBinding binding;
    private BatikRepository repo;
    private PesananAdapter adapter;
    private List<Pesanan> semua = new ArrayList<>();
    private String filterStatus = "Semua";
    private String kataKunci = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentPesananBinding.inflate(inflater, container, false);
        Tampilan.insetAtas(binding.header);
        repo = new BatikRepository(requireContext());

        adapter = new PesananAdapter(repo, p -> {
            Intent i = new Intent(requireContext(), DetailPesananActivity.class);
            i.putExtra(DetailPesananActivity.EXTRA_ID, p.id);
            startActivity(i);
        });
        binding.rvPesanan.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvPesanan.setAdapter(adapter);

        binding.chipSemua.setOnClickListener(v -> pilihFilter("Semua"));
        binding.chipMenunggu.setOnClickListener(v -> pilihFilter("Menunggu"));
        binding.chipDiproses.setOnClickListener(v -> pilihFilter("Diproses"));
        binding.chipSelesai.setOnClickListener(v -> pilihFilter("Selesai"));
        binding.fabTambah.setOnClickListener(v ->
                startActivity(new Intent(requireContext(), FormPesananActivity.class)));

        binding.etCari.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                kataKunci = s.toString().trim().toLowerCase(Locale.ROOT);
                tampilkan();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        pilihFilter("Semua");
        return binding.getRoot();
    }

    @Override
    public void onResume() {
        super.onResume();
        semua = repo.semuaPesanan();
        tampilkan();
    }

    private void pilihFilter(String status) {
        filterStatus = status;
        if (binding == null) return;
        Tampilan.chip(binding.chipSemua, "Semua".equals(status));
        Tampilan.chip(binding.chipMenunggu, "Menunggu".equals(status));
        Tampilan.chip(binding.chipDiproses, "Diproses".equals(status));
        Tampilan.chip(binding.chipSelesai, "Selesai".equals(status));
        tampilkan();
    }

    private void tampilkan() {
        if (binding == null) return;
        List<Pesanan> hasil = new ArrayList<>();
        for (Pesanan p : semua) {
            boolean statusCocok = "Semua".equals(filterStatus) || filterStatus.equals(p.status);
            boolean namaCocok = kataKunci.isEmpty()
                    || p.namaPelanggan.toLowerCase(Locale.ROOT).contains(kataKunci);
            if (statusCocok && namaCocok) {
                hasil.add(p);
            }
        }
        adapter.setData(hasil);
        binding.tvKosong.setVisibility(hasil.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
