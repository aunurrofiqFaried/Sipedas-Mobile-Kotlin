package com.sipedas.app.ui.pimpinan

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sipedas.app.data.api.ApiClient
import com.sipedas.app.data.model.DetailGuruResponse
import com.sipedas.app.data.model.PiketGuru
import com.sipedas.app.data.model.SesiJadwalGuru
import com.sipedas.app.ui.components.GlassCard
import com.sipedas.app.ui.components.ScreenHeader

@Composable
fun DetailGuruScreen(
    guruId: Int,
    onBack: () -> Unit,
    viewModel: MuatViewModel<DetailGuruResponse> = viewModel(
        key = "detail-guru-$guruId",
        factory = MuatViewModel.pabrik { ApiClient.service.detailGuru(guruId) },
    ),
) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(title = "Detail Guru", onBack = onBack)

        LayarMuat(viewModel) { data -> IsiDetailGuru(data) }
    }
}

private fun labelJamKe(mulai: Int, selesai: Int) =
    if (mulai == selesai) "Jam $mulai" else "Jam $mulai–$selesai"

private fun labelStatus(status: String?) = when (status) {
    "baik" -> "Baik"
    "cukup" -> "Cukup"
    "kurang" -> "Kurang"
    else -> "Belum ada data"
}

@Composable
private fun IsiDetailGuru(d: DetailGuruResponse) {
    val kep = d.kepatuhan.ringkasan

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Identitas dan beban mengajar
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Text(d.guru.nama, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    d.guru.roleLabel + (d.guru.nip?.let { "  ·  NIP $it" } ?: ""),
                    fontSize = 13.sp,
                    color = PimpinanWarna.Abu500,
                )

                Spacer(Modifier.height(14.dp))

                Row(Modifier.fillMaxWidth()) {
                    Kpi("Jam/minggu", "${d.mengajar.jamPerMinggu}", "${d.mengajar.sesiPerMinggu} sesi", PimpinanWarna.Abu500, PimpinanWarna.Hijau, Modifier.weight(1f))
                    Kpi("Kelas", "${d.mengajar.jumlahKelas}", null, PimpinanWarna.Abu500, PimpinanWarna.Biru, Modifier.weight(1f))
                    Kpi("Mapel", "${d.mengajar.jumlahMapel}", null, PimpinanWarna.Abu500, PimpinanWarna.Oranye, Modifier.weight(1f))
                }
            }
        }

        if (d.waliKelas.isNotEmpty()) {
            item {
                Bagian("Wali kelas") {
                    Text(d.waliKelas.joinToString(", "), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        if (d.piket.isNotEmpty()) {
            item {
                Bagian("Jadwal piket") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        d.piket.forEach { BarisPiket(it) }
                    }
                }
            }
        }

        item {
            Bagian("Jadwal mengajar") {
                if (d.jadwalMingguan.isEmpty()) {
                    Text("Tidak ada jadwal mengajar.", fontSize = 13.sp, color = PimpinanWarna.Abu400)
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        d.jadwalMingguan.forEach { hari ->
                            Column {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(hari.label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                    Text("${hari.jam} jam", fontSize = 12.sp, color = PimpinanWarna.Abu500)
                                }

                                Spacer(Modifier.height(6.dp))

                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    hari.sesi.forEach { BarisSesi(it) }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            Bagian("Kepatuhan jurnal") {
                Text(d.kepatuhan.periode.label, fontSize = 12.sp, color = PimpinanWarna.Abu500)
                Spacer(Modifier.height(10.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Cincin(
                        nilai = kep.persen,
                        ukuran = 92.dp,
                        tebal = 10.dp,
                        gradasi = gradPersen(kep.persen),
                    ) {
                        Text(teksPersen(kep.persen), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.width(18.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("Status: ${labelStatus(kep.status)}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text("${kep.terisi} dari ${kep.seharusnya} sesi terisi", fontSize = 12.sp, color = PimpinanWarna.Abu500)
                        Text("${kep.terlewat} sesi terlewat", fontSize = 12.sp, color = PimpinanWarna.TeksMerah)
                        Text(
                            if (kep.terakhirIsi == null) "Belum pernah mengisi jurnal" else "Terakhir mengisi ${kep.terakhirIsi}",
                            fontSize = 11.sp,
                            color = PimpinanWarna.Abu400,
                        )
                    }
                }
            }
        }

        if (d.kepatuhan.terlewat.isNotEmpty()) {
            item {
                Bagian("Sesi terlewat") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        d.kepatuhan.terlewat.forEach { s ->
                            Column {
                                Text(
                                    "${s.hari}, ${s.tanggalLabel}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    "${labelJamKe(s.jamKeMulai, s.jamKeSelesai)}  ·  ${s.kelas ?: "-"}  ·  ${s.mapel ?: "-"}",
                                    fontSize = 12.sp,
                                    color = PimpinanWarna.Abu500,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BarisSesi(s: SesiJadwalGuru) {
    Column {
        Text(
            "${labelJamKe(s.jamKeMulai, s.jamKeSelesai)}  ·  ${s.jamMulai}–${s.jamSelesai}",
            fontSize = 12.sp,
            color = PimpinanWarna.Abu500,
        )
        Text(
            listOfNotNull(s.kelas, s.mapel, s.ruang).joinToString("  ·  "),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun BarisPiket(p: PiketGuru) {
    Column {
        Text("${p.hariLabel}  ·  ${p.jam}", fontSize = 14.sp, fontWeight = FontWeight.Medium)
        if (!p.tugas.isNullOrBlank()) {
            Text(p.tugas, fontSize = 12.sp, color = PimpinanWarna.Abu500)
        }
    }
}