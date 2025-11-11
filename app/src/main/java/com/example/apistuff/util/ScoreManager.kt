import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ScoreManager {
    private var sharedPreferences: SharedPreferences? = null

    fun initialize(context: Context) {
        sharedPreferences = context.getSharedPreferences("trivia_scores", Context.MODE_PRIVATE)
    }

    fun saveScore(score: Int, totalQuestions: Int) {
        val scores = getScores().toMutableList()
        scores.add(QuizScore(score, totalQuestions, System.currentTimeMillis()))
        sharedPreferences?.edit()?.putString("scores", Gson().toJson(scores))?.apply()
    }

    fun getScores(): List<QuizScore> {
        val scoresJson = sharedPreferences?.getString("scores", "[]") ?: "[]"
        val type = object : TypeToken<List<QuizScore>>() {}.type
        return Gson().fromJson(scoresJson, type) ?: emptyList()
    }

    fun getHighScore(): Int {
        return getScores().maxOfOrNull { it.score } ?: 0
    }
}

data class QuizScore(
    val score: Int,
    val totalQuestions: Int,
    val timestamp: Long
)