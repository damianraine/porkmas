package tv.porkmas.app.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import tv.porkmas.core.model.TriviaTier

sealed interface PorkRoute {
    data object MainMenu : PorkRoute
    data class TriviaSetup(val tier: TriviaTier) : PorkRoute
    data class TriviaPlay(val tier: TriviaTier) : PorkRoute
    data class TriviaWinner(val tier: TriviaTier) : PorkRoute
    data object PlaygroundMenu : PorkRoute
    data class MiniGame(val id: String) : PorkRoute
    data object OpenSpotify : PorkRoute
    data object Settings : PorkRoute
    data object HowToPlay : PorkRoute
    data object MusicalPorktues : PorkRoute
    data object PartyPigs : PorkRoute
    data object NameTheCutSetup : PorkRoute
    data object NameTheCutPlay : PorkRoute
    data object NameTheCutWinner : PorkRoute
}

class PorkNavigator : ViewModel() {
    private val stack = ArrayDeque<PorkRoute>().apply { add(PorkRoute.MainMenu) }
    var route by mutableStateOf<PorkRoute>(PorkRoute.MainMenu)
        private set

    fun push(route: PorkRoute) {
        stack.add(route)
        this.route = route
    }

    fun replace(route: PorkRoute) {
        if (stack.isNotEmpty()) stack.removeLast()
        stack.add(route)
        this.route = route
    }

    fun pop(): Boolean {
        if (stack.size <= 1) return false
        stack.removeLast()
        route = stack.last()
        return true
    }

    fun goHome() {
        stack.clear()
        stack.add(PorkRoute.MainMenu)
        route = PorkRoute.MainMenu
    }
}