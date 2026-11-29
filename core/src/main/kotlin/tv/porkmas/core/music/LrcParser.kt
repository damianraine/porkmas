package tv.porkmas.core.music

data class LrcLine(val timeMs: Long, val text: String)

object LrcParser {
    private val timePattern = Regex("""\[(\d{1,2}):(\d{2})[.:](\d{2,3})\]""")

    fun parse(lrc: String): List<LrcLine> =
        lrc.lineSequence()
            .mapNotNull { line ->
                val match = timePattern.find(line) ?: return@mapNotNull null
                val (min, sec, frac) = match.destructured
                val fracMs = when (frac.length) {
                    1 -> (frac.toLongOrNull() ?: 0L) * 100
                    2 -> (frac.toLongOrNull() ?: 0L) * 10 // centiseconds
                    else -> frac.toLongOrNull() ?: 0L
                }
                val timeMs = min.toLong() * 60_000 + sec.toLong() * 1_000 + fracMs
                val text = line.substring(match.range.last + 1).trim()
                if (text.isEmpty()) null else LrcLine(timeMs, text)
            }
            .sortedBy { it.timeMs }
            .distinctBy { it.timeMs to it.text }
            .toList()

    fun activeLineIndex(lines: List<LrcLine>, positionMs: Long): Int {
        if (lines.isEmpty()) return -1
        var idx = -1
        for (i in lines.indices) {
            if (lines[i].timeMs <= positionMs) idx = i
            else break
        }
        return idx
    }
}