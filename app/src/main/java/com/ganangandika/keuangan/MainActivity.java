
package com.ganangandika.keuangan;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.database.Cursor;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.text.*;
import java.util.*;
import java.io.*;

public class MainActivity extends Activity {

    DbHelper db;
    LinearLayout root, daftar;
    TextView saldo, masuk, keluar, bulanLabel;

    String bulan = new SimpleDateFormat("yyyy-MM", Locale.US)
            .format(new Date());

    int navy = 0xFF17324D;
    int green = 0xFF16865B;
    int red = 0xFFD65353;
    int pale = 0xFFF3F6FA;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        db = new DbHelper(this);
        getWindow().setStatusBarColor(navy);
        getWindow().setNavigationBarColor(navy);
        render();
    }

    int dp(float n) {
        return (int)(n * getResources().getDisplayMetrics().density);
    }

    TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(null, Typeface.BOLD);
        return t;
    }

    GradientDrawable bg(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    String rupiah(double n) {
        NumberFormat f = NumberFormat.getNumberInstance(
                new Locale("id", "ID"));
        f.setMaximumFractionDigits(0);
        return "Rp " + f.format(n);
    }

    void render() {
        ScrollView scroll = new ScrollView(this);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(28));
        root.setBackgroundColor(pale);

        scroll.addView(root);
        setContentView(scroll);

        TextView title = text(
                "Keuangan Harian", 24, 0xFFFFFFFF, true);

        LinearLayout header = new LinearLayout(this);
        header.setPadding(dp(18), dp(22), dp(18), dp(22));
        header.setBackground(bg(navy, 18));
        header.addView(title);

        root.addView(header);

        LinearLayout monthRow = new LinearLayout(this);
        monthRow.setGravity(Gravity.CENTER_VERTICAL);
        monthRow.setPadding(0, dp(18), 0, dp(10));

        bulanLabel = text(
                "Ringkasan bulan ini", 16, navy, true);

        monthRow.addView(
                bulanLabel,
                new LinearLayout.LayoutParams(0, -2, 1));

        Button export = button("Ekspor CSV", navy);
        export.setOnClickListener(v -> ekspor());
        monthRow.addView(export);

        root.addView(monthRow);

        LinearLayout summary = new LinearLayout(this);
        summary.setOrientation(LinearLayout.VERTICAL);
        summary.setPadding(dp(16), dp(16), dp(16), dp(16));
        summary.setBackground(bg(0xFFFFFFFF, 16));

        saldo = text("", 24, navy, true);
        masuk = text("", 15, green, true);
        keluar = text("", 15, red, true);

        summary.addView(text(
                "SALDO BERSIH BULAN INI",
                11, 0xFF68798A, true));

        summary.addView(saldo);

        LinearLayout pair = new LinearLayout(this);
        pair.setPadding(0, dp(12), 0, 0);

        pair.addView(
                masuk,
                new LinearLayout.LayoutParams(0, -2, 1));

        pair.addView(
                keluar,
                new LinearLayout.LayoutParams(0, -2, 1));

        summary.addView(pair);
        root.addView(summary);

        Button add = button("+ Tambah Transaksi", green);

        LinearLayout.LayoutParams ap =
                new LinearLayout.LayoutParams(-1, dp(52));

        ap.topMargin = dp(16);
        root.addView(add, ap);

        add.setOnClickListener(v -> dialogTransaksi(-1));

        TextView sub = text(
                "Riwayat Transaksi", 19, navy, true);

        sub.setPadding(0, dp(22), 0, dp(10));
        root.addView(sub);

        daftar = new LinearLayout(this);
        daftar.setOrientation(LinearLayout.VERTICAL);
        root.addView(daftar);

        refresh();
    }

    Button button(String label, int color) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextColor(0xFFFFFFFF);
        b.setAllCaps(false);
        b.setTextSize(13);
        b.setBackground(bg(color, 12));
        return b;
    }

    void refresh() {
        double a = db.total("Pemasukan", bulan);
        double b = db.total("Pengeluaran", bulan);

        saldo.setText(rupiah(a - b));
        masuk.setText("Masuk\n" + rupiah(a));
        keluar.setText("Keluar\n" + rupiah(b));

        bulanLabel.setText("Ringkasan: " + bulan);

        daftar.removeAllViews();

        Cursor c = db.semua();
        int count = 0;

        while (c.moveToNext()) {
            count++;

            long id = c.getLong(0);
            String tipe = c.getString(1);
            String kategori = c.getString(2);
            double jumlah = c.getDouble(3);
            String cat = c.getString(4);
            String tanggal = c.getString(5);

            LinearLayout card = new LinearLayout(this);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(14), dp(12), dp(14), dp(12));
            card.setBackground(bg(0xFFFFFFFF, 14));

            LinearLayout.LayoutParams cp =
                    new LinearLayout.LayoutParams(-1, -2);

            cp.bottomMargin = dp(8);
            daftar.addView(card, cp);

            LinearLayout line = new LinearLayout(this);
            line.setGravity(Gravity.CENTER_VERTICAL);

            TextView name = text(
                    kategori +
                    (cat == null || cat.isEmpty() ? "" : " • " + cat),
                    15, navy, true);

            line.addView(
                    name,
                    new LinearLayout.LayoutParams(0, -2, 1));

            TextView amount = text(
                    (tipe.equals("Pemasukan") ? "+ " : "- ")
                            + rupiah(jumlah),
                    15,
                    tipe.equals("Pemasukan") ? green : red,
                    true);

            line.addView(amount);
            card.addView(line);

            card.addView(text(
                    tanggal + " • " + tipe,
                    12, 0xFF788797, false));

            LinearLayout actions = new LinearLayout(this);
            actions.setGravity(Gravity.END);
            actions.setPadding(0, dp(6), 0, 0);

            Button edit = button("Edit", navy);
            Button del = button("Hapus", 0xFF9AA6B2);

            LinearLayout.LayoutParams bp =
                    new LinearLayout.LayoutParams(-2, dp(38));

            bp.leftMargin = dp(6);

            actions.addView(edit, bp);
            actions.addView(del, bp);
            card.addView(actions);

            edit.setOnClickListener(
                    v -> dialogTransaksi(id));

            del.setOnClickListener(v ->
                    new AlertDialog.Builder(this)
                    .setTitle("Hapus transaksi?")
                    .setMessage("Catatan ini akan dihapus.")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Hapus", (x, w) -> {
                        db.hapus(id);
                        refresh();
                    }).show());
        }

        c.close();

        if (count == 0) {
            TextView empty = text(
                    "Belum ada transaksi. Tekan tombol Tambah Transaksi untuk mulai mencatat.",
                    14, 0xFF788797, false);

            empty.setPadding(
                    dp(10), dp(18), dp(10), dp(18));

            daftar.addView(empty);
        }
    }

    void dialogTransaksi(long editId) {

        boolean editMode = editId > 0;

        String tipeAwal = "Pengeluaran";
        String kategoriAwal = "";
        String catatanAwal = "";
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
            } else {
                c.close();
                Toast.makeText(this,
                        "Transaksi tidak ditemukan.",
                        Toast.LENGTH_SHORT).show();
                return;
            }

            c.close();
        }

        final String kategoriSebelumnya = kategoriAwal;

        LinearLayout form = new LinearLayout(this);
        form.setPadding(dp(20), dp(8), dp(20), 0);
        form.setOrientation(LinearLayout.VERTICAL);

        Spinner tipe = new Spinner(this);

        ArrayAdapter<String> ta = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Pengeluaran", "Pemasukan"});

        tipe.setAdapter(ta);

        tipe.setSelection(
                tipeAwal.equals("Pemasukan") ? 1 : 0);

        Spinner kategori = new Spinner(this);

        EditText jumlah = new EditText(this);
        jumlah.setHint("Jumlah (contoh: 25000)");
        jumlah.setInputType(8194);

        if (editMode) {
            jumlah.setText(String.valueOf((long) jumlahAwal));
        }

        EditText catatan = new EditText(this);
        catatan.setHint("Catatan (opsional)");
        catatan.setText(
                catatanAwal == null ? "" : catatanAwal);

        String[][] cats = {
            {"Makanan", "Transportasi", "Belanja",
             "Tagihan", "Kesehatan", "Hiburan", "Lainnya"},

            {"Gaji", "Usaha", "Bonus",
             "Hadiah", "Investasi", "Lainnya"}
        };

        Runnable fill = () -> {
            String[] arr =
                    cats[tipe.getSelectedItemPosition()];

            ArrayAdapter<String> adapter =
                    new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_spinner_dropdown_item,
                            arr);

            kategori.setAdapter(adapter);

            for (int i = 0; i < arr.length; i++) {
                if (arr[i].equals(kategoriSebelumnya)) {
                    kategori.setSelection(i);
                    break;
                }
            }
        };

        tipe.setOnItemSelectedListener(
                new android.widget.AdapterView.OnItemSelectedListener() {

            public void onNothingSelected(
                    android.widget.AdapterView<?> p) {}

            public void onItemSelected(
                    android.widget.AdapterView<?> p,
                    View v, int pos, long id) {

                fill.run();
            }
        });

        form.addView(text(
                "Jenis transaksi", 13, navy, true));
        form.addView(tipe);

        form.addView(text(
                "Kategori", 13, navy, true));
        form.addView(kategori);

        form.addView(jumlah);
        form.addView(catatan);

        String judul = editMode
                ? "Edit Transaksi"
                : "Tambah Transaksi";

        // Perbaikan: simpan tanggal dalam variabel final.
        final String tanggalSimpan = tanggalAwal;

        new AlertDialog.Builder(this)
                .setTitle(judul)
                .setView(form)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Simpan", (d, w) -> {

                    try {
                        String raw = jumlah.getText()
                                .toString()
                                .replace(".", "")
                                .replace(",", "")
                                .trim();

                        double value = Double.parseDouble(raw);

                        if (value <= 0) {
                            throw new Exception();
                        }

                        String jenis =
                                tipe.getSelectedItem().toString();

                        String kat =
                                kategori.getSelectedItem().toString();

                        String cat =
                                catatan.getText().toString().trim();

                        boolean berhasil;

                        if (editMode) {
                            int result = db.ubah(
                                    editId, jenis, kat,
                                    value, cat, tanggalSimpan);

                            berhasil = result > 0;

                        } else {
                            long result = db.tambah(
                                    jenis, kat, value,
                                    cat, tanggalSimpan);

                            berhasil = result > 0;
                        }

                        if (berhasil) {
                            bulan = tanggalSimpan.substring(0, 7);
                            refresh();

                            Toast.makeText(this,
                                    editMode
                                    ? "Transaksi berhasil diperbarui."
                                    : "Transaksi berhasil disimpan.",
                                    Toast.LENGTH_SHORT).show();

                        } else {
                            Toast.makeText(this,
                                    "Gagal menyimpan transaksi.",
                                    Toast.LENGTH_LONG).show();
                        }

                    } catch (Exception e) {
                        Toast.makeText(this,
                                "Masukkan jumlah yang benar dan lebih dari nol.",
                                Toast.LENGTH_LONG).show();
                    }

                }).show();
    }

    void ekspor() {
        StringBuilder csv = new StringBuilder(
                "Tanggal,Jenis,Kategori,Jumlah,Catatan\n");

        Cursor c = db.semua();

        while (c.moveToNext()) {
            csv.append(c.getString(5))
                    .append(",")
                    .append(c.getString(1))
                    .append(",")
                    .append(c.getString(2))
                    .append(",")
                    .append(c.getDouble(3))
                    .append(",\"")
                    .append(c.getString(4) == null
                            ? ""
                            : c.getString(4).replace("\"", "\"\""))
                    .append("\"\n");
        }

        c.close();

        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("text/csv");
        i.putExtra(
                Intent.EXTRA_TITLE,
                "catatan-keuangan.csv");

        pendingCsv = csv.toString();
        startActivityForResult(i, 44);
    }

    String pendingCsv = "";

    @Override
    protected void onActivityResult(
            int requestCode, int resultCode, Intent data) {

        super.onActivityResult(
                requestCode, resultCode, data);

        if (requestCode == 44 &&
                resultCode == RESULT_OK &&
                data != null) {

            try (OutputStream out =
                    getContentResolver().openOutputStream(
                            data.getData())) {

                if (out == null) {
                    throw new IOException();
                }

                out.write(pendingCsv.getBytes("UTF-8"));

                Toast.makeText(this,
                        "File CSV berhasil disimpan.",
                        Toast.LENGTH_LONG).show();

            } catch (Exception e) {
                Toast.makeText(this,
                        "Gagal menyimpan CSV.",
                        Toast.LENGTH_LONG).show();
            }
        }
    }
}
