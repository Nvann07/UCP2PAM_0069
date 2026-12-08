package com.example.ucp2pam.view.screen


import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.view.Alignment
import androidx.compose.view.Modifier
import androidx.compose.view.platform.LocalContext
import androidx.compose.view.text.font.FontWeight
import androidx.compose.view.unit.dp
import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.view.state.UiState
import com.example.ucp2pam.view.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanDetailScreen(
    vm: HewanViewModel,
    id: Int,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDeleted: () -> Unit
) {
    val detail by vm.detailState.collectAsState()
    val action by vm.actionState.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current

    LaunchedEffect(id) {
        vm.resetAction()
        vm.loadDetail(id)
    }

    LaunchedEffect(action) {
        when (val a = action) {
            is UiState.Success -> {
                Toast.makeText(context, a.data, Toast.LENGTH_SHORT).show()
                vm.resetAction()
                onDeleted()
            }
            is UiState.Error -> {
                Toast.makeText(context, a.message, Toast.LENGTH_LONG).show()
                vm.resetAction()
            }
            else -> Unit
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Data") },
            text = { Text("Data hewan ini akan dihapus permanen. Lanjutkan?") },
            confirmButton = {
                TextButton(onClick = { showDeleteDialog = false; vm.delete(id) }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Hewan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    if (detail is UiState.Success) {
                        IconButton(onClick = onEdit) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                        }
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(Icons.Default.Delete, contentDescription = "Hapus")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when (val s = detail) {
                is UiState.Idle, is UiState.Loading ->
                    CircularProgressIndicator(Modifier.align(Alignment.Center))
                is UiState.Error -> Column(
                    Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(s.message, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { vm.loadDetail(id) }) { Text("Coba Lagi") }
                }
                is UiState.Success -> DetailContent(s.data)
            }
            if (action is UiState.Loading) {
                CircularProgressIndicator(Modifier.align(Alignment.Center))
            }
        }
    }
}

@Composable
private fun DetailContent(h: Hewan) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(h.nama, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        DetailRow("Jenis", h.jenis)
        DetailRow("Tanggal Lahir", h.tanggal_lahir ?: "-")
        DetailRow("Harga", formatRupiah(h.harga))
        DetailRow("Status", h.status)
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Text(value, style = MaterialTheme.typography.bodyLarge)
        HorizontalDivider(Modifier.padding(top = 8.dp))
    }
}
