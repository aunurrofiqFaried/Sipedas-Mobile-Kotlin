package com.sipedas.app.ui.pimpinan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sipedas.app.data.api.ApiClient
import com.sipedas.app.data.model.JadwalGuruResponse
import com.sipedas.app.data.model.JadwalIndukResponse
import com.sipedas.app.data.model.JadwalKelasResponse
import com.sipedas.app.data.model.PilihanJadwalResponse
import com.sipedas.app.ui.components.BannerLibur
import com.sipedas.app.ui.components.GlassCard
import com.sipedas.app.ui.components.ScreenHeader

private val PADDING_DAFTAR = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp)

@Composable
fun JadwalSekolahScreen(
    onBack: () -> Unit,
    viewModel: MuatViewModel<PilihanJadwalResponse> = viewModel(
        key = "jadwal-pilihan",
        factory = MuatViewModel.pabrik { ApiClient.service.jadwalPilihan() },
    ),
) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(title = "Jadwal Sekolah", onBack = onBack)

        // Tab di dalamnya punya tarik-untuk-segarkan sendiri
        LayarMuat(viewModel, tarik = false) { pilihan -> IsiJadwal(pilihan) }
    }
}

@Composable
private fun IsiJadwal(p: PilihanJadwalResponse) {
    var tab by rememberSaveable { mutableStateOf(0) }
    var hari by rememberSaveable { mutableStateOf<Int?>(null) }
    var kelasId by rememberSaveable { mutableStateOf<Int?>(null) }
    var guruId by rememberSaveable { mutableStateOf<Int?>(null) }

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            listOf("Hari", "Kelas", "Guru").forEachIndexed { i, label ->
                PilihanChip(label, aktif = tab == i) { tab = i }
            }
        }

        when (tab) {
            0 -> TabHari(
                p = p,
                hari = hari ?: p.hariIni,
                onGantiHari = { hari = it },
                onBukaKelas = {
                    kelasId = it
                    tab = 1
                },
            )

            1 -> TabKelas(p, kelasId) { kelasId = it }

            else -> TabGuru(p, guruId) { guruId = it }
        }
    }
}

/* ---------- Tab Hari: semua kelas pada satu hari ---------- */

@Composable
private fun TabHari(
    p: PilihanJadwalResponse,
    hari: Int,
    onGantiHari: (Int) -> Unit,
    onBukaKelas: (Int) -> Unit,
) {
    val viewModel = viewModel<MuatViewModel<JadwalIndukResponse>>(
        key = "jadwal-hari-$hari",
        factory = MuatViewModel.pabrik { ApiClient.service.jadwalHari(hari) },
    )

    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            p.hari.forEach { h ->
                PilihanChip(
                    teks = if (h.hari == p.hariIni) "${h.label} (hari ini)" else h.label,
                    aktif = h.hari == hari,
                ) { onGantiHari(h.hari) }
            }
        }

        LayarMuat(viewModel) { d -> IsiHari(d, onBukaKelas) }
    }
}

@Composable
private fun IsiHari(d: JadwalIndukResponse, onBukaKelas: (Int) -> Unit) {
    var cari by rememberSaveable { mutableStateOf("") }

    val kata = cari.trim()
    val r = d.ringkasan

    val kelas = d.kelas.filter {
        kata.isBlank() ||
                it.nama.contains(kata, ignoreCase = true) ||
                it.jurusan.contains(kata, ignoreCase = true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PADDING_DAFTAR,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (d.libur != null) {
            item { BannerLibur(judul = d.libur, keterangan = "Tidak ada kegiatan belajar mengajar.") }
        } else if (d.jamSekarang != null) {
            item {
                Text(
                    "Sesi berlatar hijau sedang berlangsung (pukul ${d.jamSekarang}).",
                    fontSize = 11.sp,
                    color = PimpinanWarna.Abu400,
                )
            }
        }

        item {
            Bagian("Ringkasan ${d.label}") {
                Row(Modifier.fillMaxWidth()) {
                    AngkaKecil("Kelas", r.kelas, PimpinanWarna.TeksBiru, Modifier.weight(1f))
                    AngkaKecil("Guru", r.guru, PimpinanWarna.TeksHijau, Modifier.weight(1f))
                    AngkaKecil("Sesi", r.sesi, PimpinanWarna.TeksOranye, Modifier.weight(1f))
                    AngkaKecil("Jam", r.jam, PimpinanWarna.TeksBiru, Modifier.weight(1f))
                }
            }
        }

        item {
            OutlinedTextField(
                value = cari,
                onValueChange = { cari = it },
                placeholder = { Text("Cari kelas atau jurusan") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (d.kelas.isEmpty()) {
            item { PesanKosong("Belum ada jadwal pada hari ${d.label}.") }
        }

        items(kelas, key = { it.id }) { k ->
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .clickable { onBukaKelas(k.id) },
                contentPadding = 16.dp,
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(k.nama, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(k.jurusan, fontSize = 12.sp, color = PimpinanWarna.Abu500)
                    }
                    Text("Ketuk untuk jadwal mingguan", fontSize = 10.sp, color = PimpinanWarna.Abu400)
                }

                Spacer(Modifier.height(10.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    k.sesi.forEach { BarisSesiJadwal(it, tampilGuru = true) }
                }
            }
        }

        if (d.piket.isNotEmpty()) {
            item {
                Bagian("Guru piket") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        d.piket.forEach { BarisPiketJadwal(it, tampilHari = false) }
                    }
                }
            }
        }
    }
}

/* ---------- Tab Kelas ---------- */

@Composable
private fun TabKelas(p: PilihanJadwalResponse, kelasId: Int?, onPilih: (Int) -> Unit) {
    var dialog by remember { mutableStateOf(false) }
    val terpilih = p.kelas.firstOrNull { it.id == kelasId }

    Column(Modifier.fillMaxSize()) {
        TombolPemilih(
            label = terpilih?.nama ?: "Pilih kelas",
            keterangan = terpilih?.jurusan,
            onClick = { dialog = true },
        )

        if (terpilih == null) {
            PesanKosong("Pilih kelas untuk melihat jadwal mingguannya.")
        } else {
            IsiKelas(terpilih.id)
        }
    }

    if (dialog) {
        PemilihDialog(
            judul = "Pilih kelas",
            opsi = p.kelas.map { OpsiPilih(it.id, it.nama, it.jurusan) },
            terpilih = kelasId,
            onPilih = {
                onPilih(it)
                dialog = false
            },
            onTutup = { dialog = false },
        )
    }
}

@Composable
private fun IsiKelas(kelasId: Int) {
    val viewModel = viewModel<MuatViewModel<JadwalKelasResponse>>(
        key = "jadwal-kelas-$kelasId",
        factory = MuatViewModel.pabrik { ApiClient.service.jadwalKelas(kelasId) },
    )

    LayarMuat(viewModel) { d ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PADDING_DAFTAR,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                GlassCard(Modifier.fillMaxWidth()) {
                    Text(d.kelas.nama, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(
                        listOfNotNull(d.kelas.jurusan, d.kelas.waliKelas?.let { "Wali: $it" }).joinToString("  ·  "),
                        fontSize = 12.sp,
                        color = PimpinanWarna.Abu500,
                    )

                    Spacer(Modifier.height(12.dp))

                    Row(Modifier.fillMaxWidth()) {
                        AngkaKecil("Sesi", d.ringkasan.sesi, PimpinanWarna.TeksOranye, Modifier.weight(1f))
                        AngkaKecil("Jam/minggu", d.ringkasan.jam, PimpinanWarna.TeksHijau, Modifier.weight(1f))
                        AngkaKecil("Mapel", d.ringkasan.mapel, PimpinanWarna.TeksBiru, Modifier.weight(1f))
                    }
                }
            }

            items(d.hari, key = { it.hari }) { h -> KartuHari(h, tampilGuru = true) }
        }
    }
}

/* ---------- Tab Guru ---------- */

@Composable
private fun TabGuru(p: PilihanJadwalResponse, guruId: Int?, onPilih: (Int) -> Unit) {
    var dialog by remember { mutableStateOf(false) }
    val terpilih = p.guru.firstOrNull { it.id == guruId }

    Column(Modifier.fillMaxSize()) {
        TombolPemilih(
            label = terpilih?.nama ?: "Pilih guru",
            keterangan = terpilih?.nip?.let { "NIP $it" },
            onClick = { dialog = true },
        )

        if (terpilih == null) {
            PesanKosong("Pilih guru untuk melihat jadwal mingguan dan piketnya.")
        } else {
            IsiGuru(terpilih.id)
        }
    }

    if (dialog) {
        PemilihDialog(
            judul = "Pilih guru",
            opsi = p.guru.map { OpsiPilih(it.id, it.nama, it.nip?.let { nip -> "NIP $nip" }) },
            terpilih = guruId,
            onPilih = {
                onPilih(it)
                dialog = false
            },
            onTutup = { dialog = false },
        )
    }
}

@Composable
private fun IsiGuru(guruId: Int) {
    val viewModel = viewModel<MuatViewModel<JadwalGuruResponse>>(
        key = "jadwal-guru-$guruId",
        factory = MuatViewModel.pabrik { ApiClient.service.jadwalGuru(guruId) },
    )

    LayarMuat(viewModel) { d ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PADDING_DAFTAR,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                GlassCard(Modifier.fillMaxWidth()) {
                    Text(d.guru.nama, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    if (d.guru.nip != null) {
                        Text("NIP ${d.guru.nip}", fontSize = 12.sp, color = PimpinanWarna.Abu500)
                    }

                    Spacer(Modifier.height(12.dp))

                    Row(Modifier.fillMaxWidth()) {
                        AngkaKecil("Sesi", d.ringkasan.sesi, PimpinanWarna.TeksOranye, Modifier.weight(1f))
                        AngkaKecil("Jam/minggu", d.ringkasan.jam, PimpinanWarna.TeksHijau, Modifier.weight(1f))
                        AngkaKecil("Mapel", d.ringkasan.mapel, PimpinanWarna.TeksBiru, Modifier.weight(1f))
                    }
                }
            }

            items(d.hari, key = { it.hari }) { h -> KartuHari(h, tampilGuru = false) }

            if (d.piket.isNotEmpty()) {
                item {
                    Bagian("Jadwal piket") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            d.piket.forEach { BarisPiketJadwal(it, tampilHari = true) }
                        }
                    }
                }
            }
        }
    }
}