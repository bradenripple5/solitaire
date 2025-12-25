package com.example.solitaire.game

import kotlin.random.Random

enum class Suit(val symbol: String) {
    HEARTS("♥"),
    DIAMONDS("♦"),
    CLUBS("♣"),
    SPADES("♠");

    val color: CardColor
        get() = when (this) {
            HEARTS, DIAMONDS -> CardColor.RED
            CLUBS, SPADES -> CardColor.BLACK
        }
}

enum class Rank(val value: Int, val label: String) {
    ACE(1, "A"),
    TWO(2, "2"),
    THREE(3, "3"),
    FOUR(4, "4"),
    FIVE(5, "5"),
    SIX(6, "6"),
    SEVEN(7, "7"),
    EIGHT(8, "8"),
    NINE(9, "9"),
    TEN(10, "10"),
    JACK(11, "J"),
    QUEEN(12, "Q"),
    KING(13, "K")
}

enum class CardColor { RED, BLACK }

data class Card(
    val suit: Suit,
    val rank: Rank,
    val isFaceUp: Boolean = false,
    val id: Int = suit.ordinal * 13 + rank.ordinal
) {
    fun faceUp() = if (isFaceUp) this else copy(isFaceUp = true)
    fun faceDown() = if (!isFaceUp) this else copy(isFaceUp = false)
}

sealed class CardLocation {
    data object Stock : CardLocation()
    data object Waste : CardLocation()
    data class Foundation(val index: Int) : CardLocation()
    data class Tableau(val column: Int, val cardIndex: Int? = null) : CardLocation()
}

data class Selection(
    val location: CardLocation,
    val cards: List<Card>
)

data class GameState(
    val tableau: List<List<Card>>,
    val foundations: List<List<Card>>,
    val stock: List<Card>,
    val waste: List<Card>,
    val selected: Selection? = null,
    val moves: Int = 0,
    val won: Boolean = false
) 

object KlondikeGame {

    fun newGame(seed: Long = System.currentTimeMillis()): GameState {
        val deck = createDeck(seed)
        val tableau = MutableList(7) { mutableListOf<Card>() }
        var index = 0
        for (column in 0 until 7) {
            repeat(column + 1) { row ->
                val card = deck[index++]
                val isTopCard = row == column
                tableau[column].add(if (isTopCard) card.faceUp() else card)
            }
        }
        val stock = deck.drop(index)
        val foundations = List(4) { emptyList<Card>() }
        return GameState(
            tableau = tableau,
            foundations = foundations,
            stock = stock,
            waste = emptyList()
        )
    }

    fun onLocationTapped(state: GameState, location: CardLocation): GameState {
        if (state.won) return state
        return when (location) {
            CardLocation.Stock -> drawFromStock(state)
            else -> handlePlayAreaTap(state, location)
        }
    }

    fun autoMoveToFoundations(state: GameState): GameState {
        var current = state
        while (true) {
            val selection = findAutoMovableCard(current) ?: break
            val foundationIndex = findFoundationSlot(current, selection.cards.first()) ?: break
            val updated = moveSelection(current, selection, CardLocation.Foundation(foundationIndex))
            current = updated ?: break
        }
        return current
    }

    private fun findFoundationSlot(state: GameState, card: Card): Int? {
        state.foundations.forEachIndexed { index, pile ->
            val canPlace = if (pile.isEmpty()) {
                card.rank == Rank.ACE
            } else {
                pile.last().suit == card.suit && card.rank.value == pile.last().rank.value + 1
            }
            if (canPlace) {
                return index
            }
        }
        return null
    }

    private fun findAutoMovableCard(state: GameState): Selection? {
        val wasteCard = state.waste.lastOrNull()
        if (wasteCard != null && canPlaceOnFoundation(state, wasteCard, foundationIndex = null)) {
            return Selection(CardLocation.Waste, listOf(wasteCard))
        }

        state.tableau.forEachIndexed { column, pile ->
            val card = pile.lastOrNull()?.takeIf { it.isFaceUp }
            if (card != null && canPlaceOnFoundation(state, card, foundationIndex = null)) {
                return Selection(CardLocation.Tableau(column, pile.lastIndex), listOf(card))
            }
        }
        return null
    }

    private fun handlePlayAreaTap(state: GameState, location: CardLocation): GameState {
        val selection = state.selected
        if (selection == null) {
            val newSelection = selectCards(state, location)
            return if (newSelection != null) {
                state.copy(selected = newSelection)
            } else {
                state
            }
        }

        if (selection.location == location) {
            return state.copy(selected = null)
        }

        val moved = moveSelection(state, selection, location)
        return if (moved != null) {
            moved
        } else {
            val newSelection = selectCards(state, location)
            if (newSelection != null) state.copy(selected = newSelection) else state
        }
    }

    private fun moveSelection(state: GameState, selection: Selection, destination: CardLocation): GameState? {
        return when (destination) {
            is CardLocation.Foundation -> moveToFoundation(state, selection, destination.index)
            is CardLocation.Tableau -> moveToTableau(state, selection, destination.column)
            CardLocation.Waste, CardLocation.Stock -> null
        }
    }

    private fun moveToFoundation(state: GameState, selection: Selection, foundationIndex: Int): GameState? {
        if (selection.cards.size != 1) return null
        val card = selection.cards.first()
        val targetPile = state.foundations[foundationIndex]
        val canPlace = canPlaceOnFoundation(state, card, foundationIndex)
        if (!canPlace) return null

        val updatedFoundations = state.foundations.toMutableList()
        updatedFoundations[foundationIndex] = targetPile + card
        val nextState = removeFromSource(state, selection, flipAfterMove = true).copy(
            foundations = updatedFoundations,
            selected = null,
            moves = state.moves + 1
        )
        return maybeMarkWin(nextState)
    }

    private fun canPlaceOnFoundation(state: GameState, card: Card, foundationIndex: Int?): Boolean {
        val piles = state.foundations
        if (foundationIndex != null) {
            val pile = piles[foundationIndex]
            return if (pile.isEmpty()) card.rank == Rank.ACE else
                (pile.last().suit == card.suit && card.rank.value == pile.last().rank.value + 1)
        }
        piles.forEach { pile ->
            val canPlace = if (pile.isEmpty()) {
                card.rank == Rank.ACE
            } else {
                pile.last().suit == card.suit && card.rank.value == pile.last().rank.value + 1
            }
            if (canPlace) return true
        }
        return false
    }

    private fun moveToTableau(state: GameState, selection: Selection, column: Int): GameState? {
        if (selection.location is CardLocation.Tableau && selection.location.column == column) {
            return null
        }
        val destination = state.tableau[column]
        val movingCard = selection.cards.first()
        val canPlace = if (destination.isEmpty()) {
            movingCard.rank == Rank.KING
        } else {
            val targetCard = destination.last()
            targetCard.isFaceUp &&
                targetCard.suit.color != movingCard.suit.color &&
                movingCard.rank.value + 1 == targetCard.rank.value
        }
        if (!canPlace) return null

        val cleanedState = removeFromSource(
            state,
            selection,
            flipAfterMove = selection.location is CardLocation.Tableau
        )
        val updatedTableau = cleanedState.tableau.toMutableList()
        updatedTableau[column] = cleanedState.tableau[column] + selection.cards
        val nextState = cleanedState.copy(
            tableau = updatedTableau,
            selected = null,
            moves = cleanedState.moves + 1
        )
        return maybeMarkWin(nextState)
    }

    private fun maybeMarkWin(state: GameState): GameState {
        val allComplete = state.foundations.all { it.size == Rank.entries.size }
        return if (allComplete) state.copy(won = true, selected = null) else state
    }

    private fun removeFromSource(state: GameState, selection: Selection, flipAfterMove: Boolean): GameState {
        return when (val location = selection.location) {
            CardLocation.Waste -> state.copy(waste = state.waste.dropLast(1))
            is CardLocation.Tableau -> {
                val updatedTableau = state.tableau.mapIndexed { index, pile ->
                    if (index == location.column) {
                        val cutIndex = location.cardIndex ?: pile.lastIndex
                        val retained = pile.take(cutIndex)
                        if (flipAfterMove && retained.isNotEmpty()) {
                            val head = retained.dropLast(1)
                            val newTop = retained.last().faceUp()
                            head + newTop
                        } else {
                            retained
                        }
                    } else {
                        pile
                    }
                }
                state.copy(tableau = updatedTableau)
            }
            is CardLocation.Foundation -> {
                val updated = state.foundations.mapIndexed { index, pile ->
                    if (index == location.index) pile.dropLast(1) else pile
                }
                state.copy(foundations = updated)
            }
            CardLocation.Stock -> state
        }
    }

    private fun selectCards(state: GameState, location: CardLocation): Selection? {
        return when (location) {
            CardLocation.Stock -> null
            CardLocation.Waste -> state.waste.lastOrNull()?.let { Selection(location, listOf(it)) }
            is CardLocation.Foundation -> {
                val pile = state.foundations.getOrNull(location.index) ?: return null
                val card = pile.lastOrNull() ?: return null
                Selection(location, listOf(card))
            }
            is CardLocation.Tableau -> {
                val pile = state.tableau.getOrNull(location.column) ?: return null
                if (pile.isEmpty()) return null
                val index = location.cardIndex ?: pile.indexOfLast { it.isFaceUp }
                if (index < 0 || index >= pile.size) return null
                val card = pile[index]
                if (!card.isFaceUp) return null
                Selection(CardLocation.Tableau(location.column, index), pile.drop(index))
            }
        }
    }

    private fun drawFromStock(state: GameState): GameState {
        return if (state.stock.isNotEmpty()) {
            val drawn = state.stock.last().faceUp()
            state.copy(
                stock = state.stock.dropLast(1),
                waste = state.waste + drawn,
                selected = null
            )
        } else if (state.waste.isNotEmpty()) {
            state.copy(
                stock = state.waste.map { it.faceDown() }.reversed(),
                waste = emptyList(),
                selected = null
            )
        } else {
            state
        }
    }

    private fun createDeck(seed: Long): List<Card> {
        val cards = Suit.entries.flatMap { suit ->
            Rank.entries.map { rank -> Card(suit, rank) }
        }
        return cards.shuffled(Random(seed))
    }
}
