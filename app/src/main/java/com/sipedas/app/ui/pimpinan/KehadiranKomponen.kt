package com.sipedas.app.ui.pimpinan

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// Angka dengan label kecil di bawahnya
@Composable
fun AngkaKecil(label: String, nilai: Int, warna: Color, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$nilai", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = warna)
        Text(label, fontSize = 11.sp, color = PimpinanWarna.Abu500, maxLines = 1)
    }
}

fun labelStatusAbsen(status: String?): String = when (status) {
    "hadir" -> "Hadir"
    "sakit" -> "Sakit"
    "izin" -> "Izin"
    "alpa" -> "Alpa"
    else -> "Belum"
}

fun warnaStatusAbsen(status: String?): Color = when (status) {
    "hadir" -> PimpinanWarna.TeksHijau
    "sakit", "izin" -> PimpinanWarna.TeksBiru
    "alpa" -> PimpinanWarna.TeksMerah
    else -> PimpinanWarna.Abu400
}

fun labelSholat(status: String?): String = when (status) {
    "hadir" -> "Hadir"
    "tidak_hadir" -> "Tidak hadir"
    "berhalangan" -> "Berhalangan"
    else -> "Belum"
}

fun labelStatusKelas(status: String): String = when (status) {
    "lengkap" -> "Lengkap"
    "sebagian" -> "Sebagian"
    else -> "Belum diabsen"
}

fun warnaStatusKelas(status: String): Color = when (status) {
    "lengkap" -> PimpinanWarna.TeksHijau
    "sebagian" -> PimpinanWarna.TeksKuning
    else -> PimpinanWarna.TeksMerah
}