package tv.porkmas.app

import androidx.lifecycle.ViewModel
import tv.porkmas.core.model.TriviaSetup
import tv.porkmas.core.trivia.TriviaEngine

class TriviaSessionViewModel : ViewModel() {
    var engine: TriviaEngine? = null
    var setup: TriviaSetup? = null
}