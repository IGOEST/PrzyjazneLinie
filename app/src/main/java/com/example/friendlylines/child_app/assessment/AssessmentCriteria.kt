package com.example.friendlylines.child_app.assessment

import com.example.shared.data.drafts.AccuracyLevel

/**
 * Decides whether an attempt is successful
 */
object AssessmentCriteria {

    fun areaScore(coverage: Int, outside: Int): Double {
        return (coverage + (100 - outside)) / 2.0
    }
    fun isSuccessful(coverage: Int, outside: Int): Boolean {
        return areaScore(coverage, outside) >= 80
    }
}