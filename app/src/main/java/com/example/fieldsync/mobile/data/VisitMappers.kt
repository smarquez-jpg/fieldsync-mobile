package com.example.fieldsync.mobile.data

import com.example.fieldsync.mobile.data.local.VisitEntity
import com.example.fieldsync.mobile.data.remote.dto.VisitResponse

fun VisitResponse.toEntity() = VisitEntity(
    clientId = clientId,
    serverId = id,
    customerName = customerName,
    notes = notes,
    visitedAt = visitedAt,
    version = version,
    createdAt = createdAt,
    updatedAt = updatedAt,
)