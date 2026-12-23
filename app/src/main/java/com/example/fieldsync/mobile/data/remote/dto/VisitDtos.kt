package com.example.fieldsync.mobile.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class VisitResponse(
    val id: String,
    val clientId: String,
    val customerName: String,
    val notes: String? = null,
    val visitedAt: String,
    val version: Long,
    val createdAt: String? = null,
    val updatedAt: String? = null,
)

@Serializable
data class CreateVisitRequest(
    val clientId: String,
    val customerName: String,
    val notes: String? = null,
    val visitedAt: String,
)

@Serializable
data class PageResponse<T>(val content: List<T>)