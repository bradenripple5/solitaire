package com.example.solitaire.game

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

class SolitaireViewModel : ViewModel() {
    private val _state = mutableStateOf(KlondikeGame.newGame())
    val state: State<GameState> = _state

    fun onLocationTapped(location: CardLocation) {
        _state.value = KlondikeGame.onLocationTapped(_state.value, location)
    }

    fun newGame() {
        _state.value = KlondikeGame.newGame()
    }

    fun autoMoveToFoundations() {
        _state.value = KlondikeGame.autoMoveToFoundations(_state.value)
    }
}
