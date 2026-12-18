package com.example.batikorder.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.batikorder.data.BatikRepository;
import com.example.batikorder.databinding.ItemPesananBinding;
import com.example.batikorder.model.Pesanan;
import com.example.batikorder.util.Tampilan;

import java.util.ArrayList;
import java.util.List;

public class PesananAdapter extends RecyclerView.Adapter<PesananAdapter.VH> {

    public interface OnKlik {
        void saatDiklik(Pesanan pesanan);
    }

    private final List<Pesanan> daftar = new ArrayList<>();
    private final BatikRepository repo;
    private final OnKlik klik;

    public PesananAdapter(BatikRepository repo, OnKlik klik) {
        this.repo = repo;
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
        return new VH(ItemPesananBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Pesanan p = daftar.get(position);
        ItemPesananBinding b = holder.binding;
        int sisa = repo.sisa(p);

        b.tvNama.setText(p.namaPelanggan);
        b.tvProduk.setText(p.namaProduk + ", " + p.jumlah + " pcs");
        b.tvAmbil.setText("Ambil " + Tampilan.tanggal(p.tanggalSelesai));
        b.tvSisa.setText(sisa > 0 ? "Sisa " + Tampilan.rupiah(sisa) : "Pembayaran lunas");
        Tampilan.badge(b.tvStatus, p.status, Tampilan.warnaStatus(p.status));
        Tampilan.badge(b.tvBayar, sisa > 0 ? "Belum lunas" : "Lunas", sisa > 0 ? "merah" : "hijau");
        holder.itemView.setOnClickListener(v -> klik.saatDiklik(p));
    }

    @Override
    public int getItemCount() {
        return daftar.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final ItemPesananBinding binding;

        VH(ItemPesananBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
