package com.app.piringsisa.data

import com.google.firebase.Timestamp

data class MysteryBag(
    val bag_id: String = "",
    val mid: String = "",
    val category: String = "",
    val price: Int = 0,
    val stock: Int = 0,
    val status: String = "active",
    val pickup_start: Timestamp? = null,
    val pickup_end: Timestamp? = null,
    val created_at: Timestamp? = null,
    val updated_at: Timestamp? = null
)