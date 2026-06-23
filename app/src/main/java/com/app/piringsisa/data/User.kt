package com.app.piringsisa.data

import com.google.firebase.Timestamp

data class User(
    val uid: String = "",
    val name: String = "",
    val email: String = "",
    val role: String = "user",
    val credit_score: Int = 100,
    val last_daily_claim: String? = null,
    val merchant_id: String? = null,
    val created_at: Timestamp? = null
)