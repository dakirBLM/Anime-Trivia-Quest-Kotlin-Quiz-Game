package com.example.apistuff.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import ScoreManager
import com.example.apistuff.repository.TriviaRepository
import com.example.apistuff.model.TriviaQuestion
import com.example.apistuff.model.TriviaResponse
import kotlin.collections.isNotEmpty
class TriviaViewModel : ViewModel() {
    private val repository = TriviaRepository()
    private val _uiState = MutableStateFlow<TriviaUiState>(TriviaUiState.Loading)
    val uiState: StateFlow<TriviaUiState> = _uiState.asStateFlow()

    private val scoreManager = ScoreManager()

    // In TriviaViewModel, update the loadQuestions method:
    fun loadQuestions(amount: Int = 10, difficulty: String? = null) {
        viewModelScope.launch {
            _uiState.value = TriviaUiState.Loading
            try {
                val questions = repository.getQuestions(amount, difficulty)
                if (questions.isNotEmpty()) {
                    _uiState.value = TriviaUiState.Success(
                        questions = questions,
                        currentQuestionIndex = 0,
                        score = 0,
                        selectedAnswer = null,
                        showResult = false
                    )
                } else {
                    _uiState.value = TriviaUiState.Error("No anime questions available")
                }
            } catch (e: Exception) {
                _uiState.value = TriviaUiState.Error("Failed to load anime questions: ${e.message}")
            }
        }
    }

    fun selectAnswer(answer: String) {
        val currentState = _uiState.value
        if (currentState is TriviaUiState.Success && !currentState.showResult) {
            val isCorrect = answer == currentState.questions[currentState.currentQuestionIndex].correctAnswer
            val newScore = if (isCorrect) currentState.score + 1 else currentState.score

            _uiState.value = currentState.copy(
                selectedAnswer = answer,
                showResult = true,
                score = newScore
            )
        }
    }

    fun nextQuestion() {
        val currentState = _uiState.value
        if (currentState is TriviaUiState.Success) {
            val nextIndex = currentState.currentQuestionIndex + 1
            if (nextIndex < currentState.questions.size) {
                _uiState.value = currentState.copy(
                    currentQuestionIndex = nextIndex,
                    selectedAnswer = null,
                    showResult = false
                )
            } else {
                // Quiz completed
                scoreManager.saveScore(currentState.score, currentState.questions.size)
                _uiState.value = TriviaUiState.Completed(
                    score = currentState.score,
                    totalQuestions = currentState.questions.size
                )
            }
        }
    }

    fun restartQuiz() {
        loadQuestions()
    }

    fun getHighScore(): Int {
        return scoreManager.getHighScore()
    }
}

// Define TriviaUiState sealed class here
sealed class TriviaUiState {
    object Loading : TriviaUiState()
    data class Success(
        val questions: List<TriviaQuestion>,
        val currentQuestionIndex: Int,
        val score: Int,
        val selectedAnswer: String?,
        val showResult: Boolean
    ) : TriviaUiState()

    data class Error(val message: String) : TriviaUiState()
    data class Completed(val score: Int, val totalQuestions: Int) : TriviaUiState()
}