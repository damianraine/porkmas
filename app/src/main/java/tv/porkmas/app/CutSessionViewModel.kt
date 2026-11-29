package tv.porkmas.app

import androidx.lifecycle.ViewModel
import tv.porkmas.core.model.TriviaSetup
import tv.porkmas.core.porkcut.NameTheCutEngine

class CutSessionViewModel : ViewModel() {
    var engine: NameTheCutEngine? = null
    var setup: TriviaSetup? = null
}