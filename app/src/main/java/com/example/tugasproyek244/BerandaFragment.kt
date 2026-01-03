package com.example.tugasproyek244

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class BerandaFragment : Fragment() {

    private lateinit var rvBarangHariIni: RecyclerView
    private lateinit var rvBarangTemuan: RecyclerView
    private val listBarangAll = ArrayList<Barang>()
    private val listBarangFiltered = ArrayList<Barang>()
    private lateinit var barangVerticalAdapter: BarangVerticalAdapter
    private lateinit var barangHorizontalAdapter: BarangHorizontalAdapter
    private lateinit var btnBelumDiklaim: Button
    private lateinit var btnSudahDiklaim: Button
    private lateinit var etSearch: EditText
    private lateinit var tvLihatSemua: TextView
    private var isShowClaimed = false
    private var currentSearchText = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_beranda, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvBarangTemuan = view.findViewById(R.id.rv_barang_temuan)
        rvBarangHariIni = view.findViewById(R.id.rv_hari_ini)
        btnBelumDiklaim = view.findViewById(R.id.btn_belum_diklaim)
        btnSudahDiklaim = view.findViewById(R.id.btn_sudah_diklaim)
        etSearch = view.findViewById(R.id.et_search)
        tvLihatSemua = view.findViewById(R.id.tv_lihat_semua)

        // Setup RecyclerView Vertical (Tampilkan listBarangFiltered)
        rvBarangTemuan.setHasFixedSize(true)
        rvBarangTemuan.layoutManager = LinearLayoutManager(requireContext())
        barangVerticalAdapter = BarangVerticalAdapter(listBarangFiltered, isCheckBoxVisible = true)
        rvBarangTemuan.adapter = barangVerticalAdapter

        // Setup RecyclerView Horizontal
        rvBarangHariIni.setHasFixedSize(true)
        rvBarangHariIni.layoutManager = LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false)
        barangHorizontalAdapter = BarangHorizontalAdapter(listBarangAll)
        rvBarangHariIni.adapter = barangHorizontalAdapter

        // Listener Search Bar
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                currentSearchText = s.toString().lowercase()
                updateFilter()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        // Listener Tombol Filter
        btnBelumDiklaim.setOnClickListener {
            isShowClaimed = false
            updateFilter()
            updateButtonUI()
        }

        btnSudahDiklaim.setOnClickListener {
            isShowClaimed = true
            updateFilter()
            updateButtonUI()
        }
        
        // Listener "Lihat Semua"
        tvLihatSemua.setOnClickListener {
            val bottomNav = requireActivity().findViewById<BottomNavigationView>(R.id.bottom_navigation)
            if (bottomNav != null) {
                bottomNav.selectedItemId = R.id.navigation_barang
            }
        }

        updateButtonUI() // Set warna awal

        // Ambil Data Firebase
        ambilDataFirebase()
    }

    private fun updateFilter() {
        listBarangFiltered.clear()
        for (barang in listBarangAll) {
            // 1. Cek status Klaim sesuai Tab
            val matchStatus = (barang.isClaimed == isShowClaimed)

            // 2. Cek Search Query (Nama Barang)
            val matchSearch = if (currentSearchText.isEmpty()) {
                true
            } else {
                barang.namaBarang.lowercase().contains(currentSearchText)
            }

            // Jika Keduanya Cocok -> Tampilkan
            if (matchStatus && matchSearch) {
                listBarangFiltered.add(barang)
            }
        }
        barangVerticalAdapter.notifyDataSetChanged()
    }

    private fun updateButtonUI() {
        // Safe context check for colors
        val context = context ?: return
        
        val goldColor = ContextCompat.getColor(context, R.color.gold)
        val blueColor = ContextCompat.getColor(context, R.color.blue_dark)
        val whiteColor = ContextCompat.getColor(context, R.color.white)

        if (isShowClaimed) {
            // Tombol "Sudah Diklaim" aktif (Blue)
            btnSudahDiklaim.setBackgroundColor(blueColor)
            btnSudahDiklaim.setTextColor(whiteColor)
            
            // Tombol "Belum Diklaim" non-aktif (Gold pudar atau tetap Gold)
            btnBelumDiklaim.setBackgroundColor(goldColor)
            btnBelumDiklaim.setTextColor(whiteColor)
            btnBelumDiklaim.alpha = 0.5f
            btnSudahDiklaim.alpha = 1.0f

        } else {
            // Tombol "Belum Diklaim" aktif (Gold)
            btnBelumDiklaim.setBackgroundColor(goldColor)
            btnBelumDiklaim.setTextColor(whiteColor)
            
            // Tombol "Sudah Diklaim" non-aktif
            btnSudahDiklaim.setBackgroundColor(blueColor)
            btnSudahDiklaim.setTextColor(whiteColor)
            btnSudahDiklaim.alpha = 0.5f
            btnBelumDiklaim.alpha = 1.0f
        }
    }

    private fun ambilDataFirebase() {
        val ref = FirebaseDatabase.getInstance().getReference("daftar_barang")

        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (!isAdded) return

                listBarangAll.clear()
                for (childSnapshot in snapshot.children) {
                    val barang = childSnapshot.getValue(Barang::class.java)
                    if (barang != null) {
                        listBarangAll.add(0, barang)
                    }
                }
                
                barangHorizontalAdapter.notifyDataSetChanged()
                updateFilter()
            }

            override fun onCancelled(error: DatabaseError) {
                if (isAdded) {
                    Toast.makeText(requireContext(), "Gagal: ${error.message}", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }
}