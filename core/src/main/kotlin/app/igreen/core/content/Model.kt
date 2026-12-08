package app.igreen.core.content

import kotlinx.serialization.Serializable

@Serializable
data class Term(val id: String, val en: String, val ar: String, val example: String, val exampleAr: String)

@Serializable
data class Phrase(val id: String, val en: String, val ar: String, val situation: String)

/** keywords: groups of synonyms; every group must be covered. hints: strongest first. */
@Serializable
data class Turn(
    val supplier: String,
    val cueAr: String,
    val accepted: List<String>,
    val keywords: List<List<String>>,
    val hints: List<String>,
)

@Serializable
data class Dialogue(val id: String, val titleAr: String, val long: Boolean, val turns: List<Turn>)

@Serializable
data class Level(
    val number: Int,
    val id: String,
    val titleAr: String,
    val terms: List<Term>,
    val phrases: List<Phrase>,
    val dialogues: List<Dialogue>,
)

class ContentException(message: String) : RuntimeException(message)
