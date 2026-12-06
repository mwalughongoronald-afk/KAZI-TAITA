package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface JobPostDao {

    @Query("SELECT * FROM job_posts ORDER BY createdAtMillis DESC, id DESC")
    fun observeAllPosts(): Flow<List<JobPostEntity>>

    @Query("SELECT * FROM job_posts WHERE id = :id LIMIT 1")
    fun observePostById(id: Long): Flow<JobPostEntity?>

    @Query("SELECT * FROM job_posts WHERE id = :id LIMIT 1")
    suspend fun getPostById(id: Long): JobPostEntity?

    @Query("SELECT COUNT(*) FROM job_posts")
    suspend fun countPosts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: JobPostEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(posts: List<JobPostEntity>)

    @Query("UPDATE job_posts SET isPhoneUnlocked = 1, mpesaCode = :mpesaCode WHERE id = :id")
    suspend fun markPhoneUnlocked(id: Long, mpesaCode: String)

    @Query("UPDATE job_posts SET isTaken = :isTaken WHERE id = :id")
    suspend fun updateTakenStatus(id: Long, isTaken: Boolean)

    @Query("DELETE FROM job_posts WHERE id = :id")
    suspend fun deleteById(id: Long)
}
