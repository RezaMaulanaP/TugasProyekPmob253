package com.example.tugasproyek244

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class BarangFragment : Fragment() {

    private lateinit var adapter: BarangVerticalAdapter
    private val listBarang = ArrayList<Barang>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_barang, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val rvBarang: RecyclerView = view.findViewById(R.id.rv_semua_barang)

        // 1. SIAPIN ADAPTER
        // CHECKBOX TIDAK MUNCUL DI SINI (BarangFragment) -> isCheckBoxVisible = false (default)
        adapter = BarangVerticalAdapter(listBarang, isCheckBoxVisible = false)
        rvBarang.adapter = adapter
        rvBarang.layoutManager = LinearLayoutManager(context)

        ambilDataDariFirebase()
    }

    private fun ambilDataDariFirebase() {
        val databaseRef = FirebaseDatabase.getInstance().getReference("daftar_barang")

        databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                listBarang.clear()

                if (snapshot.exists()) {
                    for (data in snapshot.children) {
                        val id = data.child("id").getValue(String::class.java) ?: ""
                        val nama = data.child("namaBarang").getValue(String::class.java) ?: ""
                        val waktu = data.child("waktu").getValue(String::class.java) ?: ""
                        val lokasi = data.child("lokasi").getValue(String::class.java) ?: ""
                        val gambar = data.child("gambarUrl").getValue(String::class.java) ?: ""
                        
                        // Penting: ambil status klaim juga biar data konsisten
                        val isClaimed = data.child("isClaimed").getValue(Boolean::class.java) ?: false

                        val barangBaru = Barang(id, nama, waktu, lokasi, gambar, isClaimed)

                        listBarang.add(0, barangBaru)
                    }
                }
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(context, "Gagal ambil data: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}