package com.ganangandika.keuangan;

import android.app.*;
import android.os.Bundle;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    DbHelper db;
    LinearLayout root, body;
    String page="Beranda", selectedDate=today(), reportKey="";
    final int navy=0xFF142B4A, blue=0xFF2864D8, green=0xFF15966A,
        red=0xFFE05252, bg=0xFFF3F6FB, muted=0xFF78869A, ink=0xFF1D2B40;
    final String[] incomeCats={"Gaji","Usaha","Bonus","Hadiah","Investasi","Penjualan","Lainnya"};
    final String[] expenseCats={"Makanan","Transportasi","Belanja","Tagihan","Kesehatan","Hiburan","Pendidikan","Rumah Tangga","Lainnya"};

    @Override public void onCreate(Bundle b) {
        super.onCreate(b); db=new DbHelper(this);
        getWindow().setStatusBarColor(navy);getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        show("Beranda");
    }
    String today(){return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());}
    int dp(float n){return (int)(n*getResources().getDisplayMetrics().density);}
    GradientDrawable shape(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
    TextView txt(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(null,Typeface.BOLD);return t;}
    String money(double n){NumberFormat f=NumberFormat.getNumberInstance(new Locale("id","ID"));f.setMaximumFractionDigits(0);return "Rp "+f.format(n);}
    LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    void show(String p){
        page=p;root=vertical();root.setBackgroundColor(bg);setContentView(root);
        LinearLayout head=vertical();head.setPadding(dp(20),dp(17),dp(20),dp(17));
        head.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xFF102A52,0xFF1E579B}));
        LinearLayout brand=horizontal();brand.addView(txt("◈",25,0xFF8FC5FF,true));
        LinearLayout brandText=vertical();brandText.setPadding(dp(8),0,0,0);
        brandText.addView(txt("CATATAN KEUANGAN",11,0xFFD8E9FF,true));brandText.addView(txt("GANANG ANDIKA",10,0xFFAAC5E8,true));
        brand.addView(brandText);head.addView(brand);
        TextView heading=txt(p,25,Color.WHITE,true);heading.setPadding(0,dp(15),0,0);head.addView(heading);root.addView(head);
        ScrollView scroll=new ScrollView(this);body=vertical();body.setPadding(dp(17),dp(16),dp(17),dp(24));scroll.addView(body);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=horizontal();nav.setPadding(dp(5),dp(7),dp(5),dp(7));nav.setBackgroundColor(Color.WHITE);
        String[] pages={"Beranda","Rekening","Transaksi","Laporan","Pengaturan"},icons={"⌂","▣","＋","▤","⚙"};
        for(int i=0;i<pages.length;i++){final String dest=pages[i];boolean active=dest.equals(p);
            LinearLayout item=vertical();item.setGravity(Gravity.CENTER);item.setPadding(0,dp(5),0,dp(5));
            TextView ic=txt(icons[i],21,active?blue:0xFF9AA6B7,true);ic.setGravity(Gravity.CENTER);item.addView(ic);
            TextView label=txt(dest,10,active?blue:0xFF8995A7,active);label.setGravity(Gravity.CENTER);item.addView(label);
            if(active)item.setBackground(shape(0xFFEAF1FF,12));item.setOnClickListener(v->show(dest));
            nav.addView(item,new LinearLayout.LayoutParams(0,-2,1));}
        root.addView(nav);
        if(p.equals("Beranda"))dashboard();else if(p.equals("Rekening"))accounts();else if(p.equals("Transaksi"))transactions();else if(p.equals("Laporan"))reports();else settings();
    }
    void title(String s){TextView t=txt(s,16,0xFF172B4D,true);t.setPadding(0,dp(17),0,dp(10));body.addView(t);}
    void card(View v){LinearLayout c=vertical();c.setPadding(dp(15),dp(14),dp(15),dp(14));c.setBackground(shape(Color.WHITE,18));c.setElevation(dp(2));c.addView(v);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(11);body.addView(c,lp);}
    Button btn(String s,Runnable r){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(Color.WHITE);b.setTextSize(13);b.setTypeface(null,Typeface.BOLD);b.setBackground(shape(blue,12));b.setOnClickListener(v->r.run());return b;}
    Button small(String s){Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(10);b.setMinHeight(0);b.setMinimumHeight(dp(30));b.setTextColor(ink);b.setBackground(shape(0xFFEDF1F7,8));return b;}
    void percentageCard(double income,double expense){
        double total=income+expense;int ip=total<=0?0:(int)Math.round(income/total*100),ep=total<=0?0:100-ip;
        LinearLayout content=horizontal();content.addView(new DonutView(this,ip,ep),new LinearLayout.LayoutParams(dp(116),dp(116)));
        LinearLayout legend=vertical();legend.setPadding(dp(14),0,0,0);legend.addView(txt("Komposisi arus uang",13,ink,true));
        TextView a=txt("●  Pemasukan  "+ip+"%",12,green,true);a.setPadding(0,dp(9),0,dp(5));legend.addView(a);
        TextView b=txt("●  Pengeluaran  "+ep+"%",12,red,true);b.setPadding(0,dp(5),0,dp(8));legend.addView(b);
        legend.addView(txt("Total tercatat: "+money(total),10,muted,false));content.addView(legend,new LinearLayout.LayoutParams(0,-2,1));card(content);
    }
    void dashboard(){
        String month=new SimpleDateFormat("yyyy-MM",Locale.US).format(new Date());
        TextView date=txt(new SimpleDateFormat("EEEE, dd MMMM yyyy",new Locale("id","ID")).format(new Date()),12,muted,false);date.setPadding(dp(2),0,0,dp(12));body.addView(date);
        LinearLayout hero=vertical();hero.setPadding(dp(19),dp(19),dp(19),dp(19));GradientDrawable gd=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xFF16365F,0xFF2869C9});gd.setCornerRadius(dp(23));hero.setBackground(gd);
        hero.addView(txt("◉  TOTAL SALDO SELURUH REKENING",11,0xFFD4E6FF,true));hero.addView(txt(money(db.saldoSemua()),29,Color.WHITE,true));
        TextView sub=txt("Gabungan seluruh rekening dan dompet",10,0xFFBBD2F2,false);sub.setPadding(0,dp(3),0,dp(15));hero.addView(sub);
        LinearLayout pair=horizontal(),a=vertical(),b=vertical();a.addView(txt("↗ PEMASUKAN BULAN INI",10,0xFFBCEBD8,true));a.addView(txt(money(db.total("Pemasukan",month)),14,Color.WHITE,true));b.addView(txt("↘ PENGELUARAN BULAN INI",10,0xFFFFD3D3,true));b.addView(txt(money(db.total("Pengeluaran",month)),14,Color.WHITE,true));
        pair.addView(a,new LinearLayout.LayoutParams(0,-2,1));pair.addView(b,new LinearLayout.LayoutParams(0,-2,1));hero.addView(pair);LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.bottomMargin=dp(8);body.addView(hero,hp);
        title("Persentase pemasukan & pengeluaran");percentageCard(db.total("Pemasukan",month),db.total("Pengeluaran",month));
        title("Aksi cepat");LinearLayout quick=horizontal();Button inc=btn("＋ Pemasukan",()->transactionDialog(0,"Pemasukan"));inc.setBackground(shape(0xFF138B68,14));Button exp=btn("－ Pengeluaran",()->transactionDialog(0,"Pengeluaran"));exp.setBackground(shape(0xFFE05A61,14));
        LinearLayout.LayoutParams q1=new LinearLayout.LayoutParams(0,dp(49),1);q1.rightMargin=dp(7);quick.addView(inc,q1);LinearLayout.LayoutParams q2=new LinearLayout.LayoutParams(0,dp(49),1);q2.leftMargin=dp(7);quick.addView(exp,q2);body.addView(quick);
        title("Rekening & dompet");Cursor c=db.semuaRekening();int n=0;while(c.moveToNext()){n++;long id=c.getLong(0);LinearLayout row=horizontal();TextView badge=txt("◈",19,blue,true);badge.setGravity(Gravity.CENTER);badge.setBackground(shape(0xFFEAF1FF,12));row.addView(badge,new LinearLayout.LayoutParams(dp(42),dp(42)));LinearLayout info=vertical();info.setPadding(dp(10),0,0,0);info.addView(txt(c.getString(1),13,0xFF233653,true));info.addView(txt(c.getString(2),10,muted,false));row.addView(info,new LinearLayout.LayoutParams(0,-2,1));row.addView(txt(money(db.saldoRekening(id)),13,0xFF245DB4,true));card(row);}c.close();if(n==0)card(txt("Belum ada rekening.",12,muted,false));
        LinearLayout more=horizontal();more.addView(txt("Transaksi terbaru",16,0xFF172B4D,true),new LinearLayout.LayoutParams(0,-2,1));TextView all=txt("Lihat semua  ›",11,blue,true);more.addView(all);all.setOnClickListener(v->show("Transaksi"));body.addView(more);recent(db.semua(),5);
    }
    void accounts(){
        LinearLayout r=horizontal(),intro=vertical();intro.addView(txt("Semua sumber dana",15,0xFF203653,true));intro.addView(txt("Kelola bank, e-wallet, dan uang tunai",10,muted,false));r.addView(intro,new LinearLayout.LayoutParams(0,-2,1));r.addView(btn("+ Tambah",()->accountDialog(0)),new LinearLayout.LayoutParams(dp(105),dp(43)));body.addView(r);
        body.addView(btn("⇄  Pindahkan saldo antar rekening",()->transferDialog()),new LinearLayout.LayoutParams(-1,dp(48)));
        Cursor c=db.semuaRekening();while(c.moveToNext()){long id=c.getLong(0);LinearLayout box=vertical(),row=horizontal();TextView badge=txt("◈",20,blue,true);badge.setGravity(Gravity.CENTER);badge.setBackground(shape(0xFFEAF1FF,13));row.addView(badge,new LinearLayout.LayoutParams(dp(44),dp(44)));LinearLayout names=vertical();names.setPadding(dp(10),0,0,0);names.addView(txt(c.getString(1),15,0xFF203653,true));names.addView(txt(c.getString(2),11,muted,false));row.addView(names,new LinearLayout.LayoutParams(0,-2,1));box.addView(row);TextView balance=txt(money(db.saldoRekening(id)),22,0xFF1F5DB8,true);balance.setPadding(0,dp(14),0,dp(4));box.addView(balance);box.addView(txt("Saldo awal: "+money(c.getDouble(3)),10,muted,false));LinearLayout actions=horizontal();Button edit=small("Edit"),del=small("Hapus");actions.addView(edit);actions.addView(del);LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-2,dp(34));ap.topMargin=dp(10);box.addView(actions,ap);edit.setOnClickListener(v->accountDialog(id));del.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Hapus rekening?").setMessage("Rekening yang sudah dipakai transaksi atau transfer tidak dapat dihapus.").setNegativeButton("Batal",null).setPositiveButton("Hapus",(d,w)->{if(!db.hapusRekening(id))toast("Rekening masih digunakan atau merupakan rekening terakhir.");show("Rekening");}).show());card(box);}c.close();
    }
    void transactions(){
        body.addView(btn("+ Catat transaksi baru",()->transactionDialog(0,"Pengeluaran")));
        Button transfer=small("⇄  Pindahkan saldo antar rekening");transfer.setTextColor(blue);transfer.setBackground(shape(0xFFEAF1FF,12));body.addView(transfer);transfer.setOnClickListener(v->transferDialog());
        title("Riwayat transaksi");LinearLayout filter=horizontal();TextView date=txt("Tanggal: "+displayDate(selectedDate)+"  ▾",13,blue,true);date.setPadding(dp(12),dp(12),dp(12),dp(12));date.setBackground(shape(0xFFEAF1FF,12));filter.addView(date);filter.addView(new View(this),new LinearLayout.LayoutParams(0,1,1));TextView today=txt("Hari ini",12,muted,true);filter.addView(today);body.addView(filter);
        date.setOnClickListener(v->pickDate());today.setOnClickListener(v->{selectedDate=today();show("Transaksi");});
        recent(db.berdasarkanTanggal(selectedDate),10000);
    }
    String displayDate(String d){try{return new SimpleDateFormat("EEEE, dd MMMM yyyy",new Locale("id","ID")).format(new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(d));}catch(Exception e){return d;}}
    void pickDate(){Calendar c=Calendar.getInstance();try{Date d=new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(selectedDate);c.setTime(d);}catch(Exception e){}new DatePickerDialog(this,(v,y,m,d)->{Calendar x=Calendar.getInstance();x.set(y,m,d);selectedDate=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(x.getTime());show("Transaksi");},c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show();}
    void recent(Cursor c,int max){
        int count=0;while(c.moveToNext()&&count<max){count++;long rawId=c.getLong(0);boolean transfer=rawId<0;long id=Math.abs(rawId);String type=c.getString(1),cat=c.getString(2),note=c.getString(4),date=c.getString(5),party=c.getString(6);double amount=c.getDouble(3);
            LinearLayout box=vertical(),row=horizontal();int iconColor=transfer?blue:(type.equals("Pemasukan")?green:red);TextView icon=txt(transfer?"⇄":type.equals("Pemasukan")?"＋":"－",20,iconColor,true);icon.setGravity(Gravity.CENTER);icon.setBackground(shape(transfer?0xFFEAF1FF:type.equals("Pemasukan")?0xFFE5F6EE:0xFFFFEEEE,11));row.addView(icon,new LinearLayout.LayoutParams(dp(40),dp(40)));
            LinearLayout info=vertical();info.setPadding(dp(9),0,0,0);info.addView(txt(transfer?"Pemindahan saldo":cat,14,ink,true));String detail=(party==null?"":party)+(note==null||note.isEmpty()?"":" · "+note);info.addView(txt(detail.isEmpty()?date:detail,11,muted,false));row.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            row.addView(txt((transfer?"":type.equals("Pemasukan")?"+":"−")+money(amount),13,iconColor,true));box.addView(row);LinearLayout actions=horizontal();actions.addView(txt(date,10,muted,false),new LinearLayout.LayoutParams(0,-2,1));if(!transfer){Button edit=small("Edit");actions.addView(edit);edit.setOnClickListener(v->transactionDialog(id,type));}Button del=small("Hapus");actions.addView(del);del.setOnClickListener(v->new AlertDialog.Builder(this).setTitle(transfer?"Hapus pemindahan saldo?":"Hapus transaksi?").setNegativeButton("Batal",null).setPositiveButton("Hapus",(d,w)->{if(transfer)db.hapusTransfer(id);else db.hapus(id);show(page);}).show());box.addView(actions);card(box);}
        c.close();if(count==0)body.addView(txt("Tidak ada transaksi pada tanggal ini.",13,muted,false));
    }
    void transferDialog(){
        Cursor c=db.semuaRekening();ArrayList<Long> ids=new ArrayList<>();ArrayList<String> names=new ArrayList<>();while(c.moveToNext()){ids.add(c.getLong(0));names.add(c.getString(1)+" · "+c.getString(2));}c.close();
        if(ids.size()<2){toast("Tambahkan minimal dua rekening terlebih dahulu.");return;}
        LinearLayout f=vertical();f.setPadding(dp(16),dp(8),dp(16),dp(8));Spinner from=new Spinner(this),to=new Spinner(this);ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,names);from.setAdapter(adapter);to.setAdapter(adapter);to.setSelection(1);
        addFormLabel(f,"Pindahkan dari");f.addView(from,formParams());addFormLabel(f,"Pindahkan ke");f.addView(to,formParams());
        EditText amount=field("Contoh: 100000");amount.setInputType(8194);addFormLabel(f,"Nominal (Rupiah)");f.addView(amount,formParams());
        EditText date=field("YYYY-MM-DD");date.setText(today());addFormLabel(f,"Tanggal");f.addView(date,formParams());
        EditText note=field("Contoh: Isi saldo e-wallet");addFormLabel(f,"Keterangan (opsional)");f.addView(note,formParams());
        new AlertDialog.Builder(this).setTitle("Pemindahan saldo").setView(f).setNegativeButton("Batal",null).setPositiveButton("Pindahkan",(d,w)->{try{int fi=from.getSelectedItemPosition(),ti=to.getSelectedItemPosition();double val=Double.parseDouble(amount.getText().toString().trim().replace(".","").replace(",",""));String dt=date.getText().toString().trim();if(fi<0||ti<0||fi==ti||val<=0||!dt.matches("\\d{4}-\\d{2}-\\d{2}"))throw new Exception();if(db.tambahTransfer(ids.get(fi),ids.get(ti),val,dt,note.getText().toString())<0)throw new Exception();toast("Saldo berhasil dipindahkan.");show(page);}catch(Exception e){toast("Periksa rekening, nominal, dan tanggal.");}}).show();
    }
    void accountDialog(long id){
        boolean edit=id>0;String oldName="",oldType="Bank";double oldBal=0;if(edit){Cursor c=db.semuaRekening();while(c.moveToNext())if(c.getLong(0)==id){oldName=c.getString(1);oldType=c.getString(2);oldBal=c.getDouble(3);}c.close();}
        LinearLayout f=vertical();EditText name=field("Nama rekening / dompet");name.setText(oldName);addFormLabel(f,"Nama rekening");f.addView(name);String[] types={"Bank","E-Wallet","Uang Tunai","Tabungan","Lainnya"};Spinner type=new Spinner(this);type.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,types));int pos=Arrays.asList(types).indexOf(oldType);if(pos>=0)type.setSelection(pos);addFormLabel(f,"Jenis");f.addView(type);EditText bal=field("Saldo awal");bal.setInputType(8194);bal.setText(edit?String.valueOf((long)oldBal):"0");addFormLabel(f,"Saldo awal");f.addView(bal);
        new AlertDialog.Builder(this).setTitle(edit?"Edit rekening":"Tambah rekening").setView(f).setNegativeButton("Batal",null).setPositiveButton("Simpan",(d,w)->{try{String n=name.getText().toString().trim();double b=Double.parseDouble(bal.getText().toString().trim().replace(",",""));if(n.isEmpty()||b<0)throw new Exception();if(edit)db.ubahRekening(id,n,type.getSelectedItem().toString(),b);else db.tambahRekening(n,type.getSelectedItem().toString(),b);show("Rekening");}catch(Exception e){toast("Periksa nama dan saldo awal.");}}).show();
    }
    void transactionDialog(long id,String defaultType){
        boolean edit=id>0;String type0=defaultType,cat0="",note0="",party0="",date0=today();double amount0=0;long account0=-1;
        if(edit){Cursor c=db.berdasarkanId(id);if(c.moveToFirst()){type0=c.getString(1);cat0=c.getString(2);amount0=c.getDouble(3);note0=c.getString(4);date0=c.getString(5);party0=c.getString(6);account0=c.getLong(7);}c.close();}final String savedParty=party0;
        LinearLayout f=vertical();f.setPadding(dp(18),dp(8),dp(18),dp(8));f.addView(txt(edit?"Perbarui detail transaksi":"Isi detail transaksi keuangan",12,muted,false));
        Spinner type=new Spinner(this);type.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Pengeluaran","Pemasukan"}));type.setSelection(type0.equals("Pemasukan")?1:0);addFormLabel(f,"Jenis transaksi");f.addView(type,formParams());
        Spinner cat=new Spinner(this);ArrayList<String> cats=new ArrayList<>();final String[] selected={cat0};Runnable load=()->{cats.clear();cats.addAll(Arrays.asList(type.getSelectedItem().toString().equals("Pemasukan")?incomeCats:expenseCats));Cursor c=db.semuaKategori(type.getSelectedItem().toString());while(c.moveToNext())if(!cats.contains(c.getString(0)))cats.add(c.getString(0));c.close();cat.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,cats));int ix=cats.indexOf(selected[0]);if(ix>=0)cat.setSelection(ix);};
        type.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onNothingSelected(AdapterView<?>p){}public void onItemSelected(AdapterView<?>p,View v,int x,long l){load.run();}});addFormLabel(f,"Kategori");f.addView(cat,formParams());
        Button addCat=small("+ Tambah kategori");f.addView(addCat);addCat.setOnClickListener(v->{EditText e=field("Nama kategori");new AlertDialog.Builder(this).setTitle("Kategori baru").setView(e).setNegativeButton("Batal",null).setPositiveButton("Simpan",(d,w)->{String value=e.getText().toString().trim();if(!value.isEmpty()){selected[0]=value;db.tambahKategori(type.getSelectedItem().toString(),value);load.run();}}).show();});
        EditText amount=field("Contoh: 50000");amount.setInputType(8194);if(edit)amount.setText(String.valueOf((long)amount0));addFormLabel(f,"Nominal (Rupiah)");f.addView(amount,formParams());
        Spinner account=new Spinner(this);ArrayList<Long> ids=new ArrayList<>();ArrayList<String> names=new ArrayList<>();Cursor ac=db.semuaRekening();while(ac.moveToNext()){ids.add(ac.getLong(0));names.add(ac.getString(1)+" · "+ac.getString(2));}ac.close();account.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,names));int ai=ids.indexOf(account0);if(ai>=0)account.setSelection(ai);addFormLabel(f,"Rekening / sumber dana");f.addView(account,formParams());
        EditText note=field("Keterangan transaksi");note.setText(note0==null?"":note0);note.setMinLines(2);note.setGravity(Gravity.TOP|Gravity.START);addFormLabel(f,"Keterangan / tujuan");f.addView(note,formParams());
        EditText date=field("YYYY-MM-DD");date.setText(date0);addFormLabel(f,"Tanggal transaksi");f.addView(date,formParams());
        ScrollView sc=new ScrollView(this);sc.addView(f);AlertDialog dialog=new AlertDialog.Builder(this).setTitle(edit?"Edit transaksi":"Transaksi baru").setView(sc).setNegativeButton("Batal",null).setPositiveButton("Simpan",null).create();
        dialog.setOnShowListener(x->{dialog.getButton(-1).setTextColor(blue);dialog.getButton(-2).setTextColor(muted);dialog.getButton(-1).setOnClickListener(v->{try{double val=Double.parseDouble(amount.getText().toString().trim().replace(".","").replace(",",""));String dt=date.getText().toString().trim();if(val<=0||!dt.matches("\\d{4}-\\d{2}-\\d{2}")||ids.isEmpty()||cat.getSelectedItem()==null||account.getSelectedItemPosition()<0)throw new Exception();String t=type.getSelectedItem().toString();long acc=ids.get(account.getSelectedItemPosition());boolean ok=edit?db.ubah(id,t,cat.getSelectedItem().toString(),val,note.getText().toString(),dt,savedParty,acc)>0:db.tambah(t,cat.getSelectedItem().toString(),val,note.getText().toString(),dt,"",acc)>0;if(!ok)throw new Exception();dialog.dismiss();show(page.equals("Transaksi")?"Transaksi":"Beranda");}catch(Exception e){toast("Periksa nominal, tanggal, dan rekening.");}});});
        dialog.show();dialog.getWindow().setLayout((int)(getResources().getDisplayMetrics().widthPixels*.90),-2);
    }
    class DonutView extends View {
        final int incomePct,expensePct;final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);final RectF oval=new RectF();
        DonutView(Activity c,int i,int e){super(c);incomePct=i;expensePct=e;}
        @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);float w=getWidth(),h=getHeight(),side=Math.min(w,h)-dp(12),left=(w-side)/2f,top=(h-side)/2f;oval.set(left,top,left+side,top+side);paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(13));paint.setStrokeCap(Paint.Cap.ROUND);paint.setColor(0xFFE8EDF4);canvas.drawArc(oval,0,360,false,paint);if(incomePct+expensePct>0){paint.setColor(0xFF15966A);canvas.drawArc(oval,-90,3.6f*incomePct,false,paint);paint.setColor(0xFFE05252);canvas.drawArc(oval,-90+3.6f*incomePct,3.6f*expensePct,false,paint);}paint.setStyle(Paint.Style.FILL);paint.setColor(ink);paint.setTextAlign(Paint.Align.CENTER);paint.setTypeface(Typeface.create(Typeface.DEFAULT,Typeface.BOLD));paint.setTextSize(dp(18));canvas.drawText((incomePct+expensePct)==0?"0%":expensePct+"%",w/2f,h/2f+dp(6),paint);paint.setTypeface(Typeface.DEFAULT);paint.setTextSize(dp(8));paint.setColor(muted);canvas.drawText("PENGELUARAN",w/2f,h/2f+dp(20),paint);}
    }
    void reports(){
        title("Pilih periode laporan");LinearLayout row=horizontal();String[] labels={"Harian","Bulanan","Tahunan"};for(int i=0;i<3;i++){final int mode=i;Button b=small(labels[i]);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(44),1);lp.setMargins(dp(3),0,dp(3),0);row.addView(b,lp);b.setOnClickListener(v->pickReport(mode));}body.addView(row);
        if(reportKey.isEmpty())reportKey=new SimpleDateFormat("yyyy-MM",Locale.US).format(new Date());
        showReport(reportKey);
    }
    void showReport(String key){
        reportKey=key;double income=db.total("Pemasukan",key),expense=db.total("Pengeluaran",key);
        title("Ringkasan · "+key);LinearLayout sum=vertical();sum.addView(txt("Pemasukan",12,muted,false));sum.addView(txt(money(income),21,green,true));TextView ex=txt("Pengeluaran  "+money(expense),14,red,true);ex.setPadding(0,dp(10),0,dp(5));sum.addView(ex);TextView net=txt("Saldo bersih  "+money(income-expense),15,blue,true);net.setPadding(0,dp(5),0,dp(5));sum.addView(net);sum.addView(txt("Jumlah aktivitas: "+db.jumlahPeriode(key),11,muted,false));card(sum);
        percentageCard(income,expense);title("Rincian transaksi periode ini");recent(db.berdasarkanPeriode(key),10000);
    }
    void pickReport(int mode){Calendar c=Calendar.getInstance();new DatePickerDialog(this,(v,y,m,d)->{Calendar x=Calendar.getInstance();x.set(y,m,d);reportKey=mode==0?new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(x.getTime()):mode==1?new SimpleDateFormat("yyyy-MM",Locale.US).format(x.getTime()):String.valueOf(y);show("Laporan");},c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show();}
    void settings(){
        title("Pengaturan");LinearLayout v=vertical();v.addView(txt("Catatan Keuangan",18,ink,true));v.addView(txt("Data tersimpan secara lokal di perangkat. Tambahkan kategori sendiri melalui menu transaksi.",13,muted,false));card(v);
        body.addView(btn("Tambah kategori",()->{String[] t={"Pengeluaran","Pemasukan"};new AlertDialog.Builder(this).setTitle("Pilih jenis kategori").setItems(t,(d,w)->{EditText e=field("Nama kategori");new AlertDialog.Builder(this).setTitle("Kategori baru").setView(e).setNegativeButton("Batal",null).setPositiveButton("Simpan",(x,z)->{db.tambahKategori(t[w],e.getText().toString());toast("Kategori disimpan");}).show();}).show();}));
    }
    void addFormLabel(LinearLayout p,String s){TextView t=txt(s,12,ink,true);t.setPadding(dp(2),dp(5),0,dp(5));p.addView(t);}
    LinearLayout.LayoutParams formParams(){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=dp(9);return p;}
    EditText field(String hint){EditText e=new EditText(this);e.setHint(hint);e.setTextSize(14);e.setPadding(dp(12),dp(10),dp(12),dp(10));e.setBackground(shape(0xFFF0F3F8,12));return e;}
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}
