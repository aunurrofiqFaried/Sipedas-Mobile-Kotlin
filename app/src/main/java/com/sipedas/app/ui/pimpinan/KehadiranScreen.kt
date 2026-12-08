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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.sipedas.app.data.model.KehadiranResponse
import com.sipedas.app.data.model.KelasKehadiran
import com.sipedas.app.data.model.SholatRingkas
import com.sipedas.app.ui.components.BannerLibur
import com.sipedas.app.ui.components.GlassCard
import com.sipedas.app.ui.components.ScreenHeader
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@Composable
fun KehadiranScreen(
    onBack: () -> Unit,
    onBukaKelas: (id: Int, tanggal: String) -> Unit,
) {
    // null = biarkan server memilih hari efektif terakhir
    var tanggal by rememberSaveable { mutableStateOf<String?>(null) }
    val tgl = tanggal

    val viewModel = viewModel<MuatViewModel<KehadiranResponse>>(
        key = "kehadiran-${tgl ?: "awal"}",
        factory = MuatViewModel.pabrik { ApiClient.service.kehadiran(tgl) },
    )

    Column(Modifier.fillMaxSize()) {
        ScreenHeader(title = "Kehadiran Kelas", onBack = onBack)

        LayarMuat(viewModel) { data ->
            IsiKehadiran(
                data = data,
                onGanti = { tanggal = it },
                onBukaKelas = onBukaKelas,
            )
        }
    }
}

@Composable
private fun IsiKehadiran(
    data: KehadiranResponse,
    onGanti: (String) -> Unit,
    onBukaKelas: (Int, String) -> Unit,
) {
    var cari by rememberSaveable { mutableStateOf("") }
    var saring by rememberSaveable { mutableStateOf("semua") }

    val kata = cari.trim()
    val r = data.ringkasan

    val tampil = data.kelas.filter { k ->
        (saring == "semua" || k.absensi.status == saring) &&
                (kata.isBlank() ||
                        k.nama.contains(kata, ignoreCase = true) ||
                        k.jurusan.contains(kata, ignoreCase = true))
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { BarTanggal(data.label, data.tanggal, data.hariIni, onGanti) }

        if (data.libur != null) {
            item { BannerLibur(judul = data.libur, keterangan = "Tidak ada kegiatan belajar mengajar.") }
        }

        item {
            Bagian("Absensi siswa") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Cincin(r.persen, 100.dp, 11.dp, gradPersen(r.persen)) {
                        Text(teksPersen(r.persen), fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    }

                    Spacer(Modifier.width(16.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("${r.hadir} hadir dari ${r.tercatat} tercatat", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("${r.tercatat} dari ${r.siswa} siswa sudah diabsen", fontSize = 12.sp, color = PimpinanWarna.Abu500)
                        Text("${r.kelasLengkap} kelas lengkap  ·  ${r.kelasSebagian} sebagian", fontSize = 12.sp, color = PimpinanWarna.Abu500)
                        Text("${r.kelasBelum} kelas belum diabsen", fontSize = 12.sp, color = PimpinanWarna.TeksMerah)
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(Modifier.fillMaxWidth()) {
                    AngkaKecil("Hadir", r.hadir, PimpinanWarna.TeksHijau, Modifier.weight(1f))
                    AngkaKecil("Sakit", r.sakit, PimpinanWarna.TeksBiru, Modifier.weight(1f))
                    AngkaKecil("Izin", r.izin, PimpinanWarna.TeksBiru, Modifier.weight(1f))
                    AngkaKecil("Alpa", r.alpa, PimpinanWarna.TeksMerah, Modifier.weight(1f))
                    AngkaKecil("Belum", r.belum, PimpinanWarna.Abu400, Modifier.weight(1f))
                }
            }
        }

        item {
            Bagian("Sholat berjamaah") {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    RingkasanSholat("Dhuhur", data.sholat.dhuhur, r.kelas, Modifier.weight(1f))
                    RingkasanSholat("Ashar", data.sholat.ashar, r.kelas, Modifier.weight(1f))
                }

                Spacer(Modifier.height(8.dp))
                Text(
                    "${data.sholat.peserta} siswa muslim sebagai peserta",
                    fontSize = 11.sp,
                    color = PimpinanWarna.Abu400,
                )
            }
        }

        item {
            Bagian("Kelas (${tampil.size})") {
                OutlinedTextField(
                    value = cari,
                    onValueChange = { cari = it },
                    placeholder = { Text("Cari kelas atau jurusan") },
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
                        "belum" to "Belum (${r.kelasBelum})",
                        "sebagian" to "Sebagian (${r.kelasSebagian})",
                        "lengkap" to "Lengkap (${r.kelasLengkap})",
                    ).forEach { (kode, label) ->
                        PilihanChip(label, aktif = saring == kode) { saring = kode }
                    }
                }
            }
        }

        if (tampil.isEmpty()) {
            item {
                Text(
                    "Tidak ada kelas yang cocok.",
                    fontSize = 13.sp,
                    color = PimpinanWarna.Abu400,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                )
            }
        }

        items(tampil, key = { it.id }) { k ->
            BarisKelas(k) { onBukaKelas(k.id, data.tanggal) }
        }
    }
}

/* ---------- Pilihan tanggal ---------- */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BarTanggal(
    label: String,
    tanggalIso: String,
    hariIni: Boolean,
    onGanti: (String) -> Unit,
) {
    var tampilPicker by remember { mutableStateOf(false) }

    val tanggal = LocalDate.parse(tanggalIso)
    val bisaMaju = tanggal.isBefore(LocalDate.now())

    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = { onGanti(tanggal.minusDays(1).toString()) }) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Hari sebelumnya")
        }

        Column(
            Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable { tampilPicker = true }
                .padding(vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center)
            Text(
                if (hariIni) "Hari ini  ·  ketuk untuk pilih tanggal" else "Ketuk untuk pilih tanggal",
                fontSize = 11.sp,
                color = PimpinanWarna.Abu400,
            )
        }

        IconButton(
            onClick = { onGanti(tanggal.plusDays(1).toString()) },
            enabled = bisaMaju,
        ) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Hari berikutnya")
        }
    }

    if (tampilPicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = tanggal.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    !Instant.ofEpochMilli(utcTimeMillis).atZone(ZoneOffset.UTC).toLocalDate()
                        .isAfter(LocalDate.now())
            },
        )

        DatePickerDialog(
            onDismissRequest = { tampilPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { ms ->
                        onGanti(Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate().toString())
                    }
                    tampilPicker = false
                }) { Text("Pilih") }
            },
            dismissButton = {
                TextButton(onClick = { tampilPicker = false }) { Text("Batal") }
            },
        ) { DatePicker(state = state) }
    }
}

/* ---------- Sholat ---------- */

@Composable
private fun RingkasanSholat(waktu: String, s: SholatRingkas, kelasTotal: Int, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(waktu, fontSize = 12.sp, color = PimpinanWarna.Abu500)
        Text(
            teksPersen(s.persen),
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = gradPersen(s.persen)[0],
        )
        Text(
            "${s.hadir} hadir  ·  ${s.tidakHadir} tidak  ·  ${s.berhalangan} berhalangan",
            fontSize = 11.sp,
            color = PimpinanWarna.Abu500,
        )
        Text(
            "${s.kelas} dari $kelasTotal kelas tercatat",
            fontSize = 11.sp,
            color = PimpinanWarna.Abu400,
        )
    }
}

/* ---------- Baris kelas ---------- */

@Composable
private fun BarisKelas(k: KelasKehadiran, onClick: () -> Unit) {
    val a = k.absensi
    val warna = gradPersen(a.persen)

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
                    k.nama,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    k.jurusan + (k.waliKelas?.let { "  ·  Wali: $it" } ?: ""),
                    fontSize = 12.sp,
                    color = PimpinanWarna.Abu500,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(teksPersen(a.persen), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = warna[0])
                Text(
                    labelStatusKelas(a.status),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = warnaStatusKelas(a.status),
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        Batang(a.persen ?: 0, 100, warna)
        Spacer(Modifier.height(6.dp))

        Text(
            "Hadir ${a.hadir}  ·  Sakit ${a.sakit}  ·  Izin ${a.izin}  ·  Alpa ${a.alpa}  (${a.tercatat}/${k.siswa})",
            fontSize = 12.sp,
            color = PimpinanWarna.Abu500,
        )

        Text(
            "Sholat: Dhuhur ${teksPersen(k.sholat.dhuhur.persen)}  ·  Ashar ${teksPersen(k.sholat.ashar.persen)}",
            fontSize = 12.sp,
            color = PimpinanWarna.Abu500,
        )

        if (a.diabsenOleh != null) {
            Text("Diabsen oleh ${a.diabsenOleh}", fontSize = 11.sp, color = PimpinanWarna.Abu400)
        }
    }
}