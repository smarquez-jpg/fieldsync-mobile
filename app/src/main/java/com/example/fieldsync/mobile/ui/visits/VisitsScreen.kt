package com.example.fieldsync.mobile.ui.visits

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.fieldsync.mobile.data.local.VisitEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitsScreen(viewModel: VisitsViewModel = hiltViewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showAdd by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<VisitEntity?>(null) }

    LaunchedEffect(state.message, state.error) {
        (state.message ?: state.error)?.let { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(if (state.pendingCount > 0) "Visits (${state.pendingCount} pending)" else "Visits") },
                actions = { TextButton(onClick = { viewModel.sync() }, enabled = !state.isLoading) { Text("Sync") } },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAdd = true }) { Text("+", style = MaterialTheme.typography.headlineSmall) }
        },
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                state.isLoading && state.visits.isEmpty() ->
                    CircularProgressIndicator(Modifier.align(Alignment.Center))

                state.error != null && state.visits.isEmpty() ->
                    Text(state.error!!, Modifier.align(Alignment.Center), color = MaterialTheme.colorScheme.error)

                state.visits.isEmpty() ->
                    Text("No visits yet. Tap + to add one.", Modifier.align(Alignment.Center))

                else -> LazyColumn(Modifier.fillMaxSize()) {
                    items(state.visits, key = { it.clientId }) { v ->
                        ListItem(
                            headlineContent = { Text(v.customerName) },
                            supportingContent = { v.notes?.let { Text(it) } },
                            trailingContent = {
                                when {
                                    v.hasConflict -> Text("⚠ conflict", color = MaterialTheme.colorScheme.error)
                                    v.dirty -> Text("● pending", color = MaterialTheme.colorScheme.primary)
                                    else -> Text("v${v.version}")
                                }
                            },
                            modifier = Modifier.clickable { editing = v },
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }

    if (showAdd) {
        VisitDialog("New visit", "", "", onDismiss = { showAdd = false },
            onConfirm = { n, no -> viewModel.addVisit(n, no); showAdd = false })
    }
    editing?.let { v ->
        VisitDialog("Edit visit", v.customerName, v.notes ?: "", onDismiss = { editing = null },
            onConfirm = { n, no -> viewModel.updateVisit(v.clientId, n, no); editing = null })
    }
}

@Composable
private fun AddVisitDialog(onDismiss: () -> Unit, onConfirm: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "New Visit") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = {name = it}, label = {Text("Customer Name")}, singleLine = true)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = notes, onValueChange = {notes = it}, label = {Text("Notes (optional)")})
            }
        },
        confirmButton = {TextButton(onClick = {if(name.isNotBlank()) onConfirm(name, notes)}) {Text(text = "Save")}},
        dismissButton = {TextButton(onClick = onDismiss){Text(text = "Cancel")} },
    )
}

@Composable
private fun VisitDialog(
    title: String, initialName: String, initialNotes: String,
    onDismiss: () -> Unit, onConfirm: (String, String) -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var notes by remember { mutableStateOf(initialNotes) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(name, { name = it }, label = { Text("Customer name") }, singleLine = true)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(notes, { notes = it }, label = { Text("Notes (optional)") })
            }
        },
        confirmButton = { TextButton(onClick = { if (name.isNotBlank()) onConfirm(name, notes) }) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}