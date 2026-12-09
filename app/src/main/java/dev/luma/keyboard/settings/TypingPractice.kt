package dev.luma.keyboard.settings

/** One practice line: what to type (Telex keys) and the text it should produce. */
data class PracticeSample(val keys: String, val expected: String)

/** How much of [PracticeSample.expected] the user has typed correctly so far. */
data class PracticeProgress(val matched: Int, val total: Int, val wrongAt: Int?, val done: Boolean)

object TypingPractice {
    val samples: List<PracticeSample> = listOf(
        PracticeSample("xin chaof cacs banj", "Xin chào các bạn"),
        PracticeSample("hoom nay trowif ddepj quas", "Hôm nay trời đẹp quá"),
        PracticeSample("nguwowif dduwowngf truwowngf chuyeenr nghieeng", "Người đường trường chuyển nghiêng"),
        PracticeSample("chuaw muaw cuawr quawng", "Chưa mưa cửa quăng"),
        PracticeSample("tieengs Vieetj", "Tiếng Việt"),
    )

    /** Compares by Unicode code points; letter case is ignored so auto-capitalisation never counts as an error. */
    fun progress(expected: String, typed: String): PracticeProgress {
        val want = expected.trim().codePoints().toArray()
        val got = typed.trim().codePoints().toArray()
        var matched = 0
        while (matched < want.size && matched < got.size && sameChar(want[matched], got[matched])) matched++
        val wrongAt = if (matched < got.size && matched < want.size) matched else null
        val done = matched == want.size && got.size == want.size
        return PracticeProgress(matched, want.size, wrongAt, done)
    }

    private fun sameChar(a: Int, b: Int) =
        a == b || Character.toLowerCase(a) == Character.toLowerCase(b)
}
