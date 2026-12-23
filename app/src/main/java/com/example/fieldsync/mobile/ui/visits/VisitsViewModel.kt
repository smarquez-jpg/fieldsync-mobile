package com.example.fieldsync.mobile.ui.visits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.fieldsync.mobile.data.VisitsRepository
import com.example.fieldsync.mobile.data.local.VisitEntity
import com.example.fieldsync.mobile.data.remote.dto.VisitResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VisitsUiState(
    val visits: List<VisitEntity> = emptyList(),
    val pendingCount: Int = 0,
    val isLoading: Boolean = false,
    val error: String? = null,
    val message: String? = null,
)

@HiltViewModel
class VisitsViewModel @Inject constructor(private val repo: VisitsRepository) : ViewModel(){
    private data class Status(val isLoading: Boolean = false, val error: String? = null, val message: String? = null)
    private val status = MutableStateFlow(Status())

    val state: StateFlow<VisitsUiState> =
        combine(repo.observeVisits(), repo.pendingCount(), status) { visits, pending, s ->
            VisitsUiState(visits = visits, pendingCount = pending, isLoading = s.isLoading, error = s.error, message = s.message)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), VisitsUiState(isLoading = true))

    init { refresh() }

    fun refresh() = viewModelScope.launch {
        status.update { it.copy(isLoading = true, error = null) }
        repo.refresh().onFailure { status.update { it.copy(error = it.error) } }
        status.update { it.copy(isLoading = false) }
    }

    fun addVisit(customerName: String, notes: String) = viewModelScope.launch {
        repo.createVisit(customerName, notes)
    }

    fun sync() = viewModelScope.launch {
        status.update { it.copy(isLoading = true, error = null, message = null) }
        repo.sync()
            .onSuccess { o -> status.update { it.copy(message = "Synced — ${o.applied} applied, ${o.conflicts} conflict(s), ${o.rejected} rejected") } }
            .onFailure { e -> status.update { it.copy(error = e.message ?: "Sync failed") } }
        repo.refresh()
        status.update { it.copy(isLoading = false) }
    }

    fun updateVisit(clientId: String, customerName: String, notes: String) = viewModelScope.launch {
        repo.updateVisit(clientId, customerName, notes)
    }

    private fun Throwable.error() = message ?: "Something went wrong"
}