package app.igreen.speech

import android.content.Context
import app.igreen.core.download.DownloadPlan
import app.igreen.core.download.ModelFile
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

sealed interface ModelState {
    data object Missing : ModelState
    data class Downloading(val percent: Int) : ModelState
    data class Failed(val messageAr: String) : ModelState
    data object Ready : ModelState
}

class ModelStore(private val context: Context) {
    companion object {
        private const val ASR = "https://huggingface.co/csukuangfj/sherpa-onnx-streaming-zipformer-en-2023-06-26/resolve/main"
        private const val TTS = "https://huggingface.co/csukuangfj/vits-piper-en_US-lessac-medium/resolve/main"
        private const val ASR_P = "epoch-99-avg-1-chunk-16-left-128"

        // The 20M model dropped the first words of every sentence; this one keeps them.
        val ASR_ENCODER = ModelFile("asr2-encoder.int8.onnx", "$ASR/encoder-$ASR_P.int8.onnx",
            "563fde436d16cf7607cf408cd6b30909819d03162652ef389c2450ced3f45ac1", 71_083_163)
        val ASR_DECODER = ModelFile("asr2-decoder.onnx", "$ASR/decoder-$ASR_P.onnx",
            "7bf787f90b194b307e5a4ad6a34fadb4e748304c35f78a8d66358a05b13ee6ef", 2_092_621)
        val ASR_JOINER = ModelFile("asr2-joiner.int8.onnx", "$ASR/joiner-$ASR_P.int8.onnx",
            "d944208d660d67c8d72cd2acaeac971fa5ceb8c80e76c1968148846fedd6e297", 259_335)
        val ASR_TOKENS = ModelFile("asr2-tokens.txt", "$ASR/tokens.txt",
            "49e3c2646595fd907228b3c6787069658f67b17377c60aeb8619c4551b2316fb", 5_048)
        val TTS_MODEL = ModelFile("tts-en_US-lessac-medium.onnx", "$TTS/en_US-lessac-medium.onnx",
            "ea793a648ce0370665f99fbf891eae3b3a973565c72b08534bb5b2c04e8f2332", 63_201_425)
        val TTS_TOKENS = ModelFile("tts-tokens.txt", "$TTS/tokens.txt",
            "87c8ef66eae5473ed0cc0366b3964c736ca6c5f676c979522ea31234e47430b9", 921)

        val ALL = listOf(ASR_ENCODER, ASR_DECODER, ASR_JOINER, ASR_TOKENS, TTS_MODEL, TTS_TOKENS)
        val TOTAL_BYTES = ALL.sumOf { it.bytes }
    }

    val dir: File = File(context.filesDir, "models").apply { mkdirs() }
    val espeakDir: File = File(context.filesDir, "espeak-ng-data")
    private val verifiedMarker = File(dir, "verified.txt")

    private val _state = MutableStateFlow<ModelState>(if (pending().isEmpty()) ModelState.Ready else ModelState.Missing)
    val state: StateFlow<ModelState> = _state

    fun path(f: ModelFile): String = File(dir, f.name).absolutePath

    private fun verified(): Set<String> = if (verifiedMarker.exists()) verifiedMarker.readLines().toSet() else emptySet()

    private fun pending(): List<ModelFile> =
        DownloadPlan.next(ALL, ALL.associate { it.name to File(dir, it.name).length() }, verified())

    private val running = Mutex()

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Starts the download in the app's own scope, so leaving or rotating the screen does not cancel it.
     * Only one download runs at a time; a call while one is running does nothing.
     */
    fun start() {
        if (!running.tryLock()) return
        scope.launch { try { download() } finally { running.unlock() } }
    }

    private suspend fun download() = withContext(Dispatchers.IO) {
        _state.value = ModelState.Downloading(0)
        try {
            copyEspeak()
            DownloadPlan.stale(ALL, dir.list().orEmpty().toList()).forEach { File(dir, it).delete() }
            val todo = pending()
            var done = TOTAL_BYTES - todo.sumOf { it.bytes }
            for (f in todo) {
                val file = File(dir, f.name)
                if (file.length() > f.bytes) file.delete()
                val from = DownloadPlan.resumeFrom(f, file.length())
                if (from == 0L) file.delete()
                done += from
                fetch(f, file, from) { n ->
                    done += n
                    _state.value = ModelState.Downloading((done * 100 / TOTAL_BYTES).toInt())
                }
                if (sha256(file) != f.sha256) {
                    file.delete()
                    throw IllegalStateException("checksum")
                }
                verifiedMarker.appendText(f.name + "\n")
            }
            _state.value = ModelState.Ready
        } catch (e: kotlinx.coroutines.CancellationException) {
            _state.value = ModelState.Missing
            throw e
        } catch (e: Exception) {
            _state.value = ModelState.Failed("تعذر التنزيل. تأكد من الاتصال بالإنترنت ثم اضغط إعادة المحاولة.")
        }
    }

    private fun fetch(f: ModelFile, file: File, from: Long, progress: (Long) -> Unit) {
        val conn = URL(f.url).openConnection() as HttpURLConnection
        conn.connectTimeout = 20_000
        conn.readTimeout = 30_000
        if (from > 0) conn.setRequestProperty("Range", "bytes=$from-")
        val code = conn.responseCode
        val append = from > 0 && code == HttpURLConnection.HTTP_PARTIAL
        if (code !in 200..299) throw IllegalStateException("http $code")
        RandomAccessFile(file, "rw").use { out ->
            if (append) out.seek(from) else out.setLength(0)
            conn.inputStream.use { input ->
                val buf = ByteArray(64 * 1024)
                while (true) {
                    val n = input.read(buf)
                    if (n < 0) break
                    out.write(buf, 0, n)
                    progress(n.toLong())
                }
            }
        }
    }

    private fun sha256(file: File): String {
        val md = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buf = ByteArray(1 shl 16)
            while (true) {
                val n = input.read(buf)
                if (n < 0) break
                md.update(buf, 0, n)
            }
        }
        return md.digest().joinToString("") { "%02x".format(it) }
    }

    private fun copyEspeak() {
        val done = File(espeakDir, ".copied")
        if (done.exists()) return
        copyAssetDir("espeak-ng-data", espeakDir)
        done.createNewFile()
    }

    private fun copyAssetDir(asset: String, dest: File) {
        val children = context.assets.list(asset).orEmpty()
        if (children.isEmpty()) {
            dest.parentFile?.mkdirs()
            context.assets.open(asset).use { i -> FileOutputStream(dest).use { i.copyTo(it) } }
        } else {
            dest.mkdirs()
            children.forEach { copyAssetDir("$asset/$it", File(dest, it)) }
        }
    }
}
