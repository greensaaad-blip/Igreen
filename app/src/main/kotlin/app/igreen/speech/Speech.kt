package app.igreen.speech

interface Speaker {
    suspend fun say(text: String, speed: Float)
}

interface Listener {
    /** Records once until the speaker stops or maxSeconds pass. Returns "" on silence. */
    suspend fun listenOnce(maxSeconds: Int = 8): String
}
