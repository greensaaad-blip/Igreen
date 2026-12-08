package app.igreen.core.match

import app.igreen.core.content.Turn
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class HotwordsTest {
    @Test fun keywords_become_upper_case_lines_without_numbers_or_duplicates() {
        val turn = Turn("", "", listOf("x"),
            listOf(listOf("need", "would like"), listOf("2", "two"), listOf("ton", "tons"), listOf("Need")), emptyList())
        assertEquals("NEED\nWOULD LIKE\nTWO\nTON\nTONS", Hotwords.of(turn))
    }

    @Test fun punctuation_is_dropped_and_apostrophes_kept() {
        val turn = Turn("", "", listOf("x"), listOf(listOf("pre-harvest", "i'm", "15%")), emptyList())
        assertEquals("PRE HARVEST\nI'M", Hotwords.of(turn))
    }
}
