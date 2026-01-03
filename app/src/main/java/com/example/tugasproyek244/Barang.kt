package com.example.tugasproyek244

data class Barang(
    var id: String = "",
    var namaBarang: String = "",
    var waktu: String = "",
    var lokasi: String = "",
    var gambarUrl: String = "",
    var isClaimed: Boolean = false // Tambahan untuk status klaim
)