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
    String page="Beranda";
    final int navy=0xFF142B4A, blue=0xFF2864D8, green=0xFF15966A,
        red=0xFFE05252, bg=0xFFF3F6FB, muted=0xFF78869A, ink=0xFF1D2B40;
    final String[] incomeCats={"Gaji","Usaha","Bonus","Hadiah","Investasi","Penjualan","Lainnya"};
    final String[] expenseCats={"Makanan","Transportasi","Belanja","Tagihan","Kesehatan","Hiburan","Pendidikan","Rumah Tangga","Lainnya"};

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        db=new DbHelper(this);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        show("Beranda");
    }
    int dp(float n){return (int)(n*getResources().getDisplayMetrics().density);}
    GradientDrawable shape(int c,int r){GradientDrawable d=new GradientDrawable();d.setColor(c);d.setCornerRadius(dp(r));return d;}
    TextView txt(String s,int size,int color,boolean bold){
        TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);
        if(bold)t.setTypeface(null,Typeface.BOLD);return t;
    }
    String money(double n){
        NumberFormat f=NumberFormat.getNumberInstance(new Locale("id","ID"));
        f.setMaximumFractionDigits(0);return "Rp "+f.format(n);
    }
    LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
    LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}

    void show(String p){
        page=p;root=vertical();root.setBackgroundColor(bg);setContentView(root);
        LinearLayout head=vertical();head.setPadding(dp(20),dp(17),dp(20),dp(17));
        GradientDrawable header=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{0xFF102A52,0xFF1E579B});head.setBackground(header);
        LinearLayout brand=horizontal();
        TextView logo=txt("◈",25,0xFF8FC5FF,true);brand.addView(logo);
        LinearLayout brandText=vertical();brandText.setPadding(dp(8),0,0,0);
        brandText.addView(txt("KEUANGAN HARIAN",11,0xFFD8E9FF,true));
        brandText.addView(txt("GANANG ANDIKA",10,0xFFAAC5E8,true));
        brand.addView(brandText);head.addView(brand);
        TextView heading=txt(p,25,Color.WHITE,true);heading.setPadding(0,dp(15),0,0);head.addView(heading);
        root.addView(head);

        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(false);
        body=vertical();body.setPadding(dp(17),dp(16),dp(17),dp(24));scroll.addView(body);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));

        LinearLayout nav=horizontal();nav.setPadding(dp(5),dp(7),dp(5),dp(7));nav.setBackgroundColor(Color.WHITE);
        String[] pages={"Beranda","Rekening","Transaksi","Laporan","Pengaturan"};
        String[] icons={"⌂","▣","＋","▤","⚙"};
        for(int i=0;i<pages.length;i++){
            final String dest=pages[i];boolean active=dest.equals(p);
            LinearLayout item=vertical();item.setGravity(Gravity.CENTER);item.setPadding(0,dp(5),0,dp(5));
            TextView ic=txt(icons[i],21,active?blue:0xFF9AA6B7,true);ic.setGravity(Gravity.CENTER);item.addView(ic);
            TextView label=txt(dest,10,active?blue:0xFF8995A7,active);label.setGravity(Gravity.CENTER);item.addView(label);
            if(active)item.setBackground(shape(0xFFEAF1FF,12));
            item.setOnClickListener(v->show(dest));
            nav.addView(item,new LinearLayout.LayoutParams(0,-2,1));
        }
        root.addView(nav);
        if(p.equals("Beranda"))dashboard();
        else if(p.equals("Rekening"))accounts();
        else if(p.equals("Transaksi"))transactions();
        else if(p.equals("Laporan"))reports();
        else settings();
    }
    void title(String s){
        TextView t=txt(s,16,0xFF172B4D,true);t.setPadding(0,dp(17),0,dp(10));body.addView(t);
    }
    void card(View v){
        LinearLayout c=vertical();c.setPadding(dp(15),dp(14),dp(15),dp(14));
        c.setBackground(shape(Color.WHITE,18));c.setElevation(dp(2));c.addView(v);
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(11);body.addView(c,lp);
    }
    Button btn(String s,Runnable r){
        Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(Color.WHITE);
        b.setTextSize(13);b.setTypeface(null,Typeface.BOLD);b.setBackground(shape(blue,12));
        b.setOnClickListener(v->r.run());return b;
    }
    Button small(String s){
        Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextSize(10);
        b.setMinHeight(0);b.setMinimumHeight(dp(30));b.setTextColor(ink);
        b.setBackground(shape(0xFFEDF1F7,8));return b;
    }


    void percentageCard(double income,double expense){
        double total=income+expense;
        int incomePct=total<=0?0:(int)Math.round(income/total*100.0);
        int expensePct=total<=0?0:100-incomePct;
        LinearLayout content=horizontal();
        DonutView donut=new DonutView(this,incomePct,expensePct);
        content.addView(donut,new LinearLayout.LayoutParams(dp(116),dp(116)));
        LinearLayout legend=vertical();legend.setPadding(dp(14),0,0,0);
        legend.addView(txt("Komposisi arus uang",13,ink,true));
        TextView in=txt("●  Pemasukan  "+incomePct+"%",12,green,true);
        in.setPadding(0,dp(9),0,dp(5));legend.addView(in);
        TextView out=txt("●  Pengeluaran  "+expensePct+"%",12,red,true);
        out.setPadding(0,dp(5),0,dp(8));legend.addView(out);
        legend.addView(txt("Total tercatat: "+money(total),10,muted,false));
        content.addView(legend,new LinearLayout.LayoutParams(0,-2,1));
        card(content);
    }

    void dashboard(){
        String month=new SimpleDateFormat("yyyy-MM",Locale.US).format(new Date());
        TextView date=txt(new SimpleDateFormat("EEEE, dd MMMM yyyy",new Locale("id","ID")).format(new Date()),12,muted,false);
        date.setPadding(dp(2),0,0,dp(12));body.addView(date);
        LinearLayout hero=vertical();hero.setPadding(dp(19),dp(19),dp(19),dp(19));
        GradientDrawable gd=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xFF16365F,0xFF2869C9});
        gd.setCornerRadius(dp(23));hero.setBackground(gd);
        hero.addView(txt("◉  TOTAL SALDO SELURUH REKENING",11,0xFFD4E6FF,true));
        hero.addView(txt(money(db.saldoSemua()),29,Color.WHITE,true));
        TextView sub=txt("Gabungan seluruh rekening dan dompet",10,0xFFBBD2F2,false);
        sub.setPadding(0,dp(3),0,dp(15));hero.addView(sub);
        LinearLayout pair=horizontal();LinearLayout a=vertical(),b=vertical();
        a.addView(txt("↗ PEMASUKAN BULAN INI",10,0xFFBCEBD8,true));
        a.addView(txt(money(db.total("Pemasukan",month)),14,Color.WHITE,true));
        b.addView(txt("↘ PENGELUARAN BULAN INI",10,0xFFFFD3D3,true));
        b.addView(txt(money(db.total("Pengeluaran",month)),14,Color.WHITE,true));
        pair.addView(a,new LinearLayout.LayoutParams(0,-2,1));pair.addView(b,new LinearLayout.LayoutParams(0,-2,1));hero.addView(pair);
        LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.bottomMargin=dp(8);body.addView(hero,hp);

        title("Persentase pemasukan & pengeluaran");
        percentageCard(db.total("Pemasukan",month),db.total("Pengeluaran",month));

        title("Aksi cepat");LinearLayout quick=horizontal();
        Button inc=btn("＋ Pemasukan",()->transactionDialog(0,"Pemasukan"));inc.setBackground(shape(0xFF138B68,14));
        Button exp=btn("－ Pengeluaran",()->transactionDialog(0,"Pengeluaran"));exp.setBackground(shape(0xFFE05A61,14));
        LinearLayout.LayoutParams q1=new LinearLayout.LayoutParams(0,dp(49),1);q1.rightMargin=dp(7);quick.addView(inc,q1);
        LinearLayout.LayoutParams q2=new LinearLayout.LayoutParams(0,dp(49),1);q2.leftMargin=dp(7);quick.addView(exp,q2);body.addView(quick);

        title("Rekening & dompet");Cursor c=db.semuaRekening();int n=0;
        while(c.moveToNext()){
            n++;long id=c.getLong(0);LinearLayout row=horizontal();
            TextView badge=txt(c.getString(2).equals("E-Wallet")?"◉":c.getString(2).equals("Bank")?"▣":"◈",19,blue,true);
            badge.setGravity(Gravity.CENTER);badge.setBackground(shape(0xFFEAF1FF,12));
            row.addView(badge,new LinearLayout.LayoutParams(dp(42),dp(42)));
            LinearLayout info=vertical();info.setPadding(dp(10),0,0,0);
            info.addView(txt(c.getString(1),13,0xFF233653,true));info.addView(txt(c.getString(2),10,0xFF8996A8,false));
            row.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            row.addView(txt(money(db.saldoRekening(id)),13,0xFF245DB4,true));card(row);
        }
        c.close();if(n==0)card(txt("Belum ada rekening.",12,muted,false));
        LinearLayout more=horizontal();
        more.addView(txt("Transaksi terbaru",16,0xFF172B4D,true),new LinearLayout.LayoutParams(0,-2,1));
        TextView all=txt("Lihat semua  ›",11,blue,true);more.addView(all);all.setOnClickListener(v->show("Transaksi"));
        body.addView(more);recent(5);
    }

    void accounts(){
        LinearLayout r=horizontal();LinearLayout intro=vertical();
        intro.addView(txt("Semua sumber dana",15,0xFF203653,true));
        intro.addView(txt("Kelola bank, e-wallet, dan uang tunai",10,muted,false));
        r.addView(intro,new LinearLayout.LayoutParams(0,-2,1));
        r.addView(btn("+ Tambah",()->accountDialog(0)),new LinearLayout.LayoutParams(dp(105),dp(43)));body.addView(r);
        Cursor c=db.semuaRekening();
        while(c.moveToNext()){
            long id=c.getLong(0);LinearLayout box=vertical();LinearLayout row=horizontal();
            TextView badge=txt(c.getString(2).equals("E-Wallet")?"◉":c.getString(2).equals("Bank")?"▣":"◈",20,blue,true);
            badge.setGravity(Gravity.CENTER);badge.setBackground(shape(0xFFEAF1FF,13));
            row.addView(badge,new LinearLayout.LayoutParams(dp(44),dp(44)));
            LinearLayout names=vertical();names.setPadding(dp(10),0,0,0);
            names.addView(txt(c.getString(1),15,0xFF203653,true));names.addView(txt(c.getString(2),11,muted,false));
            row.addView(names,new LinearLayout.LayoutParams(0,-2,1));box.addView(row);
            TextView balance=txt(money(db.saldoRekening(id)),22,0xFF1F5DB8,true);
            balance.setPadding(0,dp(14),0,dp(4));box.addView(balance);
            box.addView(txt("Saldo awal: "+money(c.getDouble(3)),10,muted,false));
            LinearLayout actions=horizontal();Button edit=small("Edit"),del=small("Hapus");actions.addView(edit);actions.addView(del);
            LinearLayout.LayoutParams ap=new LinearLayout.LayoutParams(-2,dp(34));ap.topMargin=dp(10);box.addView(actions,ap);
            edit.setOnClickListener(v->accountDialog(id));
            del.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Hapus rekening?")
                .setMessage("Rekening yang sudah dipakai transaksi tidak dapat dihapus.")
                .setNegativeButton("Batal",null).setPositiveButton("Hapus",(d,w)->{
                    if(!db.hapusRekening(id))toast("Rekening dipakai transaksi atau merupakan rekening terakhir.");
                    show("Rekening");
                }).show());
            card(box);
        }
        c.close();
    }

    void transactions(){body.addView(btn("+ Catat transaksi baru",()->transactionDialog(0,"Pengeluaran")));title("Riwayat transaksi");recent(10000);}
    void recent(int max){
        Cursor c=db.semua();int count=0;
        while(c.moveToNext()&&count<max){
            count++;long id=c.getLong(0);String type=c.getString(1),cat=c.getString(2),note=c.getString(4),
                date=c.getString(5),party=c.getString(6);double amount=c.getDouble(3);
            LinearLayout box=vertical(),row=horizontal();
            TextView icon=txt(type.equals("Pemasukan")?"＋":"－",20,type.equals("Pemasukan")?green:red,true);
            icon.setGravity(Gravity.CENTER);icon.setBackground(shape(type.equals("Pemasukan")?0xFFE5F6EE:0xFFFFEEEE,11));
            row.addView(icon,new LinearLayout.LayoutParams(dp(40),dp(40)));
            LinearLayout info=vertical();info.setPadding(dp(9),0,0,0);info.addView(txt(cat,14,ink,true));
            String detail=(party==null?"":party)+(note==null||note.isEmpty()?"":" · "+note);
            info.addView(txt(detail.isEmpty()?date:detail,11,muted,false));
            row.addView(info,new LinearLayout.LayoutParams(0,-2,1));
            row.addView(txt((type.equals("Pemasukan")?"+":"−")+money(amount),13,type.equals("Pemasukan")?green:red,true));
            box.addView(row);LinearLayout actions=horizontal();
            actions.addView(txt(date,10,muted,false),new LinearLayout.LayoutParams(0,-2,1));
            Button edit=small("Edit"),del=small("Hapus");actions.addView(edit);actions.addView(del);box.addView(actions);
            edit.setOnClickListener(v->transactionDialog(id,type));
            del.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("Hapus transaksi?")
                .setNegativeButton("Batal",null).setPositiveButton("Hapus",(d,w)->{db.hapus(id);show(page);}).show());
            card(box);
        }
        c.close();if(count==0)body.addView(txt("Belum ada transaksi. Tambahkan transaksi pertama.",13,muted,false));
    }

    void accountDialog(long id){
        boolean edit=id>0;String oldName="",oldType="Bank";double oldBal=0;
        if(edit){Cursor c=db.semuaRekening();while(c.moveToNext())if(c.getLong(0)==id){
            oldName=c.getString(1);oldType=c.getString(2);oldBal=c.getDouble(3);}c.close();}
        LinearLayout f=vertical();EditText name=field("Nama rekening / dompet");name.setText(oldName);
        f.addView(txt("Nama rekening",12,ink,true));f.addView(name);
        String[] types={"Bank","E-Wallet","Uang Tunai","Tabungan","Lainnya"};
        Spinner type=new Spinner(this);type.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,types));
        int pos=Arrays.asList(types).indexOf(oldType);if(pos>=0)type.setSelection(pos);
        f.addView(txt("Jenis",12,ink,true));f.addView(type);
        EditText bal=field("Saldo awal");bal.setInputType(8194);bal.setText(edit?String.valueOf((long)oldBal):"0");
        f.addView(txt("Saldo awal",12,ink,true));f.addView(bal);
        new AlertDialog.Builder(this).setTitle(edit?"Edit rekening":"Tambah rekening").setView(f)
            .setNegativeButton("Batal",null).setPositiveButton("Simpan",(d,w)->{
                try{String n=name.getText().toString().trim();double b=Double.parseDouble(bal.getText().toString().trim().replace(",",""));
                    if(n.isEmpty()||b<0)throw new Exception();
                    if(edit)db.ubahRekening(id,n,type.getSelectedItem().toString(),b);
                    else db.tambahRekening(n,type.getSelectedItem().toString(),b);show("Rekening");
                }catch(Exception e){toast("Periksa nama dan saldo awal.");}
            }).show();
    }

    void transactionDialog(long id,String defaultType){
        boolean edit=id>0;String type0=defaultType,cat0="",note0="",party0="";
        String date0=new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date());
        double amount0=0;long account0=-1;
        if(edit){Cursor c=db.berdasarkanId(id);if(c.moveToFirst()){
            type0=c.getString(1);cat0=c.getString(2);amount0=c.getDouble(3);note0=c.getString(4);
            date0=c.getString(5);party0=c.getString(6);account0=c.getLong(7);}c.close();}
        final String savedParty=party0;

        LinearLayout f=vertical();
        f.setPadding(dp(18),dp(8),dp(18),dp(8));
        f.setBackgroundColor(Color.WHITE);

        TextView intro=txt(edit?"Perbarui detail transaksi":"Isi detail transaksi keuangan",12,muted,false);
        intro.setPadding(0,0,0,dp(12));f.addView(intro);

        Spinner type=new Spinner(this);
        type.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,new String[]{"Pengeluaran","Pemasukan"}));
        type.setSelection(type0.equals("Pemasukan")?1:0);
        styleSpinner(type);
        addFormLabel(f,"Jenis transaksi");
        f.addView(type,formParams());

        Spinner cat=new Spinner(this);ArrayList<String> cats=new ArrayList<>();
        final String[] selectedCategory={cat0};
        Runnable load=()->{
            cats.clear();
            cats.addAll(Arrays.asList(type.getSelectedItem().toString().equals("Pemasukan")?incomeCats:expenseCats));
            Cursor c=db.semuaKategori(type.getSelectedItem().toString());
            while(c.moveToNext())if(!cats.contains(c.getString(0)))cats.add(c.getString(0));
            c.close();
            cat.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,cats));
            int ix=cats.indexOf(selectedCategory[0]);if(ix>=0)cat.setSelection(ix);
        };
        type.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            public void onNothingSelected(AdapterView<?>p){}
            public void onItemSelected(AdapterView<?>p,View v,int x,long l){load.run();}
        });
        addFormLabel(f,"Kategori");
        styleSpinner(cat);
        f.addView(cat,formParams());

        Button addCat=small("+ Tambah kategori");
        addCat.setTextColor(blue);
        addCat.setBackground(shape(0xFFEAF1FF,12));
        LinearLayout.LayoutParams addParams=new LinearLayout.LayoutParams(-1,dp(43));
        addParams.topMargin=dp(2);addParams.bottomMargin=dp(10);
        f.addView(addCat,addParams);
        addCat.setOnClickListener(v->{
            EditText e=field("Contoh: Freelance / Belanja bulanan");
            new AlertDialog.Builder(this).setTitle("Kategori baru").setView(e)
                .setNegativeButton("Batal",null)
                .setPositiveButton("Simpan",(d,w)->{
                    String value=e.getText().toString().trim();
                    if(value.isEmpty()){toast("Nama kategori belum diisi.");return;}
                    selectedCategory[0]=value;
                    db.tambahKategori(type.getSelectedItem().toString(),value);load.run();
                }).show();
        });

        EditText amount=field("Contoh: 50000");
        amount.setInputType(8194);
        if(edit)amount.setText(String.valueOf((long)amount0));
        addFormLabel(f,"Nominal (Rupiah)");
        f.addView(amount,formParams());

        Spinner account=new Spinner(this);
        ArrayList<Long> ids=new ArrayList<>();ArrayList<String> names=new ArrayList<>();
        Cursor ac=db.semuaRekening();
        while(ac.moveToNext()){ids.add(ac.getLong(0));names.add(ac.getString(1)+"  ·  "+ac.getString(2));}
        ac.close();
        account.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,names));
        int ai=ids.indexOf(account0);if(ai>=0)account.setSelection(ai);
        styleSpinner(account);
        addFormLabel(f,"Rekening / sumber dana");
        f.addView(account,formParams());

        EditText note=field("Contoh: Belanja bulanan, bayar listrik...");
        note.setText(note0==null?"":note0);note.setMinLines(2);
        note.setGravity(Gravity.TOP|Gravity.START);
        addFormLabel(f,"Keterangan / tujuan");
        f.addView(note,formParams());

        EditText date=field("YYYY-MM-DD");date.setText(date0);
        addFormLabel(f,"Tanggal transaksi");
        f.addView(date,formParams());

        ScrollView scroller=new ScrollView(this);
        scroller.setFillViewport(false);
        scroller.addView(f);
        AlertDialog dialog=new AlertDialog.Builder(this)
            .setTitle(edit?"Edit transaksi":"Transaksi baru")
            .setView(scroller)
            .setNegativeButton("Batal",null)
            .setPositiveButton("Simpan",null).create();

        dialog.setOnShowListener(x->{
            dialog.getWindow().setBackgroundDrawable(shape(Color.WHITE,20));
            dialog.getButton(-1).setTextColor(blue);
            dialog.getButton(-2).setTextColor(muted);
            dialog.getButton(-1).setOnClickListener(v->{
                try{
                    double val=Double.parseDouble(amount.getText().toString().trim().replace(".","").replace(",",""));
                    String dt=date.getText().toString().trim();
                    if(val<=0||!dt.matches("\\d{4}-\\d{2}-\\d{2}")||ids.isEmpty()||
                        cat.getSelectedItem()==null||account.getSelectedItemPosition()<0)throw new Exception();
                    String t=type.getSelectedItem().toString();
                    long acc=ids.get(account.getSelectedItemPosition());
                    // party0 dipertahankan saat edit agar data lama tidak hilang; form pihak terkait dihapus.
                    boolean ok=edit?
                        db.ubah(id,t,cat.getSelectedItem().toString(),val,note.getText().toString(),dt,savedParty,acc)>0:
                        db.tambah(t,cat.getSelectedItem().toString(),val,note.getText().toString(),dt,"",acc)>0;
                    if(!ok)throw new Exception();
                    dialog.dismiss();show(page.equals("Transaksi")?"Transaksi":"Beranda");
                }catch(Exception e){toast("Periksa nominal, tanggal, dan rekening.");}
            });
        });
        dialog.show();
        dialog.getWindow().setLayout((int)(getResources().getDisplayMetrics().widthPixels*0.90),-2);
    }


    class DonutView extends View {
        final int incomePct,expensePct;
        final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        final RectF oval=new RectF();
        DonutView(Activity context,int income,int expense){
            super(context);incomePct=income;expensePct=expense;
        }
        @Override protected void onDraw(Canvas canvas){
            super.onDraw(canvas);
            float w=getWidth(),h=getHeight(),side=Math.min(w,h)-dp(12);
            float left=(w-side)/2f,top=(h-side)/2f;
            oval.set(left,top,left+side,top+side);
            paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(dp(13));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(0xFFE8EDF4);canvas.drawArc(oval,0,360,false,paint);
            if(incomePct+expensePct>0){
                paint.setColor(0xFF15966A);
                canvas.drawArc(oval,-90,3.6f*incomePct,false,paint);
                paint.setColor(0xFFE05252);
                canvas.drawArc(oval,-90+3.6f*incomePct,3.6f*expensePct,false,paint);
            }
            paint.setStyle(Paint.Style.FILL);paint.setColor(0xFF1D2B40);
            paint.setTextAlign(Paint.Align.CENTER);
            paint.setTypeface(Typeface.create(Typeface.DEFAULT,Typeface.BOLD));
            paint.setTextSize(dp(18));
            String value=(incomePct+expensePct)==0?"0%":expensePct+"%";
            canvas.drawText(value,w/2f,h/2f+dp(6),paint);
            paint.setTypeface(Typeface.DEFAULT);paint.setTextSize(dp(8));paint.setColor(0xFF78869A);
            canvas.drawText("PENGELUARAN",w/2f,h/2f+dp(20),paint);
        }
    }

    void addFormLabel(LinearLayout parent,String label){
        TextView t=txt(label,12,ink,true);
        t.setPadding(dp(2),dp(5),0,dp(5));
        parent.addView(t);
    }
    LinearLayout.LayoutParams formParams(){
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);
        p.bottomMargin=dp(9);return p;
    }
    void styleSpinner(Spinner s){
        s.setPadding(dp(12),dp(8),dp(12),dp(8));
        s.setBackground(shape(0xFFF0F3F8,12));
    }

    void reports(){
        title("Pilih periode laporan");LinearLayout row=horizontal();String[] labels={"Harian","Bulanan","Tahunan"};
        for(int i=0;i<3;i++){final int mode=i;Button b=small(labels[i]);
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(44),1);
            lp.setMargins(dp(3),0,dp(3),0);row.addView(b,lp);b.setOnClickListener(v->pickReport(mode));}
        body.addView(row);
        String m=new SimpleDateFormat("yyyy-MM",Locale.US).format(new Date());
        String y=new SimpleDateFormat("yyyy",Locale.US).format(new Date());
        title("Ringkasan bulan ini");reportCard(m);title("Ringkasan tahun ini");reportCard(y);
    }
    void reportCard(String key){
        double a=db.total("Pemasukan",key),b=db.total("Pengeluaran",key);LinearLayout v=vertical();
        v.addView(txt("Pemasukan   "+money(a),14,green,true));
        v.addView(txt("Pengeluaran "+money(b),14,red,true));
        v.addView(txt("Selisih       "+money(a-b),16,blue,true));card(v);
        percentageCard(a,b);
    }
    void pickReport(int mode){
        Calendar c=Calendar.getInstance();
        new DatePickerDialog(this,(v,y,m,d)->{
            Calendar x=Calendar.getInstance();x.set(y,m,d);
            String key=mode==0?new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(x.getTime()):
                mode==1?new SimpleDateFormat("yyyy-MM",Locale.US).format(x.getTime()):String.valueOf(y);
            double a=db.total("Pemasukan",key),b=db.total("Pengeluaran",key);
            new AlertDialog.Builder(this).setTitle("Laporan · "+key)
                .setMessage("Pemasukan\n"+money(a)+"\n\nPengeluaran\n"+money(b)+"\n\nSaldo bersih\n"+money(a-b)+
                    "\n\nJumlah transaksi: "+db.jumlahPeriode(key)).setPositiveButton("Tutup",null).show();
        },c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show();
    }
    void settings(){
        title("Pengaturan");LinearLayout v=vertical();
        v.addView(txt("Keuangan Harian",18,ink,true));
        v.addView(txt("Data tersimpan secara lokal di perangkat. Tambahkan kategori sendiri melalui menu transaksi.",13,muted,false));
        card(v);
        body.addView(btn("Tambah kategori",()->{
            String[] t={"Pengeluaran","Pemasukan"};
            new AlertDialog.Builder(this).setTitle("Pilih jenis kategori").setItems(t,(d,w)->{
                EditText e=field("Nama kategori");
                new AlertDialog.Builder(this).setTitle("Kategori baru").setView(e).setNegativeButton("Batal",null)
                    .setPositiveButton("Simpan",(x,z)->{db.tambahKategori(t[w],e.getText().toString());toast("Kategori disimpan");}).show();
            }).show();
        }));
    }
    EditText field(String hint){
        EditText e=new EditText(this);e.setHint(hint);e.setTextSize(14);
        e.setPadding(dp(12),dp(10),dp(12),dp(10));
        e.setBackground(shape(0xFFF0F3F8,12));return e;
    }
    void toast(String s){Toast.makeText(this,s,Toast.LENGTH_SHORT).show();}
}
