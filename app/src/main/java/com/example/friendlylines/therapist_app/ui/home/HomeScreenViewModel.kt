package com.example.friendlylines.therapist_app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shared.data.entities.LearningStepEntity
import com.example.shared.data.repositories.LearningStepsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeScreenViewModel @Inject constructor(
    private val learningStepsRepository: LearningStepsRepository
) : ViewModel() {

    private val _activeLearningStep = MutableStateFlow<LearningStepEntity?>(null)

    val activeLearningStep: StateFlow<LearningStepEntity?> = _activeLearningStep.asStateFlow()

    private val _recordingEnabled = MutableStateFlow(false)
    val recordingEnabled: StateFlow<Boolean> = _recordingEnabled.asStateFlow()

    private val _canRecord = MutableStateFlow(false)
    val canRecord = _canRecord.asStateFlow()

    fun loadActiveLearningStep() {
        viewModelScope.launch {
            val step = learningStepsRepository.getActiveStepForHomeScreen()

            _activeLearningStep.value = step
            _recordingEnabled.value = step?.recordingEnabled ?: false
            _canRecord.value = step != null
        }
    }

    fun setRecordingEnabled(enabled: Boolean) {
        val stepId = _activeLearningStep.value?.id ?: return

        viewModelScope.launch {
            try {
                learningStepsRepository.enableRecording(
                    id = stepId,
                    recordingEnabled = enabled
                )

                _recordingEnabled.value = enabled

            } catch (e: Exception) {}
        }
    }
}