package com.example.tugasproyek244

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class BarangHorizontalAdapter(private val listBarang: ArrayList<Barang>) : RecyclerView.Adapter<BarangHorizontalAdapter.ListViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ListViewHolder {
        val view: View = LayoutInflater.from(parent.context).inflate(R.layout.item_barang_horizontal, parent, false)
        return ListViewHolder(view)
    }

    override fun onBindViewHolder(holder: ListViewHolder, position: Int) {
        val barang = listBarang[position]

        // 1. TAMPILIN NAMA BARANG (Bukan lokasi lagi)
        // Kalau nama kosong, pake "Tanpa Nama" biar gak blank
        holder.tvNama.text = if (barang.namaBarang.isNotEmpty()) barang.namaBarang else "Tanpa Nama"

        // 2. LOAD GAMBAR (Pake Glide kayak biasa)
        try {
            val imageBytes = android.util.Base64.decode(barang.gambarUrl, android.util.Base64.DEFAULT)
            Glide.with(holder.itemView.context)
                .load(imageBytes)
                .centerCrop()
                .placeholder(R.drawable.ic_launcher_background)
                .into(holder.imgGambar)
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // 3. KLIK ITEM -> PINDAH KE DETAIL (Ini yang paling PENTING!)
        holder.itemView.setOnClickListener {
            val intent = Intent(holder.itemView.context, DetailBarangActivity::class.java)

            // Masukin data ke "Tas" (Intent) buat dibawa ke sebelah
            intent.putExtra("nama_barang", barang.namaBarang)
            intent.putExtra("waktu", barang.waktu)
            intent.putExtra("lokasi", barang.lokasi)
            intent.putExtra("gambar", barang.gambarUrl)

            // Berangkat!
            holder.itemView.context.startActivity(intent)
        }
    }

    override fun getItemCount(): Int = listBarang.size

    class ListViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgGambar: ImageView = itemView.findViewById(R.id.iv_barang)
        val tvNama: TextView = itemView.findViewById(R.id.tv_nama_barang)
    }
}