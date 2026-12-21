package es.altamirano.fmdroid.playback

import android.os.SystemClock
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * El temporizador de apagado: a la hora puesta, la radio se pone en pausa (para dormirse con
 * ella). Vive en el proceso, como lo que suena: lo pone la pantalla y lo cumple [RadioService].
 * No se guarda: si el sistema cierra la app, la radio ya se ha callado.
 */
object SleepTimer {
    /** Las opciones que se ofrecen, en minutos. */
    val OPTIONS = listOf(15, 30, 45, 60, 90)

    private val _endsAt = MutableStateFlow<Long?>(null)
    /** Cuándo se apaga, en `SystemClock.elapsedRealtime()`; null si no hay temporizador. */
    val endsAt: StateFlow<Long?> = _endsAt.asStateFlow()

    fun set(minutes: Int) { _endsAt.value = SystemClock.elapsedRealtime() + minutes * 60_000L }
    fun cancel() { _endsAt.value = null }

    /** Minutos que quedan (redondeando hacia arriba), o null sin temporizador. */
    fun minutesLeft(endsAt: Long?, now: Long = SystemClock.elapsedRealtime()): Int? =
        endsAt?.let { ((it - now + 59_999L) / 60_000L).toInt().coerceAtLeast(0) }
}
