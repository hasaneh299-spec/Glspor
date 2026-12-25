package com.example.data

import kotlinx.coroutines.delay

/**
 * Single abstraction for all AI-powered football analysis and assistant features.
 *
 * Currently backed by [PlaceholderAiRepository] because Firebase AI Logic has not
 * been enabled. Once Firebase is enabled, swap in a Firebase AI Logic implementation
 * behind this interface without changing UI screens.
 */
interface AiRepository {
    val isLiveAiEnabled: Boolean

    suspend fun askFootballAssistant(
        question: String,
        matchesContext: String,
        language: AppLanguage
    ): String

    suspend fun analyzeMatch(
        matchLabel: String,
        language: AppLanguage
    ): String
}

data class AiChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val isPlaceholder: Boolean = false
)

class PlaceholderAiRepository : AiRepository {
    override val isLiveAiEnabled: Boolean = false

    override suspend fun askFootballAssistant(
        question: String,
        matchesContext: String,
        language: AppLanguage
    ): String {
        delay(450)
        val trimmed = question.trim()
        return if (language == AppLanguage.AR) {
            buildString {
                appendLine("[رد تجريبي — يتطلب تفعيل Firebase لتشغيل الذكاء الاصطناعي الحقيقي]")
                appendLine()
                appendLine("سؤالك: \"$trimmed\"")
                appendLine()
                appendLine("• مثال على التحليل التكتيكي: عند مقارنة الفرق في المواجهات الكبرى، يُنصح بمراقبة السيطرة على خط الوسط، التحولات السريعة، والكرات الثابتة.")
                if (matchesContext.isNotBlank()) {
                    appendLine("• السياق الحالي متاح للربط فور تفعيل الذكاء الاصطناعي المباشر عبر Firebase.")
                }
            }.trim()
        } else {
            buildString {
                appendLine("[Sample placeholder response — enable Firebase for live AI]")
                appendLine()
                appendLine("Your prompt: \"$trimmed\"")
                appendLine()
                appendLine("• Example tactical note: In big fixtures, look at midfield control, counter-attack transitions, and set-piece efficiency.")
                if (matchesContext.isNotBlank()) {
                    appendLine("• Live match context is ready to connect once Firebase AI Logic is enabled.")
                }
            }.trim()
        }
    }

    override suspend fun analyzeMatch(
        matchLabel: String,
        language: AppLanguage
    ): String {
        delay(450)
        return if (language == AppLanguage.AR) {
            "[تحليل تجريبي — يتطلب تفعيل Firebase]\n\nمعاينة عامة لمباراة $matchLabel: راقب بداية الشوط الأول، ضغط الأطراف، ودقة التمريرات في الثلث الأخير."
        } else {
            "[Sample analysis — requires Firebase]\n\nGeneral preview for $matchLabel: watch the opening 15 minutes, wide-area pressing, and final-third passing accuracy."
        }
    }
}
