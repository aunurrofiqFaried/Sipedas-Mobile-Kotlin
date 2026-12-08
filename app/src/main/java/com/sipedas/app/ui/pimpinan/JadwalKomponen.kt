package com.sipedas.app.ui.pimpinan

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sipedas.app.data.model.HariJadwalSekolah
import com.sipedas.app.data.model.PiketSekolah
import com.sipedas.app.data.model.SesiSekolah

/* ---------- Warna mapel: mapel yang sama selalu berwarna sama ---------- */

private val PALET_MAPEL = listOf(
    Color(0xFFF97316), Color(0xFF10B981), Color(0xFF0EA5E9), Color(0xFFF59E0B),
    Color(0xFFF43F5E), Color(0xFF14B8A6), Color(0xFF8B5CF6), Color(0xFF84CC16),
)

fun warnaMapel(mapel: String?): Color {
    if (mapel == null) return PimpinanWarna.Abu400

    var h = 0
    for (c in mapel) h = (h * 31 + c.code) % 997

    return PALET_MAPEL[h % PALET_MAPEL.size]
}

fun teksJamKe(mulai: Int, selesai: Int): String =
    if (mulai == selesai) "Jam $mulai" else "Jam $mulai–$selesai"

/* ---------- Satu sesi pelajaran ---------- */

// tampilGuru = true: tampilkan nama guru; false: tampilkan nama kelas
@Composable
fun BarisSesiJadwal(s: SesiSekolah, tampilGuru: Boolean) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (s.berlangsung) PimpinanWarna.TeksHijau.copy(alpha = 0.10f) else Color.Transparent)
            .padding(vertical = 4.dp)
            .height(IntrinsicSize.Min),
    ) {
        Box(
            Modifier
                .width(4.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(2.dp))
                .background(warnaMapel(s.mapel)),
        )

        Spacer(Modifier.width(10.dp))

        Column(Modifier.weight(1f)) {
            Text(s.mapel ?: "-", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(
                listOfNotNull(if (tampilGuru) s.guru else s.kelas, s.ruang).joinToString("  ·  "),
                fontSize = 12.sp,
                color = PimpinanWarna.Abu500,
            )
            Text(
                "${teksJamKe(s.jamKeMulai, s.jamKeSelesai)}  ·  ${s.jamMulai}–${s.jamSelesai}" +
                        if (s.berlangsung) "  ·  Sedang berlangsung" else "",
                fontSize = 11.sp,
                color = if (s.berlangsung) PimpinanWarna.TeksHijau else PimpinanWarna.Abu400,
                fontWeight = if (s.berlangsung) FontWeight.SemiBold else FontWeight.Normal,
            )
        }
    }
}

/* ---------- Satu hari dalam jadwal mingguan ---------- */

@Composable
fun KartuHari(h: HariJadwalSekolah, tampilGuru: Boolean) {
    Bagian(
        h.label,
        aksi = {
            if (h.jam > 0) Text("${h.jam} jam", fontSize = 12.sp, color = PimpinanWarna.Abu500)
        },
    ) {
        if (h.sesi.isEmpty()) {
            Text("Tidak ada jadwal.", fontSize = 13.sp, color = PimpinanWarna.Abu400)
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                h.sesi.forEach { BarisSesiJadwal(it, tampilGuru) }
            }
        }
    }
}

/* ---------- Satu baris piket ---------- */

@Composable
fun BarisPiketJadwal(p: PiketSekolah, tampilHari: Boolean) {
    Column {
        Text(
            if (p.guru != null) p.guru else "${p.hariLabel}",
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
        )
        Text(
            listOfNotNull(
                if (tampilHari) p.hariLabel else null,
                teksJamKe(p.jamKeMulai, p.jamKeSelesai) + (
                        if (p.jamMulai.isNotBlank()) " (${p.jamMulai}–${p.jamSelesai})" else ""
                        ),
                p.tugas?.takeIf { it.isNotBlank() },
            ).joinToString("  ·  "),
            fontSize = 12.sp,
            color = PimpinanWarna.Abu500,
        )
    }
}

/* ---------- Pemilih kelas atau guru ---------- */

data class OpsiPilih(val id: Int, val judul: String, val keterangan: String?)

// Tombol yang tampak seperti kolom pilihan
@Composable
fun TombolPemilih(label: String, keterangan: String?, onClick: () -> Unit) {
    val bentuk = RoundedCornerShape(16.dp)

    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .clip(bentuk)
            .background(Color.White.copy(alpha = 0.7f))
            .border(1.dp, PimpinanWarna.Abu200, bentuk)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(label, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
            if (keterangan != null) {
                Text(keterangan, fontSize = 12.sp, color = PimpinanWarna.Abu500)
            }
        }
        Icon(Icons.Filled.ArrowDropDown, contentDescription = null, tint = PimpinanWarna.Abu500)
    }
}

@Composable
fun PemilihDialog(
    judul: String,
    opsi: List<OpsiPilih>,
    terpilih: Int?,
    onPilih: (Int) -> Unit,
    onTutup: () -> Unit,
) {
    var cari by remember { mutableStateOf("") }
    val kata = cari.trim()

    val tampil = opsi.filter {
        kata.isBlank() ||
                it.judul.contains(kata, ignoreCase = true) ||
                it.keterangan?.contains(kata, ignoreCase = true) == true
    }

    AlertDialog(
        onDismissRequest = onTutup,
        title = { Text(judul) },
        text = {
            Column {
                OutlinedTextField(
                    value = cari,
                    onValueChange = { cari = it },
                    placeholder = { Text("Cari") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                Spacer(Modifier.height(8.dp))

                LazyColumn(Modifier.heightIn(max = 360.dp)) {
                    if (tampil.isEmpty()) {
                        item {
                            Text(
                                "Tidak ada hasil.",
                                fontSize = 13.sp,
                                color = PimpinanWarna.Abu400,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                textAlign = TextAlign.Center,
                            )
                        }
                    }

                    items(tampil, key = { it.id }) { o ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { onPilih(o.id) }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(o.judul, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                if (o.keterangan != null) {
                                    Text(o.keterangan, fontSize = 12.sp, color = PimpinanWarna.Abu500)
                                }
                            }
                            if (o.id == terpilih) {
                                Icon(Icons.Filled.Check, contentDescription = "Dipilih")
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onTutup) { Text("Tutup") } },
    )
}

@Composable
fun PesanKosong(teks: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(teks, fontSize = 13.sp, color = PimpinanWarna.Abu400, textAlign = TextAlign.Center)
    }
}