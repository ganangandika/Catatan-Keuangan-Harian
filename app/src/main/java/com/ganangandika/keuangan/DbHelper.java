package com.ganangandika.keuangan;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DbHelper extends SQLiteOpenHelper {
    private static final String DB="keuangan.db";
    private static final int VERSION=5;
    private static final String TX="transaksi", CAT="kategori_custom", ACC="rekening", TR="transfer";
    public DbHelper(Context c){super(c,DB,null,VERSION);}

    @Override public void onCreate(SQLiteDatabase db){
        db.execSQL("CREATE TABLE "+ACC+" (id INTEGER PRIMARY KEY AUTOINCREMENT,nama TEXT NOT NULL,jenis TEXT NOT NULL,saldo_awal REAL NOT NULL DEFAULT 0)");
        ContentValues a=new ContentValues(); a.put("nama","Tunai"); a.put("jenis","Uang Tunai"); a.put("saldo_awal",0);
        db.insert(ACC,null,a);
        db.execSQL("CREATE TABLE "+TX+" (id INTEGER PRIMARY KEY AUTOINCREMENT,tipe TEXT NOT NULL,kategori TEXT NOT NULL,jumlah REAL NOT NULL,catatan TEXT,tanggal TEXT NOT NULL,pihak TEXT NOT NULL DEFAULT '',rekening_id INTEGER NOT NULL DEFAULT 1)");
        createCategory(db); createTransfer(db); indexes(db);
    }
    private void createCategory(SQLiteDatabase db){
        db.execSQL("CREATE TABLE IF NOT EXISTS "+CAT+" (id INTEGER PRIMARY KEY AUTOINCREMENT,tipe TEXT NOT NULL,nama TEXT NOT NULL COLLATE NOCASE,UNIQUE(tipe,nama))");
    }
    private void createTransfer(SQLiteDatabase db){
        db.execSQL("CREATE TABLE IF NOT EXISTS "+TR+" (id INTEGER PRIMARY KEY AUTOINCREMENT,dari_id INTEGER NOT NULL,ke_id INTEGER NOT NULL,jumlah REAL NOT NULL,tanggal TEXT NOT NULL,catatan TEXT)");
    }
    private void indexes(SQLiteDatabase db){
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_tx_date ON "+TX+"(tanggal)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_tx_account ON "+TX+"(rekening_id)");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_transfer_date ON "+TR+"(tanggal)");
    }
    @Override public void onUpgrade(SQLiteDatabase db,int oldV,int newV){
        if(oldV<3) db.execSQL("ALTER TABLE "+TX+" ADD COLUMN pihak TEXT NOT NULL DEFAULT ''");
        if(oldV<4){
            db.execSQL("CREATE TABLE "+ACC+" (id INTEGER PRIMARY KEY AUTOINCREMENT,nama TEXT NOT NULL,jenis TEXT NOT NULL,saldo_awal REAL NOT NULL DEFAULT 0)");
            ContentValues a=new ContentValues();a.put("nama","Tunai");a.put("jenis","Uang Tunai");a.put("saldo_awal",0);db.insert(ACC,null,a);
            db.execSQL("ALTER TABLE "+TX+" ADD COLUMN rekening_id INTEGER NOT NULL DEFAULT 1");
        }
        createCategory(db);
        if(oldV<5)createTransfer(db);
        indexes(db);
    }
    private ContentValues txValues(String t,String k,double n,String note,String date,String party,long acc){
        ContentValues v=new ContentValues();v.put("tipe",t);v.put("kategori",k);v.put("jumlah",n);v.put("catatan",note);v.put("tanggal",date);v.put("pihak",party==null?"":party);v.put("rekening_id",acc);return v;
    }
    private String combined(){
        return "SELECT id,tipe,kategori,jumlah,catatan,tanggal,pihak,rekening_id FROM "+TX+
        " UNION ALL SELECT -t.id,'Pemindahan','Transfer',t.jumlah,t.catatan,t.tanggal,"+
        "'Ke: '||COALESCE(b.nama,'Rekening'),t.dari_id FROM "+TR+" t LEFT JOIN "+ACC+" b ON b.id=t.ke_id";
    }
    public Cursor semua(){return getReadableDatabase().rawQuery("SELECT * FROM ("+combined()+") ORDER BY tanggal DESC,id DESC",null);}
    public Cursor berdasarkanTanggal(String date){return getReadableDatabase().rawQuery("SELECT * FROM ("+combined()+") WHERE tanggal=? ORDER BY tanggal DESC,id DESC",new String[]{date});}
    public Cursor berdasarkanPeriode(String period){
        String op=period.length()==10?"=":"LIKE";String value=period.length()==10?period:period+"%";
        return getReadableDatabase().rawQuery("SELECT * FROM ("+combined()+") WHERE tanggal "+op+" ? ORDER BY tanggal DESC,id DESC",new String[]{value});
    }
    public Cursor berdasarkanId(long id){return getReadableDatabase().rawQuery("SELECT id,tipe,kategori,jumlah,catatan,tanggal,pihak,rekening_id FROM "+TX+" WHERE id=?",new String[]{""+id});}
    public long tambah(String t,String k,double n,String note,String date,String party,long acc){return getWritableDatabase().insert(TX,null,txValues(t,k,n,note,date,party,acc));}
    public int ubah(long id,String t,String k,double n,String note,String date,String party,long acc){return getWritableDatabase().update(TX,txValues(t,k,n,note,date,party,acc),"id=?",new String[]{""+id});}
    public void hapus(long id){getWritableDatabase().delete(TX,"id=?",new String[]{""+id});}
    public long tambahTransfer(long from,long to,double amount,String date,String note){
        if(from==to||amount<=0)return -1;
        ContentValues v=new ContentValues();v.put("dari_id",from);v.put("ke_id",to);v.put("jumlah",amount);v.put("tanggal",date);v.put("catatan",note);
        return getWritableDatabase().insert(TR,null,v);
    }
    public void hapusTransfer(long id){getWritableDatabase().delete(TR,"id=?",new String[]{""+id});}
    public Cursor semuaRekening(){return getReadableDatabase().rawQuery("SELECT id,nama,jenis,saldo_awal FROM "+ACC+" ORDER BY id",null);}
    public long tambahRekening(String n,String j,double s){ContentValues v=new ContentValues();v.put("nama",n);v.put("jenis",j);v.put("saldo_awal",s);return getWritableDatabase().insert(ACC,null,v);}
    public int ubahRekening(long id,String n,String j,double s){ContentValues v=new ContentValues();v.put("nama",n);v.put("jenis",j);v.put("saldo_awal",s);return getWritableDatabase().update(ACC,v,"id=?",new String[]{""+id});}
    public boolean hapusRekening(long id){
        Cursor c=getReadableDatabase().rawQuery("SELECT (SELECT COUNT(*) FROM "+TX+" WHERE rekening_id=?)+(SELECT COUNT(*) FROM "+TR+" WHERE dari_id=? OR ke_id=?)",new String[]{""+id,""+id,""+id});
        c.moveToFirst();boolean used=c.getInt(0)>0;c.close();
        Cursor a=semuaRekening();int count=a.getCount();a.close();if(used||count<=1)return false;
        getWritableDatabase().delete(ACC,"id=?",new String[]{""+id});return true;
    }
    public double saldoRekening(long id){
        String sql="SELECT a.saldo_awal+"+
        "COALESCE((SELECT SUM(CASE WHEN tipe='Pemasukan' THEN jumlah ELSE -jumlah END) FROM "+TX+" WHERE rekening_id=a.id),0)+"+
        "COALESCE((SELECT SUM(jumlah) FROM "+TR+" WHERE ke_id=a.id),0)-"+
        "COALESCE((SELECT SUM(jumlah) FROM "+TR+" WHERE dari_id=a.id),0) FROM "+ACC+" a WHERE a.id=?";
        Cursor c=getReadableDatabase().rawQuery(sql,new String[]{""+id});double v=0;if(c.moveToFirst())v=c.getDouble(0);c.close();return v;
    }
    public double saldoSemua(){
        Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(saldo_awal),0) FROM "+ACC,null);double v=0;if(c.moveToFirst())v=c.getDouble(0);c.close();
        c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(CASE WHEN tipe='Pemasukan' THEN jumlah ELSE -jumlah END),0) FROM "+TX,null);if(c.moveToFirst())v+=c.getDouble(0);c.close();return v;
    }
    public double total(String tipe,String period){
        String op=period.length()==10?"=":"LIKE";String value=period.length()==10?period:period+"%";
        Cursor c=getReadableDatabase().rawQuery("SELECT COALESCE(SUM(jumlah),0) FROM "+TX+" WHERE tipe=? AND tanggal "+op+" ?",new String[]{tipe,value});
        double v=0;if(c.moveToFirst())v=c.getDouble(0);c.close();return v;
    }
    public int jumlahPeriode(String period){
        String op=period.length()==10?"=":"LIKE";String value=period.length()==10?period:period+"%";
        Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM "+TX+" WHERE tanggal "+op+" ?",new String[]{value});
        c.moveToFirst();int n=c.getInt(0);c.close();
        c=getReadableDatabase().rawQuery("SELECT COUNT(*) FROM "+TR+" WHERE tanggal "+op+" ?",new String[]{value});
        c.moveToFirst();n+=c.getInt(0);c.close();return n;
    }
    public long tambahKategori(String t,String n){
        if(n==null||n.trim().isEmpty())return -1;ContentValues v=new ContentValues();v.put("tipe",t);v.put("nama",n.trim());
        return getWritableDatabase().insertWithOnConflict(CAT,null,v,SQLiteDatabase.CONFLICT_IGNORE);
    }
    public Cursor semuaKategori(String t){return getReadableDatabase().rawQuery("SELECT nama FROM "+CAT+" WHERE tipe=? ORDER BY nama COLLATE NOCASE",new String[]{t});}
}
