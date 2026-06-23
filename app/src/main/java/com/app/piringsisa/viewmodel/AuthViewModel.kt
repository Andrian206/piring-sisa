package com.app.piringsisa.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.app.piringsisa.data.AuthRepository
import com.app.piringsisa.data.User

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    // LiveData untuk memantau status loading (True = Loading, False = Selesai)
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    // LiveData untuk menangkap pesan eror
    private val _errorMessage = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> get() = _errorMessage

    // LiveData untuk menyimpan data user yang berhasil login (Dipakai untuk Routing Role)
    private val _userData = MutableLiveData<User?>()
    val userData: LiveData<User?> get() = _userData

    // LiveData penanda register berhasil
    private val _isRegisterSuccess = MutableLiveData<Boolean>()
    val isRegisterSuccess: LiveData<Boolean> get() = _isRegisterSuccess

    // 1. FUNGSI UNTUK REGISTER
    fun register(user: User, password: String) {
        _isLoading.value = true
        _errorMessage.value = null
        _isRegisterSuccess.value = false

        repository.registerUser(
            user = user,
            password = password,
            onSuccess = {
                _isLoading.value = false
                _isRegisterSuccess.value = true
            },
            onFailure = { error ->
                _isLoading.value = false
                _errorMessage.value = error
            }
        )
    }

    // 2. FUNGSI UNTUK LOGIN
    fun login(email: String, password: String) {
        _isLoading.value = true
        _errorMessage.value = null
        _userData.value = null

        repository.loginUser(
            email = email,
            password = password,
            onSuccess = { uid ->
                // Jika login sukses, langsung ambil data profil/role dari Firestore
                getUserProfile(uid)
            },
            onFailure = { error ->
                _isLoading.value = false
                _errorMessage.value = error
            }
        )
    }

    // 3. FUNGSI INTERNAL AMBIL PROFIL & ROLE
    private fun getUserProfile(uid: String) {
        repository.getCurrentUserData(
            uid = uid,
            onSuccess = { user ->
                _isLoading.value = false
                _userData.value = user // Di sini UI akan mendeteksi role user
            },
            onFailure = { error ->
                _isLoading.value = false
                _errorMessage.value = error
            }
        )
    }

    // Fungsi untuk reset error setelah ditampilkan di Toast agar tidak muncul berulang
    fun clearErrorMessage() {
        _errorMessage.value = null
    }
}