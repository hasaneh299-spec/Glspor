package com.example.data

enum class NewsLanguage(
    val code: String,
    val flag: String,
    val nativeName: String,
    val isRtl: Boolean,
    val query: String,
    val hl: String,
    val gl: String,
    val ceid: String
) {
    AR("ar", "🇸🇦", "العربية", true, "(\"كرة القدم\" OR \"دوري أبطال أوروبا\" OR \"الدوري الإنجليزي\" OR \"الدوري الإسباني\" OR \"دوري روشن\" OR \"ريال مدريد\" OR \"برشلونة\") -سياسة -حرب -انتخابات -غزة -إسرائيل -أوكرانيا -ترامب -وزير -حكومة", "ar", "EG", "EG:ar"),
    EN("en", "🇬🇧", "English", false, "football soccer news", "en-US", "US", "US:en"),
    FR("fr", "🇫🇷", "Français", false, "football ligue 1 mercato", "fr", "FR", "FR:fr"),
    ES("es", "🇪🇸", "Español", false, "fútbol LaLiga fichajes", "es", "ES", "ES:es"),
    DE("de", "🇩🇪", "Deutsch", false, "Fußball Bundesliga Transfers", "de", "DE", "DE:de"),
    IT("it", "🇮🇹", "Italiano", false, "calcio Serie A calciomercato", "it", "IT", "IT:it"),
    PT("pt", "🇧🇷", "Português", false, "futebol notícias mercado", "pt-BR", "BR", "BR:pt-419"),
    TR("tr", "🇹🇷", "Türkçe", false, "futbol süper lig transfer", "tr", "TR", "TR:tr");

    companion object {
        fun fromCode(code: String): NewsLanguage = entries.firstOrNull { it.code == code } ?: AR
    }
}

data class TranslationResult(
    val targetLanguage: NewsLanguage,
    val title: String,
    val body: String,
    val isPlaceholder: Boolean,
    val notice: String? = null
)

interface NewsTranslationRepository {
    suspend fun translateArticle(
        article: NewsArticle,
        targetLanguage: NewsLanguage,
        uiLanguage: AppLanguage
    ): TranslationResult
}

/**
 * Placeholder implementation used when Firebase AI Logic is not enabled.
 * Clearly labels previews and informs users that AI translation requires Firebase.
 */
class PlaceholderNewsTranslationRepository : NewsTranslationRepository {
    override suspend fun translateArticle(
        article: NewsArticle,
        targetLanguage: NewsLanguage,
        uiLanguage: AppLanguage
    ): TranslationResult {
        val noticeText = if (uiLanguage == AppLanguage.AR) {
            "الترجمة التلقائية بالذكاء الاصطناعي تتطلب تفعيل Firebase AI Logic — يمكنك تصفح الأخبار الأصلية المباشرة بجميع اللغات الثماني من الشريط العلوي."
        } else {
            "AI article translation requires Firebase AI Logic. You can switch between live native news feeds in all 8 languages using the language bar above."
        }
        val baseTitle = article.displayTitle(uiLanguage)
        val baseBody = article.displayBody(uiLanguage)
        return TranslationResult(
            targetLanguage = targetLanguage,
            title = "[${targetLanguage.nativeName} • Preview] $baseTitle",
            body = baseBody,
            isPlaceholder = true,
            notice = noticeText
        )
    }
}
