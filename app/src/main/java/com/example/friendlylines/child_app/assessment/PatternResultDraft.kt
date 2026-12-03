package com.example.friendlylines.child_app.ui

import androidx.compose.ui.unit.Dp
import com.example.shared.data.drafts.AccuracyLevel
import com.example.shared.data.drafts.ColorOption
import com.example.shared.data.models.Point
import com.example.shared.data.models.PointWithTime

data class PatternConfig(
    val patternColor: ColorOption,
    val traceColor: ColorOption,
    val backgroundColor: ColorOption,
    val patternThickness: String,
    val patternThicknessDp: Dp,
    val smoothingEnabled: Boolean,
    val patternVariety: Boolean,
    val order: Int,
    val colorVariety: Boolean
)

data class LearningStepResult(
    val name: String,
    var correctCoverage: Int = 0,
    var lineOutOfBounds: Int = 0,
    var shapeMatch: Int = 0,
    val showStartingPoint: Boolean,
    val testMode: Boolean,
    val timeLimit: Int,
    val attempts: Int,
    val randomPatternOrder: Boolean,
    val accuracyLevel: String,
    val exampleKey: String? = null,
    val praiseWords: Set<String>,
    val praiseWordsEnabled: Boolean,
    val animations: Set<String>,
    val animationsEnabled: Boolean,
    val endFanfare: Boolean,
    val endAnimation: Boolean,
    val isExample: Boolean = false,
    val recordingEnabled: Boolean
)

data class PatternResult(
    val patternId: Long,
    val configId: Long = 0L,    // shared by repetitions
    var patternName: String,
    var originalName: String,
    var config: PatternConfig,
    var lastAttemptTime: Double = 0.0,
    var totalTime: Double = 0.0,
    val exampleKey: String? = null,
    var attemptResults: List<AttemptResult> = emptyList(),
    val referenceStrokes: List<List<Point>> = emptyList()
)

data class AttemptResult(
    val attemptNumber: Int,
    val shapeMatch: Int,
    val insideArea: Int,
    val outsideArea: Int,
    val timeSeconds: Double,
    val isSuccessful: Boolean,
    val trajectory: List<List<PointWithTime>> = emptyList(),
    val shapeDistance: Float? = null,
    val shapeIsValid: Boolean? = null,
    val correctStartingPoint: Boolean = true
)