
package com.example.friendlylines.child_app.reports

import android.content.Context
import com.example.friendlylines.R
import com.example.friendlylines.child_app.assessment.summarizePatterns
import com.example.friendlylines.child_app.ui.LearningStepResult
import com.example.friendlylines.child_app.ui.PatternResult
import java.text.SimpleDateFormat
import java.util.Date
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
        context: Context,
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

        appendLine(context.getString(R.string.pdf_report_title))
        appendLine()

        section(context.getString(R.string.pdf_learning_step_section))

        field(context.getString(R.string.steps_list_header_name), learningStepResult.name)
        field(context.getString(R.string.results_correct_covering), "${learningStepResult.correctCoverage}%")
        field(context.getString(R.string.results_line_out_of_bounds), "${learningStepResult.lineOutOfBounds}%")
        field(context.getString(R.string.results_correct_shape), "${learningStepResult.shapeMatch}%")
        field(context.getString(R.string.results_starting_point), learningStepResult.showStartingPoint)
        field(context.getString(R.string.results_accuracy_level), learningStepResult.accuracyLevel)
        field(context.getString(R.string.test_mode), learningStepResult.testMode)
        field(context.getString(R.string.time_limit), "${learningStepResult.timeLimit} s")
        field(context.getString(R.string.attempts), learningStepResult.attempts)
        field(context.getString(R.string.random_pattern_order), learningStepResult.randomPatternOrder)

        section(context.getString(R.string.pdf_pattern_results_section))

        val summaries = summarizePatterns(patterns)
        field(context.getString(R.string.pdf_number_of_patterns), patterns.size)

        summaries.forEachIndexed { index, summary ->

            section(context.getString(R.string.pdf_pattern_title) + "${index + 1}: ${summary.name}")

            appendLine(context.getString(R.string.pdf_pattern_result))
            field(context.getString(R.string.num_of_repetitions), summary.repetitions)
            field(context.getString(R.string.num_of_attempts), summary.attemptCount)
            field(context.getString(R.string.results_correct_covering), "${summary.insideArea}%")
            field(context.getString(R.string.results_line_out_of_bounds), "${summary.outsideArea}%")
            field(context.getString(R.string.results_correct_shape), "${summary.shapeMatch}%")
            field(context.getString(R.string.results_correct_starting_point), "${summary.correctStartingPointPercent}%")
            field(context.getString(R.string.pattern_thickness_text), summary.thickness)
            field(context.getString(R.string.pattern_color_text), summary.patternColor?.key ?: "random")
            field(context.getString(R.string.drawing_color_text), summary.traceColor?.key ?: "random")
            field(context.getString(R.string.background_color_text), summary.backgroundColor?.key ?: "random")

            val repetitions = patterns.filter { it.configId == summary.configId }

            repetitions.forEachIndexed { repetitionIndex, repetition ->

                appendLine()
                appendLine(context.getString(R.string.pdf_repetition_title) + "${repetitionIndex + 1}")
                appendLine()

                field(context.getString(R.string.pattern_color_text), repetition.config.patternColor.key)
                field(context.getString(R.string.drawing_color_text), repetition.config.traceColor.key)
                field(context.getString(R.string.background_color_text), repetition.config.backgroundColor.key)
                field(context.getString(R.string.pattern_variety_text), repetition.config.patternVariety)
                field(context.getString(R.string.color_variety_text), repetition.config.colorVariety)
                field(context.getString(R.string.num_of_attempts), repetition.attemptResults.size)
                field(context.getString(R.string.pdf_last_attempt_time), "${decimal(repetition.lastAttemptTime)} s")
                field(context.getString(R.string.pdf_total_time), "${decimal(repetition.totalTime)} s")

                repetition.attemptResults.forEach { attempt ->

                    appendLine()
                    appendLine(context.getString(R.string.pdf_attempt_title) + "${attempt.attemptNumber}")

                    field(context.getString(R.string.results_correct_covering), "${attempt.insideArea}%")
                    field(context.getString(R.string.results_line_out_of_bounds), "${attempt.outsideArea}%")
                    field(context.getString(R.string.results_correct_shape), "${attempt.shapeMatch}%")
                    field(context.getString(R.string.results_correct_starting_point), attempt.correctStartingPoint)
                    field(context.getString(R.string.pdf_time), "${decimal(attempt.timeSeconds)} s")
                    field(context.getString(R.string.pdf_successful), attempt.isSuccessful)
                }
            }
        }
    }

    /**
     * CSV
     */
    private fun formatTimestamp(timestamp: Long): String {
        val formatter = SimpleDateFormat(
            "yyyy-MM-dd HH:mm:ss.SSS",
            Locale.US
        )
        return "'${formatter.format(Date(timestamp))}"
    }

    fun buildCsvReport(
        context: Context,
        learningStepResult: LearningStepResult?,
        patterns: List<PatternResult>
    ): String = buildString {

        fun csv(value: Any?): String {
            val text = value?.toString() ?: ""
            return "\"${text.replace("\"", "\"\"")}\""
        }

        fun buildRow(values: List<Any?>) {
            appendLine(values.joinToString(",") { csv(it) })
        }

        val summaries = summarizePatterns(patterns)

        // column names
        appendLine(
            listOf(
                // Learning step
                context.getString(R.string.csv_learning_step_name),
                context.getString(R.string.csv_correct_coverage),
                context.getString(R.string.csv_line_out_of_bounds),
                context.getString(R.string.csv_shape_match),
                context.getString(R.string.csv_accuracy_level),
                context.getString(R.string.csv_show_starting_point),
                context.getString(R.string.csv_test_mode),
                context.getString(R.string.csv_time_limit),
                context.getString(R.string.csv_max_attempts),
                context.getString(R.string.csv_random_pattern_order),

                // Pattern
                context.getString(R.string.csv_data_type),
                context.getString(R.string.csv_pattern_id),
                context.getString(R.string.csv_pattern_name),
                context.getString(R.string.csv_pattern_thickness),
                context.getString(R.string.csv_pattern_color),
                context.getString(R.string.csv_drawing_color),
                context.getString(R.string.csv_background_color),
                context.getString(R.string.csv_pattern_variety),
                context.getString(R.string.csv_color_variety),

                // Attempt
                context.getString(R.string.csv_attempt_number),
                context.getString(R.string.csv_attempt_time_seconds),
                context.getString(R.string.csv_is_successful),
                context.getString(R.string.csv_attempt_correct_coverage),
                context.getString(R.string.csv_attempt_line_out_of_bounds),
                context.getString(R.string.csv_attempt_shape_match),

                // Trajectory
                context.getString(R.string.csv_stroke_number),
                context.getString(R.string.csv_point_number),
                context.getString(R.string.csv_x),
                context.getString(R.string.csv_y),
                context.getString(R.string.csv_timestamp),
                context.getString(R.string.csv_pressure)
            ).joinToString(",")
        )

        patterns.forEach { pattern ->
            val summary = summaries.firstOrNull { it.configId == pattern.configId }

            val learningStepColumns = listOf(
                learningStepResult?.name,
                learningStepResult?.correctCoverage,
                learningStepResult?.lineOutOfBounds,
                learningStepResult?.shapeMatch,
                learningStepResult?.accuracyLevel,
                learningStepResult?.showStartingPoint,
                learningStepResult?.testMode,
                learningStepResult?.timeLimit,
                learningStepResult?.attempts,
                learningStepResult?.randomPatternOrder
            )

            val patternColumns = listOf(
                pattern.patternId,
                pattern.patternName,
                summary?.thickness,
                pattern.config.patternColor.key,
                pattern.config.traceColor.key,
                pattern.config.backgroundColor.key,
                pattern.config.patternVariety,
                pattern.config.colorVariety
            )

            // reference points
            pattern.referenceStrokes.forEachIndexed { strokeIndex, stroke ->
                stroke.forEachIndexed { pointIndex, point ->
                    buildRow(
                        learningStepColumns + listOf("reference") + patternColumns + listOf(
                            null,
                            null,
                            null,
                            null,
                            null,
                            null,
                            strokeIndex + 1,
                            pointIndex + 1,
                            decimal(point.x),
                            decimal(point.y),
                            null,
                            null
                        )
                    )
                }
            }

            // child's points
            pattern.attemptResults.forEach { attempt ->
                attempt.trajectory.forEachIndexed { strokeIndex, stroke ->
                    stroke.forEachIndexed { pointIndex, timedPoint ->
                        buildRow(
                            learningStepColumns + listOf("trajectory") + patternColumns + listOf(
                                attempt.attemptNumber,
                                decimal(attempt.timeSeconds),
                                attempt.isSuccessful,
                                attempt.insideArea,
                                attempt.outsideArea,
                                attempt.shapeMatch,
                                strokeIndex + 1,
                                pointIndex + 1,
                                decimal(timedPoint.point.x),
                                decimal(timedPoint.point.y),
                                formatTimestamp(timedPoint.timestamp),
                                decimal(timedPoint.pressure)
                            )
                        )
                    }
                }
            }
        }
    }
}
