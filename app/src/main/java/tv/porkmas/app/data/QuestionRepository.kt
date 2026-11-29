package tv.porkmas.app.data

import android.content.Context
import tv.porkmas.core.model.TriviaTier
import tv.porkmas.core.trivia.QuestionBank

class QuestionRepository(context: Context) {
    private val bank: QuestionBank by lazy {
        val assets = context.assets
        QuestionBank.fromJsonStrings(
            kids = assets.open("questions/kids.json").bufferedReader().readText(),
            family = assets.open("questions/family.json").bufferedReader().readText(),
            adults = assets.open("questions/adults.json").bufferedReader().readText(),
        )
    }

    fun bank(): QuestionBank = bank

    fun questions(tier: TriviaTier) = bank.questionsFor(tier)
}