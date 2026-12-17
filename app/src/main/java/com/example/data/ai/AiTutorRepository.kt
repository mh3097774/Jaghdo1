package com.example.data.ai

interface AiTutorRepository {
    val isCloudAiConnected: Boolean
    suspend fun generateConversationReply(
        languageNameFa: String,
        targetLanguageCode: String,
        userMessage: String,
        scenarioTopic: String
    ): AiTutorReply

    suspend fun explainGrammar(
        languageNameFa: String,
        sentence: String,
        question: String
    ): AiTutorReply
}

data class AiTutorReply(
    val targetLanguageReply: String,
    val persianTranslation: String,
    val coachingTipFa: String,
    val isPlaceholderSample: Boolean
)

/**
 * Fallback local tutor used when Firebase AI Logic is not enabled.
 * Clearly marks all responses as offline/sample responses per policy.
 */
class PlaceholderAiTutorRepository : AiTutorRepository {
    override val isCloudAiConnected: Boolean = false

    override suspend fun generateConversationReply(
        languageNameFa: String,
        targetLanguageCode: String,
        userMessage: String,
        scenarioTopic: String
    ): AiTutorReply {
        val clean = userMessage.trim().lowercase()
        return when (targetLanguageCode.lowercase()) {
            "de" -> when {
                "hallo" in clean || "guten" in clean -> AiTutorReply(
                    targetLanguageReply = "Hallo! Schön dich kennenzulernen. Wie geht es dir heute?",
                    persianTranslation = "سلام! از آشنایی با تو خوشحالم. امروز چطوری؟",
                    coachingTipFa = "پاسخ نمونه آفلاین: جمله شما برای شروع مکالمه عالی بود! برای اتصال به هوش مصنوعی زنده جغد، Firebase را فعال کنید.",
                    isPlaceholderSample = true
                )
                else -> AiTutorReply(
                    targetLanguageReply = "Sehr gut! Möchtest du noch ein Beispiel üben?",
                    persianTranslation = "بسیار عالی! دوست داری یک مثال دیگر تمرین کنی؟",
                    coachingTipFa = "پاسخ نمونه آفلاین (بدون نیاز به اینترنت). برای تحلیل هوشمند و گفت‌وگوی آزاد، Firebase AI Logic لازم است.",
                    isPlaceholderSample = true
                )
            }
            "fr" -> AiTutorReply(
                targetLanguageReply = "Bonjour ! C'est un très bon début. Qu'est-ce que tu aimes faire ?",
                persianTranslation = "سلام! شروع خیلی خوبی است. چه کاری دوست داری انجام بدهی؟",
                coachingTipFa = "پاسخ نمونه آفلاین جوجو؛ برای گفت‌وگوی زنده هوش مصنوعی، Firebase را متصل کنید.",
                isPlaceholderSample = true
            )
            "es" -> AiTutorReply(
                targetLanguageReply = "¡Hola! Muy bien dicho. ¿Cómo te llamas?",
                persianTranslation = "سلام! خیلی خوب گفتی. اسمت چیست؟",
                coachingTipFa = "پاسخ نمونه آفلاین جوجو؛ برای هوش مصنوعی زنده، فعال‌سازی Firebase لازم است.",
                isPlaceholderSample = true
            )
            else -> when {
                "hello" in clean || "hi" in clean -> AiTutorReply(
                    targetLanguageReply = "Hello there! Welcome to Joghd Cafe. What would you like to order today?",
                    persianTranslation = "سلام! به کافه جغد خوش آمدی. امروز چه سفارشی داری؟",
                    coachingTipFa = "نکته جوجو (پاسخ نمونه آفلاین): می‌توانی بگویی «I would like a tea, please.» برای گفت‌وگوی پویا با هوش مصنوعی، Firebase را فعال کن.",
                    isPlaceholderSample = true
                )
                "coffee" in clean || "tea" in clean || "water" in clean -> AiTutorReply(
                    targetLanguageReply = "Great choice! Coming right up. Would you like anything else?",
                    persianTranslation = "انتخاب عالی! الان آماده می‌شود. چیز دیگری هم میل دارید؟",
                    coachingTipFa = "نکته جوجو (پاسخ نمونه آفلاین): ترکیب «Would you like...» مودبانه‌ترین شکل پرسش است.",
                    isPlaceholderSample = true
                )
                else -> AiTutorReply(
                    targetLanguageReply = "Nice sentence! Keep practicing every day—one step ahead with Jojo!",
                    persianTranslation = "جمله خوبی بود! هر روز تمرین کن؛ با جوجو یک قدم جلوتر!",
                    coachingTipFa = "این پاسخ نمونه آفلاین است. قابلیت معلم هوشمند زنده نیازمند اتصال به Firebase است.",
                    isPlaceholderSample = true
                )
            }
        }
    }

    override suspend fun explainGrammar(
        languageNameFa: String,
        sentence: String,
        question: String
    ): AiTutorReply {
        return AiTutorReply(
            targetLanguageReply = sentence,
            persianTranslation = "تحلیل ساختار جمله: فاعل در ابتدای جمله و فعل متناسب با زمان جمله قرار گرفته است.",
            coachingTipFa = "پاسخ نمونه آفلاین: برای توضیحات شخصی‌سازی‌شده گرامر توسط هوش مصنوعی، اتصال Firebase مورد نیاز است.",
            isPlaceholderSample = true
        )
    }
}
