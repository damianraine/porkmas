package tv.porkmas.core

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import tv.porkmas.core.json.PorkmasJson
import tv.porkmas.core.model.QuestionDto
import tv.porkmas.core.trivia.QuestionArtifactGuard
import kotlinx.serialization.builtins.ListSerializer
import java.nio.file.Files
import java.nio.file.Paths

class QuestionArtifactTest {

    @Test
    fun questionBanksHaveNoTemplateArtifacts() {
        val root = Paths.get(System.getProperty("user.dir")).parent ?: Paths.get(".")
        val tiers = listOf("kids", "family", "adults")
        val issues = mutableListOf<String>()
        for (tier in tiers) {
            val json = Files.readString(root.resolve("content/questions/$tier.json"))
            val dtos = PorkmasJson.decodeFromString(ListSerializer(QuestionDto.serializer()), json)
            val blobs = dtos.map { dto ->
                buildString {
                    append(dto.question)
                    dto.funFact?.let { append(' '); append(it) }
                    dto.options?.forEach { append(' '); append(it) }
                }
            }
            issues += QuestionArtifactGuard.scanTierBodies(blobs, tier)
        }
        assertTrue(issues.isEmpty(), issues.joinToString("\n"))
    }
}