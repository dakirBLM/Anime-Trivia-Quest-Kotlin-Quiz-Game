package com.example.apistuff.repository

import com.example.apistuff.model.TriviaQuestion
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TriviaRepository {

    suspend fun getQuestions(
        amount: Int = 10,
        difficulty: String? = null
    ): List<TriviaQuestion> {
        return withContext(Dispatchers.IO) {
            // Always use our hardcoded anime questions
            getHardcodedAnimeQuestions().shuffled().take(amount)
        }
    }

    private fun getHardcodedAnimeQuestions(): List<TriviaQuestion> {
        return listOf(
            TriviaQuestion(
                type = "multiple",
                difficulty = "medium",
                category = "Naruto",
                question = "In Naruto, what is the name of Naruto's signature technique?",
                correctAnswer = "Rasengan",
                incorrectAnswers = listOf("Chidori", "Kamehameha", "Gum-Gum Pistol")
            ),
            TriviaQuestion(
                type = "multiple",
                difficulty = "easy",
                category = "One Piece",
                question = "What is the name of Luffy's pirate crew in One Piece?",
                correctAnswer = "Straw Hat Pirates",
                incorrectAnswers = listOf("Red Hair Pirates", "Whitebeard Pirates", "Blackbeard Pirates")
            ),
            TriviaQuestion(
                type = "multiple",
                difficulty = "medium",
                category = "Dragon Ball",
                question = "In Dragon Ball Z, what is the final form of Frieza?",
                correctAnswer = "Final Form",
                incorrectAnswers = listOf("First Form", "Second Form", "Third Form")
            ),
            TriviaQuestion(
                type = "multiple",
                difficulty = "hard",
                category = "Attack on Titan",
                question = "In Attack on Titan, what is the name of the outermost wall that protects humanity?",
                correctAnswer = "Wall Maria",
                incorrectAnswers = listOf("Wall Rose", "Wall Sina", "Wall Titan")
            ),
            TriviaQuestion(
                type = "multiple",
                difficulty = "medium",
                category = "Naruto",
                question = "Who is Naruto's father?",
                correctAnswer = "Minato Namikaze",
                incorrectAnswers = listOf("Jiraiya", "Kakashi Hatake", "Hiruzen Sarutobi")
            ),
            TriviaQuestion(
                type = "multiple",
                difficulty = "easy",
                category = "One Piece",
                question = "What fruit gave Luffy his rubber powers in One Piece?",
                correctAnswer = "Gum-Gum Fruit",
                incorrectAnswers = listOf("Flame-Flame Fruit", "Ice-Ice Fruit", "Light-Light Fruit")
            ),
            TriviaQuestion(
                type = "multiple",
                difficulty = "medium",
                category = "Dragon Ball",
                question = "What is Goku's signature attack in Dragon Ball?",
                correctAnswer = "Kamehameha",
                incorrectAnswers = listOf("Rasengan", "Spirit Gun", "Getta Beam")
            ),
            TriviaQuestion(
                type = "multiple",
                difficulty = "hard",
                category = "Attack on Titan",
                question = "In Attack on Titan, what is the name of Eren's Titan form?",
                correctAnswer = "Attack Titan",
                incorrectAnswers = listOf("Armored Titan", "Colossal Titan", "Beast Titan")
            ),
            TriviaQuestion(
                type = "multiple",
                difficulty = "easy",
                category = "Naruto",
                question = "What is the name of Naruto's nine-tailed fox?",
                correctAnswer = "Kurama",
                incorrectAnswers = listOf("Shukaku", "Matatabi", "Isobu")
            ),
            TriviaQuestion(
                type = "multiple",
                difficulty = "medium",
                category = "One Piece",
                question = "What is the main goal of the Straw Hat Pirates in One Piece?",
                correctAnswer = "To find the One Piece treasure",
                incorrectAnswers = listOf("To become marine admirals", "To destroy the World Government", "To capture all devil fruits")
            ),
            TriviaQuestion(
                type = "multiple",
                difficulty = "hard",
                category = "Dragon Ball",
                question = "What is the name of Goku's Saiyan name?",
                correctAnswer = "Kakarot",
                incorrectAnswers = listOf("Vegeta", "Raditz", "Bardock")
            ),
            TriviaQuestion(
                type = "multiple",
                difficulty = "medium",
                category = "Attack on Titan",
                question = "Who is the commander of the Survey Corps?",
                correctAnswer = "Erwin Smith",
                incorrectAnswers = listOf("Levi Ackerman", "Hange Zoë", "Mike Zacharias")
            ),
            TriviaQuestion(
                type = "multiple",
                difficulty = "easy",
                category = "Naruto",
                question = "What village is Naruto from?",
                correctAnswer = "Hidden Leaf Village",
                incorrectAnswers = listOf("Hidden Sand Village", "Hidden Mist Village", "Hidden Cloud Village")
            ),
            TriviaQuestion(
                type = "multiple",
                difficulty = "hard",
                category = "One Piece",
                question = "What is the name of Zoro's three-sword style technique?",
                correctAnswer = "Santoryu",
                incorrectAnswers = listOf("Nitoryu", "Ittoryu", "Yontoryu")
            ),
            TriviaQuestion(
                type = "multiple",
                difficulty = "medium",
                category = "Dragon Ball",
                question = "What is the transformation that turns Saiyans into giant apes?",
                correctAnswer = "Great Ape",
                incorrectAnswers = listOf("Super Saiyan", "Ultra Instinct", "Kaioken")
            ),
            TriviaQuestion(
                type = "multiple",
                difficulty = "easy",
                category = "Attack on Titan",
                question = "What is the primary weapon used against Titans?",
                correctAnswer = "Vertical Maneuvering Equipment",
                incorrectAnswers = listOf("Swords", "Cannons", "Spears")
            ),
            TriviaQuestion(
                type = "multiple",
                difficulty = "hard",
                category = "Naruto",
                question = "What is Itachi Uchiha's signature technique?",
                correctAnswer = "Tsukuyomi",
                incorrectAnswers = listOf("Amaterasu", "Susanoo", "Izanagi")
            ),
            TriviaQuestion(
                type = "multiple",
                difficulty = "medium",
                category = "One Piece",
                question = "Who is the cook of the Straw Hat Pirates?",
                correctAnswer = "Sanji",
                incorrectAnswers = listOf("Zoro", "Usopp", "Franky")
            ),
            TriviaQuestion(
                type = "multiple",
                difficulty = "easy",
                category = "Dragon Ball",
                question = "What is the name of Goku's wife?",
                correctAnswer = "Chi-Chi",
                incorrectAnswers = listOf("Bulma", "Android 18", "Videl")
            ),
            TriviaQuestion(
                type = "multiple",
                difficulty = "hard",
                category = "Attack on Titan",
                question = "What is the name of the Titan that can harden its body?",
                correctAnswer = "Armored Titan",
                incorrectAnswers = listOf("Colossal Titan", "Female Titan", "Beast Titan")
            )
        )
    }

    private fun decodeHtmlEntities(text: String): String {
        return text.replace("&quot;", "\"")
            .replace("&#039;", "'")
            .replace("&amp;", "&")
    }
}