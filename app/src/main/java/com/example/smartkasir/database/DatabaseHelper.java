package com.example.smartkasir.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.smartkasir.model.Barang;
import com.example.smartkasir.model.Transaksi;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "smartkasir.db";
    private static final int DATABASE_VERSION = 2;

    // Tabel Barang
    private static final String TABLE_BARANG = "barang";
    private static final String COL_ID = "id";
    private static final String COL_NAMA = "nama";
    private static final String COL_KATEGORI = "kategori";
    private static final String COL_HARGA = "harga";
    private static final String COL_STOK = "stok";

    // Tabel Transaksi
    private static final String TABLE_TRANSAKSI = "transaksi";
    private static final String COL_TRX_ID = "id";
    private static final String COL_TRX_KODE = "kode_transaksi";
    private static final String COL_TRX_TANGGAL = "tanggal";
    private static final String COL_TRX_PELANGGAN = "pelanggan";
    private static final String COL_TRX_DETAIL = "detail_item";
    private static final String COL_TRX_TOTAL = "total";
    private static final String COL_TRX_BAYAR = "bayar";
    private static final String COL_TRX_KEMBALIAN = "kembalian";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createBarang = "CREATE TABLE " + TABLE_BARANG + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NAMA + " TEXT NOT NULL, " +
                COL_KATEGORI + " TEXT NOT NULL, " +
                COL_HARGA + " INTEGER NOT NULL, " +
                COL_STOK + " INTEGER NOT NULL)";
        db.execSQL(createBarang);

        String createTransaksi = "CREATE TABLE " + TABLE_TRANSAKSI + " (" +
                COL_TRX_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TRX_KODE + " TEXT NOT NULL, " +
                COL_TRX_TANGGAL + " TEXT NOT NULL, " +
                COL_TRX_PELANGGAN + " TEXT NOT NULL, " +
                COL_TRX_DETAIL + " TEXT NOT NULL, " +
                COL_TRX_TOTAL + " INTEGER NOT NULL, " +
                COL_TRX_BAYAR + " INTEGER NOT NULL, " +
                COL_TRX_KEMBALIAN + " INTEGER NOT NULL)";
        db.execSQL(createTransaksi);

        // Data awal contoh produk
        insertInitialData(db, "Kopi Susu Gula Aren", "Minuman", 18000, 25);
        insertInitialData(db, "Matcha Latte Ice", "Minuman", 22000, 18);
        insertInitialData(db, "Roti Bakar Cokelat Keju", "Makanan", 15000, 12);
        insertInitialData(db, "Nasi Goreng Spesial", "Makanan", 25000, 10);
        insertInitialData(db, "Kentang Goreng Crispy", "Snack", 12000, 4);
    }

    private void insertInitialData(SQLiteDatabase db, String nama, String kategori, int harga, int stok) {
        ContentValues values = new ContentValues();
        values.put(COL_NAMA, nama);
        values.put(COL_KATEGORI, kategori);
        values.put(COL_HARGA, harga);
        values.put(COL_STOK, stok);
        db.insert(TABLE_BARANG, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BARANG);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRANSAKSI);
        onCreate(db);
    }

    public boolean tambahBarang(String nama, String kategori, int harga, int stok) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAMA, nama);
        values.put(COL_KATEGORI, kategori);
        values.put(COL_HARGA, harga);
        values.put(COL_STOK, stok);
        return db.insert(TABLE_BARANG, null, values) != -1;
    }

    public boolean updateBarang(int id, String nama, String kategori, int harga, int stok) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_NAMA, nama);
        values.put(COL_KATEGORI, kategori);
        values.put(COL_HARGA, harga);
        values.put(COL_STOK, stok);
        return db.update(TABLE_BARANG, values, COL_ID + " = ?", new String[]{String.valueOf(id)}) > 0;
    }

    public void updateStok(int id, int stokBaru) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_STOK, stokBaru);
        db.update(TABLE_BARANG, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public void hapusBarang(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_BARANG, COL_ID + " = ?", new String[]{String.valueOf(id)});
    }

    public List<Barang> getAllBarang() {
        List<Barang> listBarang = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_BARANG + " ORDER BY " + COL_ID + " DESC", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID));
                String nama = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAMA));
                String kategori = cursor.getString(cursor.getColumnIndexOrThrow(COL_KATEGORI));
                int harga = cursor.getInt(cursor.getColumnIndexOrThrow(COL_HARGA));
                int stok = cursor.getInt(cursor.getColumnIndexOrThrow(COL_STOK));
                listBarang.add(new Barang(id, nama, kategori, harga, stok));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return listBarang;
    }

    public void simpanTransaksi(String kode, String tanggal, String pelanggan, String detailItem,
                                int total, int bayar, int kembalian) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TRX_KODE, kode);
        values.put(COL_TRX_TANGGAL, tanggal);
        values.put(COL_TRX_PELANGGAN, pelanggan);
        values.put(COL_TRX_DETAIL, detailItem);
        values.put(COL_TRX_TOTAL, total);
        values.put(COL_TRX_BAYAR, bayar);
        values.put(COL_TRX_KEMBALIAN, kembalian);
        db.insert(TABLE_TRANSAKSI, null, values);
    }

    public List<Transaksi> getAllTransaksi() {
        List<Transaksi> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_TRANSAKSI + " ORDER BY " + COL_TRX_ID + " DESC", null);

        if (cursor.moveToFirst()) {
            do {
                list.add(new Transaksi(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_TRX_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TRX_KODE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TRX_TANGGAL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TRX_PELANGGAN)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COL_TRX_DETAIL)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_TRX_TOTAL)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_TRX_BAYAR)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COL_TRX_KEMBALIAN))
                ));
            } while (cursor.moveToNext());
        }
        cursor.close();
        return list;
    }

    public int getTotalOmzet() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_TRX_TOTAL + ") FROM " + TABLE_TRANSAKSI, null);
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        return total;
    }

    public int getJumlahTransaksi() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_TRANSAKSI, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }
}