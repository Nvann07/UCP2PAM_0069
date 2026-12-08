package com.example.ucp2pam.view.screen


import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.view.Alignment
import androidx.compose.view.Modifier
import androidx.compose.view.platform.LocalContext
import androidx.compose.view.text.input.KeyboardType
import androidx.compose.view.unit.dp
import com.example.ucp2pam.data.model.HewanRequest
import com.example.ucp2pam.view.state.UiState
import com.example.ucp2pam.view.viewmodel.HewanViewModel

private val DATE_REGEX = Regex("""^\d{4}-\d{2}-\d{2}$""")

/** id == null -> mode tambah, id != null -> mode edit. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HewanFormScreen(
    vm: HewanViewModel,
    id: Int?,
    onBack: () -> Unit
) {
    val isEdit = id != null
    val detail by vm.detailState.collectAsState()
    val action by vm.actionState.collectAsState()
    val context = LocalContext.current

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggal by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }
    var formError by remember { mutableStateOf<String?>(null) }

    // Mode edit: ambil data lalu isi form
    LaunchedEffect(id) {
        vm.resetAction()
        if (id != null) vm.loadDetail(id)
    }
    LaunchedEffect(detail) {
        val d = detail
        if (isEdit && d is UiState.Success) {
            nama = d.data.nama
            jenis = d.data.jenis
            tanggal = d.data.tanggal_lahir.orEmpty()
            harga = d.data.harga.toString()
            status = d.data.status
        }
    }

    LaunchedEffect(action) {
        when (val a = action) {
            is UiState.Success -> {
                Toast.makeText(context, a.data, Toast.LENGTH_SHORT).show()
                vm.resetAction()
                onBack()
            }
            is UiState.Error -> {
                formError = a.message
                vm.resetAction()
            }
            else -> Unit
        }
    }

    fun submit() {
        val hargaInt = harga.toIntOrNull()
        formError = when {
            nama.isBlank() -> "Nama hewan wajib diisi"
            jenis.isBlank() -> "Jenis hewan wajib diisi"
            !DATE_REGEX.matches(tanggal.trim()) -> "Format tanggal harus YYYY-MM-DD (contoh 2024-03-15)"
            hargaInt == null || hargaInt <= 0 -> "Harga harus berupa angka lebih dari 0"
            else -> null
        }
        if (formError != null) return
        val req = HewanRequest(nama.trim(), jenis.trim(), tanggal.trim(), hargaInt!!, status)
        if (id == null) vm.create(req) else vm.update(id, req)
    }

    val loading = action is UiState.Loading || (isEdit && detail is UiState.Loading)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Hewan" else "Tambah Hewan") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = nama, onValueChange = { nama = it },
                label = { Text("Nama") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = jenis, onValueChange = { jenis = it },
                label = { Text("Jenis (mis. Sapi, Kambing)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = tanggal, onValueChange = { tanggal = it },
                label = { Text("Tanggal Lahir (YYYY-MM-DD)") }, singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = harga, onValueChange = { harga = it.filter(Char::isDigit) },
                label = { Text("Harga (Rp)") }, singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Text("Status", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("tersedia", "terjual").forEach { option ->
                    FilterChip(
                        selected = status == option,
                        onClick = { status = option },
                        label = { Text(option) }
                    )
                }
            }

            formError?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = { submit() },
                enabled = !loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (loading) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(if (isEdit) "Simpan Perubahan" else "Simpan")
                }
            }
        }
    }
}
