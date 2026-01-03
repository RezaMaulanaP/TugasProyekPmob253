package com.example.tugasproyek244

import android.graphics.BitmapFactory
import android.os.Bundle
import android.util.Base64
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.database.FirebaseDatabase

class BarangVerticalAdapter(
    private val listBarang: ArrayList<Barang>,
    private val isCheckBoxVisible: Boolean = false // Tambahan parameter default false
) : RecyclerView.Adapter<BarangVerticalAdapter.BarangViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BarangViewHolder {
        val view: View = LayoutInflater.from(parent.context).inflate(R.layout.item_barang_vertical, parent, false)
        return BarangViewHolder(view)
    }

    override fun onBindViewHolder(holder: BarangViewHolder, position: Int) {
        val barang = listBarang[position]

        // 1. SET NAMA BARANG
        holder.tvNama.text = if (barang.namaBarang.isNotEmpty()) barang.namaBarang else "Tanpa Nama"

        // 2. SET LOKASI
        holder.tvLokasi.text = if (barang.lokasi.isNotEmpty()) barang.lokasi else "-"

        // 3. SET GAMBAR
        try {
            if (barang.gambarUrl.isNotEmpty()) {
                val imageBytes = Base64.decode(barang.gambarUrl, Base64.DEFAULT)
                val options = BitmapFactory.Options()
                options.inSampleSize = 2
                val decodedImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.size, options)
                holder.ivGambar.setImageBitmap(decodedImage)
            } else {
                holder.ivGambar.setImageResource(R.drawable.ic_launcher_background)
            }
        } catch (e: Exception) {
            e.printStackTrace()
            holder.ivGambar.setImageResource(R.drawable.ic_launcher_background)
        }

        // 4. CHECKBOX LOGIC
        // Atur visibility berdasarkan parameter
        if (isCheckBoxVisible) {
            holder.cbClaim.visibility = View.VISIBLE
        } else {
            holder.cbClaim.visibility = View.GONE
        }

        // Hapus listener sementara agar tidak trigger saat kita setChecked secara program
        holder.cbClaim.setOnCheckedChangeListener(null)
        holder.cbClaim.isChecked = barang.isClaimed

        holder.cbClaim.setOnCheckedChangeListener { _, isChecked ->
            // Update status di lokal
            barang.isClaimed = isChecked

            // Update status di Firebase
            if (barang.id.isNotEmpty()) {
                val ref = FirebaseDatabase.getInstance().getReference("daftar_barang").child(barang.id)
                ref.child("isClaimed").setValue(isChecked).addOnSuccessListener {
                    if (isChecked) {
                        Toast.makeText(holder.itemView.context, "${barang.namaBarang} berhasil diklaim!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(holder.itemView.context, "Klaim ${barang.namaBarang} dibatalkan.", Toast.LENGTH_SHORT).show()
                    }
                }.addOnFailureListener {
                    Toast.makeText(holder.itemView.context, "Gagal update status klaim", Toast.LENGTH_SHORT).show()
                    // Revert checkbox jika gagal
                    holder.cbClaim.isChecked = !isChecked
                    barang.isClaimed = !isChecked
                }
            }
        }

        // 5. KLIK -> GANTI FRAGMENT
        holder.itemView.setOnClickListener {
            val activity = holder.itemView.context as? AppCompatActivity

            if (activity != null) {
                val fragment = DetailBarangFragment()
                val bundle = Bundle()

                bundle.putString("nama_barang", barang.namaBarang)
                bundle.putString("waktu", barang.waktu)
                bundle.putString("lokasi", barang.lokasi)
                bundle.putString("gambar", barang.gambarUrl)
                fragment.arguments = bundle

                val bottomNav = activity.findViewById<BottomNavigationView>(R.id.bottom_navigation)
                if (bottomNav != null) {
                    bottomNav.selectedItemId = R.id.navigation_barang
                }

                activity.supportFragmentManager.beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit()
            }
        }
    }

    override fun getItemCount(): Int = listBarang.size

    class BarangViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivGambar: ImageView = itemView.findViewById(R.id.id_gambar_final)
        val tvNama: TextView = itemView.findViewById(R.id.id_teks_final)
        val tvLokasi: TextView = itemView.findViewById(R.id.tv_lokasi_final)
        val cbClaim: CheckBox = itemView.findViewById(R.id.cb_claim)
    }
}