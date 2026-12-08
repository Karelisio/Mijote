package com.karelisio.mijote.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class VoiceCommandsTest {
    @Test
    fun frenchCommands() {
        assertEquals(VoiceCommand.Next, parseVoiceCommand("Suivant"))
        assertEquals(VoiceCommand.Next, parseVoiceCommand("étape suivante s'il te plaît"))
        assertEquals(VoiceCommand.Previous, parseVoiceCommand("Précédent"))
        assertEquals(VoiceCommand.Previous, parseVoiceCommand("l'étape précédente"))
        assertEquals(VoiceCommand.Repeat, parseVoiceCommand("Répète"))
        assertEquals(VoiceCommand.Repeat, parseVoiceCommand("tu peux répéter"))
        assertEquals(VoiceCommand.Timer, parseVoiceCommand("lance le minuteur"))
    }

    @Test
    fun englishCommands() {
        assertEquals(VoiceCommand.Next, parseVoiceCommand("Next"))
        assertEquals(VoiceCommand.Next, parseVoiceCommand("next step please"))
        assertEquals(VoiceCommand.Previous, parseVoiceCommand("previous"))
        assertEquals(VoiceCommand.Previous, parseVoiceCommand("go back"))
        assertEquals(VoiceCommand.Repeat, parseVoiceCommand("Repeat that"))
        assertEquals(VoiceCommand.Timer, parseVoiceCommand("start the timer"))
    }

    @Test
    fun otherSpeechIsIgnored() {
        assertNull(parseVoiceCommand(""))
        assertNull(parseVoiceCommand("ajoute le sel"))
        // Whole words only.
        assertNull(parseVoiceCommand("nextdoor"))
        assertNull(parseVoiceCommand("timers"))
    }

    @Test
    fun firstCommandWordAndFirstMatchingHypothesis() {
        assertEquals(VoiceCommand.Previous, parseVoiceCommand("retour puis suivant"))
        assertEquals(VoiceCommand.Timer, parseVoiceCommand(listOf("mini tour", "minuteur", "suivant")))
        assertNull(parseVoiceCommand(emptyList()))
    }

    @Test
    fun listeningBackoffGrowsAfterErrorsAndIsCapped() {
        assertEquals(0, listenBackoffMs(0))
        assertEquals(500, listenBackoffMs(1))
        assertEquals(1_000, listenBackoffMs(2))
        assertEquals(4_000, listenBackoffMs(4))
        assertEquals(8_000, listenBackoffMs(5))
        assertEquals(8_000, listenBackoffMs(50))
    }
}
