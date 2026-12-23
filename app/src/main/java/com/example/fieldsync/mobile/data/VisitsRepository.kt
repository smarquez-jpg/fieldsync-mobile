package com.example.fieldsync.mobile.data

import com.example.fieldsync.mobile.data.local.VisitDao
import com.example.fieldsync.mobile.data.local.VisitEntity
import com.example.fieldsync.mobile.data.remote.FieldSyncApi
import com.example.fieldsync.mobile.data.remote.dto.CreateVisitRequest
import com.example.fieldsync.mobile.data.remote.dto.SyncItem
import com.example.fieldsync.mobile.data.remote.dto.SyncRequest
import com.example.fieldsync.mobile.data.remote.dto.VisitResponse
import kotlinx.coroutines.flow.Flow
import java.time.Instant
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

data class SyncOutcome(val applied: Int = 0, val conflicts: Int = 0, val rejected: Int = 0)

@Singleton
class VisitsRepository @Inject constructor(private val api: FieldSyncApi, private val dao: VisitDao) {
    suspend fun getVisits(): Result<List<VisitResponse>> =
        runCatching { api.getVisits().content }

    fun observeVisits(): Flow<List<VisitEntity>> = dao.observeAll()

    fun pendingCount(): Flow<Int> = dao.pendingCount()
    suspend fun refresh(): Result<Unit> = runCatching {
        val remote = api.getVisits().content
        val dirtyIds = dao.dirtyVisits().map { it.clientId }.toSet()
        dao.upsertAll(remote.filter { it.clientId !in dirtyIds }.map { it.toEntity() })
    }

    suspend fun createVisit(customerName: String, notes: String?): Result<Unit> = runCatching {
        val now = Instant.now().toString()
        dao.upsert(
            VisitEntity(
                clientId = UUID.randomUUID().toString(),
                serverId = null,          // not on the server yet
                customerName = customerName,
                notes = notes?.ifBlank { null },
                visitedAt = now,
                version = 0,
                dirty = true,             // flagged for the next sync
                hasConflict = false,
                createdAt = now,
                updatedAt = now,
            )
        )
    }

    suspend fun sync(): Result<SyncOutcome> = runCatching {
        val dirty = dao.dirtyVisits()
        if (dirty.isEmpty()) return@runCatching SyncOutcome()

        val response = api.sync(
            SyncRequest(
                changes = dirty.map { v ->
                    SyncItem(
                        clientId = v.clientId,
                        baseVersion = if (v.serverId == null) null else v.version, // null = create
                        customerName = v.customerName,
                        notes = v.notes,
                        visitedAt = v.visitedAt,
                    )
                }
            )
        )

        var applied = 0; var conflicts = 0; var rejected = 0
        for (r in response.results) {
            val local = dao.findByClientId(r.clientId) ?: continue
            when (r.status) {
                "APPLIED" -> {
                    dao.upsert(local.copy(
                        serverId = r.id ?: local.serverId,
                        version = r.version ?: local.version,
                        dirty = false,
                        hasConflict = false,
                    ))
                    applied++
                }
                "CONFLICT" -> {
                    // Surface it, keep the user's edit, and adopt the server's version
                    // so a deliberate re-sync pushes their change (local-wins-on-retry).
                    dao.upsert(local.copy(
                        serverId = r.server?.id ?: local.serverId,
                        version = r.server?.version ?: r.version ?: local.version,
                        hasConflict = true,   // stays dirty
                    ))
                    conflicts++
                }
                "REJECTED" -> {
                    dao.upsert(local.copy(hasConflict = true)) // flag; stays dirty to fix
                    rejected++
                }
            }
        }
        SyncOutcome(applied, conflicts, rejected)
    }

    suspend fun updateVisit(clientId: String, customerName: String, notes: String?): Result<Unit> = runCatching {
        val existing = dao.findByClientId(clientId) ?: return@runCatching
        dao.upsert(existing.copy(
            customerName = customerName,
            notes = notes?.ifBlank { null },
            dirty = true, // flag for next sync; keeps its version as baseVersion
            updatedAt = java.time.Instant.now().toString(),
        ))
    }
}