package com.example.shared.data.repositories

import com.example.shared.data.daos.LearningStepsDao
import com.example.shared.data.drafts.LearningStepsDraft
import com.example.shared.data.drafts.LearningStepsPatternConfigDraft
import com.example.shared.data.drafts.LearningStepsPatternsDraft
import com.example.shared.data.drafts.PatternConfigOptions
import com.example.shared.data.drafts.PatternWidth
import com.example.shared.data.entities.LearningStepEntity
import com.example.shared.data.entities.LearningStepPatternEntity
import com.example.shared.data.examples.ExampleLearningSteps
import com.example.shared.data.examples.ExamplePatternConfiguration
import com.example.shared.data.models.PatternItem
import com.example.shared.data.models.toPatternDrawing
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LearningStepsRepository @Inject constructor(
    private val learningStepsDao: LearningStepsDao,
    private val patternRepository: PatternRepository
) {

    fun observeActiveStep(): Flow<LearningStepEntity?> {
        return learningStepsDao.observeActiveStep()
    }

    suspend fun saveLearningStep(draft: LearningStepsDraft): Long {

        val learningStepEntity = LearningStepEntity(
            id = 0L,
            name = draft.name,

            isActive = draft.isActive,
            isLearning = draft.isLearning,
            isTest = draft.isTest,
            isExample = draft.isExample,

            recordingEnabled = false,

            learning = draft.learning,
            test = draft.test,
            reinforcements = draft.reinforcements
        )

        val patternEntities = draft.patterns.patterns.map { patternDraft ->
            LearningStepPatternEntity(
                learningStepId = 0, // zostanie ustawione przez DAO
                patternId = patternDraft.pattern.pattern.id,
                width = patternDraft.width.name,
                patternColor = patternDraft.patternColor?.key,
                writingColor = patternDraft.writingColor?.key,
                backgroundColor = patternDraft.backgroundColor?.key,
                patternVariety = patternDraft.patternVariety,
                colorVariety = patternDraft.colorVariety,
                order = patternDraft.order,
                isEnabled = patternDraft.isEnabled,
                isLearning = patternDraft.isLearning,
                isTest = patternDraft.isTest
            )
        }

        return learningStepsDao.insertLearningStepWithPatterns(
            learningStep = learningStepEntity,
            patterns = patternEntities
        )
    }

    suspend fun getLearningStep(stepId: Long): LearningStepsDraft? {
        val data = learningStepsDao.getLearningStepWithPatterns(stepId) ?: return null
        val learningStep = data.learningStep

        val patternDrafts = data.patterns
            .sortedBy { it.order }
            .mapNotNull { patternConfig ->
                val patternWithStrokes = patternRepository.getPattern(
                    patternConfig.patternId
                ) ?: return@mapNotNull null

                LearningStepsPatternConfigDraft(
                    id = patternConfig.id,
                    pattern = PatternItem(
                        pattern = patternWithStrokes.pattern,
                        drawing = patternWithStrokes.toPatternDrawing()
                    ),
                    width = PatternWidth.valueOf(patternConfig.width),
                    patternColor = patternConfig.patternColor?.let { name ->
                        PatternConfigOptions.patternAndWriting.firstOrNull{ it.key == name }
                    },
                    writingColor = patternConfig.writingColor?.let { name ->
                        PatternConfigOptions.patternAndWriting.firstOrNull { it.key == name }
                    },
                    backgroundColor = patternConfig.backgroundColor?.let { name ->
                        PatternConfigOptions.background.firstOrNull { it.key == name }
                    },
                    patternVariety = patternConfig.patternVariety,
                    colorVariety = patternConfig.colorVariety,
                    order = patternConfig.order,
                    isEnabled = patternConfig.isEnabled,
                    isLearning = patternConfig.isLearning,
                    isTest = patternConfig.isTest
                )
            }

        return LearningStepsDraft(
            id = learningStep.id,
            name = learningStep.name,
            isActive = learningStep.isActive,
            isLearning = learningStep.isLearning,
            isTest = learningStep.isTest,
            isExample = learningStep.isExample,
            recordingEnabled = learningStep.recordingEnabled,
            patterns = LearningStepsPatternsDraft(
                patterns = patternDrafts
            ),
            learning = learningStep.learning,
            test = learningStep.test,
            reinforcements = learningStep.reinforcements
        )
    }

    suspend fun getAllLearningSteps(): List<LearningStepEntity> {
        return learningStepsDao.getAll()
    }

    // returns active learning step
    suspend fun getActiveStep(): LearningStepEntity {
        return learningStepsDao.getActiveStep()
    }

    suspend fun getActiveStepForHomeScreen(): LearningStepEntity? {
        return learningStepsDao.getActiveStepForHomeScreen()
    }

    // returns all pattern configurations belonging to a learning step
    suspend fun getPatternConfigurations(learningStepId: Long): List<LearningStepPatternEntity> {
        return learningStepsDao.getForLearningStep(learningStepId)
    }

    suspend fun existsLearningStepByName(name: String, excludedId: Long): Boolean {
        return learningStepsDao.existsLearningStepByName(
            name = name,
            excludedId = excludedId
        )
    }

    suspend fun updateLearningStepActive(id: Long, isActive: Boolean) {
        learningStepsDao.updateActiveStep(
            id = id,
            isActive = isActive
        )
    }

    suspend fun enableRecording(id: Long, recordingEnabled: Boolean) {
        learningStepsDao.enableRecording(
            id = id,
            recordingEnabled = recordingEnabled
        )
    }

    suspend fun updateLearningStepMode(id: Long, isTest: Boolean) {
        learningStepsDao.updateMode(
            id = id,
            isTest = isTest,
            isLearning = !isTest
        )
    }

    suspend fun updateLearningStep(draft: LearningStepsDraft) {
        val existing = learningStepsDao.getLearningStepWithPatterns(draft.id) ?: return
        val current = existing.learningStep

        val learningStepEntity = LearningStepEntity(
            id = draft.id,
            name = draft.name,

            isActive = current.isActive,
            isLearning = current.isLearning,
            isTest = current.isTest,
            isExample = current.isExample,

            recordingEnabled = current.recordingEnabled,

            learning = draft.learning,
            test = draft.test,
            reinforcements = draft.reinforcements
        )

        val patternEntities = draft.patterns.patterns.map { patternDraft ->
            LearningStepPatternEntity(
                id = 0L,
                learningStepId = draft.id,
                patternId = patternDraft.pattern.pattern.id,
                width = patternDraft.width.name,
                patternColor = patternDraft.patternColor?.key,
                writingColor = patternDraft.writingColor?.key,
                backgroundColor = patternDraft.backgroundColor?.key,
                patternVariety = patternDraft.patternVariety,
                colorVariety = patternDraft.colorVariety,
                order = patternDraft.order,
                isEnabled = patternDraft.isEnabled,
                isLearning = patternDraft.isLearning,
                isTest = patternDraft.isTest
            )
        }

        learningStepsDao.updateLearningStepWithPatterns(
            learningStep = learningStepEntity,
            patterns = patternEntities
        )
    }

    suspend fun deleteLearningStep(id: Long) {
        learningStepsDao.deleteLearningStepWithPatterns(id)
    }

    suspend fun copyLearningStep(id: Long, originalName: String, copySuffix: String): Long {
        val source = learningStepsDao.getLearningStepWithPatterns(id) ?: return 0L

        val newName = uniqueCopyName(
            originalName = originalName,
            copySuffix = copySuffix
        )

        val newLearningStep = source.learningStep.copy(
            id = 0L,
            name = newName,
            isActive = false,
            isExample = false
        )

        val newLearningStepId = learningStepsDao.insertLearningStep(newLearningStep)

        val copiedPatterns = source.patterns.map {
            it.copy(
                id = 0L,
                learningStepId = newLearningStepId
            )
        }

        if (copiedPatterns.isNotEmpty()) {
            learningStepsDao.insertLearningStepPatterns(copiedPatterns)
        }

        return newLearningStepId
    }

    private suspend fun uniqueCopyName(
        originalName: String,
        copySuffix: String
    ): String {
        val existingNames = learningStepsDao.getAll()
            .map { it.name }
            .toSet()

        val baseName = "$originalName - $copySuffix"

        if (baseName !in existingNames) {
            return baseName
        }

        var n = 2
        var nextCopyName: String

        do {
            nextCopyName = "$baseName $n"
            n++
        } while (nextCopyName in existingNames)

        return nextCopyName
    }

    suspend fun insertExampleLearningSteps() {
        if (getAllLearningSteps().isNotEmpty()) return

        for (exampleStep in ExampleLearningSteps.create()) {
            val patterns = exampleStep.patternKeys.mapIndexed { index, key ->
                val pattern = requireNotNull(
                    patternRepository.getExamplePatternByKey(key)
                )

                ExamplePatternConfiguration.create(
                    patternId = pattern.id,
                    order = index
                )
            }

            learningStepsDao.insertLearningStepWithPatterns(
                learningStep = exampleStep.step,
                patterns = patterns
            )
        }
    }
}