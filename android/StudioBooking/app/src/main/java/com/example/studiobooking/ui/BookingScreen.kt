package com.example.studiobooking.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studiobooking.data.BookingDto
import com.example.studiobooking.data.BookingRequest
import com.example.studiobooking.ui.theme.StudioBookingTheme

@Composable
fun BookingScreen(vm: BookingViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val filter by vm.filter.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(Unit) { vm.pesan.collect { snackbar.showSnackbar(it) } }

    BookingContent(
        state = state, filter = filter, snackbar = snackbar,
        onFilter = vm::pilihFilter, onRetry = { vm.muat() },
        onSimpan = vm::simpan, onHapus = vm::hapus
    )
}

@Composable
fun BookingContent(
    state: BookingUiState,
    filter: String?,
    snackbar: SnackbarHostState,
    onFilter: (String?) -> Unit,
    onRetry: () -> Unit,
    onSimpan: (Int, BookingRequest) -> Unit,
    onHapus: (Int) -> Unit
) {
    var form by remember { mutableStateOf<BookingDto?>(null) }

    Scaffold(snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(Modifier.padding(padding).padding(horizontal = 16.dp).fillMaxSize()) {
            Text("Studio Booking", style = MaterialTheme.typography.headlineSmall)
            Text("Reservasi sesi foto • REST API + Supabase", style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf<Pair<String?, String>>(null to "Semua", "menunggu" to "Menunggu", "selesai" to "Selesai")
                    .forEach { (nilai, label) ->
                        FilterChip(selected = filter == nilai, onClick = { onFilter(nilai) }, label = { Text(label) })
                    }
            }
            Button({ form = BookingDto(nama = "") }, Modifier.fillMaxWidth()) { Text("+ Tambah Booking (POST)") }
            Spacer(Modifier.height(8.dp))

            when (state) {
                BookingUiState.Loading -> Box(Modifier.fillMaxSize(), Alignment.Center) { CircularProgressIndicator() }
                is BookingUiState.Error -> Column(
                    Modifier.fillMaxSize(), Arrangement.Center, Alignment.CenterHorizontally
                ) {
                    Text(state.pesan, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(12.dp))
                    Button(onRetry) { Text("Coba Lagi") }
                }
                is BookingUiState.Success -> if (state.daftar.isEmpty()) {
                    Box(Modifier.fillMaxSize(), Alignment.Center) { Text("Belum ada booking.") }
                } else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.daftar, key = { it.id }) { b -> KartuBooking(b, { form = b }, { onHapus(b.id) }) }
                }
            }
        }
    }

    form?.let { b ->
        FormBooking(b, { form = null }) { r -> onSimpan(b.id, r); form = null }
    }
}

@Composable
private fun KartuBooking(b: BookingDto, onUbah: () -> Unit, onHapus: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp)) {
            Text(b.nama, fontWeight = FontWeight.Bold)
            Text("${b.paket} • ${b.tanggal} ${b.jam}", style = MaterialTheme.typography.bodySmall)
            if (!b.catatan.isNullOrBlank()) Text(b.catatan, style = MaterialTheme.typography.bodySmall)
            Row(verticalAlignment = Alignment.CenterVertically) {
                AssistChip(onClick = {}, label = { Text(b.status) })
                Spacer(Modifier.weight(1f))
                TextButton(onUbah) { Text("Ubah") }
                TextButton(onHapus) { Text("Hapus") }
            }
        }
    }
}

@Composable
private fun FormBooking(b: BookingDto, onTutup: () -> Unit, onSimpan: (BookingRequest) -> Unit) {
    var nama by remember { mutableStateOf(b.nama) }
    var paket by remember { mutableStateOf(b.paket) }
    var tanggal by remember { mutableStateOf(b.tanggal) }
    var jam by remember { mutableStateOf(b.jam) }
    var catatan by remember { mutableStateOf(b.catatan.orEmpty()) }
    var selesai by remember { mutableStateOf(b.status == "selesai") }

    AlertDialog(
        onDismissRequest = onTutup,
        title = { Text(if (b.id == 0) "Booking Baru" else "Ubah Booking #${b.id} (PUT)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedTextField(nama, { nama = it }, label = { Text("Nama pelanggan") }, singleLine = true)
                OutlinedTextField(paket, { paket = it }, label = { Text("Paket (mis. Self Photo)") }, singleLine = true)
                OutlinedTextField(tanggal, { tanggal = it }, label = { Text("Tanggal (2026-12-20)") }, singleLine = true)
                OutlinedTextField(jam, { jam = it }, label = { Text("Jam (10:00)") }, singleLine = true)
                OutlinedTextField(catatan, { catatan = it }, label = { Text("Catatan") })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Sudah selesai", Modifier.weight(1f))
                    Switch(selesai, { selesai = it })
                }
            }
        },
        confirmButton = {
            TextButton({
                onSimpan(BookingRequest(nama.trim(), paket.trim(), tanggal.trim(), jam.trim(),
                    if (selesai) "selesai" else "menunggu", catatan.trim()))
            }) { Text("Simpan") }
        },
        dismissButton = { TextButton(onTutup) { Text("Batal") } }
    )
}

@Preview(showBackground = true)
@Composable
private fun BookingPreview() {
    StudioBookingTheme {
        BookingContent(
            state = BookingUiState.Success(
                listOf(
                    BookingDto(1, "Rina", "Self Photo", "2026-12-20", "10:00", "menunggu", "Bawa properti"),
                    BookingDto(2, "Dimas", "Group Photo", "2026-12-21", "14:30", "selesai")
                )
            ),
            filter = null, snackbar = remember { SnackbarHostState() },
            onFilter = {}, onRetry = {}, onSimpan = { _, _ -> }, onHapus = {}
        )
    }
}
