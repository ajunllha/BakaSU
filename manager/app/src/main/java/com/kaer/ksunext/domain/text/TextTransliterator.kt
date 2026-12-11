package com.kaer.ksunext.domain.text

fun interface TextTransliterator {
    fun transliterate(value: String): String
}
