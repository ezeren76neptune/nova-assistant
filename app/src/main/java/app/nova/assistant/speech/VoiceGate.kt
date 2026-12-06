package app.nova.assistant.speech

/**
 * Decides whether a 100 ms mic chunk is worth decoding. Running Vosk on every chunk around the clock is
 * Nova's main battery cost; most of the day the room is quiet, so quiet chunks are skipped.
 * Tracks the room's noise floor and opens on anything clearly louder; stays open [hangMs] after the last
 * loud chunk so whole words and the pauses between them get decoded.
 * shortcut: fixed ratios tuned by reading, not measured on many phones; if wakes get missed, tune
 * [ratio]/[minRms] from the "gate opened" log lines (or turn the gate off in Settings).
 */
class VoiceGate(
    private val ratio: Double = 2.0,   // ~ +6 dB over the room
    private val minRms: Double = 40.0, // below this it's mic hiss, even in a silent room (int16 scale)
    private val hangMs: Long = 1500,
) {
    var floor = 0.0; private set
    private var lastLoud = Long.MIN_VALUE / 2
    var isOpen = false; private set
    var opened = false; private set

    /** Feed one chunk's RMS. Returns true when it should be decoded; [opened] marks the chunk that opened it. */
    fun update(rms: Double, nowMs: Long): Boolean {
        val loud = floor > 0 && rms > maxOf(floor * ratio, minRms)
        // falls fast, rises slowly: a few seconds of speech barely moves it, a fan or traffic catches up in ~5 s
        floor = when {
            floor <= 0 -> maxOf(rms, 1.0)
            rms < floor -> floor * 0.8 + rms * 0.2
            else -> floor * 0.995 + rms * 0.005
        }
        if (loud) lastLoud = nowMs
        val was = isOpen
        isOpen = nowMs - lastLoud < hangMs
        opened = isOpen && !was
        return isOpen
    }
}
