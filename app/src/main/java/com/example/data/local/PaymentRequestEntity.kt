package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "payment_requests")
data class PaymentRequestEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val postId: Long,
    val payerName: String,
    val mpesaCode: String,
    val payerPhone: String,
    val postTitle: String,
    val postTown: String,
    val posterName: String,
    val amountKsh: Int = 50,
    val status: String = STATUS_PENDING,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    companion object {
        const val STATUS_PENDING = "PENDING"
        const val STATUS_APPROVED = "APPROVED"
        const val STATUS_REJECTED = "REJECTED"
    }
}
