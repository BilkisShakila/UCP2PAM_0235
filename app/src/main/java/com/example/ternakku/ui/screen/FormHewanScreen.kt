package com.example.ternakku.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.ternakku.R
import com.example.ternakku.ui.viewmodel.HewanViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormHewanScreen(
    hewanId: Int?,
    viewModel: HewanViewModel,
    onNavigateBack: () -> Unit
) {
    val isEditMode = hewanId != null && hewanId > 0
    val uiState by viewModel.uiState.collectAsState()

    var nama by remember { mutableStateOf("") }
    var jenis by remember { mutableStateOf("") }
    var tanggalLahir by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("tersedia") }
    var isInitialized by remember { mutableStateOf(false) }

    var showDatePicker by remember { mutableStateOf(false) }

    val maxDateMillis = remember {
        val localCal = Calendar.getInstance()
        Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                localCal.get(Calendar.YEAR),
                localCal.get(Calendar.MONTH),
                localCal.get(Calendar.DAY_OF_MONTH),
                23, 59, 59
            )
        }.timeInMillis
    }

    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis <= maxDateMillis
            }

            override fun isSelectableYear(year: Int): Boolean {
                return year <= Calendar.getInstance().get(Calendar.YEAR)
            }
        }
    )

    LaunchedEffect(hewanId) {
        if (isEditMode) {
            viewModel.fetchHewanById(hewanId!!)
        }
    }

    LaunchedEffect(uiState.selectedHewan) {
        if (isEditMode && uiState.selectedHewan != null && !isInitialized) {
            val h = uiState.selectedHewan!!
            nama = h.nama
            jenis = h.jenis
            tanggalLahir = h.tanggalLahir?.take(10) ?: ""
            harga = h.harga.toString()
            status = h.status
            isInitialized = true
        }
    }

    LaunchedEffect(uiState.actionSuccessMessage) {
        if (uiState.actionSuccessMessage != null) {
            viewModel.clearMessages()
            onNavigateBack()
        }
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
                                timeZone = TimeZone.getTimeZone("UTC")
                            }
                            tanggalLahir = formatter.format(Date(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.btn_pilih))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (isEditMode) R.string.form_title_edit else R.string.form_title_tambah
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.clearMessages()
                        onNavigateBack()
                    }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_kembali)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            OutlinedTextField(
                value = nama,
                onValueChange = { input ->
                    val filtered = input.filter { it.isLetter() || it.isWhitespace() }
                    if (filtered.length <= 50) nama = filtered
                },
                label = { Text(stringResource(R.string.label_nama_hewan)) },
                supportingText = {
                    Text(stringResource(R.string.supporting_nama_hewan, nama.trim().length))
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = jenis,
                onValueChange = { input ->
                    val filtered = input.filter { it.isLetter() || it.isWhitespace() }
                    if (filtered.length <= 30) jenis = filtered
                },
                label = { Text(stringResource(R.string.label_jenis_hewan)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = tanggalLahir,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.label_tanggal_lahir_form)) },
                    placeholder = { Text(stringResource(R.string.placeholder_tanggal_lahir)) },
                    trailingIcon = {
                        Row {
                            if (tanggalLahir.isNotEmpty()) {
                                IconButton(onClick = { tanggalLahir = "" }) {
                                    Icon(
                                        Icons.Default.Clear,
                                        contentDescription = stringResource(R.string.cd_hapus_tanggal)
                                    )
                                }
                            }
                            IconButton(onClick = { showDatePicker = true }) {
                                Icon(
                                    Icons.Default.CalendarToday,
                                    contentDescription = stringResource(R.string.cd_pilih_tanggal)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .padding(end = if (tanggalLahir.isNotEmpty()) 96.dp else 48.dp)
                        .clickable { showDatePicker = true }
                )
            }

            OutlinedTextField(
                value = harga,
                onValueChange = { input ->
                    val digitsOnly = input.filter { it.isDigit() }
                    if (digitsOnly.length <= 10) {
                        harga = digitsOnly.trimStart('0')
                    }
                },
                label = { Text(stringResource(R.string.label_harga_hewan)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = stringResource(R.string.label_status_ketersediaan),
                style = MaterialTheme.typography.labelLarge
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                FilterChip(
                    selected = status == "tersedia",
                    onClick = { status = "tersedia" },
                    label = { Text(stringResource(R.string.chip_tersedia)) }
                )
                FilterChip(
                    selected = status == "terjual",
                    onClick = { status = "terjual" },
                    label = { Text(stringResource(R.string.chip_terjual)) }
                )
            }

            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage!!,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (isEditMode) {
                        viewModel.updateHewan(hewanId!!, nama, jenis, tanggalLahir, harga, status)
                    } else {
                        viewModel.createHewan(nama, jenis, tanggalLahir, harga, status)
                    }
                },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        stringResource(
                            if (isEditMode) R.string.btn_simpan_perubahan else R.string.btn_simpan_data
                        )
                    )
                }
            }
        }
    }
}