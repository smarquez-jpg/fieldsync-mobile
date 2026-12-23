package com.example.fieldsync.mobile.data.remote.dto

import kotlinx.serialization.Serializable
@Serializable
data class SyncItem(
    val clientId: String,
    val baseVersion: Long? = null,
    val customerName: String,
    val notes: String? = null,
    val visitedAt: String,
)

@Serializable
data class SyncRequest(val changes: List<SyncItem>)

@Serializable
data class SyncResult(
    val clientId: String,
    val status: String,
    val id: String? = null,
    val version: Long? = null,
    val server: VisitResponse? = null,
    val reason: String? = null,
)

@Serializable
data class SyncResponse(val results: List<SyncResult>)