package tv.porkmas.core

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import tv.porkmas.core.trivia.QuestionBank
import tv.porkmas.core.trivia.QuestionLayoutLimits
import java.nio.file.Files
import java.nio.file.Paths

class QuestionLayoutLimitsTest {

    @Test
    fun questionBankFitsTriviaPlayLayout() {
        val root = Paths.get(System.getProperty("user.dir")).parent ?: Paths.get(".")
        val kids = Files.readString(root.resolve("content/questions/kids.json"))
        val family = Files.readString(root.resolve("content/questions/family.json"))
        val adults = Files.readString(root.resolve("content/questions/adults.json"))
        val bank = QuestionBank.fromJsonStrings(kids, family, adults)
        val worst = QuestionLayoutLimits.worstCase(bank)
        val issues = QuestionLayoutLimits.validateBank(bank)
        assertTrue(
            issues.isEmpty(),
            "worst question=${worst.longestQuestionChars} (${worst.longestQuestionTier}), " +
                "worst option=${worst.longestOptionChars} (${worst.longestOptionTier}); ${issues.joinToString()}",
        )
    }
}