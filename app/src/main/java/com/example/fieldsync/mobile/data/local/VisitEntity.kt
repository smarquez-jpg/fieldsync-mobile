package com.example.fieldsync.mobile.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "visits")
data class VisitEntity (
    @PrimaryKey val clientId: String,
    val serverId: String?,
    val customerName: String,
    val notes: String?,
    val visitedAt: String,
    val version: Long,
    val dirty: Boolean = false,
    val hasConflict: Boolean = false,
    val createdAt: String?,
    val updatedAt: String?,
)