package com.example.tugasproyek244

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.os.Bundle
import android.util.Base64
import android.widget.EditText
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase
import java.io.ByteArrayOutputStream

class KeteranganActivity : AppCompatActivity() {

    // --- FUNGSI TAMBAHAN: BUAT NGECILIN UKURAN GAMBAR ---
    private fun kecilinGambar(image: Bitmap, maxSize: Int): Bitmap {
        var width = image.width
        var height = image.height
        val bitmapRatio = width.toFloat() / height.toFloat()

        if (bitmapRatio > 1) {
            width = maxSize
            height = (width / bitmapRatio).toInt()
        } else {
            height = maxSize
            width = (height * bitmapRatio).toInt()
        }
        return Bitmap.createScaledBitmap(image, width, height, true)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_keterangan)

        // 1. INISIALISASI VIEW
        val ivPreviewGambar: ImageView = findViewById(R.id.iv_preview_gambar)
        val etNamaBarang: EditText = findViewById(R.id.et_nama_barang)
        val etWaktu: EditText = findViewById(R.id.et_waktu)
        val etLokasi: EditText = findViewById(R.id.et_keterangan)
        val btnUpload: ImageButton = findViewById(R.id.btn_upload)

        // Ambil gambar dari Activity sebelumnya
        var gambarBitmap: Bitmap? = intent.getParcelableExtra("DATA_GAMBAR")

        if (gambarBitmap != null) {
            ivPreviewGambar.setImageBitmap(gambarBitmap)
        }

        btnUpload.setOnClickListener {
            // 2. AMBIL TEXT
            val namaBarang = etNamaBarang.text.toString().trim()
            val waktu = etWaktu.text.toString().trim()
            val lokasi = etLokasi.text.toString().trim()

            // 3. VALIDASI
            if (namaBarang.isEmpty()) { etNamaBarang.error = "Isi dulu bos"; return@setOnClickListener }
            if (waktu.isEmpty()) { etWaktu.error = "Kapan?"; return@setOnClickListener }
            if (lokasi.isEmpty()) { etLokasi.error = "Di mana?"; return@setOnClickListener }

            // Cek gambar
            if (gambarBitmap == null) {
                if (ivPreviewGambar.drawable != null) {
                    gambarBitmap = (ivPreviewGambar.drawable as BitmapDrawable).bitmap
                } else {
                    Toast.makeText(this, "Gambarnya mana?", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
            }

            btnUpload.isEnabled = false
            Toast.makeText(this, "Mengupload...", Toast.LENGTH_SHORT).show()

            try {
                // Resize & Convert ke Base64
                val gambarKecil = kecilinGambar(gambarBitmap!!, 500)
                val baos = ByteArrayOutputStream()
                gambarKecil.compress(Bitmap.CompressFormat.JPEG, 60, baos)
                val imageBytes = baos.toByteArray()
                val imageString = Base64.encodeToString(imageBytes, Base64.DEFAULT)

                // Simpan ke Realtime Database
                val databaseRef = FirebaseDatabase.getInstance().getReference("daftar_barang")
                val keyId = databaseRef.push().key ?: ""

                // 4. BUNGKUS JADI OBJECT BARANG
                val dataBarang = Barang(
                    id = keyId,
                    namaBarang = namaBarang,
                    waktu = waktu,
                    lokasi = lokasi,
                    gambarUrl = imageString
                )

                // --- TAMBAHAN PENTING: MASUKIN KE GUDANG LOKAL ---
                // Ini biar pas pindah halaman, datanya langsung nongol di list!
                BarangData.listBarang.add(0, dataBarang)
                // -------------------------------------------------

                // Kirim ke Firebase (Cloud)
                databaseRef.child(keyId).setValue(dataBarang)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Upload Berhasil!", Toast.LENGTH_SHORT).show()

                        // Pindah ke Halaman Sukses
                        val intentSukses = Intent(this@KeteranganActivity, BerhasilUploadActivity::class.java)
                        startActivity(intentSukses)
                        finish()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Gagal ke Firebase: ${it.message}", Toast.LENGTH_LONG).show()
                        // Walaupun gagal ke cloud, di list lokal tetep ada (karena udah di-add di atas)
                        btnUpload.isEnabled = true
                    }

            } catch (e: Exception) {
                e.printStackTrace()
                Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                btnUpload.isEnabled = true
            }
        }
    }
}