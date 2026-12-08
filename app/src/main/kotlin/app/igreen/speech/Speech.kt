package app.igreen.speech

interface Speaker {
    suspend fun say(text: String, speed: Float)
}

interface Listener {
    /**
     * Records once until the speaker stops or maxSeconds pass. Returns "" on silence.
     * hotwords: expected words, one per line, that the recognizer should favour.
     */
    suspend fun listenOnce(maxSeconds: Int = 8, hotwords: String = ""): String
}
