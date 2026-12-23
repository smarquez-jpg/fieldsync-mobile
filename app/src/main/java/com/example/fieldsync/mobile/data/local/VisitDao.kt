package com.example.fieldsync.mobile.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface VisitDao {
    @Query("SELECT * FROM visits ORDER BY visitedAt DESC")
    fun observeAll(): Flow<List<VisitEntity>>

    @Upsert
    suspend fun upsertAll(visits: List<VisitEntity>)

    @Upsert
    suspend fun upsert(visit: VisitEntity)

    @Query("SELECT * FROM visits WHERE dirty = 1")
    suspend fun dirtyVisits(): List<VisitEntity>

    @Query("SELECT COUNT(*) FROM visits WHERE dirty = 1")
    fun pendingCount(): Flow<Int>

    @Query("SELECT * FROM visits WHERE clientId = :clientId")
    suspend fun findByClientId(clientId: String): VisitEntity?
}