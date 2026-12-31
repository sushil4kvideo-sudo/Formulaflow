package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SourceSerifMath

private sealed class MathToken {
    data class Plain(val text: String) : MathToken()
    data class Fraction(val num: String, val den: String) : MathToken()
    data class Radical(val inner: String) : MathToken()
    data class ReactionArrow(val condition: String) : MathToken()
}

/**
 * Lightweight, faithful Compose math expression renderer supporting:
 * - Stacked fractions (\frac{a}{b}) with proper horizontal vinculum bar
 * - Square roots (\sqrt{x})
 * - Superscripts (^{x}) & subscripts (_{y})
 * - Vectors, Greek symbols, integrals, limits, reaction arrows (\xrightarrow{...})
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MathExpressionView(
    expression: String,
    color: Color,
    fontSize: TextUnit = 24.sp,
    modifier: Modifier = Modifier,
    centered: Boolean = true,
    fontWeight: FontWeight = FontWeight.SemiBold
) {
    val tokens = remember(expression) { parseMathTokens(expression) }

    FlowRow(
        modifier = modifier,
        horizontalArrangement = if (centered) Arrangement.Center else Arrangement.Start,
        verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterVertically),
        itemVerticalAlignment = Alignment.CenterVertically
    ) {
        tokens.forEach { token ->
            when (token) {
                is MathToken.Plain -> {
                    val annotated = remember(token.text, fontSize, color, fontWeight) {
                        formatInlineMath(token.text, color, fontSize)
                    }
                    Text(
                        text = annotated,
                        style = TextStyle(
                            fontFamily = SourceSerifMath,
                            fontSize = fontSize,
                            fontWeight = fontWeight,
                            color = color,
                            lineHeight = fontSize * 1.25f
                        )
                    )
                }

                is MathToken.Fraction -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .width(IntrinsicSize.Max)
                            .padding(horizontal = 3.dp)
                    ) {
                        val subSize = (fontSize.value * 0.72f).sp
                        Text(
                            text = formatInlineMath(token.num, color, subSize),
                            style = TextStyle(
                                fontFamily = SourceSerifMath,
                                fontSize = subSize,
                                fontWeight = fontWeight,
                                color = color
                            ),
                            maxLines = 1
                        )
                        Spacer(Modifier.height(1.dp))
                        HorizontalDivider(
                            thickness = 1.6.dp,
                            color = color.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.height(1.dp))
                        Text(
                            text = formatInlineMath(token.den, color, subSize),
                            style = TextStyle(
                                fontFamily = SourceSerifMath,
                                fontSize = subSize,
                                fontWeight = fontWeight,
                                color = color
                            ),
                            maxLines = 1
                        )
                    }
                }

                is MathToken.Radical -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 2.dp)
                    ) {
                        Text(
                            text = "√",
                            style = TextStyle(
                                fontFamily = SourceSerifMath,
                                fontSize = fontSize * 1.08f,
                                fontWeight = FontWeight.Normal,
                                color = color
                            )
                        )
                        Column(modifier = Modifier.width(IntrinsicSize.Max)) {
                            HorizontalDivider(
                                thickness = 1.5.dp,
                                color = color.copy(alpha = 0.85f)
                            )
                            Text(
                                text = formatInlineMath(token.inner, color, (fontSize.value * 0.86f).sp),
                                style = TextStyle(
                                    fontFamily = SourceSerifMath,
                                    fontSize = (fontSize.value * 0.86f).sp,
                                    fontWeight = fontWeight,
                                    color = color
                                ),
                                modifier = Modifier.padding(horizontal = 2.dp)
                            )
                        }
                    }
                }

                is MathToken.ReactionArrow -> {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        val condSize = (fontSize.value * 0.50f).coerceAtLeast(10f).sp
                        Text(
                            text = formatInlineMath(token.condition, color.copy(alpha = 0.85f), condSize),
                            style = TextStyle(
                                fontFamily = SourceSerifMath,
                                fontSize = condSize,
                                fontWeight = FontWeight.Medium,
                                color = color.copy(alpha = 0.85f)
                            ),
                            maxLines = 1
                        )
                        Text(
                            text = "⟶",
                            style = TextStyle(
                                fontSize = fontSize * 0.95f,
                                color = color,
                                lineHeight = fontSize * 0.7f
                            )
                        )
                    }
                }
            }
        }
    }
}

private fun parseMathTokens(raw: String): List<MathToken> {
    val tokens = mutableListOf<MathToken>()
    val buf = StringBuilder()
    var i = 0

    fun flush() {
        if (buf.isNotEmpty()) {
            val s = buf.toString()
            if (s.isNotBlank() || s == " ") {
                tokens.add(MathToken.Plain(s))
            }
            buf.clear()
        }
    }

    while (i < raw.length) {
        when {
            raw.startsWith("\\frac{", i) -> {
                flush()
                val (num, afterNum) = extractBraced(raw, i + 5)
                if (afterNum < raw.length && raw[afterNum] == '{') {
                    val (den, afterDen) = extractBraced(raw, afterNum)
                    tokens.add(MathToken.Fraction(num, den))
                    i = afterDen
                } else {
                    buf.append(num)
                    i = afterNum
                }
            }

            raw.startsWith("\\sqrt{", i) -> {
                flush()
                val (inner, next) = extractBraced(raw, i + 5)
                tokens.add(MathToken.Radical(inner))
                i = next
            }

            raw.startsWith("\\xrightarrow{", i) -> {
                flush()
                val (cond, next) = extractBraced(raw, i + 12)
                tokens.add(MathToken.ReactionArrow(cond))
                i = next
            }

            else -> {
                buf.append(raw[i])
                i++
            }
        }
    }
    flush()
    return tokens
}

private fun extractBraced(s: String, openIndex: Int): Pair<String, Int> {
    if (openIndex >= s.length || s[openIndex] != '{') return "" to openIndex
    var depth = 0
    var j = openIndex
    while (j < s.length) {
        if (s[j] == '{') depth++
        else if (s[j] == '}') {
            depth--
            if (depth == 0) {
                return s.substring(openIndex + 1, j) to (j + 1)
            }
        }
        j++
    }
    return s.substring(openIndex + 1) to s.length
}

private fun formatInlineMath(raw: String, color: Color, baseSize: TextUnit): AnnotatedString {
    val cleaned = raw
        .replace("\\left", "").replace("\\right", "")
        .replace("\\quad", "   ").replace("\\;", "  ").replace("\\,", " ")
        .replace("\\oint", "∮").replace("\\int", "∫").replace("\\sum", "∑")
        .replace("\\sin", "sin").replace("\\cos", "cos").replace("\\tan", "tan")
        .replace("\\log", "log").replace("\\ln", "ln").replace("\\lim", "lim")
        .replace("\\max", "max").replace("\\min", "min")
        .replace("\\theta", "θ").replace("\\alpha", "α").replace("\\beta", "β")
        .replace("\\gamma", "γ").replace("\\lambda", "λ").replace("\\omega", "ω")
        .replace("\\mu", "μ").replace("\\nu", "ν").replace("\\pi", "π")
        .replace("\\phi", "φ").replace("\\varepsilon", "ε").replace("\\tau", "τ")
        .replace("\\Delta", "Δ").replace("\\Phi", "Φ").replace("\\Pi", "Π")
        .replace("\\circ", "°").replace("\\infty", "∞").replace("\\approx", "≈")
        .replace("\\times", "×").replace("\\cdot", "·").replace("\\pm", "±")
        .replace("\\ge", "≥").replace("\\le", "≤").replace("\\neq", "≠")
        .replace("\\implies", "⇒").replace("\\iff", "⇔").replace("\\rightarrow", "→")
        .replace("\\to", "→").replace("\\&", "&").replace("\\angle", "∠")
        .replace(Regex("""\\vec\{([^}]+)\}"""), "$1⃗")
        .replace(Regex("""\\hat\{([^}]+)\}"""), "$1̂")
        .replace(Regex("""\\text\{([^}]+)\}"""), "$1")
        .replace(Regex("""\\operatorname\{([^}]+)\}"""), "$1")

    return buildAnnotatedString {
        var i = 0
        while (i < cleaned.length) {
            when {
                cleaned.startsWith("^{", i) -> {
                    val (sup, next) = extractBraced(cleaned, i + 1)
                    pushStyle(
                        SpanStyle(
                            fontSize = baseSize * 0.65f,
                            baselineShift = BaselineShift.Superscript,
                            color = color,
                            fontStyle = FontStyle.Normal
                        )
                    )
                    append(sup)
                    pop()
                    i = next
                }

                cleaned.startsWith("_{", i) -> {
                    val (sub, next) = extractBraced(cleaned, i + 1)
                    pushStyle(
                        SpanStyle(
                            fontSize = baseSize * 0.65f,
                            baselineShift = BaselineShift.Subscript,
                            color = color.copy(alpha = 0.92f),
                            fontStyle = FontStyle.Normal
                        )
                    )
                    append(sub)
                    pop()
                    i = next
                }

                cleaned[i] == '{' || cleaned[i] == '}' || cleaned[i] == '\\' -> {
                    i++
                }

                else -> {
                    append(cleaned[i])
                    i++
                }
            }
        }
    }
}
