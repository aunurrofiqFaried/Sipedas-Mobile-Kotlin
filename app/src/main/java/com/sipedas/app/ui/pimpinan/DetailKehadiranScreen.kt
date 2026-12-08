package com.sipedas.app.ui.pimpinan

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sipedas.app.data.api.ApiClient
import com.sipedas.app.data.model.DetailKehadiranResponse
import com.sipedas.app.data.model.SholatWaktuDetail
import com.sipedas.app.data.model.SiswaKehadiran
import com.sipedas.app.ui.components.BannerLibur
import com.sipedas.app.ui.components.GlassCard
import com.sipedas.app.ui.components.ScreenHeader

@Composable
fun DetailKehadiranScreen(
    kelasId: Int,
    tanggal: String?,
    onBack: () -> Unit,
    viewModel: MuatViewModel<DetailKehadiranResponse> = viewModel(
        key = "kehadiran-kelas-$kelasId-$tanggal",
        factory = MuatViewModel.pabrik { ApiClient.service.detailKehadiran(kelasId, tanggal) },
    ),
) {
    Column(Modifier.fillMaxSize()) {
        ScreenHeader(title = "Kehadiran Kelas", onBack = onBack)

        LayarMuat(viewModel) { data -> IsiDetailKehadiran(data) }
    }
}

@Composable
private fun IsiDetailKehadiran(d: DetailKehadiranResponse) {
    var cari by rememberSaveable { mutableStateOf("") }
    var saring by rememberSaveable { mutableStateOf("semua") }

    val kata = cari.trim()
    val a = d.absensi

    val tampil = d.siswa.filter { s ->
        val cocokFilter = when (saring) {
            "belum" -> s.status == null
            "tidak" -> s.status == "sakit" || s.status == "izin" || s.status == "alpa"
            "sholat" -> s.ikutSholat && (s.dhuhur == "tidak_hadir" || s.ashar == "tidak_hadir")
            else -> true
        }

        cocokFilter && (kata.isBlank() || s.nama.contains(kata, ignoreCase = true) || s.nis?.contains(kata) == true)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Text(d.kelas.nama, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(d.label, fontSize = 13.sp, color = PimpinanWarna.Abu500)
                Text(
                    "${d.kelas.siswa} siswa" + (d.kelas.waliKelas?.let { "  ·  Wali: $it" } ?: ""),
                    fontSize = 12.sp,
                    color = PimpinanWarna.Abu500,
                )
            }
        }

        if (d.libur != null) {
            item { BannerLibur(judul = d.libur, keterangan = null) }
        }

        item {
            Bagian("Absensi") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Cincin(a.persen, 92.dp, 10.dp, gradPersen(a.persen)) {
                        Text(teksPersen(a.persen), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.width(16.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("${a.hadir} hadir dari ${a.tercatat} tercatat", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("${a.belum} siswa belum diabsen", fontSize = 12.sp, color = PimpinanWarna.Abu500)
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(Modifier.fillMaxWidth()) {
                    AngkaKecil("Hadir", a.hadir, PimpinanWarna.TeksHijau, Modifier.weight(1f))
                    AngkaKecil("Sakit", a.sakit, PimpinanWarna.TeksBiru, Modifier.weight(1f))
                    AngkaKecil("Izin", a.izin, PimpinanWarna.TeksBiru, Modifier.weight(1f))
                    AngkaKecil("Alpa", a.alpa, PimpinanWarna.TeksMerah, Modifier.weight(1f))
                    AngkaKecil("Belum", a.belum, PimpinanWarna.Abu400, Modifier.weight(1f))
                }
            }
        }

        item {
            Bagian("Sholat berjamaah") {
                if (d.sholat.peserta == 0) {
                    Text("Tidak ada siswa muslim di kelas ini.", fontSize = 13.sp, color = PimpinanWarna.Abu400)
                } else {
                    BarisSholat("Dhuhur", d.sholat.dhuhur)
                    Spacer(Modifier.height(12.dp))
                    BarisSholat("Ashar", d.sholat.ashar)

                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${d.sholat.peserta} siswa muslim sebagai peserta",
                        fontSize = 11.sp,
                        color = PimpinanWarna.Abu400,
                    )
                }
            }
        }

        item {
            Bagian("Siswa (${tampil.size})") {
                OutlinedTextField(
                    value = cari,
                    onValueChange = { cari = it },
                    placeholder = { Text("Cari nama atau NIS") },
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
                        "belum" to "Belum diabsen (${a.belum})",
                        "tidak" to "Tidak hadir (${a.sakit + a.izin + a.alpa})",
                        "sholat" to "Tidak sholat",
                    ).forEach { (kode, label) ->
                        PilihanChip(label, aktif = saring == kode) { saring = kode }
                    }
                }
            }
        }

        if (tampil.isEmpty()) {
            item {
                Text(
                    "Tidak ada siswa yang cocok.",
                    fontSize = 13.sp,
                    color = PimpinanWarna.Abu400,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
        }

        items(tampil, key = { it.id }) { s -> BarisSiswa(s) }
    }
}

@Composable
private fun BarisSholat(waktu: String, s: SholatWaktuDetail) {
    Column {
        Text(waktu, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth()) {
            AngkaKecil("Hadir", s.hadir, PimpinanWarna.TeksHijau, Modifier.weight(1f))
            AngkaKecil("Tidak hadir", s.tidakHadir, PimpinanWarna.TeksMerah, Modifier.weight(1f))
            AngkaKecil("Berhalangan", s.berhalangan, PimpinanWarna.TeksBiru, Modifier.weight(1f))
            AngkaKecil("Belum", s.belum, PimpinanWarna.Abu400, Modifier.weight(1f))
        }
    }
}

@Composable
private fun BarisSiswa(s: SiswaKehadiran) {
    val warna = warnaStatusAbsen(s.status)

    GlassCard(Modifier.fillMaxWidth(), contentPadding = 14.dp) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    s.nama,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    listOfNotNull(s.nis?.let { "NIS $it" }, s.jk).joinToString("  ·  "),
                    fontSize = 11.sp,
                    color = PimpinanWarna.Abu400,
                )
            }

            Spacer(Modifier.width(10.dp))

            Box(
                Modifier
                    .clip(RoundedCornerShape(50))
                    .background(warna.copy(alpha = 0.12f))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
            ) {
                Text(
                    labelStatusAbsen(s.status),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = warna,
                )
            }
        }

        if (!s.keterangan.isNullOrBlank()) {
            Spacer(Modifier.height(4.dp))
            Text(s.keterangan, fontSize = 12.sp, color = PimpinanWarna.Abu500)
        }

        Spacer(Modifier.height(4.dp))

        Text(
            if (s.ikutSholat) "Dhuhur: ${labelSholat(s.dhuhur)}  ·  Ashar: ${labelSholat(s.ashar)}"
            else "Tidak ikut sholat berjamaah",
            fontSize = 11.sp,
            color = if (s.dhuhur == "tidak_hadir" || s.ashar == "tidak_hadir") PimpinanWarna.TeksMerah else PimpinanWarna.Abu500,
        )
    }
}