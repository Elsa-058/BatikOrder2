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
import com.example.batikorder.databinding.FragmentProdukBinding;
import com.example.batikorder.model.Produk;
import com.example.batikorder.util.Tampilan;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProdukFragment extends Fragment {

    private FragmentProdukBinding binding;
    private ProdukAdapter adapter;
    private List<Produk> semuaProduk = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProdukBinding.inflate(inflater, container, false);
        Tampilan.insetAtas(binding.header);

        adapter = new ProdukAdapter(produk -> {
            Intent i = new Intent(requireContext(), DetailProdukActivity.class);
            i.putExtra(DetailProdukActivity.EXTRA_ID_PRODUK, produk.getId());
            startActivity(i);
        });
        binding.rvProduk.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvProduk.setAdapter(adapter);

        semuaProduk = new BatikRepository(requireContext()).semuaProduk();
        adapter.setData(semuaProduk);

        binding.etCari.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                saring(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
        return binding.getRoot();
    }

    private void saring(String kata) {
        String kunci = kata.trim().toLowerCase(Locale.ROOT);
        List<Produk> hasil = new ArrayList<>();
        for (Produk p : semuaProduk) {
            boolean cocok = p.getMotif().toLowerCase(Locale.ROOT).contains(kunci)
                    || p.getJenis().toLowerCase(Locale.ROOT).contains(kunci);
            if (kunci.isEmpty() || cocok) {
                hasil.add(p);
            }
        }
        adapter.setData(hasil);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
