package com.app.piringsisa.data

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class AuthRepository {

    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // 1. FUNGSI REGISTER
    fun registerUser(user: User, password: String, onSuccess: () -> Unit, onFailure: (String) -> Unit) {
        auth.createUserWithEmailAndPassword(user.email, password)
            .addOnSuccessListener { authResult ->
                val uid = authResult.user?.uid ?: ""
                // Salin data user dengan UID yang didapat dari Firebase Auth
                val newUser = user.copy(
                    uid = uid,
                    created_at = Timestamp.now()
                )

                // Simpan ke Firestore di koleksi 'users' dengan Document ID = UID
                db.collection("users").document(uid).set(newUser)
                    .addOnSuccessListener { onSuccess() }
                    .addOnFailureListener { e -> onFailure(e.message ?: "Gagal simpan data profil") }
            }
            .addOnFailureListener { e -> onFailure(e.message ?: "Gagal registrasi akun") }
    }

    // 2. FUNGSI LOGIN
    fun loginUser(email: String, password: String, onSuccess: (String) -> Unit, onFailure: (String) -> Unit) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { authResult ->
                val uid = authResult.user?.uid ?: ""
                onSuccess(uid) // Kembalikan UID untuk diambil datanya nanti
            }
            .addOnFailureListener { e -> onFailure(e.message ?: "Login gagal, periksa email/password") }
    }

    // 3. FUNGSI AMBIL DATA USER AKTIF (Untuk cek Role saat masuk aplikasi)
    fun getCurrentUserData(uid: String, onSuccess: (User) -> Unit, onFailure: (String) -> Unit) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                val user = document.toObject(User::class.java)
                if (user != null) {
                    onSuccess(user)
                } else {
                    onFailure("Data user tidak ditemukan")
                }
            }
            .addOnFailureListener { e -> onFailure(e.message ?: "Gagal mengambil data user") }
    }
}