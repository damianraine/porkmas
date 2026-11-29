package tv.porkmas.app.ui

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import tv.porkmas.core.model.TriviaTier

/** JVM smoke for every main-menu navigation target (mirrors MainMenuScreen callbacks). */
class MainMenuNavigationTest {
    @Test
    fun allMainMenuTargetsUpdateNavigator() {
        val nav = PorkNavigator()
        val targets = listOf(
            PorkRoute.TriviaSetup(TriviaTier.KIDS),
            PorkRoute.TriviaSetup(TriviaTier.FAMILY),
            PorkRoute.TriviaSetup(TriviaTier.ADULTS),
            PorkRoute.PlaygroundMenu,
            PorkRoute.OpenSpotify,
            PorkRoute.Settings,
            PorkRoute.HowToPlay,
            PorkRoute.MusicalPorktues,
            PorkRoute.PartyPigs,
            PorkRoute.NameTheCutSetup,
        )
        for (target in targets) {
            nav.goHome()
            nav.push(target)
            assertEquals(target, nav.route)
        }
    }
}