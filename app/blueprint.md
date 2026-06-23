Ini adalah cetak biru (blueprint) teknis paling komprehensif untuk aplikasi **PiringSisa**. Dokumen ini dirancang dengan standar *Software Engineering* yang siap Anda *copy-paste* untuk laporan tugas akhir atau proposal proyek Anda.

Kita akan membedah aplikasi ini dari level arsitektur hingga unit pemrosesan terkecil.

---

### 1. TOOLS & TECH STACK (Teknologi yang Dipakai)
*   **Bahasa Pemrograman:** Kotlin (Android Native).
*   **IDE:** Android Studio.
*   **Arsitektur Kode:** **MVVM** (Model-View-ViewModel) – Sangat direkomendasikan karena rapi dan dinilai tinggi oleh Dosen.
*   **Backend & Database:**
    *   *Firebase Authentication:* Untuk Login/Register.
    *   *Cloud Firestore:* Database NoSQL Real-time.
    *   *Firebase Storage:* Untuk menyimpan foto demo toko/KTP.
*   **Library Tambahan:**
    *   `Coil` atau `Glide`: Untuk memuat gambar dari URL.
    *   `Coroutines`: Untuk proses *asynchronous* (mencegah UI *freeze* saat ambil data dari Firebase).
    *   `Material Design 3`: Untuk komponen UI (Tombol, Card, dll) yang terlihat modern.

---

### 2. DESAIN ARSITEKTUR SISTEM
Sistem menggunakan pendekatan **Serverless (BaaS - Backend as a Service)** dengan pola kontrol berbasis peran (Role-Based Access Control).

*   **View (UI Layer):** Menampilkan data (Fragment/Activity). Tidak ada logika berat di sini.
*   **ViewModel (Logic Layer):** Menyimpan logika penghitung waktu mundur, logika skor kredit, dan filter data.
*   **Repository (Data Layer):** Unit yang bertugas mengirim/mengambil data dari Firestore. Menjamin pemisahan tugas (*Separation of Concerns*).

---

### 3. DESAIN DATABASE MENDETAIL (Firestore NoSQL)

**A. Collection: `users`**
*   `uid` (String, Primary Key): ID dari Firebase Auth.
*   `name` (String): Nama lengkap.
*   `email` (String): Email pengguna.
*   `role` (String): "admin", "user", "merchant".
*   `credit_score` (Integer): Default 100.
*   `last_daily_claim` (String): Format "YYYY-MM-DD" (Untuk recovery skor).
*   `merchant_id` (String): Nullable. Berisi MID jika user tersebut punya toko.

**B. Collection: `merchants`**
*   `mid` (String, Primary Key): ID Unik Toko.
*   `owner_uid` (String, Foreign Key): Terhubung ke `users.uid`.
*   `shop_name` (String): Nama toko.
*   `area` (String): Nama daerah (dropdown).
*   `image_url` (String): Link foto dari Firebase Storage.
*   `is_verified` (Boolean): Default `false`.

**C. Collection: `mystery_bags`**
*   `bag_id` (String, Primary Key)
*   `mid` (String, Foreign Key)
*   `category` (String): Misal "Roti", "Nasi", "Sayur".
*   `price` (Integer): Harga diskon.
*   `stock` (Integer): Jumlah porsi tersisa.
*   `pickup_start` (Timestamp): Kapan bisa mulai diambil.
*   `pickup_end` (Timestamp): Batas akhir pengambilan (Kunci utama penalti).
*   `status` (String): "active" atau "sold_out".

**D. Collection: `bookings`**
*   `booking_id` (String, Primary Key)
*   `bag_id` (String, Foreign Key)
*   `uid` (String, Foreign Key): ID Pembeli.
*   `mid` (String, Foreign Key): ID Toko.
*   `verify_code` (String): "123456".
*   `status` (String): "pending", "success", "expired".
*   `created_at` (Timestamp).

---

### 4. BREAKDOWN UNIT TERKECIL (Input, Proses, Output)

Kita akan memecah aplikasi ini menjadi **6 Modul/Unit** fungsional.

#### Unit 1: Sistem Autentikasi & Routing Role
*   **Fungsi:** Mengatur pendaftaran dan memisahkan tampilan berdasarkan role.
*   **Input:** Email, Password, Pilihan Role (User/Merchant).
*   **Proses:**
    1. Register via Firebase Auth.
    2. Simpan data profil ke koleksi `users`.
    3. Jika login, ambil data `role`.
    4. *Switching:* Jika "admin" -> buka AdminActivity, dst.
*   **Output:** Halaman Utama (*Home Dashboard*) sesuai peran masing-masing.

#### Unit 2: Verifikasi Merchant (Admin Control)
*   **Fungsi:** Gerbang keamanan untuk memastikan toko fiktif tidak bisa berjualan.
*   **Input:** Foto Dokumen, Nama Toko, Area (Dari Merchant). Tombol Approve/Reject (Dari Admin).
*   **Proses:**
    1. Merchant upload foto -> Masuk ke Firebase Storage -> URL disimpan di koleksi `merchants` dengan `is_verified = false`.
    2. Admin membaca daftar merchant `is_verified == false`.
    3. Admin klik "Approve" -> Ubah `is_verified = true` dan beri `merchant_id` pada koleksi `users` milik pendaftar.
*   **Output:** Merchant mendapatkan akses menu "Tambah Mystery Bag".

#### Unit 3: Manajemen Mystery Bag (CRUD Penjual)
*   **Fungsi:** Penjual memposting sisa makanan harian.
*   **Input:** Kategori, Harga, Stok, Waktu Pengambilan (Start & End).
*   **Proses:**
    1. Validasi form (tidak boleh kosong, waktu akhir harus > waktu awal).
    2. Insert ke tabel `mystery_bags`.
*   **Output:** Postingan muncul di *Feed* User berdasarkan filter area.

#### Unit 4: Booking & Concurrency Engine (Sistem Inti Transaksi)
*   **Fungsi:** User memesan tanpa terjadi tabrakan data (rebutan).
*   **Input:** Klik tombol "Booking".
*   **Proses (Menggunakan *Firestore Transaction*):**
    1. Cek `users.credit_score` -> Jika < 95, kembalikan Error (Tombol Disable).
    2. Cek `mystery_bags.stock` -> Jika < 1, kembalikan Error (Habis).
    3. Kurangi `stock` -1.
    4. Generate String 6 digit acak (`(100000..999999).random().toString()`).
    5. Insert ke tabel `bookings` dengan status "pending".
*   **Output:** Layar User menampilkan "Kode Pengambilan: 456789" dan Timer Hitung Mundur.

#### Unit 5: Verifikasi Kode 6-Digit (Sistem Serah Terima)
*   **Fungsi:** Bukti sah serah terima makanan dan uang tunai di lapangan.
*   **Input:** Merchant mengetik 6 digit kode yang ditunjukkan User.
*   **Proses:**
    1. Query ke database `bookings` dimana `mid == id_toko_ini` DAN `verify_code == input_merchant` DAN `status == "pending"`.
    2. Jika data tidak ditemukan -> Tolak.
    3. Jika ditemukan -> Update status `bookings` menjadi "success".
*   **Output:**
    *   HP Merchant: "Transaksi Berhasil".
    *   HP User (Real-time listener Firestore): "Pesanan Selesai. Terima kasih!".

#### Unit 6: Score Penalty & Recovery Engine (The "Lazy Validation" Logic)
*   **Fungsi:** Menghukum user yang "Ghosting" dan memulihkan poin.
*   **Input:** (Tanpa input user. Dipicu secara otomatis saat User membuka aplikasi).
*   **Proses Penalti:**
    1. Query semua `bookings` milik User yang `status == "pending"`.
    2. Cek apakah `Current Server Time > mystery_bags.pickup_end`.
    3. Jika Ya -> Loop data -> Ubah status jadi "expired" -> Kurangi `users.credit_score` -10 per transaksi kedaluwarsa.
*   **Proses Recovery:**
    1. Bandingkan tanggal hari ini (Format YYYY-MM-DD) dengan `last_daily_claim` milik user.
    2. Jika Hari Ini != `last_daily_claim` DAN skor < 100:
    3. Skor +1, dan simpan `last_daily_claim = Hari Ini`.
*   **Output:** Notifikasi/Pop-up bagi User: "Skor Anda berkurang 10 karena gagal mengambil pesanan" ATAU "Selamat, poin harian Anda +1".

---

### 5. ALUR MENDETAIL (Flow Execution per Aktor)

#### A. Alur Admin (Hanya 1 Job)
1. Buka aplikasi -> Login dengan email khusus `admin@piringsisa.com`.
2. Masuk halaman **Verification Queue**.
3. Lihat foto -> Klik "Approve".

#### B. Alur Penjual (Merchant)
1. Buka aplikasi -> Daftar sebagai Merchant.
2. Isi form nama toko, upload foto depan toko -> Status "Menunggu Verifikasi".
3. (Setelah di-Approve Admin) -> Buka Menu **"Tambah Sisa Makanan"**.
4. Isi stok: 3, Harga: Rp 5000, Batas Ambil: 21:00.
5. Pindah ke Menu **"Scanner/Input Kode"**.
6. Pembeli datang -> Merchant ketik `123456` -> Selesai.

#### C. Alur Pembeli (User)
1. Login -> Muncul Dashboard (Home).
2. *Background Task berjalan: Cek apakah ada skor yang harus di-update.*
3. Pilih area "Kuningan". Muncul toko yang punya *Mystery Bag*.
4. Klik toko -> Klik Booking -> Muncul Kode Unik.
5. Berangkat ke toko fisik -> Tunjukkan kode -> Berikan uang tunai -> Selesai.

---

### Kenapa Desain Ini Dijamin Aman untuk MVP (Minimum Viable Product)?
*   **Tidak ada server khusus:** Semua *logic* berada di Firebase dan Android Kotlin, menghemat biaya dan tenaga setup backend (seperti Node.js/PHP).
*   **Anti-Bypass Waktu:** Karena Anda menggunakan **Timestamp Firebase** untuk `pickup_end`, *user* tidak bisa mencurangi *timer* dengan mengubah jam di *Setting* HP mereka.
*   **Modular:** Anda bisa membagi pengerjaan. Minggu pertama fokus Unit 1 & 2. Minggu kedua Unit 3 & 4. Minggu ketiga Unit 5 & 6.

Dengan struktur dokumen ini, Anda sudah memiliki panduan teknis yang sangat rapi untuk dilaporkan di depan Dosen, yang menunjukkan pemahaman tingkat lanjut terhadap proses *Engineering* tanpa terjebak pada kode yang rumit!