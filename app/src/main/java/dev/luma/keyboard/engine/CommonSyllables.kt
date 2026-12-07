package dev.luma.keyboard.engine

/**
 * Common Vietnamese syllables of one or two letters that carry a diacritic, for the ALL-CAPS acronym rule
 * ([VietnameseComposer.foreignKeys]): "OS" → Ó or "NAS" → NÁ is a rare reading, so the keys stay; "CÓ" and "ĐI" stay Vietnamese.
 *
 * Generated from assets/glide/vi.tsv (wordfreq, CC BY-SA 4.0): syllables with Zipf ≥ 4.0. wordfreq has no one-letter
 * tokens, so those follow VietTelex CommonSyllables (MIT). Chat interjections below Zipf 4 are added by hand: ủa ừm ối ây ới.
 * Regenerate rather than edit the list by hand.
 */
internal object CommonSyllables {
    private val short: Set<String> by lazy { (WORDS.split(' ') + listOf("ủa", "ừm", "ối", "ây", "ới")).toHashSet() }
    fun commonShort(syllable: String) = syllable.lowercase() in short

    private val WORDS = """
        bà bá bã bè bé bê bì bí bò bó bù bơ bạ bả bẻ bế bề bể bệ bỉ bị bọ bỏ bố bồ bổ bộ bờ cà cá cò có cô cù
        cú cũ cơ cư cả cọ cỏ cố cổ cỗ cớ cờ cỡ cụ củ cứ cừ cử cự dã dê dì dò dù dĩ dư dạ dễ dị dỗ dở dỡ dụ dữ
        dự gà gã gì gò gõ gỗ gỡ hà há hè hò hô hư hạ hả hề hệ họ hố hồ hổ hỗ hộ hở kê kì kí ký kĩ kẻ kẽ kế kề
        kể kệ kỉ kỳ kỵ kỷ kỹ là lá lê lí lò lô lý lũ lơ lư lạ lẻ lẽ lề lễ lệ lọ lồ lỗ lộ lờ lỡ lữ mà má mã mê
        mì mò mô mù mĩ mũ mơ mạ mẹ mẻ mẽ mỏ mồ mổ mộ mờ mở mỡ mụ mỹ nà nè né nó nô nạ nề nọ nổ nỗ nộ nở nợ nụ
        nữ rã rò rô rõ rũ rẻ rẽ rể rễ rỉ rổ rỡ rủ sê sô sĩ sơ sư sẻ sẽ sỉ sọ số sổ sờ sở sợ sứ sử sự sỹ tà tá
        té tê tí tò tô tù tú tý tơ tư tạ tả tẻ tế tề tể tệ tỉ tị tỏ tố tổ tớ tờ tụ tủ tứ từ tử tự tỳ tỷ uỷ và
        vã vé vì ví vô võ vú vĩ vũ vả vẻ vẽ về vệ vị vỏ vỗ vờ vở vỡ vợ vụ xà xá xã xé xê xì xí xô xơ xạ xả xế
        xỉ xứ xử à ào á ác ái ám án áo áp âm ân âu ép ê êm ít óc ô ôi ôm ôn ù úc út úy ý ăn đa đe đi đo đà đá
        đã đè đê đó đô đả đẻ đẽ đế đề để đệ đỏ đố đồ đổ đỗ độ đỡ đủ ơ ơi ơn ư ưa ưu ạ ả ảo ấm ấn ấp ấu ấy ầm
        ẩm ẩn ốc ốm ồ ồn ổ ổn ớt ờ ở ủ ủi ủy ức ừ
    """.trimIndent().replace('\n', ' ')
}
