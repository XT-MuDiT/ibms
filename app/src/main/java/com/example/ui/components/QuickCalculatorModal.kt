package com.example.ui.components

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AuroraBlue
import com.example.ui.theme.AuroraEmerald
import com.example.ui.theme.AuroraPurple
import com.example.ui.theme.CredMonoLargeStyle
import com.example.ui.theme.CredMonoMediumStyle
import com.example.ui.theme.CredOverlineStyle
import com.example.ui.theme.LocalIbmsPalette
import java.util.Locale
import kotlin.math.abs

/**
 * Reusable quick-access wholesale calculator modal with:
 * - Multi-operator chained arithmetic expression parser (`+`, `-`, `×`, `÷`, `(`, `)`, `%`)
 * - 1-tap GST tax presets (`+5% GST`, `+12% GST`, `+18% GST`)
 * - Live calculation tape history & 1-tap Copy Result to clipboard
 */
@Composable
fun QuickCalculatorModal(
    visible: Boolean,
    initialValue: String = "",
    onApplyResult: ((Double) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    if (!visible) return

    val palette = LocalIbmsPalette.current
    val clipboard = LocalClipboardManager.current
    val context = LocalContext.current

    var expression by remember(initialValue) { mutableStateOf(initialValue) }
    val tape = remember { mutableStateListOf<Pair<String, String>>() }

    val liveValue = remember(expression) {
        if (expression.isBlank()) null else evaluateMathExpression(expression)
    }
    val formattedResult = remember(liveValue) {
        liveValue?.let { formatCalcNumber(it) } ?: "0"
    }

    fun appendToken(tok: String) {
        val last = expression.lastOrNull()
        val isOp = tok in listOf("+", "-", "×", "÷", "%")
        if (isOp && expression.isBlank() && tok != "-") return
        if (isOp && last != null && last in listOf('+', '-', '×', '÷')) {
            expression = expression.dropLast(1) + tok
            return
        }
        expression += tok
    }

    fun applyGst(pct: Int) {
        val base = evaluateMathExpression(expression) ?: return
        val withGst = base * (1.0 + pct / 100.0)
        val out = formatCalcNumber(withGst)
        tape.add(0, "$expression + $pct% GST" to out)
        if (tape.size > 15) tape.removeAt(tape.lastIndex)
        expression = out
    }

    fun commitEquals() {
        val res = evaluateMathExpression(expression) ?: return
        val out = formatCalcNumber(res)
        if (expression != out) {
            tape.add(0, expression to out)
            if (tape.size > 15) tape.removeAt(tape.lastIndex)
        }
        expression = out
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            color = palette.card,
            shape = RoundedCornerShape(26.dp),
            border = BorderStroke(1.dp, palette.border),
            shadowElevation = 24.dp,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .testTag("quick_calculator_modal")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = palette.accentPurple.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.Default.Calculate,
                                contentDescription = null,
                                tint = palette.accentPurple,
                                modifier = Modifier.padding(7.dp)
                            )
                        }
                        Column {
                            Text("COUNTER CALCULATOR", style = CredOverlineStyle, color = palette.accentPurple)
                            Text(
                                "Quick Rate, % & GST Math",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = palette.textPrimary
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close calculator", tint = palette.textSecondary)
                    }
                }

                // Calculation Tape History
                if (tape.isNotEmpty()) {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(tape) { (expr, ans) ->
                            Surface(
                                onClick = { expression = ans },
                                color = palette.cardMuted,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, palette.border)
                            ) {
                                Text(
                                    text = "$expr = $ans",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textSecondary,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }

                // Display Window
                Surface(
                    color = palette.cardMuted,
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, palette.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = expression.ifBlank { "0" },
                            style = CredMonoMediumStyle,
                            color = palette.textSecondary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "= $formattedResult",
                            style = CredMonoLargeStyle.copy(fontSize = 30.sp),
                            fontWeight = FontWeight.Black,
                            color = palette.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("calc_result_text")
                        )
                    }
                }

                // Quick GST Presets + Copy
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(5, 12, 18).forEach { pct ->
                        OutlinedButton(
                            onClick = { applyGst(pct) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .height(38.dp)
                        ) {
                            Text("+GST $pct%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            clipboard.setText(AnnotatedString(formattedResult))
                            Toast.makeText(context, "Copied $formattedResult", Toast.LENGTH_SHORT).show()
                        },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .height(38.dp)
                            .testTag("calc_copy_btn")
                    ) {
                        Icon(Icons.Default.ContentCopy, contentDescription = "Copy", modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Copy", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }

                HorizontalDivider(color = palette.border)

                // Keypad Grid
                val rows = listOf(
                    listOf("C", "(", ")", "÷"),
                    listOf("7", "8", "9", "×"),
                    listOf("4", "5", "6", "-"),
                    listOf("1", "2", "3", "+"),
                    listOf("0", ".", "%", "⌫")
                )
                rows.forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        row.forEach { key ->
                            val isOperator = key in listOf("÷", "×", "-", "+", "%")
                            val isClear = key == "C"
                            val bg = when {
                                isClear -> palette.accentRose.copy(alpha = 0.14f)
                                isOperator -> palette.accentPurple.copy(alpha = 0.16f)
                                else -> palette.cardMuted
                            }
                            val fg = when {
                                isClear -> palette.accentRose
                                isOperator -> palette.accentPurple
                                else -> palette.textPrimary
                            }
                            Surface(
                                onClick = {
                                    when (key) {
                                        "C" -> expression = ""
                                        "⌫" -> if (expression.isNotEmpty()) expression = expression.dropLast(1)
                                        else -> appendToken(key)
                                    }
                                },
                                color = bg,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, palette.border),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (key == "⌫") {
                                        Icon(
                                            Icons.AutoMirrored.Filled.Backspace,
                                            contentDescription = "Backspace",
                                            tint = fg,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    } else {
                                        Text(
                                            text = key,
                                            style = CredMonoMediumStyle,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = fg
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom = & Optional Apply Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { commitEquals() },
                        colors = ButtonDefaults.buttonColors(containerColor = AuroraBlue, contentColor = Color.White),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("calc_equals_btn")
                    ) {
                        Text("= Calculate", fontWeight = FontWeight.ExtraBold)
                    }
                    if (onApplyResult != null) {
                        Button(
                            onClick = {
                                val res = liveValue ?: 0.0
                                onApplyResult(res)
                                onDismiss()
                            },
                            enabled = liveValue != null,
                            colors = ButtonDefaults.buttonColors(containerColor = AuroraEmerald, contentColor = Color.White),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).height(50.dp)
                        ) {
                            Text("Use ₹$formattedResult", fontWeight = FontWeight.ExtraBold, maxLines = 1)
                        }
                    }
                }
            }
        }
    }
}

internal fun formatCalcNumber(value: Double): String {
    if (!value.isFinite()) return "0"
    val rounded = kotlin.math.round(value)
    return if (abs(value - rounded) < 1e-6 && abs(rounded) < 1e12) {
        rounded.toLong().toString()
    } else {
        String.format(Locale.US, "%.2f", value).trimEnd('0').trimEnd('.')
    }
}

internal fun evaluateMathExpression(raw: String): Double? {
    val clean = raw.replace("×", "*").replace("÷", "/").replace(" ", "")
    if (clean.isBlank()) return null
    return try {
        val parser = MathExprParser(clean)
        val res = parser.parseExpression()
        if (!parser.isAtEnd() || !res.isFinite()) null else res
    } catch (_: Exception) {
        null
    }
}

private class MathExprParser(private val clean: String) {
    private var pos = 0

    private fun peek(): Char? = if (pos < clean.length) clean[pos] else null

    fun isAtEnd(): Boolean = pos >= clean.length

    fun parseExpression(): Double {
        var x = parseTerm()
        while (true) {
            when (peek()) {
                '+' -> {
                    pos++
                    x += parseTerm()
                }
                '-' -> {
                    pos++
                    x -= parseTerm()
                }
                else -> return x
            }
        }
    }

    private fun parseTerm(): Double {
        var x = parseFactor()
        while (true) {
            when (peek()) {
                '*' -> {
                    pos++
                    x *= parseFactor()
                }
                '/' -> {
                    pos++
                    val d = parseFactor()
                    x = if (abs(d) < 1e-12) Double.NaN else x / d
                }
                else -> return x
            }
        }
    }

    private fun parseFactor(): Double {
        when (peek()) {
            '+' -> {
                pos++
                return parseFactor()
            }
            '-' -> {
                pos++
                return -parseFactor()
            }
        }
        var x: Double
        if (peek() == '(') {
            pos++
            x = parseExpression()
            if (peek() == ')') pos++
        } else {
            val start = pos
            while (peek()?.let { it.isDigit() || it == '.' } == true) {
                pos++
            }
            if (start == pos) throw IllegalArgumentException("Unexpected char")
            x = clean.substring(start, pos).toDouble()
        }
        while (peek() == '%') {
            pos++
            x /= 100.0
        }
        return x
    }
}
