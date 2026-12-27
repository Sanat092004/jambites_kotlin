package com.sanat.jambites.core.i18n

enum class AppLanguage(
    val bcp47Tag: String,
    val shortToggleLabel: String,
    val nativeDisplayName: String,
) {
    ENGLISH(
        bcp47Tag = "en",
        shortToggleLabel = "EN",
        nativeDisplayName = "English",
    ),
    HINDI(
        bcp47Tag = "hi",
        shortToggleLabel = "हि",
        nativeDisplayName = "हिंदी",
    ),
    ;

    fun next(): AppLanguage = when (this) {
        ENGLISH -> HINDI
        HINDI -> ENGLISH
    }

    companion object {
        fun fromTag(tag: String?): AppLanguage {
            val normalized = tag?.trim()?.lowercase().orEmpty()
            return if (normalized.startsWith("hi")) HINDI else ENGLISH
        }
    }
}
