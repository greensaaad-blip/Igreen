package app.igreen.core.match

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class NormalizerNumbersTest {
    private fun n(s: String) = Normalizer.normalize(s)

    @Test fun decimals_spoken_and_typed_agree() {
        assertEquals(listOf("0.42"), n("zero point four two"))
        assertEquals(listOf("0.42"), n("0.42"))
        assertEquals(listOf("1.5", "tons"), n("one point five tons"))
    }

    @Test fun digit_by_digit_numbers_stay_separate() {
        assertEquals(listOf("2", "5"), n("two five"))
        assertEquals(listOf("20", "26"), n("twenty twenty six"))
        assertEquals(listOf("3", "60"), n("three sixty"))
    }

    @Test fun normal_compound_numbers_still_join() {
        assertEquals(listOf("25"), n("twenty five"))
        assertEquals(listOf("250"), n("two hundred and fifty"))
        assertEquals(listOf("64000"), n("sixty four thousand"))
        assertEquals(listOf("3200"), n("three thousand two hundred"))
    }

    @Test fun spelled_letters_join_into_one_word() {
        assertEquals(listOf("is", "it", "ec"), n("is it e c"))
        assertEquals(listOf("wg", "please"), n("W G please"))
    }
}
