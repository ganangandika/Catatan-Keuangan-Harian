package com.ganangandika.keuangan;

import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import java.util.*;

public class DbHelper extends SQLiteOpenHelper {
    public DbHelper(Context c) { super(c, "keuangan.db", null, 1); }
    @Override public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE transaksi (id INTEGER PRIMARY KEY AUTOINCREMENT, tipe TEXT NOT NULL, kategori TEXT NOT NULL, jumlah REAL NOT NULL, catatan TEXT, tanggal TEXT NOT NULL)");
    }
    @Override public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {}
    public long tambah(String tipe, String kategori, double jumlah, String catatan, String tanggal) {
        ContentValues v = new ContentValues();
        v.put("tipe", tipe); v.put("kategori", kategori); v.put("jumlah", jumlah);
        v.put("catatan", catatan); v.put("tanggal", tanggal);
        return getWritableDatabase().insert("transaksi", null, v);
    }
    public void hapus(long id) { getWritableDatabase().delete("transaksi", "id=?", new String[]{String.valueOf(id)}); }
    public Cursor semua() { return getReadableDatabase().rawQuery("SELECT id,tipe,kategori,jumlah,catatan,tanggal FROM transaksi ORDER BY tanggal DESC,id DESC", null); }
    public double total(String tipe, String bulan) {
        Cursor c = getReadableDatabase().rawQuery("SELECT COALESCE(SUM(jumlah),0) FROM transaksi WHERE tipe=? AND substr(tanggal,1,7)=?", new String[]{tipe, bulan});
        double n = 0; if(c.moveToFirst()) n=c.getDouble(0); c.close(); return n;
    }
}
