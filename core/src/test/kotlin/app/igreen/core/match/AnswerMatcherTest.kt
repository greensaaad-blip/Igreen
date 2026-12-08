package app.igreen.core.match

import app.igreen.core.content.Turn
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

class AnswerMatcherTest {
    private val turn = Turn(
        supplier = "How much do you need?",
        cueAr = "قل له إنك تحتاج طنين",
        accepted = listOf("I need two tons", "We need 2 tons please"),
        keywords = listOf(listOf("need", "want", "would like"), listOf("2"), listOf("tons", "ton")),
        hints = listOf("I need two tons", "I need ...", "need"),
    )

    @Test fun exact_with_digits_and_punctuation_is_good() =
        assertEquals(Verdict.GOOD, AnswerMatcher.match("I need 2 tons.", turn).verdict)

    @Test fun synonym_phrase_and_number_word_is_good() =
        assertEquals(Verdict.GOOD, AnswerMatcher.match("we would like two ton", turn).verdict)

    @Test fun missing_number_is_not_good_and_reports_group() {
        val r = AnswerMatcher.match("I need tons", turn)
        assertNotEquals(Verdict.GOOD, r.verdict)
        assertEquals(listOf(1), r.missingGroups)
    }

    @Test fun blank_is_empty() {
        assertEquals(Verdict.EMPTY, AnswerMatcher.match("", turn).verdict)
        assertEquals(Verdict.EMPTY, AnswerMatcher.match("   ", turn).verdict)
    }

    @Test fun unrelated_is_wrong() =
        assertEquals(Verdict.WRONG, AnswerMatcher.match("hello how are you", turn).verdict)

    @Test fun normalizer_expands_contractions_numbers_and_percent() {
        assertEquals(listOf("i", "am", "15", "percent"), Normalizer.normalize("I'm fifteen percent"))
        assertEquals(listOf("2500"), Normalizer.normalize("two thousand five hundred"))
        assertEquals(listOf("15", "percent"), Normalizer.normalize("15%"))
        assertEquals(listOf("pre", "harvest"), Normalizer.normalize("pre-harvest"))
    }

    private fun word(w: String) = Turn("", "", listOf(w), listOf(listOf(w)), emptyList())

    @Test fun one_letter_off_in_a_long_word_is_good() {
        assertEquals(Verdict.GOOD, AnswerMatcher.match("manufactorer", word("manufacturer")).verdict)
        assertEquals(Verdict.GOOD, AnswerMatcher.match("kilou", word("kilo")).verdict)
    }

    @Test fun a_word_split_in_two_by_the_recognizer_is_good() =
        assertEquals(Verdict.GOOD, AnswerMatcher.match("supply her", word("supplier")).verdict)

    @Test fun short_words_stay_exact() =
        assertNotEquals(Verdict.GOOD, AnswerMatcher.match("tan", word("ton")).verdict)

    @Test fun numbers_stay_exact() =
        assertNotEquals(Verdict.GOOD, AnswerMatcher.match("I need 3 tons", turn).verdict)

    @Test fun a_different_word_is_not_good() =
        assertNotEquals(Verdict.GOOD, AnswerMatcher.match("container", word("customer")).verdict)
}
