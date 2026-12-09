package com.amjad.calculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF121212)) {
                    CalculatorScreen()
                }
            }
        }
    }
}

private val rows = listOf(
    listOf("C", "⌫", "%", "÷"),
    listOf("7", "8", "9", "×"),
    listOf("4", "5", "6", "−"),
    listOf("1", "2", "3", "+"),
    listOf("±", "0", ".", "=")
)

@Composable
fun CalculatorScreen() {
    var expression by rememberSaveable { mutableStateOf("") }
    var result by rememberSaveable { mutableStateOf("0") }

    fun onKey(key: String) {
        when (key) {
            "C" -> { expression = ""; result = "0" }
            "⌫" -> expression = expression.dropLast(1)
            "=" -> {
                result = Evaluator.evaluateOrError(expression)
                if (result != "Error") expression = result
            }
            "±" -> expression = if (expression.startsWith("-")) expression.drop(1) else "-$expression"
            else -> {
                val ops = "+−×÷%"
                if (key in ops && expression.isNotEmpty() && expression.last().toString() in ops) {
                    expression = expression.dropLast(1) + key
                } else {
                    expression += key
                }
            }
        }
        if (key != "=" && key != "C") {
            val live = Evaluator.evaluateOrError(expression)
            if (live != "Error") result = live
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.Bottom
    ) {
        Text(
            text = expression.ifEmpty { " " },
            color = Color.LightGray,
            fontSize = 32.sp,
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = result,
            color = Color.White,
            fontSize = 56.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)
        )
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                row.forEach { key -> CalcButton(key, Modifier.weight(1f)) { onKey(key) } }
            }
            Spacer(Modifier.padding(6.dp))
        }
    }
}

@Composable
fun CalcButton(label: String, modifier: Modifier, onClick: () -> Unit) {
    val color = when (label) {
        "÷", "×", "−", "+", "=" -> Color(0xFFFF9800)
        "C", "⌫", "%", "±" -> Color(0xFF505050)
        else -> Color(0xFF2E2E2E)
    }
    Button(
        onClick = onClick,
        modifier = modifier.aspectRatio(1f),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = color)
    ) {
        Text(label, fontSize = 26.sp, color = Color.White)
    }
}

/** Small recursive-descent parser that respects operator precedence. */
object Evaluator {
    fun evaluateOrError(input: String): String = try {
        if (input.isBlank()) "0" else format(Parser(input).parse())
    } catch (e: Exception) {
        "Error"
    }

    private fun format(v: Double): String {
        if (v.isNaN() || v.isInfinite()) throw ArithmeticException()
        return if (v == Math.floor(v) && Math.abs(v) < 1e15) v.toLong().toString()
        else "%.10f".format(v).trimEnd('0').trimEnd('.')
    }

    private class Parser(private val s: String) {
        private var pos = 0

        fun parse(): Double {
            val v = expr()
            if (pos != s.length) throw IllegalArgumentException()
            return v
        }

        private fun expr(): Double {
            var v = term()
            while (pos < s.length) {
                when (s[pos]) {
                    '+' -> { pos++; v += term() }
                    '−' -> { pos++; v -= term() }
                    else -> return v
                }
            }
            return v
        }

        private fun term(): Double {
            var v = factor()
            while (pos < s.length) {
                when (s[pos]) {
                    '×' -> { pos++; v *= factor() }
                    '÷' -> {
                        pos++
                        val d = factor()
                        if (d == 0.0) throw ArithmeticException()
                        v /= d
                    }
                    '%' -> { pos++; v /= 100.0 }
                    else -> return v
                }
            }
            return v
        }

        private fun factor(): Double {
            if (pos < s.length && (s[pos] == '-' || s[pos] == '−')) { pos++; return -factor() }
            val start = pos
            while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
            return s.substring(start, pos).toDouble()
        }
    }
}
