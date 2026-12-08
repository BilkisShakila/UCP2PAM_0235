package com.example.ternakku.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ternakku.R
import com.example.ternakku.data.model.Hewan
import com.example.ternakku.ui.viewmodel.HewanViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    hewanViewModel: HewanViewModel,
    onAddHewan: () -> Unit,
    onEditHewan: (Int) -> Unit,
    onLogout: () -> Unit
) {
    val hewanList by hewanViewModel.filteredHewanList.collectAsState()
    val searchQuery by hewanViewModel.searchQuery.collectAsState()
    val uiState by hewanViewModel.uiState.collectAsState()

    var hewanToDelete by remember { mutableStateOf<Hewan?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        hewanViewModel.fetchAllHewan()
    }

    LaunchedEffect(uiState.actionSuccessMessage, uiState.errorMessage) {
        uiState.actionSuccessMessage?.let {
            snackbarHostState.showSnackbar(it)
            hewanViewModel.clearMessages()
        }
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            hewanViewModel.clearMessages()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.home_title),
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { hewanViewModel.fetchAllHewan() }) {
                        Icon(
                            Icons.Default.Refresh,
                            contentDescription = stringResource(R.string.cd_refresh)
                        )
                    }
                    IconButton(onClick = onLogout) {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = stringResource(R.string.cd_logout)
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddHewan) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = stringResource(R.string.fab_add_hewan)
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { hewanViewModel.onSearchQueryChange(it) },
                placeholder = { Text(stringResource(R.string.placeholder_search_hewan)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { hewanViewModel.onSearchQueryChange("") }) {
                            Icon(
                                Icons.Default.Clear,
                                contentDescription = stringResource(R.string.cd_hapus_pencarian)
                            )
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            if (uiState.isLoading && hewanList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (hewanList.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = if (searchQuery.isBlank()) {
                            stringResource(R.string.empty_hewan_message)
                        } else {
                            stringResource(R.string.empty_search_message, searchQuery)
                        },
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp)
                ) {
                    items(hewanList, key = { it.id }) { hewan ->
                        HewanCardItem(
                            hewan = hewan,
                            onEditClick = { onEditHewan(hewan.id) },
                            onDeleteClick = { hewanToDelete = hewan }
                        )
                    }
                }
            }
        }
    }

    if (hewanToDelete != null) {
        AlertDialog(
            onDismissRequest = { hewanToDelete = null },
            title = { Text(stringResource(R.string.dialog_hapus_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.dialog_hapus_message,
                        hewanToDelete?.nama.orEmpty()
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        hewanToDelete?.let { hewanViewModel.deleteHewan(it.id) }
                        hewanToDelete = null
                    }
                ) {
                    Text(
                        text = stringResource(R.string.btn_hapus),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { hewanToDelete = null }) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        )
    }
}

private fun getAnimalVisual(jenis: String): Pair<String, Color> {
    val lower = jenis.lowercase(Locale.getDefault())
    return when {
        lower.contains("sapi") || lower.contains("lembu") -> "🐄" to Color(0xFFFFF3E0)
        lower.contains("kambing") || lower.contains("domba") -> "🐐" to Color(0xFFE8F5E9)
        lower.contains("ayam") -> "🐓" to Color(0xFFFFEBEE)
        lower.contains("bebek") || lower.contains("itik") -> "🦆" to Color(0xFFE0F7FA)
        lower.contains("kucing") -> "🐈" to Color(0xFFF3E5F5)
        lower.contains("anjing") -> "🐕" to Color(0xFFEFEBE9)
        lower.contains("kelinci") -> "🐇" to Color(0xFFFCE4EC)
        lower.contains("hamster") || lower.contains("hamzter") -> "🐹" to Color(0xFFFFF8E1)
        lower.contains("ikan") || lower.contains("lele") || lower.contains("nila") -> "🐟" to Color(0xFFE3F2FD)
        lower.contains("burung") || lower.contains("merpati") -> "🕊️" to Color(0xFFF1F8E9)
        lower.contains("kuda") -> "🐎" to Color(0xFFEDE7F6)
        lower.contains("beruang") -> "🐻" to Color(0xFFEFEBE9)
        lower.contains("ular") -> "🐍" to Color(0xFFE0F2F1)
        else -> "🐾" to Color(0xFFE8EAF6)
    }
}

@Composable
private fun HewanCardItem(
    hewan: Hewan,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val formatter = remember { NumberFormat.getCurrencyInstance(Locale("in", "ID")) }
    val isTersedia = hewan.status.equals("tersedia", ignoreCase = true)
    val (animalEmoji, avatarBgColor) = remember(hewan.jenis) { getAnimalVisual(hewan.jenis) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(avatarBgColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = animalEmoji,
                        fontSize = 32.sp
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = hewan.nama,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )

                        AssistChip(
                            onClick = {},
                            label = {
                                Text(
                                    stringResource(
                                        if (isTersedia) R.string.status_tersedia else R.string.status_terjual
                                    )
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = if (isTersedia) Color(0xFFDFF5E3) else Color(0xFFFDE2E1),
                                labelColor = if (isTersedia) Color(0xFF1B5E20) else Color(0xFFB71C1C)
                            )
                        )
                    }

                    Text(
                        text = stringResource(R.string.label_jenis_item, hewan.jenis),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = formatter.format(hewan.harga),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    if (!hewan.tanggalLahir.isNullOrBlank()) {
                        Text(
                            text = stringResource(
                                R.string.label_tanggal_lahir,
                                hewan.tanggalLahir.take(10)
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(top = 12.dp, bottom = 4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEditClick) {
                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.btn_edit))
                }
                TextButton(onClick = onDeleteClick) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = stringResource(R.string.btn_hapus),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}