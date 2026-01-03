package com.example.tugasproyek244

import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment

class DetailBarangFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Kita "tiup" layout XML yang lama biar muncul di sini
        return inflater.inflate(R.layout.activity_detail_barang, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1. KONEK KE XML
        val ivGambar: ImageView = view.findViewById(R.id.iv_detail_gambar)
        val tvNama: TextView = view.findViewById(R.id.tv_detail_nama)
        val tvWaktu: TextView = view.findViewById(R.id.tv_detail_waktu)
        val tvDeskripsi: TextView = view.findViewById(R.id.tv_detail_deskripsi)
        val btnBack: ImageButton = view.findViewById(R.id.btn_back)

        // 2. AMBIL DATA DARI BUNDLE (Bedanya Fragment di sini)
        // Kalau Activity pake "intent", Fragment pake "arguments"
        val namaBarang = arguments?.getString("nama_barang")
        val waktu = arguments?.getString("waktu")
        val lokasi = arguments?.getString("lokasi")
        val gambarString = arguments?.getString("gambar")

        // 3. TAMPILIN KE LAYAR
        tvNama.text = namaBarang ?: "Tanpa Nama"
        tvWaktu.text = waktu ?: "-"
        tvDeskripsi.text = lokasi ?: "-"

        // Decode Gambar
        if (gambarString != null) {
            try {
                val imageBytes = Base64.decode(gambarString, Base64.DEFAULT)
                val decodedImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size)
                ivGambar.setImageBitmap(decodedImage)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        // Tombol Back: Balik ke Fragment sebelumnya (Beranda)
        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }
    }
}