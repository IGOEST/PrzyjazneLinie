package com.example.friendlylines.child_app.assessment

import com.example.friendlylines.child_app.ui.AttemptResult
import com.example.friendlylines.child_app.ui.PatternConfig
import com.example.friendlylines.child_app.ui.PatternResult
import com.example.shared.data.drafts.ColorOption
import kotlin.math.roundToInt

/** Results of one pattern, average from all attempts and repetitions */
data class PatternSummary(
    val configId: Long,
    val patternId: Long,
    val name: String,
    val exampleKey: String?,
    val repetitions: Int,
    val attemptCount: Int,
    val shapeMatch: Int,
    val insideArea: Int,
    val outsideArea: Int,
    val correctStartingPointPercent: Int,
    val thickness: String,
    val patternColor: ColorOption?,     // if null, differs between repetitions
    val traceColor: ColorOption?,
    val backgroundColor: ColorOption?
)

fun summarizePatterns(results: List<PatternResult>): List<PatternSummary> {
    return results
        .groupBy { it.configId }
        .values
        .sortedBy { it.first().config.order }
        .map { group ->
            val attempts = group.flatMap { it.attemptResults }

            fun average(value: (AttemptResult) -> Int): Int {
                return if (attempts.isEmpty()) 0 else attempts.map(value).average().roundToInt()
            }

            // color if every repetition used the same one
            fun commonColor(color: (PatternConfig) -> ColorOption): ColorOption? {
                val colors = group.map { color(it.config) }
                return if (colors.map { it.key }.distinct().size == 1) colors.first() else null
            }

            val first = group.first()
            PatternSummary(
                configId = first.configId,
                patternId = first.patternId,
                name = first.originalName,
                exampleKey = first.exampleKey,
                repetitions = group.size,
                attemptCount = attempts.size,
                shapeMatch = average { it.shapeMatch },
                insideArea = average { it.insideArea },
                outsideArea = average { it.outsideArea },
                correctStartingPointPercent =
                    if (attempts.isEmpty()) 0
                    else (attempts.count { it.correctStartingPoint } * 100.0 / attempts.size).roundToInt(),
                thickness = first.config.patternThickness,
                patternColor = commonColor { it.patternColor },
                traceColor = commonColor { it.traceColor },
                backgroundColor = commonColor { it.backgroundColor }
            )
        }
}