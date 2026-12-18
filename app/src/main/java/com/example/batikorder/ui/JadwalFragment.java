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
import com.example.batikorder.databinding.FragmentJadwalBinding;
import com.example.batikorder.model.Pesanan;
import com.example.batikorder.util.Tampilan;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class JadwalFragment extends Fragment {

    private FragmentJadwalBinding binding;
    private BatikRepository repo;
    private JadwalAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentJadwalBinding.inflate(inflater, container, false);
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
        if (binding == null) return;
        List<Pesanan> belumSelesai = new ArrayList<>();
        for (Pesanan p : repo.semuaPesanan()) {
            if (!"Selesai".equals(p.status)) {
                belumSelesai.add(p);
            }
        }
        belumSelesai.sort(Comparator.comparing(p -> p.tanggalSelesai));
        adapter.setData(belumSelesai);
        binding.tvKosong.setVisibility(belumSelesai.isEmpty() ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
