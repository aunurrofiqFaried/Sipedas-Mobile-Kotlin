package com.sipedas.app.data.model

import com.google.gson.annotations.SerializedName

/* ---------- GET /api/pimpinan/kehadiran?tanggal= ---------- */

data class KehadiranResponse(
    val tanggal: String,
    val label: String,
    @SerializedName("hari_ini") val hariIni: Boolean,
    val libur: String?,
    val ringkasan: RingkasanKehadiran,
    val sholat: SholatKehadiran,
    val kelas: List<KelasKehadiran>,
)

data class RingkasanKehadiran(
    val kelas: Int,
    val siswa: Int,
    val tercatat: Int,
    val hadir: Int,
    val sakit: Int,
    val izin: Int,
    val alpa: Int,
    val belum: Int,
    val persen: Int?,
    @SerializedName("kelas_lengkap") val kelasLengkap: Int,
    @SerializedName("kelas_sebagian") val kelasSebagian: Int,
    @SerializedName("kelas_belum") val kelasBelum: Int,
)

data class SholatKehadiran(
    val peserta: Int,
    val dhuhur: SholatRingkas,
    val ashar: SholatRingkas,
)

data class KelasKehadiran(
    val id: Int,
    val nama: String,
    val jurusan: String,
    @SerializedName("wali_kelas") val waliKelas: String?,
    val siswa: Int,
    val absensi: AbsensiKelasKehadiran,
    val sholat: SholatKelasKehadiran,
)

// status: "lengkap", "sebagian", atau "belum"
data class AbsensiKelasKehadiran(
    val tercatat: Int,
    val hadir: Int,
    val sakit: Int,
    val izin: Int,
    val alpa: Int,
    val persen: Int?,
    val status: String,
    @SerializedName("diabsen_oleh") val diabsenOleh: String?,
)

data class SholatKelasKehadiran(
    val peserta: Int,
    val dhuhur: SholatWaktuKelas,
    val ashar: SholatWaktuKelas,
)

data class SholatWaktuKelas(
    val tercatat: Int,
    val hadir: Int,
    @SerializedName("tidak_hadir") val tidakHadir: Int,
    val berhalangan: Int,
    val persen: Int?,
)

/* ---------- GET /api/pimpinan/kehadiran/{kelas}?tanggal= ---------- */

data class DetailKehadiranResponse(
    val tanggal: String,
    val label: String,
    val libur: String?,
    val kelas: KelasIdentitasKehadiran,
    val absensi: AbsensiDetailKehadiran,
    val sholat: SholatDetailKehadiran,
    val siswa: List<SiswaKehadiran>,
)

data class KelasIdentitasKehadiran(
    val id: Int,
    val nama: String,
    @SerializedName("wali_kelas") val waliKelas: String?,
    val siswa: Int,
)

data class AbsensiDetailKehadiran(
    val tercatat: Int,
    val hadir: Int,
    val sakit: Int,
    val izin: Int,
    val alpa: Int,
    val belum: Int,
    val persen: Int?,
)

data class SholatDetailKehadiran(
    val peserta: Int,
    val dhuhur: SholatWaktuDetail,
    val ashar: SholatWaktuDetail,
)

data class SholatWaktuDetail(
    val hadir: Int,
    @SerializedName("tidak_hadir") val tidakHadir: Int,
    val berhalangan: Int,
    val belum: Int,
)

// status absensi: "hadir", "sakit", "izin", "alpa", atau null (belum diabsen)
// dhuhur/ashar: "hadir", "tidak_hadir", "berhalangan", atau null (belum dicatat / tidak ikut)
data class SiswaKehadiran(
    val id: Int,
    val nis: String?,
    val nama: String,
    val jk: String?,
    val status: String?,
    val keterangan: String?,
    @SerializedName("ikut_sholat") val ikutSholat: Boolean,
    val dhuhur: String?,
    val ashar: String?,
)