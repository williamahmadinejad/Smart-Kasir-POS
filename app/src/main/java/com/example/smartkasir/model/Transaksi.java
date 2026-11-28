package com.example.smartkasir.model;

public class Transaksi {
    private int id;
    private String kodeTransaksi;
    private String tanggal;
    private String pelanggan;
    private String detailItem;
    private int total;
    private int bayar;
    private int kembalian;

    public Transaksi(int id, String kodeTransaksi, String tanggal, String pelanggan,
                     String detailItem, int total, int bayar, int kembalian) {
        this.id = id;
        this.kodeTransaksi = kodeTransaksi;
        this.tanggal = tanggal;
        this.pelanggan = pelanggan;
        this.detailItem = detailItem;
        this.total = total;
        this.bayar = bayar;
        this.kembalian = kembalian;
    }

    public int getId() { return id; }
    public String getKodeTransaksi() { return kodeTransaksi; }
    public String getTanggal() { return tanggal; }
    public String getPelanggan() { return pelanggan; }
    public String getDetailItem() { return detailItem; }
    public int getTotal() { return total; }
    public int getBayar() { return bayar; }
    public int getKembalian() { return kembalian; }
}