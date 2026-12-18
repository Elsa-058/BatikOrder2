package com.example.batikorder.ui;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.batikorder.databinding.ItemProdukBinding;
import com.example.batikorder.model.Produk;
import com.example.batikorder.util.Tampilan;

import java.util.ArrayList;
import java.util.List;

public class ProdukAdapter extends RecyclerView.Adapter<ProdukAdapter.ProdukViewHolder> {

    public interface OnKlik {
        void saatDiklik(Produk produk);
    }

    private final List<Produk> daftar = new ArrayList<>();
    private final OnKlik klik;

    public ProdukAdapter(OnKlik klik) {
        this.klik = klik;
    }

    public void setData(List<Produk> dataBaru) {
        daftar.clear();
        daftar.addAll(dataBaru);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProdukViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemProdukBinding binding = ItemProdukBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ProdukViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ProdukViewHolder holder, int position) {
        Produk produk = daftar.get(position);
        ItemProdukBinding b = holder.binding;
        b.tvMotif.setText(produk.getMotif());
        b.tvJenis.setText(produk.getJenis());
        b.tvBahan.setText(produk.getBahan());
        b.tvHarga.setText(Tampilan.rupiah(produk.getHarga()));
        Tampilan.pasangFoto(b.imgFoto, produk.getFoto());
        holder.itemView.setOnClickListener(v -> klik.saatDiklik(produk));
    }

    @Override
    public int getItemCount() {
        return daftar.size();
    }

    static class ProdukViewHolder extends RecyclerView.ViewHolder {
        final ItemProdukBinding binding;

        ProdukViewHolder(ItemProdukBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
