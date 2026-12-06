package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentRequestDao {

    @Query("SELECT * FROM payment_requests ORDER BY CASE WHEN status = 'PENDING' THEN 0 WHEN status = 'APPROVED' THEN 1 ELSE 2 END, createdAtMillis DESC, id DESC")
    fun observeAllPaymentRequests(): Flow<List<PaymentRequestEntity>>

    @Query("SELECT * FROM payment_requests WHERE postId = :postId ORDER BY createdAtMillis DESC, id DESC LIMIT 1")
    fun observeLatestForPost(postId: Long): Flow<PaymentRequestEntity?>

    @Query("SELECT EXISTS(SELECT 1 FROM payment_requests WHERE UPPER(mpesaCode) = UPPER(:mpesaCode))")
    suspend fun existsByMpesaCode(mpesaCode: String): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentRequest(request: PaymentRequestEntity): Long

    @Query("UPDATE payment_requests SET status = 'APPROVED' WHERE id = :requestId")
    suspend fun markApproved(requestId: Long)

    @Query("UPDATE payment_requests SET status = 'REJECTED' WHERE id = :requestId")
    suspend fun markRejected(requestId: Long)

    @Query("DELETE FROM payment_requests WHERE id = :requestId")
    suspend fun deleteById(requestId: Long)
}
