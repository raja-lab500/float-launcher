package com.arpit.floatlauncher.overlay.tools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arpit.floatlauncher.core.CalcHistory
import com.arpit.floatlauncher.core.CalcOptions
import com.arpit.floatlauncher.core.Calculator
import com.arpit.floatlauncher.core.HistoryEntry

private val FUNCTION_KEYS = setOf("sin", "cos", "tan", "ln", "log", "exp")

private val KEY_ROWS = listOf(
    listOf("C", "DEL", "(", ")", "%"),
    listOf("sin", "cos", "tan", "^", "!"),
    listOf("ln", "log", "√", "π", "exp"),
    listOf("7", "8", "9", "÷", "×"),
    listOf("4", "5", "6", "−", "+"),
    listOf("1", "2", "3", "0", "."),
)

private fun insertText(key: String): String = when {
    key in FUNCTION_KEYS -> "$key("
    key == "√" -> "sqrt("
    else -> key
}

@Composable
fun CalculatorTool() {
    var expr by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }
    var degrees by remember { mutableStateOf(true) }
    val history = remember { CalcHistory() }
    val shown = remember { mutableStateListOf<HistoryEntry>() }

    fun evaluate() {
        try {
            val value = Calculator.evaluateForDisplay(expr, CalcOptions(degrees = degrees))
            history.add(HistoryEntry(expr, value))
            shown.clear()
            shown.addAll(history.entries().asReversed())
            expr = value
            message = ""
            isError = false
        } catch (e: com.arpit.floatlauncher.core.CalcException) {
            message = e.message ?: "Cannot calculate that."
            isError = true
        } catch (e: Exception) {
            message = "Cannot calculate that."
            isError = true
        }
    }

    fun press(key: String) {
        when (key) {
            "C" -> {
                expr = ""
                message = ""
                isError = false
            }
            "DEL" -> expr = expr.dropLast(1)
            else -> expr += insertText(key)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = expr.ifEmpty { "0" },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            text = if (message.isEmpty()) " " else message,
            style = MaterialTheme.typography.bodySmall,
            color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth(),
        )
        shown.take(2).forEach { entry ->
            TextButton(onClick = { expr = entry.result }, modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "${entry.expression} = ${entry.result}",
                    style = MaterialTheme.typography.labelSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        KEY_ROWS.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                row.forEach { key -> Key(label = key, weight = 1f) { press(key) } }
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            Key(label = if (degrees) "DEG" else "RAD", weight = 1f) { degrees = !degrees }
            Key(label = "=", weight = 2f) { evaluate() }
        }
    }
}

@Composable
private fun RowScope.Key(label: String, weight: Float, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        modifier = Modifier
            .weight(weight)
            .height(40.dp)
            .padding(2.dp),
        contentPadding = PaddingValues(0.dp),
    ) {
        Text(text = label, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Clip)
    }
}
