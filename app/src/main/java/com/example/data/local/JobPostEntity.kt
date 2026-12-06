package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "job_posts")
data class JobPostEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val postType: String,
    val posterName: String,
    val jobTitle: String,
    val town: String,
    val priceKsh: Int,
    val phoneNumber: String,
    val description: String,
    val photoPath: String? = null,
    val isTaken: Boolean = false,
    val isPhoneUnlocked: Boolean = false,
    val mpesaCode: String? = null,
    val isMine: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)
