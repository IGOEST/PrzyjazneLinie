package com.example.shared.data.drafts

enum class AccuracyLevel(val toleranceFactor: Float) {
    EASY(1.3f),
    MEDIUM(1.0f),
    HARD(0.7f)
}

data class LearningStepsLearningDraft(
    val repetitions: Int = 3,
    val attempts: Int = 3,
    val timeLimit: Int = 30,
    val accuracyLevel: AccuracyLevel = AccuracyLevel.MEDIUM,
    val startingPointEnabled: Boolean = false,
    val randomPatternOrder: Boolean = false,
)