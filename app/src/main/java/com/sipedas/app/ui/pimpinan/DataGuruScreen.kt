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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sipedas.app.data.api.ApiClient
import com.sipedas.app.data.model.DataGuruResponse
import com.sipedas.app.data.model.GuruBaris
import com.sipedas.app.data.model.RingkasanDataGuru
import com.sipedas.app.ui.components.GlassCard
import com.sipedas.app.ui.components.ScreenHeader

@Composable
fun DataGuruScreen(
    onBack: () -> Unit,
    onBukaGuru: (Int) -> Unit,
    viewModel: MuatViewModel<DataGuruResponse> = viewModel(
        key = "data-guru",
        factory = MuatViewModel.pabrik { ApiClient.service.dataGuru() },
    ),
) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(title = "Data Guru", onBack = onBack)

        LayarMuat(viewModel) { data -> IsiDataGuru(data, onBukaGuru) }
    }
}

@Composable
private fun IsiDataGuru(data: DataGuruResponse, onBukaGuru: (Int) -> Unit) {
    var cari by rememberSaveable { mutableStateOf("") }
    var saring by rememberSaveable { mutableStateOf("semua") }

    val kata = cari.trim()

    val tampil = data.guru.filter { g ->
        val cocokFilter = when (saring) {
            "mengajar" -> g.jamPerMinggu > 0
            "wali" -> g.waliKelas.isNotEmpty()
            "piket" -> g.piket.isNotEmpty()
            else -> true
        }

        cocokFilter && (
                kata.isBlank() ||
                        g.nama.contains(kata, ignoreCase = true) ||
                        g.nip?.contains(kata) == true
                )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { RingkasanGuruKartu(data.ringkasan) }

        item {
            Bagian("Guru (${tampil.size})") {
                OutlinedTextField(
                    value = cari,
                    onValueChange = { cari = it },
                    placeholder = { Text("Cari nama atau NIP") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(10.dp))

                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    listOf(
                        "semua" to "Semua",
                        "mengajar" to "Mengajar (${data.ringkasan.mengajar})",
                        "wali" to "Wali kelas (${data.ringkasan.waliKelas})",
                        "piket" to "Piket (${data.ringkasan.piket})",
                    ).forEach { (kode, label) ->
                        PilihanChip(label, aktif = saring == kode) { saring = kode }
                    }
                }
            }
        }

        if (tampil.isEmpty()) {
            item {
                Text(
                    "Tidak ada guru yang cocok.",
                    fontSize = 13.sp,
                    color = PimpinanWarna.Abu400,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
        }

        items(tampil, key = { it.id }) { g ->
            BarisGuruData(g) { onBukaGuru(g.id) }
        }
    }
}

@Composable
private fun RingkasanGuruKartu(r: RingkasanDataGuru) {
    GlassCard(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth()) {
            Kpi("Guru", "${r.guru}", null, PimpinanWarna.Abu500, PimpinanWarna.Biru, Modifier.weight(1f))
            Kpi("Mengajar", "${r.mengajar}", "punya jadwal", PimpinanWarna.Abu500, PimpinanWarna.Hijau, Modifier.weight(1f))
        }

        Spacer(Modifier.height(12.dp))

        Row(Modifier.fillMaxWidth()) {
            Kpi("Wali kelas", "${r.waliKelas}", null, PimpinanWarna.Abu500, PimpinanWarna.Oranye, Modifier.weight(1f))
            Kpi("Piket", "${r.piket}", null, PimpinanWarna.Abu500, PimpinanWarna.Biru, Modifier.weight(1f))
        }

        if (r.rataJam != null) {
            Spacer(Modifier.height(12.dp))
            Text(
                "Rata-rata ${"%.1f".format(r.rataJam)} jam mengajar per minggu",
                fontSize = 12.sp,
                color = PimpinanWarna.Abu500,
            )
        }

        r.jamTertinggi?.let {
            Text(
                "Terbanyak: ${it.nama} (${it.jam} jam)",
                fontSize = 12.sp,
                color = PimpinanWarna.Abu500,
            )
        }
    }
}

@Composable
private fun BarisGuruData(g: GuruBaris, onClick: () -> Unit) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onClick),
        contentPadding = 16.dp,
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    g.nama,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    g.roleLabel + (g.nip?.let { "  ·  NIP $it" } ?: ""),
                    fontSize = 12.sp,
                    color = PimpinanWarna.Abu500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (g.kepatuhanPersen != null) {
                Spacer(Modifier.width(12.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        teksPersen(g.kepatuhanPersen),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = gradPersen(g.kepatuhanPersen)[0],
                    )
                    Text("jurnal", fontSize = 10.sp, color = PimpinanWarna.Abu400)
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Text(
            if (g.jamPerMinggu == 0) "Tidak ada jadwal mengajar"
            else "${g.jamPerMinggu} jam/minggu  ·  ${g.jumlahKelas} kelas  ·  ${g.jumlahMapel} mapel",
            fontSize = 12.sp,
            color = PimpinanWarna.Abu500,
        )

        if (g.waliKelas.isNotEmpty()) {
            Text(
                "Wali kelas ${g.waliKelas.joinToString(", ")}",
                fontSize = 12.sp,
                color = PimpinanWarna.TeksHijau,
            )
        }

        if (g.piket.isNotEmpty()) {
            Text(
                "Piket ${g.piket.map { it.hariLabel }.distinct().joinToString(", ")}",
                fontSize = 12.sp,
                color = PimpinanWarna.TeksBiru,
            )
        }
    }
}