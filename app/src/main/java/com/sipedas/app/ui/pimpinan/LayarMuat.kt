package com.sipedas.app.ui.pimpinan

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sipedas.app.data.api.toUserMessage
import kotlinx.coroutines.launch
import retrofit2.HttpException
import androidx.compose.foundation.layout.BoxScope

/* ---------- Keadaan muat data ---------- */

sealed interface Muat<out T> {
    data object Loading : Muat<Nothing>
    data object Unauthorized : Muat<Nothing>
    data class Error(val message: String) : Muat<Nothing>
    data class Success<T>(val data: T) : Muat<T>
}

// ViewModel umum: cukup beri fungsi pengambil data
class MuatViewModel<T>(private val ambil: suspend () -> T) : ViewModel() {

    var state by mutableStateOf<Muat<T>>(Muat.Loading)
        private set

    var refreshing by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch { muat() }
    }

    fun muatUlang() {
        if (refreshing) return

        viewModelScope.launch {
            refreshing = true
            muat()
            refreshing = false
        }
    }

    fun cobaLagi() {
        state = Muat.Loading
        viewModelScope.launch { muat() }
    }

    private suspend fun muat() {
        runCatching { ambil() }
            .onSuccess { state = Muat.Success(it) }
            .onFailure { e ->
                state = if (e is HttpException && e.code() == 401) {
                    Muat.Unauthorized
                } else {
                    Muat.Error(e.toUserMessage())
                }
            }
    }

    companion object {
        fun <T> pabrik(ambil: suspend () -> T) = viewModelFactory {
            initializer { MuatViewModel(ambil) }
        }
    }
}

/* ---------- Kerangka layar: loading, error, tarik untuk menyegarkan ---------- */

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> LayarMuat(
    viewModel: MuatViewModel<T>,
    modifier: Modifier = Modifier,
    tarik: Boolean = true,
    isi: @Composable (T) -> Unit,
) {
    val konten: @Composable BoxScope.() -> Unit = {
        when (val s = viewModel.state) {
            Muat.Loading -> Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) { CircularProgressIndicator() }

            is Muat.Error -> Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(s.message, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
                Button(
                    onClick = viewModel::cobaLagi,
                    modifier = Modifier.padding(top = 16.dp),
                ) { Text("Coba lagi") }
            }

            // Sesi berakhir ditangani terpusat oleh ApiClient.onUnauthorized
            Muat.Unauthorized -> Unit

            is Muat.Success -> isi(s.data)
        }
    }

    if (tarik) {
        PullToRefreshBox(
            isRefreshing = viewModel.refreshing,
            onRefresh = viewModel::muatUlang,
            modifier = modifier.fillMaxSize(),
            content = konten,
        )
    } else {
        Box(modifier.fillMaxSize(), content = konten)
    }
}

/* ---------- Tombol pilihan bulat (filter) ---------- */

@Composable
fun PilihanChip(teks: String, aktif: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(if (aktif) MaterialTheme.colorScheme.primary else Color(0x0F000000))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 7.dp),
    ) {
        Text(
            teks,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = if (aktif) Color.White else PimpinanWarna.Abu700,
        )
    }
}