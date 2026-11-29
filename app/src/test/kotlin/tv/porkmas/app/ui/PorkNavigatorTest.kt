package tv.porkmas.app.ui

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import tv.porkmas.core.model.TriviaTier

class PorkNavigatorTest {
    @Test
    fun pushPopAndGoHomeUpdateObservableRoute() {
        val nav = PorkNavigator()
        assertEquals(PorkRoute.MainMenu, nav.route)
        nav.push(PorkRoute.TriviaSetup(TriviaTier.KIDS))
        assertEquals(PorkRoute.TriviaSetup(TriviaTier.KIDS), nav.route)
        nav.push(PorkRoute.OpenSpotify)
        assertEquals(PorkRoute.OpenSpotify, nav.route)
        assertTrue(nav.pop())
        assertEquals(PorkRoute.TriviaSetup(TriviaTier.KIDS), nav.route)
        nav.goHome()
        assertEquals(PorkRoute.MainMenu, nav.route)
        assertFalse(nav.pop())
    }
}