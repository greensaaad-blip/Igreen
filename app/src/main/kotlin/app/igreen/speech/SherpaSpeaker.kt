package app.igreen.speech

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import com.k2fsa.sherpa.onnx.OfflineTts
import com.k2fsa.sherpa.onnx.OfflineTtsConfig
import com.k2fsa.sherpa.onnx.OfflineTtsModelConfig
import com.k2fsa.sherpa.onnx.OfflineTtsVitsModelConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class SherpaSpeaker(private val store: ModelStore) : Speaker {
    private val tts by lazy {
        OfflineTts(
            assetManager = null,
            config = OfflineTtsConfig(
                model = OfflineTtsModelConfig(
                    vits = OfflineTtsVitsModelConfig(
                        model = store.path(ModelStore.TTS_MODEL),
                        tokens = store.path(ModelStore.TTS_TOKENS),
                        dataDir = store.espeakDir.absolutePath,
                    ),
                    numThreads = 2,
                ),
            ),
        )
    }

    /** One voice at a time: the native engine is shared and overlapping audio is confusing. */
    private val lock = Mutex()

    override suspend fun say(text: String, speed: Float) = lock.withLock { speak(text, speed) }

    private suspend fun speak(text: String, speed: Float) = withContext(Dispatchers.Default) {
        val audio = tts.generate(text, sid = 0, speed = speed)
        if (audio.samples.isEmpty()) throw IllegalStateException("محرك الصوت لم يُخرج أي صوت.")
        val track = AudioTrack.Builder()
            .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
            .setAudioFormat(AudioFormat.Builder().setEncoding(AudioFormat.ENCODING_PCM_FLOAT)
                .setSampleRate(audio.sampleRate).setChannelMask(AudioFormat.CHANNEL_OUT_MONO).build())
            .setBufferSizeInBytes(audio.samples.size * 4)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()
        try {
            track.write(audio.samples, 0, audio.samples.size, AudioTrack.WRITE_BLOCKING)
            track.play()
            delay(audio.samples.size * 1000L / audio.sampleRate + 150)
        } finally {
            track.release()
        }
    }
}
