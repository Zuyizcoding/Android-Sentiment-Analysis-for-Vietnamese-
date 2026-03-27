package com.example.sentimentanalysis.model

data class SentimentResponse(
    val label: String,          // "POS", "NEG", or "NEU"
    val negative: Float,
    val positive: Float,
    val neutral: Float,
    val segmented_text: String
)
