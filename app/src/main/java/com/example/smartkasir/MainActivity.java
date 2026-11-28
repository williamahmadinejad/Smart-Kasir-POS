package com.example.smartkasir;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.smartkasir.adapter.BarangAdapter;
import com.example.smartkasir.database.DatabaseHelper;
import com.example.smartkasir.model.Barang;
import com.example.smartkasir.model.Transaksi;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView tvOmzet, tvJumlahTransaksi, tvJumlahProduk;
    private TextView tvRingkasanItem, tvTotalBelanja, tvEmptyState;
    private TextInputEditText etCariBarang;
    private ChipGroup chipGroupKategori;
    private RecyclerView rvBarang;

    private DatabaseHelper dbHelper;
    private BarangAdapter adapter;
    private List<Barang> semuaBarang = new ArrayList<>();

    private String kategoriAktif = "Semua";
    private String kataKunciCari = "";
    private int totalBelanja = 0;
    private int totalItemKeranjang = 0;

    private final NumberFormat rupiah = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private final String[] daftarKategori = {"Minuman", "Makanan", "Snack"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        rupiah.setMaximumFractionDigits(0);

        dbHelper = new DatabaseHelper(this);

        tvOmzet = findViewById(R.id.tvOmzet);
        tvJumlahTransaksi = findViewById(R.id.tvJumlahTransaksi);
        tvJumlahProduk = findViewById(R.id.tvJumlahProduk);
        tvRingkasanItem = findViewById(R.id.tvRingkasanItem);
        tvTotalBelanja = findViewById(R.id.tvTotalBelanja);
        tvEmptyState = findViewById(R.id.tvEmptyState);
        etCariBarang = findViewById(R.id.etCariBarang);
        chipGroupKategori = findViewById(R.id.chipGroupKategori);
        rvBarang = findViewById(R.id.rvBarang);

        MaterialButton btnRiwayat = findViewById(R.id.btnRiwayat);
        MaterialButton btnBukaBayar = findViewById(R.id.btnBukaBayar);
        ExtendedFloatingActionButton fabTambahProduk = findViewById(R.id.fabTambahProduk);

        rvBarang.setLayoutManager(new LinearLayoutManager(this));
        adapter = new BarangAdapter(new ArrayList<>(), new BarangAdapter.OnBarangActionListener() {
            @Override
            public void onCartUpdated() {
                hitungKeranjang();
            }

            @Override
            public void onEditBarang(Barang barang) {
                tampilkanDialogFormBarang(barang);
            }

            @Override
            public void onDeleteBarang(Barang barang) {
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Hapus Produk")
                        .setMessage("Yakin ingin menghapus \"" + barang.getNama() + "\" dari daftar?")
                        .setPositiveButton("Hapus", (dialog, which) -> {
                            dbHelper.hapusBarang(barang.getId());
                            muatUlangSemuaData();
                            Toast.makeText(MainActivity.this, "Produk berhasil dihapus", Toast.LENGTH_SHORT).show();
                        })
                        .setNegativeButton("Batal", null)
                        .show();
            }
        });
        rvBarang.setAdapter(adapter);

        setupPencarianDanFilter();
        muatUlangSemuaData();

        fabTambahProduk.setOnClickListener(v -> tampilkanDialogFormBarang(null));
        btnBukaBayar.setOnClickListener(v -> bukaDialogPembayaran());
        btnRiwayat.setOnClickListener(v -> bukaDialogRiwayatTransaksi());
    }

    private void setupPencarianDanFilter() {
        etCariBarang.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                kataKunciCari = s.toString().trim().toLowerCase(Locale.ROOT);
                terapkanFilter();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        chipGroupKategori.setOnCheckedChangeListener((group, checkedId) -> {
            if (checkedId == R.id.chipMinuman) {
                kategoriAktif = "Minuman";
            } else if (checkedId == R.id.chipMakanan) {
                kategoriAktif = "Makanan";
            } else if (checkedId == R.id.chipSnack) {
                kategoriAktif = "Snack";
            } else {
                kategoriAktif = "Semua";
            }
            terapkanFilter();
        });
    }

    private void muatUlangSemuaData() {
        semuaBarang = dbHelper.getAllBarang();
        updateDashboardStatistik();
        terapkanFilter();
        hitungKeranjang();
    }

    private void updateDashboardStatistik() {
        tvOmzet.setText(rupiah.format(dbHelper.getTotalOmzet()));
        tvJumlahTransaksi.setText(String.valueOf(dbHelper.getJumlahTransaksi()));
        tvJumlahProduk.setText(String.valueOf(semuaBarang.size()));
    }

    private void terapkanFilter() {
        List<Barang> hasilFilter = new ArrayList<>();
        for (Barang b : semuaBarang) {
            boolean cocokKategori = kategoriAktif.equals("Semua") ||
                    b.getKategori().equalsIgnoreCase(kategoriAktif);
            boolean cocokNama = kataKunciCari.isEmpty() ||
                    b.getNama().toLowerCase(Locale.ROOT).contains(kataKunciCari);

            if (cocokKategori && cocokNama) {
                hasilFilter.add(b);
            }
        }
        adapter.updateList(hasilFilter);
        tvEmptyState.setVisibility(hasilFilter.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void hitungKeranjang() {
        totalBelanja = 0;
        totalItemKeranjang = 0;
        for (Barang b : semuaBarang) {
            if (b.getJumlahBeli() > 0) {
                totalItemKeranjang += b.getJumlahBeli();
                totalBelanja += b.getHarga() * b.getJumlahBeli();
            }
        }
        tvRingkasanItem.setText("Keranjang: " + totalItemKeranjang + " item");
        tvTotalBelanja.setText(rupiah.format(totalBelanja));
    }

    private void tampilkanDialogFormBarang(Barang barangEdit) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_form_barang, null);
        TextView tvJudulForm = view.findViewById(R.id.tvJudulForm);
        TextInputEditText etNama = view.findViewById(R.id.etInputNama);
        Spinner spinnerKategori = view.findViewById(R.id.spinnerKategori);
        TextInputEditText etHarga = view.findViewById(R.id.etInputHarga);
        TextInputEditText etStok = view.findViewById(R.id.etInputStok);

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, daftarKategori);
        spinnerKategori.setAdapter(spinnerAdapter);

        boolean modeEdit = (barangEdit != null);
        if (modeEdit) {
            tvJudulForm.setText("Edit / Restock Produk");
            etNama.setText(barangEdit.getNama());
            etHarga.setText(String.valueOf(barangEdit.getHarga()));
            etStok.setText(String.valueOf(barangEdit.getStok()));
            for (int i = 0; i < daftarKategori.length; i++) {
                if (daftarKategori[i].equalsIgnoreCase(barangEdit.getKategori())) {
                    spinnerKategori.setSelection(i);
                    break;
                }
            }
        }

        new AlertDialog.Builder(this)
                .setView(view)
                .setPositiveButton(modeEdit ? "Simpan Perubahan" : "Tambah Produk", (dialog, which) -> {
                    String nama = etNama.getText() != null ? etNama.getText().toString().trim() : "";
                    String hargaStr = etHarga.getText() != null ? etHarga.getText().toString().trim() : "";
                    String stokStr = etStok.getText() != null ? etStok.getText().toString().trim() : "";
                    String kategori = spinnerKategori.getSelectedItem().toString();

                    if (nama.isEmpty() || hargaStr.isEmpty() || stokStr.isEmpty()) {
                        Toast.makeText(this, "Semua kolom wajib diisi!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int harga = Integer.parseInt(hargaStr);
                    int stok = Integer.parseInt(stokStr);

                    if (modeEdit) {
                        dbHelper.updateBarang(barangEdit.getId(), nama, kategori, harga, stok);
                        Toast.makeText(this, "Data produk diperbarui", Toast.LENGTH_SHORT).show();
                    } else {
                        dbHelper.tambahBarang(nama, kategori, harga, stok);
                        Toast.makeText(this, "Produk baru ditambahkan", Toast.LENGTH_SHORT).show();
                    }
                    muatUlangSemuaData();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void bukaDialogPembayaran() {
        if (totalBelanja <= 0) {
            Toast.makeText(this, "Pilih minimal 1 produk terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }

        View view = LayoutInflater.from(this).inflate(R.layout.dialog_pembayaran, null);
        TextView tvModalTotal = view.findViewById(R.id.tvModalTotal);
        TextInputEditText etPelanggan = view.findViewById(R.id.etPelanggan);
        TextInputEditText etModalBayar = view.findViewById(R.id.etModalBayar);
        TextView tvModalKembalian = view.findViewById(R.id.tvModalKembalian);

        MaterialButton btnUangPas = view.findViewById(R.id.btnUangPas);
        MaterialButton btnUang20k = view.findViewById(R.id.btnUang20k);
        MaterialButton btnUang50k = view.findViewById(R.id.btnUang50k);
        MaterialButton btnUang100k = view.findViewById(R.id.btnUang100k);

        tvModalTotal.setText(rupiah.format(totalBelanja));

        btnUangPas.setOnClickListener(v -> etModalBayar.setText(String.valueOf(totalBelanja)));
        btnUang20k.setOnClickListener(v -> etModalBayar.setText("20000"));
        btnUang50k.setOnClickListener(v -> etModalBayar.setText("50000"));
        btnUang100k.setOnClickListener(v -> etModalBayar.setText("100000"));

        etModalBayar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String teks = s.toString().trim();
                if (teks.isEmpty()) {
                    tvModalKembalian.setText("Kembalian: Rp0");
                    return;
                }
                long bayar = Long.parseLong(teks);
                long selisih = bayar - totalBelanja;
                if (selisih >= 0) {
                    tvModalKembalian.setText("Kembalian: " + rupiah.format(selisih));
                } else {
                    tvModalKembalian.setText("Kurang: " + rupiah.format(Math.abs(selisih)));
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(view)
                .setPositiveButton("Selesaikan Transaksi", null)
                .setNegativeButton("Batal", null)
                .create();

        dialog.setOnShowListener(dialogInterface -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String bayarStr = etModalBayar.getText() != null ? etModalBayar.getText().toString().trim() : "";
                if (bayarStr.isEmpty()) {
                    Toast.makeText(this, "Masukkan nominal uang tunai!", Toast.LENGTH_SHORT).show();
                    return;
                }

                int uangBayar = Integer.parseInt(bayarStr);
                if (uangBayar < totalBelanja) {
                    Toast.makeText(this, "Uang pembayaran masih kurang!", Toast.LENGTH_SHORT).show();
                    return;
                }

                String pelanggan = etPelanggan.getText() != null && !etPelanggan.getText().toString().trim().isEmpty()
                        ? etPelanggan.getText().toString().trim()
                        : "Pelanggan Umum";

                int kembalian = uangBayar - totalBelanja;
                prosesSimpanDanStruk(pelanggan, totalBelanja, uangBayar, kembalian);
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private void prosesSimpanDanStruk(String pelanggan, int total, int bayar, int kembalian) {
        String kodeTrx = "TRX-" + new SimpleDateFormat("yyMMddHHmmss", Locale.getDefault()).format(new Date());
        String tanggal = new SimpleDateFormat("dd MMM yyyy, HH:mm", new Locale("id", "ID")).format(new Date());

        StringBuilder detailBuilder = new StringBuilder();
        for (Barang b : semuaBarang) {
            if (b.getJumlahBeli() > 0) {
                int subtotal = b.getHarga() * b.getJumlahBeli();
                detailBuilder.append("• ")
                        .append(b.getNama())
                        .append(" (")
                        .append(b.getJumlahBeli())
                        .append("x ")
                        .append(rupiah.format(b.getHarga()))
                        .append(") = ")
                        .append(rupiah.format(subtotal))
                        .append("\n");

                int sisaStok = b.getStok() - b.getJumlahBeli();
                dbHelper.updateStok(b.getId(), sisaStok);
            }
        }

        String detailItem = detailBuilder.toString().trim();
        dbHelper.simpanTransaksi(kodeTrx, tanggal, pelanggan, detailItem, total, bayar, kembalian);
        muatUlangSemuaData();

        String teksStruk = "======= SMART KASIR POS =======\n" +
                "No. Nota  : " + kodeTrx + "\n" +
                "Tanggal   : " + tanggal + "\n" +
                "Pelanggan : " + pelanggan + "\n" +
                "-------------------------------\n" +
                detailItem + "\n" +
                "-------------------------------\n" +
                "Total     : " + rupiah.format(total) + "\n" +
                "Tunai     : " + rupiah.format(bayar) + "\n" +
                "Kembalian : " + rupiah.format(kembalian) + "\n" +
                "===============================\n" +
                "Terima kasih telah berbelanja!";

        new AlertDialog.Builder(this)
                .setTitle("Transaksi Berhasil")
                .setMessage(teksStruk)
                .setPositiveButton("Selesai", null)
                .setNeutralButton("Bagikan Struk", (d, w) -> {
                    Intent shareIntent = new Intent(Intent.ACTION_SEND);
                    shareIntent.setType("text/plain");
                    shareIntent.putExtra(Intent.EXTRA_SUBJECT, "Struk Pembayaran " + kodeTrx);
                    shareIntent.putExtra(Intent.EXTRA_TEXT, teksStruk);
                    startActivity(Intent.createChooser(shareIntent, "Bagikan struk melalui"));
                })
                .show();
    }

    private void bukaDialogRiwayatTransaksi() {
        List<Transaksi> daftarTrx = dbHelper.getAllTransaksi();
        if (daftarTrx.isEmpty()) {
            Toast.makeText(this, "Belum ada riwayat transaksi", Toast.LENGTH_SHORT).show();
            return;
        }

        StringBuilder sb = new StringBuilder();
        for (Transaksi t : daftarTrx) {
            sb.append(t.getKodeTransaksi()).append(" | ").append(t.getTanggal()).append("\n")
                    .append("Pelanggan: ").append(t.getPelanggan()).append("\n")
                    .append(t.getDetailItem()).append("\n")
                    .append("Total: ").append(rupiah.format(t.getTotal()))
                    .append(" (Tunai: ").append(rupiah.format(t.getBayar())).append(")\n")
                    .append("----------------------------------------\n\n");
        }

        new AlertDialog.Builder(this)
                .setTitle("Riwayat Transaksi (" + daftarTrx.size() + ")")
                .setMessage(sb.toString().trim())
                .setPositiveButton("Tutup", null)
                .show();
    }
}