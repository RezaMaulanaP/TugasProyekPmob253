package com.example.tugasproyek244

import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class DetailBarangActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_barang)

        // 1. KONEK KE XML (ID-nya udah disesuaikan sama XML di atas)
        val ivGambar: ImageView = findViewById(R.id.iv_detail_gambar)
        val tvNama: TextView = findViewById(R.id.tv_detail_nama)
        val tvWaktu: TextView = findViewById(R.id.tv_detail_waktu)
        val tvDeskripsi: TextView = findViewById(R.id.tv_detail_deskripsi)
        val btnBack: ImageButton = findViewById(R.id.btn_back)

        // 2. AMBIL DATA DARI ADAPTER
        // "nama_barang", "waktu", dll itu adalah KUNCI. Harus sama persis kayak di Adapter.
        val namaBarang = intent.getStringExtra("nama_barang")
        val waktu = intent.getStringExtra("waktu")
        val lokasi = intent.getStringExtra("lokasi")
        val gambarString = intent.getStringExtra("gambar")

        // 3. TAMPILIN KE LAYAR
        tvNama.text = namaBarang ?: "Tanpa Nama"
        tvWaktu.text = waktu ?: "-"
        tvDeskripsi.text = lokasi ?: "-"

        // Decode Gambar Base64 biar tampil
        if (gambarString != null) {
            try {
                val imageBytes = Base64.decode(gambarString, Base64.DEFAULT)
                val decodedImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                ivGambar.setImageBitmap(decodedImage)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        btnBack.setOnClickListener {
            finish() // Balik ke halaman sebelumnya
        }
    }
}