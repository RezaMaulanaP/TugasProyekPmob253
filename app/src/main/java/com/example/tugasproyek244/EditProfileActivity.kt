package com.example.tugasproyek244

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class EditProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_profile)

        val etNama = findViewById<EditText>(R.id.et_edit_nama)
        val btnSimpan = findViewById<Button>(R.id.btn_simpan_perubahan)

        val auth = FirebaseAuth.getInstance()
        val db = FirebaseDatabase.getInstance().getReference("users")

        btnSimpan.setOnClickListener {
            val namaBaru = etNama.text.toString()
            val uid = auth.currentUser?.uid

            if (namaBaru.isNotEmpty() && uid != null) {
                db.child(uid).child("nama").setValue(namaBaru).addOnSuccessListener {
                    Toast.makeText(this, "Berhasil Diperbarui!", Toast.LENGTH_SHORT).show()
                    finish()
                }
            }
        }
    }
}