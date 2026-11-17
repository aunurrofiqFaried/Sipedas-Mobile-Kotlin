package com.sipedas.app.data.model

import com.google.gson.annotations.SerializedName

/* ---------- GET /api/pimpinan/guru ---------- */

data class DataGuruResponse(
    val ringkasan: RingkasanDataGuru,
    val guru: List<GuruBaris>,
)

data class RingkasanDataGuru(
    val guru: Int,
    val mengajar: Int,
    @SerializedName("wali_kelas") val waliKelas: Int,
    val piket: Int,
    @SerializedName("rata_jam") val rataJam: Double?,
    @SerializedName("jam_tertinggi") val jamTertinggi: JamTertinggi?,
)

data class JamTertinggi(val nama: String, val jam: Int)

data class GuruBaris(
    val id: Int,
    val nama: String,
    val nip: String?,
    val role: String,
    @SerializedName("role_label") val roleLabel: String,
    @SerializedName("jam_per_minggu") val jamPerMinggu: Int,
    @SerializedName("sesi_per_minggu") val sesiPerMinggu: Int,
    @SerializedName("jumlah_kelas") val jumlahKelas: Int,
    @SerializedName("jumlah_mapel") val jumlahMapel: Int,
    @SerializedName("wali_kelas") val waliKelas: List<String>,
    val piket: List<PiketGuru>,
    @SerializedName("kepatuhan_persen") val kepatuhanPersen: Int?,
    @SerializedName("kepatuhan_status") val kepatuhanStatus: String?,
)

data class PiketGuru(
    val hari: Int,
    @SerializedName("hari_label") val hariLabel: String,
    val jam: String,
    val tugas: String?,
)

/* ---------- GET /api/pimpinan/guru/{id} ---------- */

data class DetailGuruResponse(
    val guru: GuruIdentitas,
    val mengajar: MengajarGuru,
    @SerializedName("jadwal_mingguan") val jadwalMingguan: List<HariJadwalGuru>,
    val piket: List<PiketGuru>,
    @SerializedName("wali_kelas") val waliKelas: List<String>,
    val kepatuhan: KepatuhanDetailGuru,
)

data class GuruIdentitas(
    val id: Int,
    val nama: String,
    val nip: String?,
    val role: String,
    @SerializedName("role_label") val roleLabel: String,
)

data class MengajarGuru(
    @SerializedName("jam_per_minggu") val jamPerMinggu: Int,
    @SerializedName("sesi_per_minggu") val sesiPerMinggu: Int,
    @SerializedName("jumlah_kelas") val jumlahKelas: Int,
    @SerializedName("jumlah_mapel") val jumlahMapel: Int,
)

data class HariJadwalGuru(
    val hari: Int,
    val label: String,
    val jam: Int,
    val sesi: List<SesiJadwalGuru>,
)

data class SesiJadwalGuru(
    @SerializedName("jam_ke_mulai") val jamKeMulai: Int,
    @SerializedName("jam_ke_selesai") val jamKeSelesai: Int,
    @SerializedName("jam_mulai") val jamMulai: String,
    @SerializedName("jam_selesai") val jamSelesai: String,
    val kelas: String?,
    val mapel: String?,
    val ruang: String?,
)

data class KepatuhanDetailGuru(
    val periode: PeriodeKepatuhan,
    val ringkasan: RingkasanGuru,
    val terlewat: List<SesiTerlewat>,
)