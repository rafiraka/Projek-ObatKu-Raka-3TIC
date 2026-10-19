package com.example.projek_rafiraka.Message

data class MessageModel(
    val senderName: String, // Nama Obat (misal: Aspirin 100mg)
    val messageText: String, // Jam & Instruksi (misal: 8:00 AM - After breakfast)
    val avatarUrl: String    // URL/Gambar Obat
)