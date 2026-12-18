package com.example.batikorder.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.batikorder.databinding.ItemRiwayatBinding;
import com.example.batikorder.model.BarisRiwayat;
import com.example.batikorder.util.Tampilan;

import java.util.ArrayList;
import java.util.List;

public class RiwayatAdapter extends RecyclerView.Adapter<RiwayatAdapter.VH> {

    public interface OnKlik {
        void saatDiklik(BarisRiwayat baris);
    }

    private final List<BarisRiwayat> daftar = new ArrayList<>();
    private final OnKlik klik;

    public RiwayatAdapter(OnKlik klik) {
        this.klik = klik;
    }

    public void setData(List<BarisRiwayat> dataBaru) {
        daftar.clear();
        daftar.addAll(dataBaru);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemRiwayatBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        BarisRiwayat r = daftar.get(position);
        ItemRiwayatBinding b = holder.binding;
        b.tvJudul.setText(r.judul);
        b.tvBaris2.setText(r.baris2);
        b.tvBaris3.setText(r.baris3);
        b.tvKanan.setText(r.kanan);
        Tampilan.badge(b.tvBadge, r.badge, r.warnaBadge);
        holder.itemView.setOnClickListener(v -> klik.saatDiklik(r));
    }

    @Override
    public int getItemCount() {
        return daftar.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemRiwayatBinding binding;

        VH(ItemRiwayatBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
