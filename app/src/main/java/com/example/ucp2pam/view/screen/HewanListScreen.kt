package com.example.ucp2pam.view.screen


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.view.Alignment
import androidx.compose.view.Modifier
import androidx.compose.view.text.font.FontWeight
import androidx.compose.view.unit.dp
import com.example.ucp2pam.data.model.Hewan
import com.example.ucp2pam.view.state.UiState
import com.example.ucp2pam.view.viewmodel.AuthViewModel
import com.example.ucp2pam.view.viewmodel.HewanViewModel
import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(value: Int): String =
    NumberFormat.getCurrencyInstance(Locale("in", "ID")).apply { maximumFractionDigits = 0 }.format(value)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanListScreen(
    vm: HewanViewModel,
    authVm: AuthViewModel,
    onAdd: () -> Unit,
    onDetail: (Int) -> Unit,
    onLogout: () -> Unit,
    onUnauthorized: () -> Unit
) {
    val state by vm.listState.collectAsState()
    val query by vm.query.collectAsState()
    val username by authVm.username.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.loadAll() }

    // Token kedaluwarsa / tidak valid -> kembali ke login
    LaunchedEffect(state) {
        val s = state
        if (s is UiState.Error && (s.code == 401 || s.code == 403)) onUnauthorized()
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Logout") },
            text = { Text("Yakin ingin keluar dari akun?") },
            confirmButton = {
                TextButton(onClick = { showLogoutDialog = false; onLogout() }) { Text("Ya") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Batal") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Katalog Ternak", fontWeight = FontWeight.Bold)
                        if (!username.isNullOrEmpty()) {
                            Text("Halo, $username", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = "Tambah hewan")
            }
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = vm::onQueryChange,
                placeholder = { Text("Cari nama atau jenis hewan") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { vm.onQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            when (val s = state) {
                is UiState.Idle, is UiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator()
                }
                is UiState.Error -> Column(
                    Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(s.message, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { vm.loadAll() }) { Text("Coba Lagi") }
                }
                is UiState.Success -> {
                    if (s.data.isEmpty()) {
                        Box(Modifier.fillMaxSize(), Alignment.Center) {
                            Text(if (query.isBlank()) "Belum ada data hewan" else "Hewan tidak ditemukan")
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(s.data, key = { it.id }) { hewan ->
                                HewanCard(hewan) { onDetail(hewan.id) }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HewanCard(hewan: Hewan, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(hewan.nama, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(hewan.jenis, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(4.dp))
                Text(formatRupiah(hewan.harga), style = MaterialTheme.typography.bodyLarge)
            }
            AssistChip(onClick = onClick, label = { Text(hewan.status) })
        }
    }
}
