package com.example.tugasproyek244

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Bundle
import android.widget.ImageButton
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class AmbilGambarActivity : AppCompatActivity() {

    // 1. SIAPIN LAUNCHER KAMERA (Ini kodingan lo tadi)
    private val launcherKamera = registerForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap: Bitmap? ->
        if (bitmap != null) {
            val intent = Intent(this, KeteranganActivity::class.java)
            intent.putExtra("DATA_GAMBAR", bitmap)
            startActivity(intent)
            finish() // Tutup halaman ini biar gak numpuk
        } else {
            Toast.makeText(this, "Yah, gajadi foto?", Toast.LENGTH_SHORT).show()
        }
    }

    // 2. SIAPIN LAUNCHER IZIN (Ini yang KURANG tadi)
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            // Kalau diizinkan, langsung gas buka kamera
            launcherKamera.launch(null)
        } else {
            // Kalau ditolak
            Toast.makeText(this, "Aplikasi butuh izin kamera woy! 😭", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ambil_gambar)

        val btnAmbilGambar: ImageButton = findViewById(R.id.btn_ambil_gambar)

        btnAmbilGambar.setOnClickListener {
            // 3. CEK IZIN DULU SEBELUM BUKA
            cekIzinDanBuka()
        }
    }

    private fun cekIzinDanBuka() {
        when {
            // Cek apakah izin SUDAH dikasih sebelumnya?
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED -> {
                // Udah boleh -> Buka Kamera
                launcherKamera.launch(null)
            }
            // Kalau belum, minta izin dulu (munculin popup Allow)
            else -> {
                requestPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }
}