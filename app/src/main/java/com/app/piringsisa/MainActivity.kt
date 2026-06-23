package com.app.piringsisa

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.app.piringsisa.ui.auth.RegisterActivity
import com.app.piringsisa.ui.user.UserDashboardActivity
import com.app.piringsisa.ui.merchant.MerchantDashboardActivity
import com.app.piringsisa.viewmodel.AuthViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        viewModel = ViewModelProvider(this)[AuthViewModel::class.java]

        val etEmail = findViewById<EditText>(R.id.et_login_email)
        val etPassword = findViewById<EditText>(R.id.et_login_password)
        val btnLogin = findViewById<Button>(R.id.btn_login)
        val tvToRegister = findViewById<TextView>(R.id.tv_to_register)
        val progressBar = findViewById<ProgressBar>(R.id.login_progress_bar)

        // 1. Amati Status Loading
        viewModel.isLoading.observe(this) { isLoading ->
            if (isLoading) {
                progressBar.visibility = View.VISIBLE
                btnLogin.isEnabled = false
            } else {
                progressBar.visibility = View.GONE
                btnLogin.isEnabled = true
            }
        }

        // 2. Amati Pesan Eror
        viewModel.errorMessage.observe(this) { message ->
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                viewModel.clearErrorMessage()
            }
        }

        // 3. Amati Data User (Logika Routing Berbasis Role)
        viewModel.userData.observe(this) { user ->
            if (user != null) {
                Toast.makeText(this, "Selamat datang, ${user.name}!", Toast.LENGTH_SHORT).show()

                // Pindah halaman berdasarkan Role yang ditarik dari Firestore
                when (user.role) {
                    "merchant" -> {
                        // JALUR MERCHANT
                        val intent = Intent(this, MerchantDashboardActivity::class.java)
                        startActivity(intent)
                        Toast.makeText(this, "Membuka Halaman Penjual...", Toast.LENGTH_SHORT).show()
                    }
                    else -> {
                        // JALUR USER / PEMBELI (Default)
                        val intent = Intent(this, UserDashboardActivity::class.java)
                        startActivity(intent)
                        Toast.makeText(this, "Membuka Halaman Pembeli...", Toast.LENGTH_SHORT).show()
                    }
                }
                // Catatan: Kode intent di atas sengaja di-comment dulu agar tidak eror
                // sebelum Anda membuat file Dashboard-nya.
            }
        }

        // Tombol Masuk Klik
        btnLogin.setOnClickListener {
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Email dan Password tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            viewModel.login(email, password)
        }

        // Teks Daftar Klik (Pindah ke Layar Register)
        tvToRegister.setOnClickListener {
            val intent = Intent(this, RegisterActivity::class.java)
            startActivity(intent)
        }
    }
}