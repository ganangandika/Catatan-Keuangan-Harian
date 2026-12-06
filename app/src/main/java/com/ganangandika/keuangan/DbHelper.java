
package com.ganangandika.keuangan;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "keuangan.db";
    private static final int DATABASE_VERSION = 3;
    private static final String TABLE = "transaksi";
    private static final String TABLE_KATEGORI = "kategori_custom";

    public DbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "tipe TEXT NOT NULL," +
                "kategori TEXT NOT NULL," +
                "jumlah REAL NOT NULL," +
                "catatan TEXT," +
                "tanggal TEXT NOT NULL," +
                "pihak TEXT NOT NULL DEFAULT '')");

        buatTabelKategori(db);
        buatIndex(db);
    }

    private void buatTabelKategori(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_KATEGORI + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "tipe TEXT NOT NULL," +
                "nama TEXT NOT NULL COLLATE NOCASE," +
                "UNIQUE(tipe, nama))");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE " + TABLE +
                    " ADD COLUMN pihak TEXT NOT NULL DEFAULT ''");
        }

        buatTabelKategori(db);
        buatIndex(db);
    }

    private void buatIndex(SQLiteDatabase db) {
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_transaksi_tanggal " +
                "ON " + TABLE + "(tanggal)");

        db.execSQL("CREATE INDEX IF NOT EXISTS idx_transaksi_tipe_tanggal " +
                "ON " + TABLE + "(tipe, tanggal)");
    }

    private ContentValues buatValues(
            String tipe,
            String kategori,
            double jumlah,
            String catatan,
            String tanggal,
            String pihak) {

        ContentValues values = new ContentValues();
        values.put("tipe", tipe);
        values.put("kategori", kategori);
        values.put("jumlah", jumlah);
        values.put("catatan", catatan);
        values.put("tanggal", tanggal);
        values.put("pihak", pihak == null ? "" : pihak);
        return values;
    }

    public long tambah(
            String tipe,
            String kategori,
            double jumlah,
            String catatan,
            String tanggal) {

        return tambah(tipe, kategori, jumlah, catatan, tanggal, "");
    }

    public long tambah(
            String tipe,
            String kategori,
            double jumlah,
            String catatan,
            String tanggal,
            String pihak) {

        SQLiteDatabase db = getWritableDatabase();
        return db.insert(TABLE, null,
                buatValues(tipe, kategori, jumlah, catatan, tanggal, pihak));
    }

    public int ubah(
            long id,
            String tipe,
            String kategori,
            double jumlah,
            String catatan,
            String tanggal) {

        return ubah(id, tipe, kategori, jumlah, catatan, tanggal, "");
    }

    public int ubah(
            long id,
            String tipe,
            String kategori,
            double jumlah,
            String catatan,
            String tanggal,
            String pihak) {

        SQLiteDatabase db = getWritableDatabase();
        return db.update(TABLE,
                buatValues(tipe, kategori, jumlah, catatan, tanggal, pihak),
                "id=?",
                new String[]{String.valueOf(id)});
    }

    public void hapus(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE, "id=?", new String[]{String.valueOf(id)});
    }

    public Cursor semua() {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery(
                "SELECT id,tipe,kategori,jumlah,catatan,tanggal,pihak " +
                "FROM " + TABLE +
                " ORDER BY tanggal DESC,id DESC",
                null);
    }

    public Cursor semuaBulan(String bulan) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery(
                "SELECT id,tipe,kategori,jumlah,catatan,tanggal,pihak " +
                "FROM " + TABLE +
                " WHERE tanggal LIKE ? ORDER BY tanggal DESC,id DESC",
                new String[]{bulan + "%"});
    }

    public Cursor berdasarkanId(long id) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery(
                "SELECT id,tipe,kategori,jumlah,catatan,tanggal,pihak " +
                "FROM " + TABLE + " WHERE id=?",
                new String[]{String.valueOf(id)});
    }

    public double total(String tipe, String bulan) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT SUM(jumlah) FROM " + TABLE +
                " WHERE tipe=? AND tanggal LIKE ?",
                new String[]{tipe, bulan + "%"});

        double hasil = 0;
        if (cursor.moveToFirst()) {
            hasil = cursor.getDouble(0);
        }
        cursor.close();
        return hasil;
    }

    public long tambahKategori(String tipe, String nama) {
        if (nama == null || nama.trim().isEmpty()) {
            return -1;
        }

        ContentValues values = new ContentValues();
        values.put("tipe", tipe);
        values.put("nama", nama.trim());

        SQLiteDatabase db = getWritableDatabase();
        return db.insertWithOnConflict(
                TABLE_KATEGORI,
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE);
    }

    public Cursor semuaKategori(String tipe) {
        SQLiteDatabase db = getReadableDatabase();
        return db.rawQuery(
                "SELECT nama FROM " + TABLE_KATEGORI +
                " WHERE tipe=? ORDER BY nama COLLATE NOCASE ASC",
                new String[]{tipe});
    }
}
