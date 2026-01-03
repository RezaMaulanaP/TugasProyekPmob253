package com.example.tugasproyek244

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.database.*

class PesanFragment : Fragment() {

    private lateinit var rvPesan: RecyclerView
    private lateinit var barangVerticalAdapter: BarangVerticalAdapter
    private val listBarangDiklaim = ArrayList<Barang>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_pesan, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvPesan = view.findViewById(R.id.rv_pesan)
        rvPesan.setHasFixedSize(true)
        rvPesan.layoutManager = LinearLayoutManager(requireContext())
        
        // CHECKBOX TIDAK MUNCUL DI SINI (PesanFragment) -> isCheckBoxVisible = false
        barangVerticalAdapter = BarangVerticalAdapter(listBarangDiklaim, isCheckBoxVisible = false)
        rvPesan.adapter = barangVerticalAdapter

        ambilDataBarangDiklaim()
    }

    private fun ambilDataBarangDiklaim() {
        val ref = FirebaseDatabase.getInstance().getReference("daftar_barang")

        ref.orderByChild("isClaimed").equalTo(true).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!isAdded) return

                listBarangDiklaim.clear()
                for (childSnapshot in snapshot.children) {
                    val barang = childSnapshot.getValue(Barang::class.java)
                    if (barang != null) {
                        listBarangDiklaim.add(0, barang)
                    }
                }
                barangVerticalAdapter.notifyDataSetChanged()
                
                if (listBarangDiklaim.isEmpty()) {
                    Toast.makeText(context, "Belum ada barang yang diklaim", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                if (isAdded) {
                    Toast.makeText(context, "Gagal mengambil data: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }
}