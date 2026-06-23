package com.app.piringsisa.data

import com.google.firebase.Timestamp

data class Merchant(
    val mid: String = "",
    val owner_uid: String = "",
    val shop_name: String = "",
    val area: String = "",
    val image_url: String = "",
    val is_verified: Boolean = false,
    val created_at: Timestamp? = null,
    val verification_date: Timestamp? = null
)
