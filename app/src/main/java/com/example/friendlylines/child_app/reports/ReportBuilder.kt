
package com.example.friendlylines.child_app.reports

import com.example.friendlylines.child_app.assessment.summarizePatterns
import com.example.friendlylines.child_app.ui.LearningStepResult
import com.example.friendlylines.child_app.ui.PatternResult
import java.util.Locale

object ReportBuilder {

    private fun decimal(value: Float?): String =
        value?.let { String.format(Locale.US, "%.4f", it) } ?: "N/A"

    private fun decimal(value: Double): String =
        String.format(Locale.US, "%.2f", value)

    /**
     * PDF
     */
    fun buildPdfReport(
        learningStepResult: LearningStepResult,
        patterns: List<PatternResult>
    ): String = buildString {

        fun section(title: String) {
            appendLine()
            appendLine(title)
            appendLine()
        }

        fun field(name: String, value: Any?) {
            appendLine("$name: ${value ?: "N/A"}")
        }

        appendLine("FRIENDLY LINES - REPORT")
        appendLine()

        section("PARAMETERS EXPLANATION")
        appendLine("shapeMatch - percentage of shape similarity")
        appendLine("insideArea - percentage of drawing inside the pattern area")
        appendLine("outsideArea - percentage of drawing outside the pattern area")
        appendLine("shapeDistance - distance value returned by ShapeCorrectness")
        appendLine("shapeIsValid - whether the shape passed validity checks")
        appendLine("timeSeconds - duration of an attempt in seconds")
        appendLine("isSuccessful - whether the attempt was successful")
        appendLine("Coordinates in the trajectory CSV are normalized to the 0-1 range")
        appendLine("Each stroke represents a separate finger movement")

        section("1. LEARNING STEP (average of all attempts of all patterns)")

        field("Name", learningStepResult.name)
        field("Correct coverage", "${learningStepResult.correctCoverage}%")
        field("Line out of bounds", "${learningStepResult.lineOutOfBounds}%")
        field("Shape match", "${learningStepResult.shapeMatch}%")
        field("Show starting point", learningStepResult.showStartingPoint)
        field("Accuracy level", learningStepResult.accuracyLevel)
        field("Test mode", learningStepResult.testMode)
        field("Time limit", "${learningStepResult.timeLimit} s")
        field("Attempts", learningStepResult.attempts)
        field("Random pattern order", learningStepResult.randomPatternOrder)

        section("2. PATTERN RESULTS")

        val summaries = summarizePatterns(patterns)
        field("Number of patterns", patterns.size)

        summaries.forEachIndexed { index, summary ->

            section("PATTERN ${index + 1}: ${summary.name}")

            appendLine("Result (average of all repetitions and attempts)")
            field("Repetitions", summary.repetitions)
            field("Attempts", summary.attemptCount)
            field("Correct coverage", "${summary.insideArea}%")
            field("Line out of bounds", "${summary.outsideArea}%")
            field("Shape match", "${summary.shapeMatch}%")
            field("Correct starting point", "${summary.correctStartingPointPercent}%")
            field("Thickness", summary.thickness)
            field("Pattern color", summary.patternColor?.key ?: "random")
            field("Trace color", summary.traceColor?.key ?: "random")
            field("Background color", summary.backgroundColor?.key ?: "random")

            val repetitions = patterns.filter { it.configId == summary.configId }

            repetitions.forEachIndexed { repetitionIndex, repetition ->

                appendLine()
                appendLine("REPETITION ${repetitionIndex + 1}")
                appendLine()

                field("Pattern color", repetition.config.patternColor.key)
                field("Trace color", repetition.config.traceColor.key)
                field("Background color", repetition.config.backgroundColor.key)
                field("Pattern variety", repetition.config.patternVariety)
                field("Color variety", repetition.config.colorVariety)
                field("Attempts", repetition.attemptResults.size)
                field("Last attempt time", "${decimal(repetition.lastAttemptTime)} s")
                field("Total time", "${decimal(repetition.totalTime)} s")

                repetition.attemptResults.forEach { attempt ->

                    appendLine()
                    appendLine("ATTEMPT ${attempt.attemptNumber}")

                    field("Correct coverage", "${attempt.insideArea}%")
                    field("Line out of bounds", "${attempt.outsideArea}%")
                    field("Shape match", "${attempt.shapeMatch}%")
                    field("Correct starting point", attempt.correctStartingPoint)
                    field("Time", "${decimal(attempt.timeSeconds)} s")
                    field("Successful", attempt.isSuccessful)
                }
            }
        }
    }

    /**
     * CSV
     */
    fun buildTrajectoryCsv(
        patterns: List<PatternResult>
    ): String = buildString {

        fun csv(value: Any?): String {
            val text = value?.toString() ?: ""
            return "\"${text.replace("\"", "\"\"")}\""
        }

        // column names
        appendLine(
            listOf(
                "patternId",
                "patternName",
                "attemptNumber",
                "attemptTimeSeconds",
                "isSuccessful",
                "strokeNumber",
                "pointNumber",
                "x",
                "y",
                "timeReached",
                "pressure"
            ).joinToString(",")
        )

        patterns.forEach { pattern ->
            pattern.attemptResults.forEach { attempt ->

                attempt.trajectory.forEachIndexed { strokeIndex, stroke ->

                    stroke.forEachIndexed { pointIndex, timedPoint ->

                        appendLine(
                            listOf(
                                csv(pattern.patternId),
                                csv(pattern.patternName),
                                csv(attempt.attemptNumber),
                                csv(decimal(attempt.timeSeconds)),
                                csv(attempt.isSuccessful),
                                csv(strokeIndex + 1),
                                csv(pointIndex + 1),
                                csv(decimal(timedPoint.point.x)),
                                csv(decimal(timedPoint.point.y)),
                                csv(decimal(timedPoint.timeReached)),
                                csv(decimal(timedPoint.pressure))
                            ).joinToString(",")
                        )
                    }
                }
            }
        }
    }
}
