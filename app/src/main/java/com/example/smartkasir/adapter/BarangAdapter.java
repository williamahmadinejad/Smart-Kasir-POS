package com.example.smartkasir.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartkasir.R;
import com.example.smartkasir.model.Barang;
import com.google.android.material.button.MaterialButton;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BarangAdapter extends RecyclerView.Adapter<BarangAdapter.ViewHolder> {

    private final List<Barang> listTampil;
    private final OnBarangActionListener listener;
    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));

    public interface OnBarangActionListener {
        void onCartUpdated();
        void onEditBarang(Barang barang);
        void onDeleteBarang(Barang barang);
    }

    public BarangAdapter(List<Barang> listAwal, OnBarangActionListener listener) {
        this.listTampil = new ArrayList<>(listAwal);
        this.listener = listener;
        this.rupiah.setMaximumFractionDigits(0);
    }

    public void updateList(List<Barang> listBaru) {
        listTampil.clear();
        listTampil.addAll(listBaru);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_barang, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Barang barang = listTampil.get(position);

        holder.tvNamaBarang.setText(barang.getNama());
        holder.tvKategoriBadge.setText(barang.getKategori());
        holder.tvHargaBarang.setText(rupiah.format(barang.getHarga()));
        holder.tvJumlahBeli.setText(String.valueOf(barang.getJumlahBeli()));

        // Indikator warna badge stok
        int stok = barang.getStok();
        holder.tvStokBadge.setText("Stok: " + stok);
        if (stok == 0) {
            holder.tvStokBadge.setBackgroundColor(Color.parseColor("#FEE2E2"));
            holder.tvStokBadge.setTextColor(Color.parseColor("#DC2626"));
        } else if (stok <= 5) {
            holder.tvStokBadge.setBackgroundColor(Color.parseColor("#FEF3C7"));
            holder.tvStokBadge.setTextColor(Color.parseColor("#D97706"));
        } else {
            holder.tvStokBadge.setBackgroundColor(Color.parseColor("#F1F5F9"));
            holder.tvStokBadge.setTextColor(Color.parseColor("#334155"));
        }

        // Tampilkan subtotal item jika sudah masuk keranjang
        if (barang.getJumlahBeli() > 0) {
            int subtotal = barang.getHarga() * barang.getJumlahBeli();
            holder.tvSubtotalItem.setVisibility(View.VISIBLE);
            holder.tvSubtotalItem.setText("Subtotal: " + rupiah.format(subtotal));
        } else {
            holder.tvSubtotalItem.setVisibility(View.GONE);
        }

        holder.btnTambah.setOnClickListener(v -> {
            if (barang.getJumlahBeli() < barang.getStok()) {
                barang.setJumlahBeli(barang.getJumlahBeli() + 1);
                notifyItemChanged(holder.getAdapterPosition());
                listener.onCartUpdated();
            } else {
                Toast.makeText(v.getContext(), "Stok barang tidak mencukupi", Toast.LENGTH_SHORT).show();
            }
        });

        holder.btnKurang.setOnClickListener(v -> {
            if (barang.getJumlahBeli() > 0) {
                barang.setJumlahBeli(barang.getJumlahBeli() - 1);
                notifyItemChanged(holder.getAdapterPosition());
                listener.onCartUpdated();
            }
        });

        holder.btnEditBarang.setOnClickListener(v -> listener.onEditBarang(barang));
        holder.btnHapusBarang.setOnClickListener(v -> listener.onDeleteBarang(barang));
    }

    @Override
    public int getItemCount() {
        return listTampil.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvKategoriBadge, tvStokBadge, tvNamaBarang, tvHargaBarang, tvSubtotalItem, tvJumlahBeli;
        MaterialButton btnKurang, btnTambah;
        ImageButton btnEditBarang, btnHapusBarang;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvKategoriBadge = itemView.findViewById(R.id.tvKategoriBadge);
            tvStokBadge = itemView.findViewById(R.id.tvStokBadge);
            tvNamaBarang = itemView.findViewById(R.id.tvNamaBarang);
            tvHargaBarang = itemView.findViewById(R.id.tvHargaBarang);
            tvSubtotalItem = itemView.findViewById(R.id.tvSubtotalItem);
            tvJumlahBeli = itemView.findViewById(R.id.tvJumlahBeli);
            btnKurang = itemView.findViewById(R.id.btnKurang);
            btnTambah = itemView.findViewById(R.id.btnTambah);
            btnEditBarang = itemView.findViewById(R.id.btnEditBarang);
            btnHapusBarang = itemView.findViewById(R.id.btnHapusBarang);
        }
    }
}