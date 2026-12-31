package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.domain.CalcResult
import com.example.domain.FormulaCalculators
import com.example.ui.LocalAppStrings
import com.example.ui.components.NeuButton
import com.example.ui.components.NeuCard
import com.example.ui.components.NeuPillBadge
import com.example.ui.components.NeuWell
import com.example.ui.theme.NeuTheme

@Composable
fun CalculatorDialog(
    calculatorKey: String,
    onDismiss: () -> Unit
) {
    val neu = NeuTheme.colors
    val isHi = LocalAppStrings.current.isHindi
    val spec = remember(calculatorKey) {
        FormulaCalculators.byKey(calculatorKey) ?: FormulaCalculators.all.first()
    }
    val inputs = remember(spec.key) {
        mutableStateMapOf<String, String>().apply {
            spec.fields.forEach { put(it.key, it.defaultValue) }
        }
    }
    var result by remember(spec.key) { mutableStateOf<CalcResult?>(null) }

    Dialog(onDismissRequest = onDismiss) {
        NeuCard(
            cornerRadius = 26.dp,
            elevation = 10.dp,
            accentColor = neu.mathAccent,
            contentPadding = PaddingValues(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                NeuPillBadge(text = if (isHi) "फ़ॉर्मूला कैलकुलेटर" else "FORMULA CALCULATOR", accentColor = neu.mathAccent)
                Text(spec.title, style = MaterialTheme.typography.titleLarge, color = neu.textPrimary)
                NeuWell(cornerRadius = 14.dp, contentPadding = PaddingValues(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(spec.formulaDisplay, style = MaterialTheme.typography.titleMedium, color = neu.physicsAccent)
                }
                Text(spec.condition, style = MaterialTheme.typography.bodySmall, color = neu.textSecondary)

                spec.fields.forEach { field ->
                    OutlinedTextField(
                        value = inputs[field.key].orEmpty(),
                        onValueChange = { inputs[field.key] = it },
                        label = {
                            Text(
                                if (field.unit.isNotBlank()) "${field.label} (${field.unit})" else field.label
                            )
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                NeuButton(
                    onClick = {
                        val parsed = spec.fields.associate { f ->
                            f.key to (inputs[f.key]?.toDoubleOrNull() ?: Double.NaN)
                        }
                        result = if (parsed.values.any { it.isNaN() }) {
                            CalcResult("", "", "", if (isHi) "कृपया सभी फ़ील्ड में सही संख्या दर्ज करें।" else "Please enter valid numbers in all fields.")
                        } else {
                            spec.evaluate(parsed)
                        }
                    },
                    filledAccent = true,
                    accentColor = neu.mathAccent,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isHi) "चरण-दर-चरण हल करें" else "Calculate Step-by-Step")
                }

                result?.let { r ->
                    NeuWell(
                        cornerRadius = 16.dp,
                        contentPadding = PaddingValues(14.dp),
                        backgroundTint = (if (r.error != null) neu.forgetAccent else neu.rememberAccent).copy(alpha = 0.12f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (r.error != null) {
                                Text(r.error, style = MaterialTheme.typography.bodyMedium, color = neu.forgetAccent)
                            } else {
                                Text(if (isHi) "मान प्रतिस्थापन" else "Substitution", style = MaterialTheme.typography.labelSmall, color = neu.textMuted)
                                Text(r.expressionSteps, style = MaterialTheme.typography.bodyMedium, color = neu.textPrimary)
                                Spacer(Modifier.height(4.dp))
                                Text(r.resultText, style = MaterialTheme.typography.headlineMedium, color = neu.mathAccent)
                                Text(r.unitCheck, style = MaterialTheme.typography.labelSmall, color = neu.textSecondary)
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    NeuButton(
                        onClick = onDismiss,
                        cornerRadius = 14.dp,
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp)
                    ) {
                        Text(if (isHi) "बंद करें" else "Close")
                    }
                }
            }
        }
    }
}
