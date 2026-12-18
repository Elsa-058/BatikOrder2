package com.example.batikorder.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.batikorder.databinding.ItemJadwalBinding;
import com.example.batikorder.model.Pesanan;
import com.example.batikorder.util.Tampilan;

import java.util.ArrayList;
import java.util.List;

public class JadwalAdapter extends RecyclerView.Adapter<JadwalAdapter.VH> {

    public interface OnKlik {
        void saatDiklik(Pesanan pesanan);
    }

    private final List<Pesanan> daftar = new ArrayList<>();
    private final OnKlik klik;

    public JadwalAdapter(OnKlik klik) {
        this.klik = klik;
    }

    public void setData(List<Pesanan> dataBaru) {
        daftar.clear();
        daftar.addAll(dataBaru);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(ItemJadwalBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Pesanan p = daftar.get(position);
        ItemJadwalBinding b = holder.binding;
        b.tvBulan.setText(Tampilan.bulanSingkat(p.tanggalSelesai));
        b.tvTgl.setText(Tampilan.hariDalamBulan(p.tanggalSelesai));
        b.tvNama.setText(p.namaPelanggan);
        b.tvProduk.setText(p.namaProduk + ", " + p.jumlah + " pcs");
        Tampilan.badge(b.tvHari, Tampilan.teksSisaHari(p.tanggalSelesai),
                Tampilan.warnaHari(p.tanggalSelesai));
        holder.itemView.setOnClickListener(v -> klik.saatDiklik(p));
    }

    @Override
    public int getItemCount() {
        return daftar.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemJadwalBinding binding;

        VH(ItemJadwalBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
