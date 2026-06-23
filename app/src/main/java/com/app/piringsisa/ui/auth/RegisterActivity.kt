package com.app.piringsisa.ui.auth

import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.app.piringsisa.R
import com.app.piringsisa.data.User
import com.app.piringsisa.viewmodel.AuthViewModel

class RegisterActivity : AppCompatActivity() {

    private lateinit var viewModel: AuthViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_register)

        // Inisialisasi ViewModel
        viewModel = ViewModelProvider(this)[AuthViewModel::class.java]

        // Inisialisasi Komponen UI
        val etName = findViewById<EditText>(R.id.et_name)
        val etEmail = findViewById<EditText>(R.id.et_email)
        val etPassword = findViewById<EditText>(R.id.et_password)
        val rgRole = findViewById<RadioGroup>(R.id.rg_role)
        val btnRegister = findViewById<Button>(R.id.btn_register)
        val progressBar = findViewById<ProgressBar>(R.id.progress_bar)

        // Hubungkan LiveData dari ViewModel ke UI (Observe)
        viewModel.isLoading.observe(this) { isLoading ->
            if (isLoading) {
                progressBar.visibility = View.VISIBLE
                btnRegister.isEnabled = false
            } else {
                progressBar.visibility = View.GONE
                btnRegister.isEnabled = true
            }
        }

        viewModel.errorMessage.observe(this) { message ->
            if (message != null) {
                Toast.makeText(this, message, Toast.LENGTH_LONG).show()
                viewModel.clearErrorMessage() // Bersihkan eror agar tidak muncul lagi saat rotasi layar
            }
        }

        viewModel.isRegisterSuccess.observe(this) { isSuccess ->
            if (isSuccess) {
                Toast.makeText(this, "Registrasi Berhasil! Silakan Login.", Toast.LENGTH_SHORT).show()
                finish() // Menutup layar register dan kembali ke layar sebelumnya (Login)
            }
        }

        // Aksi Tombol Register
        btnRegister.setOnClickListener {
            val name = etName.text.toString().trim()
            val email = etEmail.text.toString().trim()
            val password = etPassword.text.toString().trim()

            // Cek Role terpilih
            val selectedRoleId = rgRole.checkedRadioButtonId
            val role = if (selectedRoleId == R.id.rb_merchant) "merchant" else "user"

            // Validasi Input Sederhana (Mencegah Crash akibat data kosong)
            if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Semua kolom wajib diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.length < 6) {
                Toast.makeText(this, "Password minimal 6 karakter!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Bungkus data ke dalam objek User model
            val userObject = User(
                name = name,
                email = email,
                role = role
            )

            // Kirim data ke ViewModel untuk diproses ke Firebase
            viewModel.register(userObject, password)
        }
    }
}