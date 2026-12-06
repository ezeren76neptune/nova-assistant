package app.nova.assistant.agent

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Calendar

/** The phrases that decide when reminders fire and whether a confirm counts as yes. */
class ParseTest {
    private val now = Calendar.getInstance().apply { set(2026, Calendar.DECEMBER, 5, 10, 0, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis

    private fun at(s: String) = TextParse.parseWhen(s, now)
    private fun clock(millis: Long?) = Calendar.getInstance().apply { timeInMillis = millis!! }.let {
        "${it.get(Calendar.DAY_OF_MONTH)} ${it.get(Calendar.HOUR_OF_DAY)}:${it.get(Calendar.MINUTE)}"
    }

    @Test fun daysAndWeeks() {
        assertEquals(now + 2 * 86_400_000L, at("in 2 days"))
        assertEquals(now + 7 * 86_400_000L, at("in a week"))
        assertEquals(3 * 86_400, TextParse.parseDurationSeconds("3 days"))
    }

    @Test fun clockTimes() {
        assertEquals("6 15:0", clock(at("tomorrow at 3")))
        assertEquals("5 18:45", clock(at("quarter to 7 pm")))
        assertEquals(now + 90 * 60_000L, at("in an hour and a half"))
        assertEquals(5400, TextParse.parseDurationSeconds("an hour and a half"))
    }

    @Test fun yesNo() {
        assertEquals(false, Agent.yesNo("okay wait, don't send it"))
        assertEquals(false, Agent.yesNo("sure, no wait"))
        assertEquals(false, Agent.yesNo("cancel"))
        assertEquals(true, Agent.yesNo("yes send it"))
        assertEquals(true, Agent.yesNo("Okay."))
        assertNull(Agent.yesNo("what time is it"))
    }
}
