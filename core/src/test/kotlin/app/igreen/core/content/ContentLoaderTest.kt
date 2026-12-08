package app.igreen.core.content

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

class ContentLoaderTest {
    private fun level(turnAccepted: String = "[\"I need two tons\"]", secondTermId: String = "t2") = """
    {
      "number": 1, "id": "basics", "titleAr": "الأساسيات",
      "terms": [
        {"id": "t1", "en": "ton", "ar": "طن", "example": "Two tons, please.", "exampleAr": "طنان من فضلك."},
        {"id": "$secondTermId", "en": "price", "ar": "السعر", "example": "What is the price?", "exampleAr": "ما السعر؟"}
      ],
      "phrases": [{"id": "p1", "en": "Nice to meet you.", "ar": "تشرفت بمعرفتك.", "situation": "greeting"}],
      "dialogues": [{
        "id": "d1", "titleAr": "طلب كمية", "long": false,
        "turns": [{
          "supplier": "How much do you need?",
          "cueAr": "قل له إنك تحتاج طنين",
          "accepted": $turnAccepted,
          "keywords": [["need", "want"], ["2"], ["tons", "ton"]],
          "hints": ["I need two tons", "I need ...", "need"]
        }]
      }]
    }
    """.trimIndent()

    @Test
    fun parses_minimal_level() {
        val l = ContentLoader.parseLevel(level())
        assertEquals(1, l.number)
        assertEquals("الأساسيات", l.titleAr)
        assertEquals("ton", l.terms[0].en)
        assertEquals("greeting", l.phrases[0].situation)
        val t = l.dialogues[0].turns[0]
        assertEquals(listOf("I need two tons"), t.accepted)
        assertEquals(listOf("2"), t.keywords[1])
        assertEquals(3, t.hints.size)
    }

    @Test
    fun rejects_turn_without_accepted_answers() {
        val e = assertThrows<ContentException> { ContentLoader.parseLevel(level(turnAccepted = "[]")) }
        assertTrue(e.message!!.contains("turns[0].accepted"), e.message)
    }

    @Test
    fun rejects_duplicate_ids_within_level() {
        val e = assertThrows<ContentException> { ContentLoader.parseLevel(level(secondTermId = "t1")) }
        assertTrue(e.message!!.contains("t1"), e.message)
    }
}
