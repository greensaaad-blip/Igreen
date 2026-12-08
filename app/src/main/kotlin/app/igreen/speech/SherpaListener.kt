package app.igreen.speech

import android.annotation.SuppressLint
import android.content.Context
import java.io.File
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import com.k2fsa.sherpa.onnx.OnlineModelConfig
import com.k2fsa.sherpa.onnx.OnlineRecognizer
import com.k2fsa.sherpa.onnx.OnlineRecognizerConfig
import com.k2fsa.sherpa.onnx.OnlineTransducerModelConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.isActive
import kotlinx.coroutines.withContext

class SherpaListener(private val context: Context, private val store: ModelStore) : Listener {
    private val rate = 16_000

    /**
     * Word-piece list for hotwords, made from the model's bpe.model with sentencepiece
     * (the model repository ships only bpe.model). Small text file bundled with the app.
     */
    private fun bpeVocab(): String {
        val f = File(context.filesDir, "asr2-bpe.vocab")
        if (!f.exists()) context.assets.open("asr/bpe.vocab").use { i -> f.outputStream().use { i.copyTo(it) } }
        return f.absolutePath
    }

    private val recognizer by lazy {
        OnlineRecognizer(
            assetManager = null,
            config = OnlineRecognizerConfig(
                modelConfig = OnlineModelConfig(
                    transducer = OnlineTransducerModelConfig(
                        encoder = store.path(ModelStore.ASR_ENCODER),
                        decoder = store.path(ModelStore.ASR_DECODER),
                        joiner = store.path(ModelStore.ASR_JOINER),
                    ),
                    tokens = store.path(ModelStore.ASR_TOKENS),
                    numThreads = 2,
                    modelingUnit = "bpe",
                    bpeVocab = bpeVocab(),
                ),
                enableEndpoint = true,
                // beam search recognises short single words better than greedy, and enables hotwords
                decodingMethod = "modified_beam_search",
                maxActivePaths = 4,
                hotwordsScore = 4.0f,
            ),
        )
    }

    @SuppressLint("MissingPermission") // the screen asks for RECORD_AUDIO before calling
    override suspend fun listenOnce(maxSeconds: Int, hotwords: String): String = withContext(Dispatchers.Default) {
        val stream = recognizer.createStream(hotwords)
        val minBuf = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val record = openRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, minBuf)
            ?: openRecord(MediaRecorder.AudioSource.MIC, minBuf)
            ?: run { stream.release(); throw IllegalStateException("الميكروفون غير متاح الآن، قد يكون تطبيق آخر يستخدمه.") }
        val chunk = ShortArray(rate / 10)
        var text = ""
        try {
            record.startRecording()
            if (record.recordingState != AudioRecord.RECORDSTATE_RECORDING)
                throw IllegalStateException("تعذر بدء التسجيل من الميكروفون.")
            val limit = maxSeconds * 10
            var i = 0
            while (isActive && i < limit) {
                val n = record.read(chunk, 0, chunk.size)
                if (n < 0) throw IllegalStateException("تعذرت قراءة الصوت من الميكروفون (رمز $n).")
                if (n == 0) continue
                stream.acceptWaveform(FloatArray(n) { chunk[it] / 32768f }, rate)
                while (recognizer.isReady(stream)) recognizer.decode(stream)
                text = recognizer.getResult(stream).text
                if (text.isNotBlank() && recognizer.isEndpoint(stream)) break
                i++
            }
        } finally {
            runCatching { record.stop() }
            record.release()
            stream.release()
        }
        text.trim().lowercase()
    }

    @SuppressLint("MissingPermission")
    private fun openRecord(source: Int, minBuf: Int): AudioRecord? {
        val r = runCatching {
            AudioRecord(source, rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, maxOf(minBuf, rate / 2))
        }.getOrNull() ?: return null
        if (r.state == AudioRecord.STATE_INITIALIZED) return r
        r.release()
        return null
    }
}
