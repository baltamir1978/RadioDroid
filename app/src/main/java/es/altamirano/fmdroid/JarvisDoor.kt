package es.altamirano.fmdroid

import android.os.Handler
import android.os.Looper
import es.altamirano.common.jarvis.JarvisLink
import es.altamirano.fmdroid.playback.LyricsState
import es.altamirano.fmdroid.core.matchStation
import es.altamirano.fmdroid.data.Station
import es.altamirano.fmdroid.net.RadioBrowser
import es.altamirano.fmdroid.playback.Connection
import es.altamirano.fmdroid.playback.SleepTimer
import es.altamirano.fmdroid.ui.PlayerController
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

/**
 * Lo que Jarvis (el asistente) puede hacer con la radio: «pon Radio 3», «¿qué suena?», «apágala en media
 * hora». Ver `JarvisLink` en droid-common: sólo contesta a la app de Jarvis, comprobando su firma.
 */
class JarvisDoor : JarvisLink() {
    override val app = "FMDroid"
    override val about = "La radio por internet de Bruno: sus emisoras guardadas, cualquier otra del mundo, qué canción suena y su letra."

    override val orders = listOf(
        Order("emisoras", "Las emisoras guardadas («Mis Emisoras»), en su orden."),
        Order(
            "poner", "Pone una emisora: primero se busca entre las guardadas y, si no está, en el directorio mundial (suena la más votada).",
            mapOf("emisora" to "el nombre, como lo diga Bruno", "pais" to "código de país de dos letras para buscar fuera de las guardadas (opcional; por defecto ES)"),
        ),
        Order("buscar", "Busca emisoras en el directorio mundial sin poner ninguna.", mapOf("texto" to "nombre o parte", "pais" to "código de dos letras (opcional)")),
        Order("guardar", "Añade a «Mis Emisoras» la emisora que está sonando (si no estaba)."),
        Order("sonando", "Qué emisora suena, la canción y el artista si se saben, y si está conectada o en pausa."),
        Order("letra", "La letra de la canción que suena, si se ha encontrado."),
        Order("control", "Pausa, sigue o para la radio.", mapOf("accion" to "pausa | seguir | parar")),
        Order("apagado", "Temporizador de apagado.", mapOf("minutos" to "en cuántos minutos se calla; 0 lo cancela")),
        Order("historial", "Las últimas canciones escuchadas.", mapOf("cuantas" to "por defecto 15", "favoritas" to "true = sólo las guardadas con el corazón")),
    )

    private var player: PlayerController? = null

    /** El reproductor se maneja en el hilo principal (Media3 lo exige); las órdenes llegan en otro. */
    private fun onMain(block: (PlayerController) -> Unit) {
        val done = CountDownLatch(1)
        Handler(Looper.getMainLooper()).post {
            try {
                block(player ?: PlayerController(context!!).also { player = it })
            } finally {
                done.countDown()
            }
        }
        done.await(5, TimeUnit.SECONDS)
    }

    override fun run(order: String, args: JSONObject): JSONObject {
        val fm = context!!.fm
        return when (order) {
            "emisoras" -> JSONObject().put("emisoras", JSONArray(fm.stations.stations.value.map { it.name }))
            "poner" -> {
                val wanted = args.optString("emisora")
                val own = fm.stations.stations.value
                val station = matchStation(wanted, own.map { it.name })?.let { own[it] }
                    ?: runBlocking { RadioBrowser.search(wanted, args.optString("pais").ifBlank { "ES" }.uppercase(), 5) }.firstOrNull()
                    ?: runBlocking { RadioBrowser.search(wanted, null, 5) }.firstOrNull()
                    ?: return JSONObject().put("error", "no encuentro ninguna emisora «$wanted»")
                onMain { it.play(station) }
                describe(station).put("ok", true).put("guardada", fm.stations.contains(station))
            }
            "buscar" -> {
                val found = runBlocking { RadioBrowser.search(args.optString("texto"), args.optString("pais").ifBlank { null }?.uppercase(), 15) }
                JSONObject().put("emisoras", JSONArray(found.map(::describe)))
            }
            "guardar" -> {
                val station = fm.nowPlaying.state.value.station ?: return JSONObject().put("error", "no suena ninguna emisora")
                JSONObject().put("ok", true).put("emisora", station.name).put("nueva", fm.stations.add(station))
            }
            "sonando" -> {
                val now = fm.nowPlaying.state.value
                JSONObject().put("emisora", now.station?.name ?: JSONObject.NULL).put(
                    "estado",
                    when (now.connection) {
                        Connection.PLAYING -> "sonando"
                        Connection.PAUSED -> "en pausa"
                        Connection.CONNECTING, Connection.RECONNECTING -> "conectando"
                        Connection.IDLE -> "parada"
                    },
                ).apply {
                    now.song?.let { put("cancion", it.track); put("artista", it.artist ?: JSONObject.NULL) }
                    SleepTimer.minutesLeft(SleepTimer.endsAt.value)?.let { put("se_apaga_en_minutos", it) }
                }
            }
            "letra" -> {
                val now = fm.nowPlaying.state.value
                val found = now.lyrics as? LyricsState.Found ?: return JSONObject().put("error", "no hay letra de lo que suena")
                JSONObject().put("cancion", now.song?.track.orEmpty()).put("letra", found.lyrics.lines.joinToString("\n").take(6000))
            }
            "control" -> {
                when (args.optString("accion").lowercase()) {
                    "parar" -> onMain { it.stop() }
                    "pausa", "pausar" -> if (fm.nowPlaying.state.value.connection != Connection.PAUSED) onMain { it.toggle() }
                    "seguir", "reproducir" -> if (fm.nowPlaying.state.value.connection != Connection.PLAYING) onMain { it.toggle() }
                    else -> return JSONObject().put("error", "acción desconocida: pausa, seguir o parar")
                }
                JSONObject().put("ok", true)
            }
            "apagado" -> {
                val minutes = args.optInt("minutos", 0)
                if (minutes > 0) SleepTimer.set(minutes) else SleepTimer.cancel()
                JSONObject().put("ok", true).put("minutos", minutes)
            }
            "historial" -> {
                val only = args.optBoolean("favoritas", false)
                val songs = fm.history.songs.value.filter { !only || it.favorite }.take(args.optInt("cuantas", 15).coerceIn(1, 100))
                JSONObject().put("canciones", JSONArray(songs.map {
                    JSONObject().put("cancion", it.title).put("artista", it.artist ?: JSONObject.NULL)
                        .put("emisora", it.stationName).put("cuando", it.listenedAt).put("favorita", it.favorite)
                }))
            }
            else -> JSONObject().put("error", "no sé qué es «$order»")
        }
    }

    private fun describe(station: Station) =
        JSONObject().put("emisora", station.name).put("pais", station.country ?: JSONObject.NULL).put("genero", station.genre ?: JSONObject.NULL)
}
