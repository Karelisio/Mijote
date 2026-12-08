package com.karelisio.mijote.domain

/* Hands-free cooking mode: what was heard → a command (French and English, whatever the app language). */

enum class VoiceCommand { Next, Previous, Repeat, Timer }

private val WORDS = mapOf(
    VoiceCommand.Next to setOf("suivant", "suivante", "next"),
    VoiceCommand.Previous to setOf("precedent", "precedente", "previous", "back", "retour"),
    VoiceCommand.Repeat to setOf("repete", "repeter", "repetez", "relis", "repeat", "again"),
    VoiceCommand.Timer to setOf("minuteur", "timer"),
)

private val WORD_SPLIT = Regex("[^a-z0-9]+")

/** The first command word heard ("étape suivante s'il te plaît" → Next), or null. */
fun parseVoiceCommand(heard: String): VoiceCommand? {
    for (word in normalizeText(heard).split(WORD_SPLIT)) {
        WORDS.entries.firstOrNull { word in it.value }?.let { return it.key }
    }
    return null
}

/** The first of the recognizer's hypotheses (best first) that holds a command. */
fun parseVoiceCommand(hypotheses: List<String>): VoiceCommand? = hypotheses.firstNotNullOfOrNull { parseVoiceCommand(it) }

/** Wait before listening again after [failures] errors in a row: 0 after a result, then 0.5 s doubling up to 8 s. */
fun listenBackoffMs(failures: Int): Long = if (failures <= 0) 0 else minOf(8_000L, 500L shl minOf(failures - 1, 4))
