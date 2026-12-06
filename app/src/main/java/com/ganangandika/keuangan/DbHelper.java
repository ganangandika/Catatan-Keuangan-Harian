
package com.ganangandika.keuangan;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "keuangan.db";
    private static final int DATABASE_VERSION = 2;
    private static final String TABLE = "transaksi";

    public DbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE transaksi (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "tipe TEXT NOT NULL, " +
                "kategori TEXT NOT NULL, " +
                "jumlah REAL NOT NULL, " +
                "catatan TEXT, " +
                "tanggal TEXT NOT NULL)");

        buatIndex(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            buatIndex(db);
        }
    }

    private void buatIndex(SQLiteDatabase db) {
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_transaksi_tanggal " +
                "ON transaksi(tanggal)");

        db.execSQL("CREATE INDEX IF NOT EXISTS idx_transaksi_tipe_tanggal " +
                "ON transaksi(tipe, tanggal)");
    }

    private ContentValues buatValues(
            String tipe,
            String kategori,
            double jumlah,
            String catatan,
            String tanggal) {

        ContentValues values = new ContentValues();
        values.put("tipe", tipe);
        values.put("kategori", kategori);
        values.put("jumlah", jumlah);
        values.put("catatan", catatan);
        values.put("tanggal", tanggal);
        return values;
    }

    public long tambah(String tipe, String kategori,
                       double jumlah, String catatan, String tanggal) {

        if (jumlah <= 0 || tipe == null ||
                kategori == null || tanggal == null) {
            return -1;
        }

        return getWritableDatabase().insert(
                TABLE, null,
                buatValues(tipe, kategori, jumlah, catatan, tanggal));
    }

    public int ubah(long id, String tipe, String kategori,
                    double jumlah, String catatan, String tanggal) {

        if (id <= 0 || jumlah <= 0 || tipe == null ||
                kategori == null || tanggal == null) {
            return 0;
        }

        return getWritableDatabase().update(
                TABLE,
                buatValues(tipe, kategori, jumlah, catatan, tanggal),
                "id=?",
                new String[]{String.valueOf(id)});
    }

    public void hapus(long id) {
        getWritableDatabase().delete(
                TABLE, "id=?",
                new String[]{String.valueOf(id)});
    }

    public Cursor semua() {
        return getReadableDatabase().rawQuery(
                "SELECT id,tipe,kategori,jumlah,catatan,tanggal " +
                "FROM transaksi ORDER BY tanggal DESC,id DESC",
                null);
    }

    public Cursor semuaBulan(String bulan) {
        return getReadableDatabase().rawQuery(
                "SELECT id,tipe,kategori,jumlah,catatan,tanggal " +
                "FROM transaksi WHERE substr(tanggal,1,7)=? " +
                "ORDER BY tanggal DESC,id DESC",
                new String[]{bulan});
    }

    public Cursor berdasarkanId(long id) {
        return getReadableDatabase().rawQuery(
                "SELECT id,tipe,kategori,jumlah,catatan,tanggal " +
                "FROM transaksi WHERE id=? LIMIT 1",
                new String[]{String.valueOf(id)});
    }

    public double total(String tipe, String bulan) {
        Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(jumlah),0) FROM transaksi " +
                "WHERE tipe=? AND substr(tanggal,1,7)=?",
                new String[]{tipe, bulan});

        double total = 0;

        try {
            if (cursor.moveToFirst()) {
                total = cursor.getDouble(0);
            }
        } finally {
            cursor.close();
        }

        return total;
    }
}
