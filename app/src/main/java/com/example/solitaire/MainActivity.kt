package com.example.solitaire

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.solitaire.game.Card
import com.example.solitaire.game.CardColor
import com.example.solitaire.game.Rank
import com.example.solitaire.game.Suit
import com.example.solitaire.ui.theme.SolitaireTheme
import kotlin.math.roundToInt

private val FeltGreen = Color(0xFF0F5132)
private val CardWidth = 64.dp
private val CardHeight = 96.dp
private const val COLUMN_SPACING_PX = 90f
private const val ROW_SPACING_PX = 32f
private const val COLUMN_LEFT_MARGIN = 20f
private const val COLUMN_TOP_OFFSET = 200f

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SolitaireTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SolitaireScreen()
                }
            }
        }
    }
}

@Composable
fun SolitaireScreen() {
    val cards = remember { demoDraggableCards() }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FeltGreen)
    ) {
        TopHeader()
        TopRow()
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            cards.forEachIndexed { index, state ->
                DraggableCard(
                    modifier = Modifier.zIndex(index.toFloat()),
                    state = state
                )
            }
        }
    }
}

private class DraggableCardState(
    val card: Card,
    val homeOffset: Offset
) {
    var dragOffset by mutableStateOf(Offset.Zero)
}

@Composable
private fun DraggableCard(
    modifier: Modifier = Modifier,
    state: DraggableCardState
) {
    Box(
        modifier = modifier
            .offset {
                val position = state.homeOffset + state.dragOffset
                IntOffset(position.x.roundToInt(), position.y.roundToInt())
            }
            .pointerInput(state.card.id) {
                if (!state.card.isFaceUp) return@pointerInput
                detectDragGestures(
                    onDrag = { change, dragAmount ->
                        state.dragOffset += dragAmount
                    },
                    onDragEnd = { state.dragOffset = Offset.Zero },
                    onDragCancel = { state.dragOffset = Offset.Zero }
                )
            }
    ) {
        CardFace(card = state.card)
    }
}

@Composable
private fun CardFace(card: Card) {
    val backgroundColor = if (card.isFaceUp) Color(0xFFFFF3E0) else Color(0xFF1E1E1E)
    Box(
        modifier = Modifier
            .size(width = CardWidth, height = CardHeight)
            .background(backgroundColor, RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.TopStart
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
                color = Color.Black,
                style = Stroke(width = 6f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f)
            )
        }
        if (card.isFaceUp) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            ) {
                Text(
                    text = card.rank.label,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.align(Alignment.TopStart)
                )
                Text(
                    text = card.suit.symbol,
                    fontSize = 20.sp,
                    color = if (card.suit.color == CardColor.RED) Color.Red else Color.Black,
                    modifier = Modifier.align(Alignment.TopEnd)
                )
            }
        }
    }
}

@Composable
private fun TopHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF8B4513))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "00:00:27", color = Color.White, fontWeight = FontWeight.Bold)
        Text(
            text = "SOLITAIRE",
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            color = Color.White,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )
        Text(text = "Score: 000", color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun TopRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CardBackFace()
        Spacer(modifier = Modifier.width(12.dp))
        CardFace(card = Card(Suit.CLUBS, Rank.EIGHT, isFaceUp = true))
        Spacer(modifier = Modifier.width(24.dp))
        repeat(4) {
            FoundationPlaceholder()
            Spacer(modifier = Modifier.width(12.dp))
        }
    }
}

@Composable
private fun CardBackFace() {
    Box(
        modifier = Modifier
            .size(width = CardWidth, height = CardHeight)
            .background(Color(0xFF4B0082), RoundedCornerShape(8.dp)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
                color = Color.Black,
                style = Stroke(width = 6f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f)
            )
            drawCircle(color = Color.White, radius = size.minDimension / 6f)
        }
    }
}

@Composable
private fun FoundationPlaceholder() {
    Box(
        modifier = Modifier
            .size(width = CardWidth, height = CardHeight),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRoundRect(
                color = Color.Black,
                style = Stroke(width = 6f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f)
            )
            drawRoundRect(
                color = Color(0xFF0D4027),
                size = size * 0.9f,
                topLeft = Offset(size.width * 0.05f, size.height * 0.05f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
            )
        }
        Text(text = "A", color = Color(0xFF4CAF50), fontSize = 28.sp, fontWeight = FontWeight.Bold)
    }
}

private fun demoDraggableCards(): List<DraggableCardState> {
    val spread = Suit.entries.flatMap { suit ->
        Rank.entries.map { rank -> Card(suit, rank, isFaceUp = true) }
    }

    var index = 0
    val states = mutableListOf<DraggableCardState>()
    for (column in 0 until 7) {
        val rows = column + 1
        for (row in 0 until rows) {
            if (index >= spread.size) break
            val card = spread[index]
            val isTopCard = row == rows - 1
            states += DraggableCardState(
                card = card.copy(isFaceUp = isTopCard),
                homeOffset = Offset(
                    x = COLUMN_LEFT_MARGIN + column * COLUMN_SPACING_PX,
                    y = COLUMN_TOP_OFFSET + row * ROW_SPACING_PX
                )
            )
            index++
        }
    }
    return states
}

private operator fun Offset.plus(other: Offset): Offset =
    Offset(x + other.x, y + other.y)
