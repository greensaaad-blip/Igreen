package app.igreen.core.match

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class RepeatTurnTest {
    private val turn = RepeatTurn.of("What's the active ingredient?", "ما المادة الفعالة؟")

    @Test fun same_sentence_is_good() =
        assertEquals(Verdict.GOOD, AnswerMatcher.match("what is the active ingredient", turn).verdict)

    @Test fun small_words_can_be_dropped() =
        assertEquals(Verdict.GOOD, AnswerMatcher.match("what active ingredient", turn).verdict)

    @Test fun missing_content_word_is_not_good() =
        assertEquals(Verdict.CLOSE, AnswerMatcher.match("what is the active", turn).verdict)

    @Test fun short_sentence_still_has_a_keyword() =
        assertEquals(Verdict.GOOD, AnswerMatcher.match("thanks", RepeatTurn.of("Thanks.", "شكراً")).verdict)
}
