package com.sipedas.app.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sipedas.app.data.local.Session
import com.sipedas.app.ui.absensi.AbsensiSiswaScreen
import com.sipedas.app.ui.absensi.KelasAbsensiScreen
import com.sipedas.app.ui.components.GlassBottomBar
import com.sipedas.app.ui.components.TabItem
import com.sipedas.app.ui.home.HomeScreen
import com.sipedas.app.ui.jurnal.JurnalFormScreen
import com.sipedas.app.ui.jurnal.JurnalScreen
import com.sipedas.app.ui.poin.CariSiswaScreen
import com.sipedas.app.ui.poin.CatatPelanggaranScreen
import com.sipedas.app.ui.poin.KontakWaliScreen
import com.sipedas.app.ui.poin.PoinSiswaScreen
import com.sipedas.app.ui.profile.ProfileScreen
import com.sipedas.app.ui.profile.UbahPasswordScreen
import com.sipedas.app.ui.sholat.SholatKelasScreen
import com.sipedas.app.ui.sholat.SholatSiswaScreen
import kotlinx.coroutines.launch
import kotlin.math.abs
import com.sipedas.app.ui.absensi.KelasBantuScreen
import com.sipedas.app.ui.absensi.RekapAbsensiScreen
import com.sipedas.app.ui.jurnal.RiwayatJurnalScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Alignment
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sipedas.app.ui.pengumuman.LoncengPengumuman
import com.sipedas.app.ui.pengumuman.PanelPengumuman
import com.sipedas.app.ui.pengumuman.PengumumanViewModel
import androidx.compose.ui.unit.dp
import com.sipedas.app.ui.notifikasi.NotifikasiHost
import com.sipedas.app.ui.poin.BeriRemisiScreen
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.runtime.remember
import com.sipedas.app.ui.components.PlaceholderScreen
import com.sipedas.app.ui.pimpinan.PimpinanScreen
import com.sipedas.app.ui.pimpinan.KepatuhanScreen
import com.sipedas.app.ui.pimpinan.DetailKepatuhanScreen
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.sipedas.app.ui.components.PilihBerandaDialog
import com.sipedas.app.ui.kaprodi.KaprodiScreen
import com.sipedas.app.ui.util.Beranda
import com.sipedas.app.ui.util.adalahPimpinan
import com.sipedas.app.ui.util.berandaAwal
import com.sipedas.app.ui.util.daftarBeranda
import com.sipedas.app.ui.util.punyaPeran
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Groups
import com.sipedas.app.ui.pimpinan.DataGuruScreen
import com.sipedas.app.ui.pimpinan.DetailGuruScreen
import com.sipedas.app.ui.pimpinan.ItemMenu
import androidx.compose.material.icons.filled.FactCheck
import com.sipedas.app.ui.pimpinan.KehadiranScreen
import com.sipedas.app.ui.pimpinan.DetailKehadiranScreen
import androidx.compose.material.icons.filled.CalendarMonth
import com.sipedas.app.ui.pimpinan.JadwalSekolahScreen
import androidx.compose.material.icons.filled.CalendarMonth
import com.sipedas.app.ui.pimpinan.JadwalSekolahScreen

object Routes {
    // Satu tujuan navigasi yang berisi kelima tab (digeser dengan pager)
    const val MAIN = "main"

    // Penanda tab (bukan tujuan navigasi tersendiri)
    const val HOME = "home"
    const val ABSENSI = "absensi"
    const val JURNAL = "jurnal"
    const val POIN = "poin"
    const val PROFIL = "profil"

    // Layar detail (bilah bawah tersembunyi)
    const val ABSENSI_SISWA = "absensi/siswa/{kelasId}"
    const val JURNAL_ISI = "jurnal/isi/{jadwalId}"
    const val POIN_SISWA = "poin/siswa/{siswaId}"
    const val POIN_CATAT = "poin/catat/{siswaId}"
    const val POIN_WALI = "poin/wali/{siswaId}"
    const val UBAH_PASSWORD = "profil/password"
    const val SHOLAT = "sholat"
    const val SHOLAT_SISWA = "sholat/{waktu}/{kelasId}"
    const val ABSENSI_BANTU = "absensi/bantu"
    const val ABSENSI_REKAP = "absensi/rekap"
    const val JURNAL_RIWAYAT = "jurnal/riwayat"
    const val POIN_REMISI = "poin/remisi/{siswaId}"
    // Khusus pimpinan
    const val PIMPINAN = "pimpinan"
    const val KAPRODI = "kaprodi"
    const val KEPATUHAN = "pimpinan/kepatuhan"
    const val KEPATUHAN_GURU = "pimpinan/kepatuhan/{guruId}?dari={dari}&sampai={sampai}"
    const val DATA_GURU = "pimpinan/guru"
    const val DATA_GURU_DETAIL = "pimpinan/guru/{guruId}"
    const val KEHADIRAN = "pimpinan/kehadiran"
    const val KEHADIRAN_KELAS = "pimpinan/kehadiran/{kelasId}?tanggal={tanggal}"
    const val JADWAL_SEKOLAH = "pimpinan/jadwal"
}

private val tabGuru = listOf(
    TabItem(Routes.HOME, "Beranda", Icons.Filled.Home),
    TabItem(Routes.ABSENSI, "Absensi", Icons.Filled.CheckCircle),
    TabItem(Routes.JURNAL, "Jurnal", Icons.Filled.Edit),
    TabItem(Routes.POIN, "Poin", Icons.Filled.Warning),
    TabItem(Routes.PROFIL, "Profil", Icons.Filled.Person),
)

private fun tabUntuk(beranda: Beranda, bisaGanti: Boolean): List<TabItem> {
    val route = when (beranda) {
        Beranda.GURU -> Routes.HOME
        Beranda.PIMPINAN -> Routes.PIMPINAN
        Beranda.KAPRODI -> Routes.KAPRODI
    }

    return listOf(TabItem(route, beranda.labelTab, beranda.ikon, bisaGanti)) + tabGuru.drop(1)
}

// Durasi singkat dan tegas supaya terasa seperti geser, bukan melayang
private val geser = tween<IntOffset>(durationMillis = 250, easing = FastOutSlowInEasing)

@Composable
fun AppNavHost(session: Session, onLogout: () -> Unit) {
    val nav = rememberNavController()
    // Pintu masuk layar pantauan, dipakai beranda pimpinan dan kaprodi
    val menuPantauan = listOf(
        ItemMenu("Kehadiran kelas", "Absensi dan sholat seluruh kelas per hari", Icons.Filled.FactCheck) {
            nav.navigate(Routes.KEHADIRAN)
        },
        ItemMenu("Data guru", "Beban mengajar, wali kelas, dan piket", Icons.Filled.Groups) {
            nav.navigate(Routes.DATA_GURU)
        },
        ItemMenu("Kepatuhan jurnal", "Pantau pengisian jurnal mengajar guru", Icons.Filled.EditNote) {
            nav.navigate(Routes.KEPATUHAN)
        },
        ItemMenu("Jadwal sekolah", "Jadwal per hari, per kelas, dan per guru", Icons.Filled.CalendarMonth) {
            nav.navigate(Routes.JADWAL_SEKOLAH)
        },
    )
    val backStack by nav.currentBackStackEntryAsState()
    val rute = backStack?.destination?.route
    val daftarBeranda = remember(session.token, session.roles, session.kaprodiKode) { session.daftarBeranda() }
    var berandaDipilih by rememberSaveable(session.token) { mutableStateOf(session.berandaAwal().name) }
    val beranda = daftarBeranda.firstOrNull { it.name == berandaDipilih } ?: daftarBeranda.first()
    var tampilPilihBeranda by remember { mutableStateOf(false) }
    val tabs = remember(beranda, daftarBeranda.size) { tabUntuk(beranda, daftarBeranda.size > 1) }
    val pagerState = rememberPagerState(pageCount = { tabs.size })
    val scope = rememberCoroutineScope()
    // Satu ViewModel pengumuman per sesi login
    val pengumuman: PengumumanViewModel = viewModel(
        key = "pengumuman-${session.token}",
        factory = PengumumanViewModel.Factory,
    )

    // Pindah tab: tetangga digeser dengan animasi, tab yang jauh langsung lompat
    // (supaya tab-tab di antaranya tidak ikut memuat data dari server)
    val pindahTab: (String) -> Unit = { route ->
        val tujuan = tabs.indexOfFirst { it.route == route }

        if (tujuan >= 0) {
            scope.launch {
                if (abs(tujuan - pagerState.currentPage) > 1) {
                    pagerState.scrollToPage(tujuan)
                } else {
                    pagerState.animateScrollToPage(tujuan)
                }
            }
        }
    }

    // Tombol kembali HP: dari tab mana pun, kembali ke Beranda dulu sebelum keluar aplikasi
    BackHandler(enabled = rute == Routes.MAIN && pagerState.currentPage != 0) {
        pindahTab(tabs[0].route)
    }

    // Hanya BK, waka kesiswaan, dan admin yang boleh menghubungi wali (server juga menolak role lain)
    val bolehHubungiWali = session.punyaPeran("guru_bk", "kesiswaan", "admin")

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = Color.Transparent,
            // inset sistem sudah ditangani di MainActivity
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                AnimatedVisibility(
                    visible = rute == Routes.MAIN,
                    enter = slideInVertically { it },
                    exit = slideOutVertically { it },
                ) {
                    GlassBottomBar(
                        items = tabs,
                        selectedRoute = tabs[pagerState.currentPage].route,
                        onSelect = { route ->
                            // Mengetuk Beranda saat sudah di sana membuka pilihan beranda
                            if (route == tabs[0].route && pagerState.currentPage == 0 && daftarBeranda.size > 1) {
                                tampilPilihBeranda = true
                            } else {
                                pindahTab(route)
                            }
                        },
                    )
                }
            },
        ) { padding ->
            NavHost(
                navController = nav,
                startDestination = Routes.MAIN,
                modifier = Modifier.padding(padding),
                enterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = geser
                    )
                },
                exitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Left,
                        animationSpec = geser
                    )
                },
                popEnterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = geser
                    )
                },
                popExitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Right,
                        animationSpec = geser
                    )
                },
            ) {

                composable(Routes.MAIN) {
                    HorizontalPager(
                        state = pagerState,
                        beyondViewportPageCount = 1,
                        modifier = Modifier.fillMaxSize(),
                    ) { index ->
                        when (tabs[index].route) {
                            Routes.HOME -> HomeScreen(
                                session = session,
                                belumDibaca = pengumuman.belumDibaca,
                                onBukaPengumuman = pengumuman::bukaPanel,
                                onKeJurnal = { pindahTab(Routes.JURNAL) },
                            )

                            Routes.PIMPINAN -> PimpinanScreen(
                                session = session,
                                belumDibaca = pengumuman.belumDibaca,
                                onBukaPengumuman = pengumuman::bukaPanel,
                                onBukaKepatuhan = { nav.navigate(Routes.KEPATUHAN) },
                                menu = menuPantauan,
                            )

                            Routes.KAPRODI -> KaprodiScreen(
                                session = session,
                                belumDibaca = pengumuman.belumDibaca,
                                onBukaPengumuman = pengumuman::bukaPanel,
                                menu = menuPantauan,
                            )

                            Routes.ABSENSI -> KelasAbsensiScreen(
                                tampilSholat = session.isWaliKelas,
                                onBukaSholat = { nav.navigate(Routes.SHOLAT) },
                                onBukaBantu = { nav.navigate(Routes.ABSENSI_BANTU) },
                                onBukaRekap = { nav.navigate(Routes.ABSENSI_REKAP) },
                                onPilihKelas = { id, _ -> nav.navigate("absensi/siswa/$id") },
                            )

                            Routes.JURNAL -> JurnalScreen(
                                onIsi = { id -> nav.navigate("jurnal/isi/$id") },
                                onBukaRiwayat = { nav.navigate(Routes.JURNAL_RIWAYAT) },
                            )

                            Routes.POIN -> CariSiswaScreen(
                                onPilih = { id -> nav.navigate("poin/siswa/$id") },
                            )

                            Routes.PROFIL -> ProfileScreen(
                                session = session,
                                onLogout = onLogout,
                                onUbahPassword = { nav.navigate(Routes.UBAH_PASSWORD) },
                            )
                        }
                    }
                }

                composable(
                    route = Routes.ABSENSI_SISWA,
                    arguments = listOf(navArgument("kelasId") { type = NavType.IntType }),
                ) { entry ->
                    val kelasId = entry.arguments?.getInt("kelasId") ?: return@composable

                    AbsensiSiswaScreen(
                        kelasId = kelasId,
                        onBack = { nav.popBackStack() },
                    )
                }

                composable(
                    route = Routes.JURNAL_ISI,
                    arguments = listOf(navArgument("jadwalId") { type = NavType.IntType }),
                ) { entry ->
                    val jadwalId = entry.arguments?.getInt("jadwalId") ?: return@composable

                    JurnalFormScreen(
                        jadwalId = jadwalId,
                        onBack = { nav.popBackStack() },
                        onSelesai = { nav.popBackStack() },
                    )
                }

                composable(
                    route = Routes.POIN_SISWA,
                    arguments = listOf(navArgument("siswaId") { type = NavType.IntType }),
                ) { entry ->
                    val siswaId = entry.arguments?.getInt("siswaId") ?: return@composable

                    PoinSiswaScreen(
                        bolehRemisi = true,
                        onBeriRemisi = { nav.navigate("poin/remisi/$siswaId") },
                        siswaId = siswaId,
                        onBack = { nav.popBackStack() },
                        onCatat = { nav.navigate("poin/catat/$siswaId") },
                        bolehHubungiWali = bolehHubungiWali,
                        onHubungiWali = { nav.navigate("poin/wali/$siswaId") },
                    )
                }

                composable(
                    route = Routes.POIN_CATAT,
                    arguments = listOf(navArgument("siswaId") { type = NavType.IntType }),
                ) { entry ->
                    val siswaId = entry.arguments?.getInt("siswaId") ?: return@composable

                    CatatPelanggaranScreen(
                        siswaId = siswaId,
                        onBack = { nav.popBackStack() },
                        onSelesai = { nav.popBackStack() },
                    )
                }

                composable(
                    route = Routes.POIN_WALI,
                    arguments = listOf(navArgument("siswaId") { type = NavType.IntType }),
                ) { entry ->
                    val siswaId = entry.arguments?.getInt("siswaId") ?: return@composable

                    KontakWaliScreen(
                        siswaId = siswaId,
                        onBack = { nav.popBackStack() },
                    )
                }

                composable(Routes.UBAH_PASSWORD) {
                    UbahPasswordScreen(
                        onBack = { nav.popBackStack() },
                        onSelesai = { nav.popBackStack() },
                    )
                }

                composable(Routes.SHOLAT) {
                    SholatKelasScreen(
                        onBack = { nav.popBackStack() },
                        onPilih = { kelasId, waktu -> nav.navigate("sholat/$waktu/$kelasId") },
                    )
                }

                composable(
                    route = Routes.SHOLAT_SISWA,
                    arguments = listOf(
                        navArgument("waktu") { type = NavType.StringType },
                        navArgument("kelasId") { type = NavType.IntType },
                    ),
                ) { entry ->
                    val waktu = entry.arguments?.getString("waktu") ?: return@composable
                    val kelasId = entry.arguments?.getInt("kelasId") ?: return@composable

                    SholatSiswaScreen(
                        waktu = waktu,
                        kelasId = kelasId,
                        onBack = { nav.popBackStack() },
                    )
                }
                composable(Routes.ABSENSI_BANTU) {
                    KelasBantuScreen(
                        onBack = { nav.popBackStack() },
                        onPilihKelas = { id, _ -> nav.navigate("absensi/siswa/$id") },
                    )
                }
                composable(Routes.ABSENSI_REKAP) {
                    RekapAbsensiScreen(onBack = { nav.popBackStack() })
                }
                composable(Routes.JURNAL_RIWAYAT) {
                    RiwayatJurnalScreen(onBack = { nav.popBackStack() })
                }
                composable(
                    route = Routes.POIN_REMISI,
                    arguments = listOf(navArgument("siswaId") { type = NavType.IntType }),
                ) { entry ->
                    val siswaId = entry.arguments?.getInt("siswaId") ?: return@composable

                    BeriRemisiScreen(
                        siswaId = siswaId,
                        onBack = { nav.popBackStack() },
                        onSelesai = { nav.popBackStack() },
                    )
                }
                composable(Routes.KEPATUHAN) {
                    KepatuhanScreen(
                        onBack = { nav.popBackStack() },
                        onBukaGuru = { id, dari, sampai ->
                            nav.navigate("pimpinan/kepatuhan/$id?dari=$dari&sampai=$sampai")
                        },
                    )
                }
                composable(
                    route = Routes.KEPATUHAN_GURU,
                    arguments = listOf(
                        navArgument("guruId") { type = NavType.IntType },
                        navArgument("dari") { type = NavType.StringType; nullable = true; defaultValue = null },
                        navArgument("sampai") { type = NavType.StringType; nullable = true; defaultValue = null },
                    ),
                ) { entry ->
                    val guruId = entry.arguments?.getInt("guruId") ?: return@composable

                    DetailKepatuhanScreen(
                        guruId = guruId,
                        dari = entry.arguments?.getString("dari"),
                        sampai = entry.arguments?.getString("sampai"),
                        onBack = { nav.popBackStack() },
                    )
                }

                composable(Routes.DATA_GURU) {
                    DataGuruScreen(
                        onBack = { nav.popBackStack() },
                        onBukaGuru = { id -> nav.navigate("pimpinan/guru/$id") },
                    )
                }
                composable(
                    route = Routes.DATA_GURU_DETAIL,
                    arguments = listOf(navArgument("guruId") { type = NavType.IntType }),
                ) { entry ->
                    val guruId = entry.arguments?.getInt("guruId") ?: return@composable

                    DetailGuruScreen(
                        guruId = guruId,
                        onBack = { nav.popBackStack() },
                    )
                }

                composable(Routes.KEHADIRAN) {
                    KehadiranScreen(
                        onBack = { nav.popBackStack() },
                        onBukaKelas = { id, tanggal ->
                            nav.navigate("pimpinan/kehadiran/$id?tanggal=$tanggal")
                        },
                    )
                }
                composable(
                    route = Routes.KEHADIRAN_KELAS,
                    arguments = listOf(
                        navArgument("kelasId") { type = NavType.IntType },
                        navArgument("tanggal") { type = NavType.StringType; nullable = true; defaultValue = null },
                    ),
                ) { entry ->
                    val kelasId = entry.arguments?.getInt("kelasId") ?: return@composable

                    DetailKehadiranScreen(
                        kelasId = kelasId,
                        tanggal = entry.arguments?.getString("tanggal"),
                        onBack = { nav.popBackStack() },
                    )
                }
                composable(Routes.JADWAL_SEKOLAH) {
                    JadwalSekolahScreen(onBack = { nav.popBackStack() })
                }
            }
            // Lonceng melayang hanya di tab selain Beranda (di Beranda ia ada di dalam kartu sambutan)
            if (rute == Routes.MAIN && pagerState.currentPage != 0) {
                LoncengPengumuman(
                    belumDibaca = pengumuman.belumDibaca,
                    onClick = pengumuman::bukaPanel,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 2.dp, end = 10.dp),
                )
            }

            // Panel dari kanan, di atas semuanya termasuk menu bawah
            PanelPengumuman(pengumuman, bolehKelola = session.adalahPimpinan)

            if (tampilPilihBeranda) {
                PilihBerandaDialog(
                    pilihan = daftarBeranda,
                    aktif = beranda,
                    onPilih = {
                        berandaDipilih = it.name
                        tampilPilihBeranda = false
                    },
                    onTutup = { tampilPilihBeranda = false },
                )
            }
            // Notifikasi dalam aplikasi: paling atas, di atas semua layar
            NotifikasiHost(modifier = Modifier.align(Alignment.TopCenter))
        }
    }
}