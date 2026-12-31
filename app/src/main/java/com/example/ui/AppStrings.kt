package com.example.ui

enum class AppLanguage {
    BN,
    EN,
}

fun tr(lang: AppLanguage, bn: String, en: String): String {
    return if (lang == AppLanguage.BN) bn else en
}

data class EmotionTag(
    val tag: String,
    val labelBn: String,
    val labelEn: String,
)

val INLINE_EMOTION_TAGS = listOf(
    EmotionTag("[laughter]", "হাসি", "Laugh"),
    EmotionTag("[whispering]", "ফিসফিস", "Whisper"),
    EmotionTag("[sigh]", "দীর্ঘশ্বাস", "Sigh"),
    EmotionTag("[pause]", "বিরতি", "Pause"),
    EmotionTag("[excited]", "উচ্ছ্বাস", "Excited"),
    EmotionTag("[calmly]", "শান্তভাবে", "Calmly"),
)

data class DialogueLine(
    val id: Long,
    val speakerSlot: Int, // 1 = Host, 2 = Guest
    val text: String,
)

data class DialogueTemplate(
    val labelBn: String,
    val labelEn: String,
    val languageCode: String,
    val lines: List<Pair<Int, String>>,
)

val DIALOGUE_TEMPLATES = listOf(
    DialogueTemplate(
        labelBn = "টেক আড্ডা",
        labelEn = "Tech Chat",
        languageCode = "bn-BD",
        lines = listOf(
            1 to "স্বাগতম আজকের পডকাস্টে! এআই ভয়েস ক্লোনিং এখন কতটা স্বাভাবিক হয়ে গেছে, তাই না?",
            2 to "একদম! [laughter] আগে মনে হতো রোবট কথা বলছে, এখন তো আবেগ, বিরতি আর উষ্ণতাও ধরা যায়।",
            1 to "দারুণ বলেছেন। চলুন শ্রোতাদের জন্য আরও একটি দারুণ টিপস শেয়ার করি।",
        ),
    ),
    DialogueTemplate(
        labelBn = "বন্ধুর গল্প",
        labelEn = "Friendly Chat",
        languageCode = "bn-BD",
        lines = listOf(
            1 to "দোস্ত, এই বিকেলবেলায় একটু চা খেতে বেরোবি?",
            2 to "আরে নিশ্চয়ই! [excited] সারাদিন কাজের পর একটু আড্ডা হলে দারুণ জমে যাবে।",
            1 to "তাহলে ১০ মিনিটে নিচে নেমে আয়, আমি অপেক্ষা করছি।",
        ),
    ),
    DialogueTemplate(
        labelBn = "English Podcast",
        labelEn = "EN Podcast",
        languageCode = "en-US",
        lines = listOf(
            1 to "Welcome back to the studio! Today we are testing multi-speaker AI voices.",
            2 to "Thanks for having me! [laughter] It really feels like a real late-night radio show.",
            1 to "Especially with this warm background pad playing softly underneath.",
        ),
    ),
)
