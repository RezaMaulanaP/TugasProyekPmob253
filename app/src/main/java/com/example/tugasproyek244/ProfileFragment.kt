package com.example.tugasproyek244

import android.content.Intent
import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class ProfileFragment : Fragment() {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance().getReference("users")

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val layoutBelumLogin = view.findViewById<LinearLayout>(R.id.layout_belum_login)
        val layoutSudahLogin = view.findViewById<LinearLayout>(R.id.layout_sudah_login)

        val tvNama = view.findViewById<TextView>(R.id.tv_nama_user)
        val tvEmail = view.findViewById<TextView>(R.id.tv_email_user)

        // CEK STATUS LOGIN
        val currentUser = auth.currentUser
        if (currentUser == null) {
            // Jika belum login, tampilkan tombol daftar/login
            layoutBelumLogin.visibility = View.VISIBLE
            layoutSudahLogin.visibility = View.GONE

            view.findViewById<Button>(R.id.btn_ke_login).setOnClickListener {
                startActivity(Intent(requireActivity(), LoginActivity::class.java))
            }
            view.findViewById<Button>(R.id.btn_ke_daftar).setOnClickListener {
                startActivity(Intent(requireActivity(), RegisterActivity::class.java))
            }
        } else {
            // Jika sudah login, tampilkan data profil
            layoutBelumLogin.visibility = View.GONE
            layoutSudahLogin.visibility = View.VISIBLE

            // Ambil data dari Firebase Database
            db.child(currentUser.uid).addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    if (snapshot.exists()) {
                        val nama = snapshot.child("nama").getValue(String::class.java)
                        val email = snapshot.child("email").getValue(String::class.java)

                        tvNama.text = nama ?: "Nama Pengguna"
                        tvEmail.text = email ?: "Email Pengguna"
                    }
                }
                override fun onCancelled(error: DatabaseError) {}
            })

            // Tombol Edit Profile
            view.findViewById<Button>(R.id.btn_edit_profile).setOnClickListener {
                startActivity(Intent(requireActivity(), EditProfileActivity::class.java))
            }

            // Tombol Logout
            view.findViewById<Button>(R.id.btn_logout).setOnClickListener {
                auth.signOut()
                // Refresh halaman profil / kembali ke status belum login
                requireActivity().recreate()
            }
        }
    }
}