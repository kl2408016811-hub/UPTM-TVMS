package com.example.uptmtvms

data class User(
    var uid: String? = null,
    var name: String? = null,
    var email: String? = null,
    var role: String? = null,        // "admin" atau "student"
    var studentId: String? = null,    // untuk student
    var phone: String? = null,
    var profileImage: String? = null,
    var createdAt: com.google.firebase.Timestamp? = null
)