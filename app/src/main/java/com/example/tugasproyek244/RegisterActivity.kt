package com.example.tugasproyek244

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class RegisterActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        val auth = FirebaseAuth.getInstance()
        val db = FirebaseDatabase.getInstance().getReference("users")

        val btnReg = findViewById<Button>(R.id.btn_register)
        val etNama = findViewById<EditText>(R.id.et_reg_nama)
        val etEmail = findViewById<EditText>(R.id.et_reg_email)
        val etPass = findViewById<EditText>(R.id.et_reg_password)

        btnReg.setOnClickListener {
            val nama = etNama.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val pass = etPass.text.toString().trim()

            if (nama.isNotEmpty() && email.isNotEmpty() && pass.length >= 6) {
                auth.createUserWithEmailAndPassword(email, pass).addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        // 1. Simpan data user ke Realtime Database agar bisa muncul di Profil
                        val userId = auth.currentUser?.uid
                        if (userId != null) {
                            val userMap = HashMap<String, String>()
                            userMap["nama"] = nama
                            userMap["email"] = email
                            
                            db.child(userId).setValue(userMap)
                        }

                        Toast.makeText(this, "Pendaftaran Berhasil!", Toast.LENGTH_SHORT).show()

                        // 2. Langsung Pindah ke Halaman Beranda (MainActivity)
                        val intent = Intent(this, MainActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()
                    } else {
                        Toast.makeText(this, "Pendaftaran Gagal: " + task.exception?.message, Toast.LENGTH_SHORT).show()
                    }
                }
            } else {
                Toast.makeText(this, "Data tidak valid (Pass min 6 Karakter)", Toast.LENGTH_SHORT).show()
            }
        }
    }
}