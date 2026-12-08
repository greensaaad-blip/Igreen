package app.igreen.speech

import android.annotation.SuppressLint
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

class SherpaListener(private val store: ModelStore) : Listener {
    private val rate = 16_000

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
                    modelType = "zipformer",
                ),
                enableEndpoint = true,
            ),
        )
    }

    @SuppressLint("MissingPermission") // the screen asks for RECORD_AUDIO before calling
    override suspend fun listenOnce(maxSeconds: Int): String = withContext(Dispatchers.Default) {
        val stream = recognizer.createStream()
        val minBuf = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val record = AudioRecord(MediaRecorder.AudioSource.VOICE_RECOGNITION, rate,
            AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT, maxOf(minBuf, rate / 5))
        val chunk = ShortArray(rate / 10)
        var text = ""
        try {
            record.startRecording()
            val limit = maxSeconds * 10
            var i = 0
            while (isActive && i < limit) {
                val n = record.read(chunk, 0, chunk.size)
                if (n <= 0) break
                stream.acceptWaveform(FloatArray(n) { chunk[it] / 32768f }, rate)
                while (recognizer.isReady(stream)) recognizer.decode(stream)
                text = recognizer.getResult(stream).text
                if (text.isNotBlank() && recognizer.isEndpoint(stream)) break
                i++
            }
        } finally {
            record.stop()
            record.release()
            stream.release()
        }
        text.trim().lowercase()
    }
}
