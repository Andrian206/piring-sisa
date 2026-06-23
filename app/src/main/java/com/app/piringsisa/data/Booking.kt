package com.app.piringsisa.data

import com.google.firebase.Timestamp

data class Booking(
    val booking_id: String = "",
    val bag_id: String = "",
    val uid: String = "",
    val mid: String = "",
    val verify_code: String = "",
    val status: String = "pending",
    val created_at: Timestamp? = null,
    val completed_at: Timestamp? = null
)