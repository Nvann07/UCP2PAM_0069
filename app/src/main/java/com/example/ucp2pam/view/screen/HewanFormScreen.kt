package com.example.ucp2pam.view.screen

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ucp2pam.data.model.HewanRequest
import com.example.ucp2pam.view.state.UiState
import com.example.ucp2pam.view.viewmodel.HewanViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone


private val JENIS_OPTIONS = listOf("Ayam", "Kambing", "Burung", "Bebek", "Kuda", "Sapi")

private const val ISO_PATTERN = "yyyy-MM-dd"


private fun isoFormat() = SimpleDateFormat(ISO_PATTERN, Locale.US).apply {
    timeZone = TimeZone.getTimeZone("UTC")
}

private fun isoToMillis(iso: String): Long? =
    try { isoFormat().parse(iso)?.time } catch (e: Exception) { null }

private fun millisToIso(millis: Long): String = isoFormat().format(Date(millis))


private fun isoToDisplay(iso: String): String {
    val millis = isoToMillis(iso) ?: return iso
    return SimpleDateFormat("d MMMM yyyy", Locale("id", "ID")).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }.format(Date(millis))
}

private fun todayIso(): String = SimpleDateFormat(ISO_PATTERN, Locale.US).format(Date())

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
    var tanggal by remember { mutableStateOf("") } // format yyyy-MM-dd (dikirim ke backend)
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }
    var formError by remember { mutableStateOf<String?>(null) }

    var jenisExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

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
            tanggal = d.data.tanggal_lahir.orEmpty().take(10)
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
            jenis.isBlank() -> "Pilih jenis hewan"
            tanggal.isBlank() -> "Pilih tanggal lahir"
            tanggal > todayIso() -> "Tanggal lahir tidak boleh di masa depan"
            hargaInt == null || hargaInt <= 0 -> "Harga harus berupa angka lebih dari 0"
            else -> null
        }
        if (formError != null) return
        val req = HewanRequest(nama.trim(), jenis.trim(), tanggal, hargaInt!!, status)
        if (id == null) vm.create(req) else vm.update(id, req)
    }

    // ===== Dialog kalender =====
    if (showDatePicker) {
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        // State dibuat saat dialog dibuka, supaya tanggal awal selalu sesuai nilai terbaru
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = isoToMillis(tanggal),
            yearRange = 1990..currentYear
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { tanggal = millisToIso(it) }
                    showDatePicker = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Batal") }
            }
        ) {
            DatePicker(state = pickerState)
        }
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

            // ===== Dropdown jenis =====
            Box {
                OutlinedTextField(
                    value = jenis,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Jenis") },
                    placeholder = { Text("Pilih jenis hewan") },
                    trailingIcon = {
                        Icon(Icons.Default.ArrowDropDown, contentDescription = "Pilih jenis")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                // Lapisan transparan: seluruh kolom bisa diketuk untuk membuka menu
                Box(
                    Modifier
                        .matchParentSize()
                        .clickable { jenisExpanded = true }
                )
                DropdownMenu(
                    expanded = jenisExpanded,
                    onDismissRequest = { jenisExpanded = false }
                ) {
                    JENIS_OPTIONS.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                jenis = option
                                jenisExpanded = false
                            }
                        )
                    }
                }
            }

            // ===== Pemilih tanggal =====
            Box {
                OutlinedTextField(
                    value = if (tanggal.isBlank()) "" else isoToDisplay(tanggal),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tanggal Lahir") },
                    placeholder = { Text("Pilih tanggal") },
                    trailingIcon = {
                        Icon(Icons.Default.DateRange, contentDescription = "Buka kalender")
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    Modifier
                        .matchParentSize()
                        .clickable { showDatePicker = true }
                )
            }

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