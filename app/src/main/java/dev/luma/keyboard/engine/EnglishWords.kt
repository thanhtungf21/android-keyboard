package dev.luma.keyboard.engine

/**
 * Common English words that Telex mangles (office → ofice, message → mesage, more → mỏe). When "restore keys on a
 * wrong syllable" is on, these go back to the keys typed at the word boundary, even after a doubled-letter escape.
 *
 * Source: the EnglishCollisions list of VietTelex (MIT, Phil Trinh, https://github.com/ptrinh/VietTelex), itself
 * built from google-10000-english. Filtered for TKeyboard (tools: docs/systems/viettelex-comparison.md):
 * - dropped words that TKeyboard already leaves as typed (class, press);
 * - dropped words whose Telex result is a Vietnamese word in assets/glide/vi.tsv (cast → cát, rest → rét,
 *   these → thế), so Vietnamese always wins;
 * - dropped by hand: test (tét), most (mót).
 */
internal object EnglishWords {
    private val words: Set<String> = """
affair affairs affect affected affecting affects affiliate affiliated affiliates affiliation afford affordable
aircraft airport analysis architecture arizona arkansas arrange arranged arrangement arrangements array arrest
arrested arrival arrivals arrive arrived arrives arrow artists ask aspects assault assembled assembly assert
asserts assess assessed assessing assessment assessments asset assets assign assigned assignment assignments
assist assistance assistant assisted assists associate associated associates association associations assume
assumed assumes assuming assumption assumptions assurance assure assured awareness barbara barrel barrier
barriers barry basis bass berry bias boats border born boss boxes buffalo buffer business businesses busy buys
canada cardiff career careers carried carrier carriers carries carroll carry carrying cases cassette causes
cemetery census character characters charms charter chassis cherry cherrypick chess chief chosen coast coffee
congress consistent constitutes consultants cookbook cordless core corner corporate corporation correct
corrected correction corrections correctly correlation corruption costs currencies currency current currently
curriculum daddy darkness database databases december dedicated deemed deeper designs dies diff differ
difference differences different differential differently difficult difficulties difficulty diffs director
directories directors directory discounts discuss discussed discussion discussions disease diseases disk
disorders displays does donor donors doom door doors dose down effect effective effectively effects efficiency
efficient efficiently effort efforts ericsson error errors essay essays essence essential essentially
essentials essex establish established estimates exists expenses explorer express expressed expression gene
genes genre genres ghost gifts goes gore gossip guess guests guns guys hardcore hardcover hardware harris
harrison harry her here hire honors horrible horror horse hose hospitals hurricane institutions irrigation
islands issue issued issues kansas karma kerry kiss kissing kits larger larry law laws lesbians lesser lesson
lessons lies life lisk listings lists loans losses major maps marks marriage married marriott mask massage
massive meets mens merry mess message messages messaging messenger meters mirror mirrors miss missed missile
missing mission missions mississippi missouri mistress mixer more morris morrison moss motors murray narrative
narrow nasa necessary needed needle nginx nissan northern nose offense offensive offer offered offering
offerings offers office officer officers offices official officially officials offline offset offsetof
offshore or order ordered ordering orders organization organized pair pairs para paragraph parameter
parameters paris parks particular particularly partner partners partnership parts pass passage passed
passenger passengers passes passing passion passive passport passwd password passwords past pasta pays peer
peers pens per permission permissions perry personals persons pets physics pieces pierre pins pisk piss
pissing poems poor porn porno ports pose positions possess possession possibility possible possibly post posts
purposes pussy puts quarter questions raw reference references referred refuse remember remembered researchers
residents resistance response responses responsible results rise risk risks rooms rose russell russia russian
sass saw says seeker seekers seem seemed seems sees server servers session sessions sexo sierra soon sorry
suffer suffered suffering sufficient sufficiently surgery surrey surround surrounded surrounding sussex swiss
systems tariff task tasks teens term terms terrace terraform terrain terrible territories territory terror
terrorism terrorist terrorists terry tests themes themselves thongs those tier ties tiffany tire tires tissue
tomorrow tons toolbox town traffic transactions transferred transmission transsexual trees tries trips troops
turn turns unsubscribe uses versions verzeichnis vessel vessels visits war warranty wars wax websites wireless
wisconsin workers writer writers wrong xanax
""".split(' ', '\n').filter { it.isNotEmpty() }.toHashSet()

    /** [keys] are the raw keys of one word, any case. */
    fun restores(keys: String): Boolean = keys.length in 2..16 && keys.lowercase() in words

    /**
     * ALL-CAPS acronyms Telex mangles even into a common syllable or an escape (ASAP → ẤP, WWDC → WDC). From VietTelex
     * EnglishContextWords.capsAcronyms; it leaves out HDD (HĐ), DDOS (ĐÓ) and every vowel-less đ abbreviation (HĐND).
     */
    private val capsAcronyms = setOf("asap", "isp", "ussr", "wwdc", "wwf", "aapl", "eeg", "eek", "ootd", "awe")
    fun capsAcronym(keys: String) = keys.length in 3..5 && keys.all { it in 'A'..'Z' } && keys.lowercase() in capsAcronyms

    /**
     * Code acronyms glued after a capitalised name (MaxID, PosURL): not Vietnamese name initials such as PhươngTH.
     * From VietTelex EnglishContextWords.codeAcronyms, which leaves out pairs that are real initials (DB, PK, TS, VM…).
     */
    private val codeAcronyms = """
        id ids url uri api ui ux ok ip io os fk sql json xml html css js pdf csv uuid guid dto dao gb en vi us uk ai qr nft faq
    """.trim().split(' ').toHashSet()
    fun codeAcronym(letters: String) = letters.lowercase() in codeAcronyms
}
