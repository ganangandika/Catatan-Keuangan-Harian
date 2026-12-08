package com.ganangandika.keuangan;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.text.*;
import java.util.*;

public class MainActivity extends Activity {

    DbHelper db;
    LinearLayout root, daftar;
    TextView saldo, masuk, keluar;
    String bulan;

    final int navy = 0xFF172B4D;
    final int green = 0xFF16A36A;
    final int red = 0xFFE05252;
    final int bgColor = 0xFFF4F6FA;
    final int muted = 0xFF7B8798;

    final String[] pengeluaran = {
        "Makanan", "Transportasi", "Belanja",
        "Tagihan", "Kesehatan", "Hiburan", "Lainnya"
    };

    final String[] pemasukan = {
        "Gaji", "Usaha", "Bonus",
        "Hadiah", "Investasi", "Lainnya"
    };

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        db = new DbHelper(this);
        bulan = new SimpleDateFormat(
            "yyyy-MM", Locale.US).format(new Date());

        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(Color.WHITE);
        getWindow().getDecorView().setSystemUiVisibility(
            View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);

        render();
    }

    int dp(float n) {
        return (int)(n * getResources()
            .getDisplayMetrics().density);
    }

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    TextView label(String value, int size, int color,
                   boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    String rupiah(double value) {
        NumberFormat f = NumberFormat.getNumberInstance(
            new Locale("id", "ID"));
        f.setMaximumFractionDigits(0);
        return "Rp " + f.format(value);
    }

    LinearLayout vertical() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    LinearLayout horizontal() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    String tanggalTampil(String tanggal) {
        try {
            SimpleDateFormat sumber =
                new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Date date = sumber.parse(tanggal);
            SimpleDateFormat tujuan =
                new SimpleDateFormat("EEEE, dd MMMM yyyy",
                    new Locale("id", "ID"));
            return tujuan.format(date);
        } catch (Exception e) {
            return tanggal;
        }
    }

    void render() {
        ScrollView scroll = new ScrollView(this);
        root = vertical();
        root.setPadding(dp(18), dp(18), dp(18), dp(28));
        root.setBackgroundColor(bgColor);
        scroll.addView(root);
        setContentView(scroll);

        LinearLayout header = vertical();
        header.setPadding(dp(20), dp(22), dp(20), dp(22));
        header.setBackground(shape(navy, 22));

        header.addView(label(
            "FINANCE PRO", 12, 0xFFB9C9DF, true));

        TextView title = label(
            "Keuangan Harian", 25, Color.WHITE, true);
        title.setPadding(0, dp(5), 0, dp(5));
        header.addView(title);

        header.addView(label(
            "Kelola uang dengan lebih mudah.",
            13, 0xFFD5DFED, false));

        root.addView(header);

        TextView section = label(
            "Ringkasan Keuangan", 18, navy, true);
        section.setPadding(0, dp(22), 0, dp(12));
        root.addView(section);

        LinearLayout summary = vertical();
        summary.setPadding(dp(18), dp(18), dp(18), dp(18));
        summary.setBackground(shape(Color.WHITE, 18));

        summary.addView(label(
            "SALDO BERSIH BULAN INI",
            11, muted, true));

        saldo = label(
            "Rp 0", 27, navy, true);
        saldo.setPadding(0, dp(8), 0, dp(16));
        summary.addView(saldo);

        LinearLayout pair = horizontal();

        LinearLayout incomeBox = vertical();
        incomeBox.addView(label(
            "↑ Pemasukan", 12, green, true));
        masuk = label(
            "Rp 0", 15, navy, true);
        masuk.setPadding(0, dp(5), 0, 0);
        incomeBox.addView(masuk);

        LinearLayout expenseBox = vertical();
        expenseBox.addView(label(
            "↓ Pengeluaran", 12, red, true));
        keluar = label(
            "Rp 0", 15, navy, true);
        keluar.setPadding(0, dp(5), 0, 0);
        expenseBox.addView(keluar);

        pair.addView(incomeBox,
            new LinearLayout.LayoutParams(0, -2, 1));
        pair.addView(expenseBox,
            new LinearLayout.LayoutParams(0, -2, 1));

        summary.addView(pair);
        root.addView(summary);

        Button add = new Button(this);
        add.setText("+  Tambah Transaksi");
        add.setTextSize(15);
        add.setTextColor(Color.WHITE);
        add.setAllCaps(false);
        add.setTypeface(null, Typeface.BOLD);
        add.setBackground(shape(green, 15));

        LinearLayout.LayoutParams addParams =
            new LinearLayout.LayoutParams(-1, dp(55));
        addParams.topMargin = dp(17);
        root.addView(add, addParams);

        add.setOnClickListener(v -> dialogTransaksi(-1));

        LinearLayout historyTitle = horizontal();
        historyTitle.setPadding(0, dp(25), 0, dp(12));

        historyTitle.addView(label(
            "Transaksi Terbaru", 18, navy, true),
            new LinearLayout.LayoutParams(0, -2, 1));

        TextView all = label(
            "Lihat rekap", 12, green, true);
        historyTitle.addView(all);
        all.setOnClickListener(v -> dialogPilihRekap());
        root.addView(historyTitle);

        daftar = vertical();
        root.addView(daftar);

        refresh();
    }

    void refresh() {
        double a = db.total("Pemasukan", bulan);
        double b = db.total("Pengeluaran", bulan);

        saldo.setText(rupiah(a - b));
        masuk.setText(rupiah(a));
        keluar.setText(rupiah(b));

        daftar.removeAllViews();

        Cursor c = db.semua();
        int count = 0;

        while (c.moveToNext()) {
            count++;

            long id = c.getLong(0);
            String tipe = c.getString(1);
            String kategori = c.getString(2);
            double jumlah = c.getDouble(3);
            String catatan = c.getString(4);
            String tanggal = c.getString(5);
            String pihak = c.getString(6);

            LinearLayout card = vertical();
            card.setPadding(dp(15), dp(14),
                dp(15), dp(14));
            card.setBackground(shape(Color.WHITE, 16));

            LinearLayout.LayoutParams cp =
                new LinearLayout.LayoutParams(-1, -2);
            cp.bottomMargin = dp(9);
            daftar.addView(card, cp);

            LinearLayout row = horizontal();

            TextView icon = label(
                tipe.equals("Pemasukan") ? "+" : "−",
                22,
                tipe.equals("Pemasukan") ? green : red,
                true);
            icon.setGravity(Gravity.CENTER);
            icon.setBackground(shape(
                tipe.equals("Pemasukan")
                    ? 0xFFE5F6EE : 0xFFFFEEEE, 13));
            row.addView(icon,
                new LinearLayout.LayoutParams(dp(43), dp(43)));

            LinearLayout info = vertical();
            info.setPadding(dp(11), 0, dp(5), 0);

            info.addView(label(
                kategori, 15, navy, true));

            String detail = "";
            if (pihak != null && !pihak.isEmpty()) {
                detail = pihak;
            }
            if (catatan != null && !catatan.isEmpty()) {
                if (!detail.isEmpty()) detail += " • ";
                detail += catatan;
            }
            if (detail.isEmpty()) detail = tanggalTampil(tanggal);

            info.addView(label(
                detail, 11, muted, false));

            row.addView(info,
                new LinearLayout.LayoutParams(0, -2, 1));

            TextView amount = label(
                (tipe.equals("Pemasukan") ? "+" : "-")
                    + rupiah(jumlah),
                14,
                tipe.equals("Pemasukan") ? green : red,
                true);
            row.addView(amount);

            card.addView(row);

            LinearLayout actions = horizontal();
            actions.setGravity(Gravity.RIGHT);
            actions.setPadding(0, dp(9), 0, 0);

            TextView date = label(
                tanggalTampil(tanggal), 11, muted, false);
            actions.addView(date,
                new LinearLayout.LayoutParams(0, -2, 1));

            Button edit = smallButton("Edit");
            Button delete = smallButton("Hapus");

            actions.addView(edit);
            actions.addView(delete);
            card.addView(actions);

            edit.setOnClickListener(
                v -> dialogTransaksi(id));

            delete.setOnClickListener(v ->
                new AlertDialog.Builder(this)
                    .setTitle("Hapus transaksi?")
                    .setMessage("Transaksi ini akan dihapus.")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Hapus", (d, w) -> {
                        db.hapus(id);
                        refresh();
                    }).show());
        }

        c.close();

        if (count == 0) {
            TextView empty = label(
                "Belum ada transaksi.\n"
                + "Tekan Tambah Transaksi untuk mulai mencatat.",
                14, muted, false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(25), 0, dp(25));
            daftar.addView(empty);
        }
    }

    void dialogPilihRekap() {
        String[] pilihan = {
            "Rekap Harian", "Rekap Bulanan", "Rekap Tahunan"
        };

        new AlertDialog.Builder(this)
            .setTitle("Pilih jenis rekap")
            .setItems(pilihan, (dialog, which) -> {
                Calendar cal = Calendar.getInstance();
                new DatePickerDialog(this, (view, year, month, day) -> {
                    Calendar dipilih = Calendar.getInstance();
                    dipilih.set(year, month, day);
                    tampilkanRekap(which, dipilih);
                }, cal.get(Calendar.YEAR),
                   cal.get(Calendar.MONTH),
                   cal.get(Calendar.DAY_OF_MONTH)).show();
            }).show();
    }

    void tampilkanRekap(int mode, Calendar cal) {
        String kunci;
        String judul;
        SimpleDateFormat fmt;

        if (mode == 0) {
            fmt = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            kunci = fmt.format(cal.getTime());
            judul = "Rekap " + tanggalTampil(kunci);
        } else if (mode == 1) {
            fmt = new SimpleDateFormat("yyyy-MM", Locale.US);
            kunci = fmt.format(cal.getTime());
            judul = "Rekap Bulan " +
                new SimpleDateFormat("MMMM yyyy",
                    new Locale("id", "ID")).format(cal.getTime());
        } else {
            fmt = new SimpleDateFormat("yyyy", Locale.US);
            kunci = fmt.format(cal.getTime());
            judul = "Rekap Tahun " + kunci;
        }

        double totalMasuk = 0;
        double totalKeluar = 0;
        int jumlahTransaksi = 0;

        Cursor c = db.semua();
        while (c.moveToNext()) {
            String tipe = c.getString(1);
            double nominal = c.getDouble(3);
            String tanggal = c.getString(5);

            if (tanggal == null) continue;

            boolean cocok;
            if (mode == 0) cocok = tanggal.equals(kunci);
            else if (mode == 1) cocok = tanggal.startsWith(kunci);
            else cocok = tanggal.startsWith(kunci);

            if (cocok) {
                jumlahTransaksi++;
                if ("Pemasukan".equals(tipe)) totalMasuk += nominal;
                else if ("Pengeluaran".equals(tipe)) totalKeluar += nominal;
            }
        }
        c.close();

        String isi =
            "Total pemasukan\n" + rupiah(totalMasuk) +
            "\n\nTotal pengeluaran\n" + rupiah(totalKeluar) +
            "\n\nSaldo bersih\n" + rupiah(totalMasuk - totalKeluar) +
            "\n\nJumlah transaksi: " + jumlahTransaksi;

        TextView hasil = label(isi, 16, navy, false);
        hasil.setPadding(dp(22), dp(18), dp(22), dp(18));

        new AlertDialog.Builder(this)
            .setTitle(judul)
            .setView(hasil)
            .setPositiveButton("Tutup", null)
            .show();
    }

    Button smallButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(10);
        b.setAllCaps(false);
        b.setMinHeight(0);
        b.setMinimumHeight(dp(32));
        b.setTextColor(navy);
        b.setBackground(shape(0xFFEFF2F7, 9));
        return b;
    }

    void dialogTransaksi(long editId) {
        boolean editMode = editId > 0;

        String tipeAwal = "Pengeluaran";
        String kategoriAwal = "";
        String catatanAwal = "";
        String pihakAwal = "";
        String tanggalAwal = new SimpleDateFormat(
            "yyyy-MM-dd", Locale.US).format(new Date());
        double jumlahAwal = 0;

        if (editMode) {
            Cursor c = db.berdasarkanId(editId);
            if (c.moveToFirst()) {
                tipeAwal = c.getString(1);
                kategoriAwal = c.getString(2);
                jumlahAwal = c.getDouble(3);
                catatanAwal = c.getString(4);
                tanggalAwal = c.getString(5);
                pihakAwal = c.getString(6);
            }
            c.close();
        }

        final String kategoriLama = kategoriAwal;

        LinearLayout form = vertical();
        form.setPadding(dp(20), dp(8), dp(20), dp(5));

        TextView typeLabel = label(
            "Jenis transaksi", 13, navy, true);
        form.addView(typeLabel);

        Spinner tipe = new Spinner(this);
        ArrayAdapter<String> typeAdapter =
            new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Pengeluaran", "Pemasukan"});
        tipe.setAdapter(typeAdapter);
        tipe.setSelection(
            tipeAwal.equals("Pemasukan") ? 1 : 0);
        form.addView(tipe);

        TextView categoryLabel = label(
            "Kategori / Sumber", 13, navy, true);
        categoryLabel.setPadding(0, dp(12), 0, 0);
        form.addView(categoryLabel);

        Spinner kategori = new Spinner(this);
        form.addView(kategori);

        Button addCategory = smallButton("+ Tambah kategori sendiri");
        form.addView(addCategory);

        EditText jumlah = field("Jumlah uang (contoh: 50000)");
        jumlah.setInputType(8194);
        if (editMode) {
            jumlah.setText(String.valueOf((long)jumlahAwal));
        }
        form.addView(label(
            "Nominal", 13, navy, true));
        form.addView(jumlah);

        EditText pihak = field(
            "Nama orang, perusahaan, toko, atau pihak terkait");
        pihak.setText(pihakAwal);
        form.addView(label(
            "Dari / Untuk siapa?", 13, navy, true));
        form.addView(pihak);

        EditText catatan = field(
            "Keterangan transaksi atau tujuan penggunaan uang");
        catatan.setMinLines(2);
        catatan.setGravity(Gravity.TOP);
        catatan.setText(
            catatanAwal == null ? "" : catatanAwal);
        form.addView(label(
            "Keterangan", 13, navy, true));
        form.addView(catatan);

        EditText tanggal = field("Tanggal (YYYY-MM-DD)");
        tanggal.setText(tanggalAwal);
        form.addView(label(
            "Tanggal", 13, navy, true));
        form.addView(tanggal);

        final ArrayList<String> daftarKategori =
            new ArrayList<>();

        Runnable loadCategories = () -> {
            String jenis = tipe.getSelectedItem().toString();
            daftarKategori.clear();

            String[] dasar = jenis.equals("Pemasukan")
                ? pemasukan : pengeluaran;

            for (String s : dasar) {
                daftarKategori.add(s);
            }

            Cursor cc = db.semuaKategori(jenis);
            while (cc.moveToNext()) {
                String nama = cc.getString(0);
                if (!daftarKategori.contains(nama)) {
                    daftarKategori.add(nama);
                }
            }
            cc.close();

            ArrayAdapter<String> adapter =
                new ArrayAdapter<>(this,
                    android.R.layout.simple_spinner_dropdown_item,
                    daftarKategori);
            kategori.setAdapter(adapter);

            int pos = daftarKategori.indexOf(kategoriLama);
            if (pos >= 0) kategori.setSelection(pos);
        };

        tipe.setOnItemSelectedListener(
            new AdapterView.OnItemSelectedListener() {
                public void onNothingSelected(
                    AdapterView<?> p) {}

                public void onItemSelected(
                    AdapterView<?> p, View v,
                    int position, long id) {
                    loadCategories.run();
                }
            });

        addCategory.setOnClickListener(v -> {
            EditText input = field("Nama kategori baru");
            new AlertDialog.Builder(this)
                .setTitle("Tambah kategori")
                .setView(input)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Simpan", (d, w) -> {
                    String nama = input.getText()
                        .toString().trim();

                    if (nama.isEmpty()) {
                        Toast.makeText(this,
                            "Nama kategori belum diisi.",
                            Toast.LENGTH_SHORT).show();
                        return;
                    }

                    db.tambahKategori(
                        tipe.getSelectedItem().toString(), nama);
                    loadCategories.run();

                    int pos = daftarKategori.indexOf(nama);
                    if (pos >= 0) kategori.setSelection(pos);
                }).show();
        });

        AlertDialog dialog = new AlertDialog.Builder(this)
            .setTitle(editMode
                ? "Edit Transaksi" : "Transaksi Baru")
            .setView(form)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan", null)
            .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {
                    try {
                        String raw = jumlah.getText()
                            .toString().replace(".", "")
                            .replace(",", "").trim();

                        double value = Double.parseDouble(raw);
                        if (value <= 0) throw new Exception();

                        String jenis =
                            tipe.getSelectedItem().toString();
                        String kat =
                            kategori.getSelectedItem().toString();
                        String cat =
                            catatan.getText().toString().trim();
                        String namaPihak =
                            pihak.getText().toString().trim();
                        String tgl =
                            tanggal.getText().toString().trim();

                        if (!tgl.matches("\\d{4}-\\d{2}-\\d{2}")) {
                            Toast.makeText(this,
                                "Format tanggal harus YYYY-MM-DD.",
                                Toast.LENGTH_LONG).show();
                            return;
                        }

                        boolean ok;
                        if (editMode) {
                            ok = db.ubah(editId, jenis, kat,
                                value, cat, tgl, namaPihak) > 0;
                        } else {
                            ok = db.tambah(jenis, kat,
                                value, cat, tgl, namaPihak) > 0;
                        }

                        if (ok) {
                            bulan = tgl.substring(0, 7);
                            refresh();
                            dialog.dismiss();
                        } else {
                            Toast.makeText(this,
                                "Transaksi gagal disimpan.",
                                Toast.LENGTH_LONG).show();
                        }

                    } catch (Exception e) {
                        Toast.makeText(this,
                            "Masukkan nominal yang benar.",
                            Toast.LENGTH_LONG).show();
                    }
                });
        });

        dialog.show();
    }

    EditText field(String hint) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setTextSize(14);
        e.setSingleLine(false);
        e.setPadding(dp(12), dp(9), dp(12), dp(9));
        e.setBackground(shape(0xFFF0F3F8, 11));
        return e;
    }
}
