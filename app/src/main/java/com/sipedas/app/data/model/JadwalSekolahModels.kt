package com.sipedas.app.data.model

import com.google.gson.annotations.SerializedName

/* ---------- GET /api/pimpinan/jadwal/pilihan ---------- */

data class PilihanJadwalResponse(
    val jam: List<JamSekolah>,
    val hari: List<HariPilihan>,
    @SerializedName("hari_ini") val hariIni: Int,
    val kelas: List<KelasPilihan>,
    val guru: List<GuruPilihan>,
)

data class JamSekolah(
    @SerializedName("jam_ke") val jamKe: Int,
    @SerializedName("jam_mulai") val jamMulai: String,
    @SerializedName("jam_selesai") val jamSelesai: String,
)

data class HariPilihan(val hari: Int, val label: String)

data class KelasPilihan(val id: Int, val nama: String, val jurusan: String)

data class GuruPilihan(val id: Int, val nama: String, val nip: String?)

/* ---------- Bagian yang dipakai bersama ---------- */

// "berlangsung" hanya dikirim pada jadwal hari; bila tidak ada, nilainya false
data class SesiSekolah(
    val id: Int,
    @SerializedName("jam_ke_mulai") val jamKeMulai: Int,
    @SerializedName("jam_ke_selesai") val jamKeSelesai: Int,
    @SerializedName("jam_mulai") val jamMulai: String,
    @SerializedName("jam_selesai") val jamSelesai: String,
    val kelas: String?,
    val mapel: String?,
    val guru: String?,
    @SerializedName("guru_id") val guruId: Int?,
    val ruang: String?,
    val berlangsung: Boolean,
)

data class HariJadwalSekolah(
    val hari: Int,
    val label: String,
    val jam: Int,
    val sesi: List<SesiSekolah>,
)

data class RingkasanJadwal(val sesi: Int, val jam: Int, val mapel: Int)

// "guru" hanya dikirim pada piket di jadwal hari
data class PiketSekolah(
    val hari: Int,
    @SerializedName("hari_label") val hariLabel: String,
    @SerializedName("jam_ke_mulai") val jamKeMulai: Int,
    @SerializedName("jam_ke_selesai") val jamKeSelesai: Int,
    @SerializedName("jam_mulai") val jamMulai: String,
    @SerializedName("jam_selesai") val jamSelesai: String,
    val tugas: String?,
    val guru: String?,
)

/* ---------- GET /api/pimpinan/jadwal/hari/{hari} ---------- */

data class JadwalIndukResponse(
    val hari: Int,
    val label: String,
    @SerializedName("hari_ini") val hariIni: Boolean,
    val libur: String?,
    @SerializedName("jam_sekarang") val jamSekarang: String?,
    val ringkasan: RingkasanInduk,
    val kelas: List<KelasInduk>,
    val piket: List<PiketSekolah>,
)

data class RingkasanInduk(
    val sesi: Int,
    val jam: Int,
    val mapel: Int,
    val kelas: Int,
    val guru: Int,
)

data class KelasInduk(
    val id: Int,
    val nama: String,
    val jurusan: String,
    val sesi: List<SesiSekolah>,
)

/* ---------- GET /api/pimpinan/jadwal/kelas/{kelas} ---------- */

data class JadwalKelasResponse(
    val kelas: KelasJadwalIdentitas,
    val ringkasan: RingkasanJadwal,
    val hari: List<HariJadwalSekolah>,
)

data class KelasJadwalIdentitas(
    val id: Int,
    val nama: String,
    val jurusan: String?,
    @SerializedName("wali_kelas") val waliKelas: String?,
)

/* ---------- GET /api/pimpinan/jadwal/guru/{guru} ---------- */

data class JadwalGuruResponse(
    val guru: GuruPilihan,
    val ringkasan: RingkasanJadwal,
    val hari: List<HariJadwalSekolah>,
    val piket: List<PiketSekolah>,
)