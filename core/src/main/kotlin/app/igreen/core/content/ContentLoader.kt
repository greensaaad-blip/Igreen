package app.igreen.core.content

import app.igreen.core.placement.PlacementItem
import kotlinx.serialization.SerializationException
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

object ContentLoader {
    internal val json = Json { ignoreUnknownKeys = false }

    fun parseLevel(text: String): Level {
        val level = try {
            json.decodeFromString(Level.serializer(), text)
        } catch (e: SerializationException) {
            throw ContentException("level: ${e.message}")
        } catch (e: IllegalArgumentException) {
            throw ContentException("level: ${e.message}")
        }
        validate(level)
        return level
    }

    fun parsePlacement(text: String): List<PlacementItem> {
        val items = try {
            json.decodeFromString(ListSerializer(PlacementItem.serializer()), text)
        } catch (e: SerializationException) {
            throw ContentException("placement: ${e.message}")
        } catch (e: IllegalArgumentException) {
            throw ContentException("placement: ${e.message}")
        }
        items.forEachIndexed { i, it -> validateTurn(it.turn, "placement[$i].turn") }
        return items
    }

    private fun validate(l: Level) {
        val ids = l.terms.map { it.id } + l.phrases.map { it.id } + l.dialogues.map { it.id }
        ids.groupBy { it }.filter { it.value.size > 1 }.keys.firstOrNull()?.let {
            throw ContentException("${l.id}: duplicate id $it")
        }
        l.dialogues.forEachIndexed { di, d ->
            d.turns.forEachIndexed { ti, t -> validateTurn(t, "${l.id}.dialogues[$di].turns[$ti]") }
        }
    }

    internal fun validateTurn(t: Turn, path: String) {
        if (t.accepted.isEmpty()) throw ContentException("$path.accepted is empty")
        if (t.keywords.isEmpty() || t.keywords.any { it.isEmpty() }) {
            throw ContentException("$path.keywords is empty")
        }
    }
}
