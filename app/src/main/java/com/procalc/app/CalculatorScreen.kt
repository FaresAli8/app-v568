package com.procalc.app

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun CalculatorScreen() {
    val viewModel: CalculatorViewModel = viewModel()
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // History Section
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(16.dp)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.05f), RoundedCornerShape(8.dp))
        ) {
            Column {
                Text(
                    text = stringResource(id = R.string.history),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(8.dp),
                    style = MaterialTheme.typography.labelMedium
                )
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(state.history) { historyItem ->
                        Text(
                            text = historyItem,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val parts = historyItem.split(" = ")
                                    if(parts.isNotEmpty()) viewModel.onAction(CalculatorAction.LoadHistory(parts[0]))
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        // Display Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.End
        ) {
            Text(
                text = state.expression,
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.End,
                maxLines = 2
            )
            Text(
                text = state.result,
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.End,
                maxLines = 1
            )
        }

        // Keypad Section
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            val rows = listOf(
                listOf("C", "(", ")", "/"),
                listOf("7", "8", "9", "*"),
                listOf("4", "5", "6", "-"),
                listOf("1", "2", "3", "+"),
                listOf(".", "0", "Del", "="),
                listOf("sqrt", "^", "%", "His")
            )

            for (row in rows) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (btn in row) {
                        CalculatorButton(
                            symbol = btn,
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(1.5f),
                            onClick = {
                                when (btn) {
                                    "C" -> viewModel.onAction(CalculatorAction.Clear)
                                    "Del" -> viewModel.onAction(CalculatorAction.Delete)
                                    "=" -> viewModel.onAction(CalculatorAction.Calculate)
                                    "His" -> viewModel.onAction(CalculatorAction.ClearHistory)
                                    "(" -> viewModel.onAction(CalculatorAction.Operator("("))
                                    ")" -> viewModel.onAction(CalculatorAction.Operator(")"))
                                    "sqrt" -> viewModel.onAction(CalculatorAction.Operator("sqrt"))
                                    "^" -> viewModel.onAction(CalculatorAction.Operator("^"))
                                    "%" -> viewModel.onAction(CalculatorAction.Operator("%"))
                                    else -> {
                                        if (btn in "0".."9") viewModel.onAction(CalculatorAction.Number(btn))
                                        else if (btn == ".") viewModel.onAction(CalculatorAction.Decimal)
                                        else viewModel.onAction(CalculatorAction.Operator(btn))
                                    }
                                }
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun CalculatorButton(
    symbol: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val isAction = symbol in listOf("C", "Del", "His")
    val isOperator = symbol in listOf("/", "*", "-", "+", "=", "^", "%", "sqrt")
    
    val containerColor = when {
        isAction -> MaterialTheme.colorScheme.secondary
        isOperator -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.surface
    }
    
    val contentColor = when {
        isAction -> MaterialTheme.colorScheme.onSecondary
        isOperator -> MaterialTheme.colorScheme.onPrimary
        else -> MaterialTheme.colorScheme.onSurface
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor)
            .clickable { onClick() }
    ) {
        Text(
            text = symbol,
            fontSize = 20.sp,
            color = contentColor,
            style = MaterialTheme.typography.titleMedium
        )
    }
}