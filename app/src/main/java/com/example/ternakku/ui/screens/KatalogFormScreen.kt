package com.example.ternakku.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.data.model.HewanDto
import com.example.ternakku.data.repository.Resource
import com.example.ternakku.ui.components.ErrorStateView
import com.example.ternakku.ui.components.LoadingStateView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

private val COMMON_JENIS_OPTIONS = listOf("Sapi", "Kambing", "Domba", "Kerbau", "Ayam")

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun KatalogFormScreen(
    hewanId: Int?,
    detailState: Resource<HewanDto>,
    isSubmitting: Boolean,
    formError: String?,
    onLoadDetail: (Int) -> Unit,
    onSubmit: (
        nama: String,
        jenis: String,
        tanggalLahir: String,
        hargaText: String,
        status: String
    ) -> Unit,
    onNavigateBack: () -> Unit,
    onClearError: () -> Unit
) {
    val isEditMode = hewanId != null

    var nama by rememberSaveable { mutableStateOf("") }
    var jenis by rememberSaveable { mutableStateOf("") }
    var harga by rememberSaveable { mutableStateOf("") }
    var tanggalLahir by rememberSaveable { mutableStateOf("") }
    var status by rememberSaveable { mutableStateOf("tersedia") }
    var isInitialized by rememberSaveable { mutableStateOf(!isEditMode) }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(hewanId) {
        onClearError()
        if (hewanId != null) {
            onLoadDetail(hewanId)
        }
    }

    LaunchedEffect(detailState) {
        if (isEditMode && !isInitialized && detailState is Resource.Success) {
            val hewan = detailState.data
            nama = hewan.nama
            jenis = hewan.jenis
            harga = hewan.harga.toString()
            tanggalLahir = hewan.tanggalLahir.orEmpty()
            status = if (hewan.status.equals("terjual", ignoreCase = true)) {
                "terjual"
            } else {
                "tersedia"
            }
            isInitialized = true
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            tanggalLahir = formatUtcMillisToIsoDate(selectedMillis)
                            if (formError != null) onClearError()
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(if (isEditMode) "Ubah Data Ternak" else "Tambah Ternak")
                },
                navigationIcon = {
                    IconButton(
                        onClick = onNavigateBack,
                        enabled = !isSubmitting,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = "Kembali"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isEditMode && !isInitialized) {
                when (detailState) {
                    is Resource.Loading -> {
                        LoadingStateView(message = "Memuat data untuk diubah...")
                    }
                    is Resource.Error -> {
                        ErrorStateView(
                            message = detailState.message,
                            onRetry = { hewanId?.let(onLoadDetail) }
                        )
                    }
                    is Resource.Success -> Unit
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            OutlinedTextField(
                                value = nama,
                                onValueChange = {
                                    nama = it
                                    if (formError != null) onClearError()
                                },
                                label = { Text("Nama Hewan") },
                                placeholder = { Text("Contoh: Sapi Limousin A1") },
                                singleLine = true,
                                enabled = !isSubmitting,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = jenis,
                                    onValueChange = {
                                        jenis = it
                                        if (formError != null) onClearError()
                                    },
                                    label = { Text("Jenis Hewan") },
                                    placeholder = { Text("Contoh: Sapi, Kambing, Domba") },
                                    singleLine = true,
                                    enabled = !isSubmitting,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    COMMON_JENIS_OPTIONS.forEach { option ->
                                        FilterChip(
                                            selected = jenis.equals(option, ignoreCase = true),
                                            onClick = {
                                                jenis = option
                                                if (formError != null) onClearError()
                                            },
                                            enabled = !isSubmitting,
                                            label = { Text(option) }
                                        )
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = harga,
                                onValueChange = { newValue ->
                                    val digitsOnly = newValue.filter { it.isDigit() }
                                    harga = digitsOnly
                                    if (formError != null) onClearError()
                                },
                                label = { Text("Harga (Rp)") },
                                placeholder = { Text("Contoh: 25000000") },
                                prefix = { Text("Rp ") },
                                singleLine = true,
                                enabled = !isSubmitting,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Next
                                ),
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = tanggalLahir,
                                onValueChange = {
                                    tanggalLahir = it
                                    if (formError != null) onClearError()
                                },
                                label = { Text("Tanggal Lahir (Opsional)") },
                                placeholder = { Text("YYYY-MM-DD") },
                                supportingText = { Text("Format YYYY-MM-DD atau pilih dari kalender.") },
                                trailingIcon = {
                                    Row {
                                        if (tanggalLahir.isNotEmpty()) {
                                            IconButton(
                                                onClick = { tanggalLahir = "" },
                                                enabled = !isSubmitting,
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Close,
                                                    contentDescription = "Hapus tanggal lahir"
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = { showDatePicker = true },
                                            enabled = !isSubmitting,
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.CalendarToday,
                                                contentDescription = "Pilih tanggal lahir"
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                enabled = !isSubmitting,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                modifier = Modifier.fillMaxWidth()
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Status Penjualan",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    FilterChip(
                                        selected = status == "tersedia",
                                        onClick = { status = "tersedia" },
                                        enabled = !isSubmitting,
                                        label = { Text("Tersedia") }
                                    )
                                    FilterChip(
                                        selected = status == "terjual",
                                        onClick = { status = "terjual" },
                                        enabled = !isSubmitting,
                                        label = { Text("Terjual") }
                                    )
                                }
                            }

                            AnimatedVisibility(visible = formError != null) {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = formError.orEmpty(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = {
                                    onSubmit(nama, jenis, tanggalLahir, harga, status)
                                },
                                enabled = !isSubmitting,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                            ) {
                                if (isSubmitting) {
                                    CircularProgressIndicator(
                                        color = MaterialTheme.colorScheme.onPrimary,
                                        strokeWidth = 2.dp,
                                        modifier = Modifier.size(20.dp)
                                    )
                                } else {
                                    Text(
                                        text = if (isEditMode) {
                                            "Simpan Perubahan"
                                        } else {
                                            "Simpan Ternak"
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatUtcMillisToIsoDate(millis: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }
    return formatter.format(Date(millis))
}
