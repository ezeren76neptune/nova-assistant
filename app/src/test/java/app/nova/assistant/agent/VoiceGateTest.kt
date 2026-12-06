package app.nova.assistant.agent

import app.nova.assistant.speech.VoiceGate
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class VoiceGateTest {
    @Test fun quietLoudHangoverClosed() {
        val g = VoiceGate()
        var t = 0L
        repeat(50) { assertFalse(g.update(60.0, t)); t += 100 }   // quiet room: never decoded
        assertTrue(g.update(600.0, t)); assertTrue(g.opened)       // speech opens it
        t += 100
        assertTrue(g.update(60.0, t)); assertFalse(g.opened)       // pause between words: still open
        t += 1500
        assertFalse(g.update(60.0, t))                              // 1.5 s of quiet: closed
    }

    @Test fun steadyNoiseRaisesTheFloor() {
        val g = VoiceGate()
        var t = 0L
        repeat(50) { g.update(60.0, t); t += 100 }
        repeat(600) { g.update(150.0, t); t += 100 }                // a fan turns on: 60 s
        assertFalse(g.update(150.0, t))
        assertTrue(g.update(600.0, t + 100))
    }
}
