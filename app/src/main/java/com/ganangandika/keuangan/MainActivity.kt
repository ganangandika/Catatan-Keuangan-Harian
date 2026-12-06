
package com.ganangandika.keuangan

import android.app.Activity
import android.app.AlertDialog
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale

class MainActivity : Activity() {

    private val prefs by lazy {
        getSharedPreferences("keuangan", MODE_PRIVATE)
    }

    private val transactions = mutableListOf<JSONObject>()
    private lateinit var content: LinearLayout

    private val formatter = NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    )

    private fun money(value: Double): String {
        return formatter.format(value)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        loadData()
        showDashboard()
    }

    private fun loadData() {
        val data = prefs.getString("transactions", "[]")
        val array = JSONArray(data)

        for (i in 0 until array.length()) {
            transactions.add(array.getJSONObject(i))
        }
    }

    private fun saveData() {
        val array = JSONArray()
        transactions.forEach { array.put(it) }
        prefs.edit().putString(
            "transactions", array.toString()
        ).apply()
    }

    private fun total(type: String): Double {
        return transactions.filter {
            it.optString("type") == type
        }.sumOf {
            it.optDouble("amount")
        }
    }

    private fun text(
        value: String,
        size: Float = 16f,
        color: Int = Color.BLACK
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            setPadding(12, 10, 12, 10)
        }
    }

    private fun button(
        title: String,
        action: () -> Unit
    ): Button {
        return Button(this).apply {
            text = title
            setOnClickListener { action() }
        }
    }

    private fun showDashboard() {
        val income = total("Masuk")
        val expense = total("Keluar")
        val balance = income - expense

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(245, 247, 250))
            setPadding(16, 16, 16, 16)
        }

        val scroll = ScrollView(this)
        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        content.addView(text(
            "KEUANGAN HARIAN", 24f,
            Color.rgb(25, 65, 120)
        ))

        content.addView(text(
            "Kelola uangmu dengan lebih mudah",
            14f, Color.GRAY
        ))

        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            setBackgroundColor(Color.rgb(25, 65, 120))
        }

        card.addView(text(
            "TOTAL SALDO", 15f, Color.WHITE
        ))

        card.addView(text(
            money(balance), 29f, Color.WHITE
        ))

        card.addView(text(
            "Pemasukan : ${money(income)}",
            15f, Color.WHITE
        ))

        card.addView(text(
            "Pengeluaran : ${money(expense)}",
            15f, Color.WHITE
        ))

        content.addView(card)

        content.addView(text(
            "TRANSAKSI BARU", 19f
        ))

        content.addView(button(
            "+ Tambah Pemasukan"
        ) {
            addTransaction("Masuk")
        })

        content.addView(button(
            "- Tambah Pengeluaran"
        ) {
            addTransaction("Keluar")
        })

        content.addView(text(
            "RIWAYAT TRANSAKSI", 19f
        ))

        if (transactions.isEmpty()) {
            content.addView(text(
                "Belum ada transaksi. Silakan tambahkan transaksi pertama."
            ))
        }

        transactions.asReversed().forEach { item ->
            val type = item.optString("type")
            val amount = item.optDouble("amount")
            val description = item.optString("description")
            val color = if (type == "Masuk") {
                Color.rgb(20, 140, 75)
            } else {
                Color.rgb(200, 55, 55)
            }

            content.addView(text(
                "$type  |  ${money(amount)}\n$description",
                15f, color
            ))
        }

        content.addView(button("Laporan Keuangan") {
            showReport()
        })

        content.addView(button("Hapus Semua Transaksi") {
            AlertDialog.Builder(this)
                .setTitle("Hapus semua transaksi?")
                .setMessage("Data transaksi akan dihapus permanen.")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Hapus") { _, _ ->
                    transactions.clear()
                    saveData()
                    showDashboard()
                }
                .show()
        })

        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
    }

    private fun addTransaction(type: String) {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 10, 20, 10)
        }

        val amountInput = EditText(this).apply {
            hint = "Nominal (contoh: 50000)"
            inputType = 2
        }

        val descriptionInput = EditText(this).apply {
            hint = "Keterangan transaksi"
        }

        layout.addView(amountInput)
        layout.addView(descriptionInput)

        AlertDialog.Builder(this)
            .setTitle("Tambah $type")
            .setView(layout)
            .setNegativeButton("Batal", null)
            .setPositiveButton("Simpan") { _, _ ->

                val amount = amountInput.text.toString()
                    .toDoubleOrNull()

                if (amount == null || amount <= 0) {
                    Toast.makeText(
                        this,
                        "Masukkan nominal yang benar",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }

                val item = JSONObject().apply {
                    put("type", type)
                    put("amount", amount)
                    put(
                        "description",
                        descriptionInput.text.toString()
                    )
                    put("date", System.currentTimeMillis())
                }

                transactions.add(item)
                saveData()
                showDashboard()

                Toast.makeText(
                    this,
                    "Transaksi berhasil disimpan",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .show()
    }

    private fun showReport() {
        val income = total("Masuk")
        val expense = total("Keluar")
        val balance = income - expense

        AlertDialog.Builder(this)
            .setTitle("Laporan Keuangan")
            .setMessage(
                "Total pemasukan:\n${money(income)}\n\n" +
                "Total pengeluaran:\n${money(expense)}\n\n" +
                "Saldo akhir:\n${money(balance)}\n\n" +
                "Jumlah transaksi: ${transactions.size}"
            )
            .setPositiveButton("Tutup", null)
            .show()
    }
}
