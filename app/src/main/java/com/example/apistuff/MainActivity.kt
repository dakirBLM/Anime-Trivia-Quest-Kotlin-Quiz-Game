package com.example.apistuff

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.view.animation.AlphaAnimation
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.setPadding
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import com.example.apistuff.viewmodel.TriviaViewModel
import com.example.apistuff.viewmodel.TriviaUiState

class MainActivity : AppCompatActivity() {

    private val viewModel: TriviaViewModel by viewModels()

    // UI containers
    private lateinit var mainContainer: LinearLayout
    private lateinit var questionContainer: LinearLayout
    private lateinit var errorContainer: LinearLayout
    private lateinit var resultsContainer: LinearLayout

    // Question UI elements
    private lateinit var progressBar: ProgressBar
    private lateinit var headerContainer: LinearLayout
    private lateinit var scoreText: TextView
    private lateinit var progressText: TextView
    private lateinit var categoryText: TextView
    private lateinit var difficultyText: TextView
    private lateinit var questionCard: LinearLayout
    private lateinit var questionText: TextView
    private lateinit var answer1Button: Button
    private lateinit var answer2Button: Button
    private lateinit var answer3Button: Button
    private lateinit var answer4Button: Button
    private lateinit var nextButton: Button

    // Error UI elements
    private lateinit var errorText: TextView
    private lateinit var retryButton: Button

    // Results UI elements
    private lateinit var finalScoreText: TextView
    private lateinit var highScoreText: TextView
    private lateinit var resultMessageText: TextView
    private lateinit var restartButton: Button

    // Anime-themed colors - more vibrant and fitting
    private val narutoOrange = Color.parseColor("#FF9500") // Naruto's iconic orange
    private val onePieceRed = Color.parseColor("#C70039") // Deeper, more pirate-like red
    private val dragonBallOrange = Color.parseColor("#FF6B00") // Dragon Ball orange from logo
    private val aotCrimson = Color.parseColor("#8B0000") // Attack on Titan blood red
    private val animeBlue = Color.parseColor("#1E90FF") // Bright anime sky blue
    private val animePurple = Color.parseColor("#8A2BE2") // Mystic purple for variety
    private val background = Color.parseColor("#1A1A2E") // Deep navy background
    private val cardColor = Color.parseColor("#16213E") // Dark blue card
    private val accentColor = Color.parseColor("#0F3460") // Dark blue accent
    private val textLight = Color.WHITE
    private val textMedium = Color.parseColor("#E2E2E2")
    private val textDark = Color.parseColor("#A0A0A0")

    // Series-specific accent colors
    private val seriesColors = mapOf(
        "Naruto" to narutoOrange,
        "One Piece" to onePieceRed,
        "Dragon Ball" to dragonBallOrange,
        "Attack on Titan" to aotCrimson,
        "Anime" to animePurple
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            createUI()
            observeViewModel()
            viewModel.loadQuestions()
        } catch (e: Exception) {
            showFallbackError(e.message ?: "Unknown error")
        }
    }

    private fun createUI() {
        // Main container with anime-themed dark background
        mainContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dpToPx(20))

        }

        createProgressBar()
        createQuestionContainer()
        createErrorContainer()
        createResultsContainer()

        setContentView(mainContainer)
        showLoading()
    }

    private fun createProgressBar() {
        progressBar = ProgressBar(this).apply {
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.CENTER
                topMargin = dpToPx(100)
            }
        }
        mainContainer.addView(progressBar)
    }

    private fun createQuestionContainer() {
        questionContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            visibility = View.GONE
        }

        // Header with dynamic anime color
        headerContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            setBackground(createRoundedDrawable(animeBlue, dpToPx(12)))
            setPadding(dpToPx(16), dpToPx(12), dpToPx(16), dpToPx(12))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dpToPx(20)
            }
        }

        scoreText = TextView(this).apply {
            textSize = 16f
            setTextColor(Color.WHITE)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            text = "🏆 Score: 0"
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        headerContainer.addView(scoreText)

        progressText = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.WHITE)
            gravity = Gravity.END
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }
        headerContainer.addView(progressText)

        questionContainer.addView(headerContainer)

        // Anime info container
        val infoContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dpToPx(16)
            }
        }

        categoryText = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.WHITE)
            setBackground(createRoundedDrawable(animePurple, dpToPx(6)))
            setPadding(dpToPx(12), dpToPx(6), dpToPx(12), dpToPx(6))
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                rightMargin = dpToPx(8)
            }
        }
        infoContainer.addView(categoryText)

        difficultyText = TextView(this).apply {
            textSize = 14f
            setTextColor(Color.WHITE)
            setBackground(createRoundedDrawable(animeBlue, dpToPx(6)))
            setPadding(dpToPx(12), dpToPx(6), dpToPx(12), dpToPx(6))
            gravity = Gravity.CENTER
        }
        infoContainer.addView(difficultyText)

        questionContainer.addView(infoContainer)

        // Question card
        questionCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackground(createRoundedDrawable(cardColor, dpToPx(16)))
            setPadding(dpToPx(24), dpToPx(20), dpToPx(24), dpToPx(20))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dpToPx(24)
            }
        }

        val questionLabel = TextView(this).apply {
            text = "ANIME TRIVIA"
            textSize = 12f
            setTextColor(animeBlue)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
        }
        questionCard.addView(questionLabel)

        questionText = TextView(this).apply {
            textSize = 18f
            setTextColor(textLight)
            setLineSpacing(dpToPx(4).toFloat(), 1.0f)
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, dpToPx(12), 0, 0)
        }
        questionCard.addView(questionText)

        questionContainer.addView(questionCard)

        // Answer buttons
        answer1Button = createAnswerButton()
        questionContainer.addView(answer1Button)

        answer2Button = createAnswerButton()
        questionContainer.addView(answer2Button)

        answer3Button = createAnswerButton()
        questionContainer.addView(answer3Button)

        answer4Button = createAnswerButton()
        questionContainer.addView(answer4Button)

        // Next button
        nextButton = Button(this).apply {
            text = "Next Question →"
            setBackground(createRoundedDrawable(animeBlue, dpToPx(25)))
            setTextColor(Color.WHITE)
            textSize = 16f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(dpToPx(32), dpToPx(16), dpToPx(32), dpToPx(16))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                gravity = Gravity.END
                topMargin = dpToPx(16)
            }
            setOnClickListener { viewModel.nextQuestion() }
            visibility = View.GONE
        }
        questionContainer.addView(nextButton)

        mainContainer.addView(questionContainer)
    }

    private fun createAnswerButton(): Button {
        return Button(this).apply {
            setBackground(createRoundedDrawable(cardColor, dpToPx(12)))
            setTextColor(textLight)
            textSize = 15f
            setPadding(dpToPx(20), dpToPx(16), dpToPx(20), dpToPx(16))
            gravity = Gravity.START
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dpToPx(12)
            }
        }
    }

    private fun createErrorContainer() {
        errorContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            visibility = View.GONE
        }

        val errorIcon = TextView(this).apply {
            text = "💢" // Anime anger symbol
            textSize = 64f
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dpToPx(16)
            }
        }
        errorContainer.addView(errorIcon)

        errorText = TextView(this).apply {
            textSize = 16f
            setTextColor(textLight)
            textAlignment = View.TEXT_ALIGNMENT_CENTER
            setLineSpacing(dpToPx(4).toFloat(), 1.0f)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dpToPx(24)
            }
        }
        errorContainer.addView(errorText)

        retryButton = Button(this).apply {
            text = "Try Again"
            setBackground(createRoundedDrawable(animePurple, dpToPx(25)))
            setTextColor(Color.WHITE)
            textSize = 16f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(dpToPx(40), dpToPx(16), dpToPx(40), dpToPx(16))
            setOnClickListener { viewModel.loadQuestions() }
        }
        errorContainer.addView(retryButton)

        mainContainer.addView(errorContainer)
    }

    private fun createResultsContainer() {
        resultsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            visibility = View.GONE
        }

        val resultIcon = TextView(this).apply {
            text = "🎮" // Game controller for anime gaming vibe
            textSize = 80f
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dpToPx(16)
            }
        }
        resultsContainer.addView(resultIcon)

        finalScoreText = TextView(this).apply {
            textSize = 28f
            setTextColor(animeBlue)
            textAlignment = View.TEXT_ALIGNMENT_CENTER
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dpToPx(8)
            }
        }
        resultsContainer.addView(finalScoreText)

        resultMessageText = TextView(this).apply {
            textSize = 16f
            setTextColor(textMedium)
            textAlignment = View.TEXT_ALIGNMENT_CENTER
            setLineSpacing(dpToPx(4).toFloat(), 1.0f)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dpToPx(16)
            }
        }
        resultsContainer.addView(resultMessageText)

        highScoreText = TextView(this).apply {
            textSize = 14f
            setTextColor(textDark)
            textAlignment = View.TEXT_ALIGNMENT_CENTER
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                bottomMargin = dpToPx(32)
            }
        }
        resultsContainer.addView(highScoreText)

        restartButton = Button(this).apply {
            text = "New Anime Quiz"
            setBackground(createRoundedDrawable(animePurple, dpToPx(25)))
            setTextColor(Color.WHITE)
            textSize = 16f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(dpToPx(40), dpToPx(16), dpToPx(40), dpToPx(16))
            setOnClickListener { viewModel.restartQuiz() }
        }
        resultsContainer.addView(restartButton)

        mainContainer.addView(resultsContainer)
    }

    private fun setupClickListeners() {
        val buttons = listOf(answer1Button, answer2Button, answer3Button, answer4Button)
        buttons.forEach { button ->
            button.setOnClickListener {
                viewModel.selectAnswer(button.text.toString())
                animateButtonPress(button)
            }
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                when (state) {
                    is TriviaUiState.Loading -> showLoading()
                    is TriviaUiState.Success -> showQuestion(state)
                    is TriviaUiState.Error -> showError(state.message)
                    is TriviaUiState.Completed -> showResults(state)
                }
            }
        }
    }

    private fun showLoading() {
        setViewVisibility(progressBar, View.VISIBLE)
        setViewVisibility(questionContainer, View.GONE)
        setViewVisibility(errorContainer, View.GONE)
        setViewVisibility(resultsContainer, View.GONE)
    }

    private fun showQuestion(state: TriviaUiState.Success) {
        setViewVisibility(progressBar, View.GONE)
        setViewVisibility(questionContainer, View.VISIBLE)
        setViewVisibility(errorContainer, View.GONE)
        setViewVisibility(resultsContainer, View.GONE)

        val question = state.questions[state.currentQuestionIndex]
        val answers = question.getAllAnswers()

        questionText.text = question.question

        // Get anime series and apply specific color
        val animeSeries = getAnimeSeries(question.question)
        val seriesColor = seriesColors[animeSeries] ?: animePurple

        // Update header with series color
        headerContainer.setBackground(createRoundedDrawable(seriesColor, dpToPx(12)))

        categoryText.text = "🎌 $animeSeries"
        categoryText.setBackground(createRoundedDrawable(seriesColor, dpToPx(6)))

        // Style difficulty with complementary colors
        difficultyText.text = "⚡ ${question.difficulty.uppercase()}"
        when (question.difficulty.lowercase()) {
            "easy" -> difficultyText.setBackground(createRoundedDrawable(animeBlue, dpToPx(6)))
            "medium" -> difficultyText.setBackground(createRoundedDrawable(narutoOrange, dpToPx(6)))
            "hard" -> difficultyText.setBackground(createRoundedDrawable(onePieceRed, dpToPx(6)))
        }

        progressText.text = "${state.currentQuestionIndex + 1}/${state.questions.size}"
        scoreText.text = "🏆 Score: ${state.score}"

        // Update answer buttons with fade animation
        val buttons = listOf(answer1Button, answer2Button, answer3Button, answer4Button)
        buttons.forEachIndexed { index, button ->
            button.text = answers[index]
            button.alpha = 0f
            button.animate().alpha(1f).setDuration(400).setStartDelay(index * 100L).start()
        }

        setupClickListeners()
        resetAnswerButtons()

        if (state.showResult && state.selectedAnswer != null) {
            highlightAnswer(state.selectedAnswer, question.correctAnswer)
            nextButton.visibility = View.VISIBLE
            animateFadeIn(nextButton)
        } else {
            nextButton.visibility = View.GONE
        }
    }

    private fun getAnimeSeries(question: String): String {
        return when {
            question.contains("Naruto", true) -> "Naruto"
            question.contains("Luffy", true) || question.contains("One Piece", true) -> "One Piece"
            question.contains("Goku", true) || question.contains("Dragon Ball", true) -> "Dragon Ball"
            question.contains("Eren", true) || question.contains("Attack on Titan", true) || question.contains("AOT", true) -> "Attack on Titan"
            else -> "Anime"
        }
    }

    private fun showError(message: String) {
        setViewVisibility(progressBar, View.GONE)
        setViewVisibility(questionContainer, View.GONE)
        setViewVisibility(errorContainer, View.VISIBLE)
        setViewVisibility(resultsContainer, View.GONE)

        errorText.text = "Anime Connection Failed!\n\n$message"
    }

    private fun showResults(state: TriviaUiState.Completed) {
        setViewVisibility(progressBar, View.GONE)
        setViewVisibility(questionContainer, View.GONE)
        setViewVisibility(errorContainer, View.GONE)
        setViewVisibility(resultsContainer, View.VISIBLE)

        val percentage = (state.score.toDouble() / state.totalQuestions.toDouble() * 100).toInt()

        finalScoreText.text = "Mission Complete!"

        resultMessageText.text = when {
            percentage >= 80 -> "You're an Anime Master! 🎯\nTrue Weeb Level!"
            percentage >= 60 -> "Great Job! 👍\nYou know your anime!"
            percentage >= 40 -> "Good Effort! 📚\nKeep watching!"
            else -> "Nice Try! 🌟\nTime for a rewatch!"
        }

        highScoreText.text = "Score: ${state.score}/${state.totalQuestions} ($percentage%)\nHigh Score: ${viewModel.getHighScore()}"
    }

    private fun resetAnswerButtons() {
        val buttons = listOf(answer1Button, answer2Button, answer3Button, answer4Button)
        buttons.forEach { button ->
            button.setBackground(createRoundedDrawable(cardColor, dpToPx(12)))
            button.setTextColor(textLight)
            button.isEnabled = true
        }
    }

    private fun highlightAnswer(selectedAnswer: String, correctAnswer: String) {
        val buttons = listOf(answer1Button, answer2Button, answer3Button, answer4Button)

        buttons.forEach { button ->
            button.isEnabled = false
            when (button.text.toString()) {
                correctAnswer -> {
                    button.setBackground(createRoundedDrawable(animeBlue, dpToPx(12)))
                    button.setTextColor(Color.WHITE)
                }
                selectedAnswer -> if (selectedAnswer != correctAnswer) {
                    button.setBackground(createRoundedDrawable(onePieceRed, dpToPx(12)))
                    button.setTextColor(Color.WHITE)
                }
            }
        }
    }

    private fun createRoundedDrawable(color: Int, cornerRadius: Int): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(color)
            setCornerRadius(cornerRadius.toFloat())
        }
    }

    private fun dpToPx(dp: Int): Int {
        return (dp * resources.displayMetrics.density).toInt()
    }

    private fun animateButtonPress(button: Button) {
        button.animate().scaleX(0.95f).scaleY(0.95f).setDuration(100).withEndAction {
            button.animate().scaleX(1f).scaleY(1f).setDuration(100).start()
        }.start()
    }

    private fun animateFadeIn(view: View) {
        val anim = AlphaAnimation(0f, 1f)
        anim.duration = 500
        view.startAnimation(anim)
    }

    private fun setViewVisibility(view: View, visibility: Int) {
        if (view.visibility != visibility) {
            view.visibility = visibility
        }
    }

    private fun showFallbackError(message: String) {
        val textView = TextView(this).apply {
            text = "Anime Error: $message\n\nPlease restart the app."
            setTextColor(animeBlue)
            gravity = Gravity.CENTER
            setPadding(50, 50, 50, 50)

        }
        setContentView(textView)
    }
}