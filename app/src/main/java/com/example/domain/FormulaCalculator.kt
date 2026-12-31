package com.example.domain

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.log10
import kotlin.math.sin
import kotlin.math.sqrt

data class CalcField(
    val key: String,
    val label: String,
    val unit: String,
    val defaultValue: String
)

data class CalcResult(
    val expressionSteps: String,
    val resultText: String,
    val unitCheck: String,
    val error: String? = null
)

data class FormulaCalculatorSpec(
    val key: String,
    val title: String,
    val formulaDisplay: String,
    val condition: String,
    val fields: List<CalcField>,
    val evaluate: (Map<String, Double>) -> CalcResult
)

object FormulaCalculators {
    val all: List<FormulaCalculatorSpec> = listOf(
        FormulaCalculatorSpec(
            key = "kinematics_v",
            title = "Final Velocity (v = u + at)",
            formulaDisplay = "v = u + a·t",
            condition = "Uniform acceleration along a straight line.",
            fields = listOf(
                CalcField("u", "Initial velocity (u)", "m/s", "5"),
                CalcField("a", "Acceleration (a)", "m/s²", "2"),
                CalcField("t", "Time (t)", "s", "4")
            ),
            evaluate = { m ->
                val u = m["u"] ?: 0.0
                val a = m["a"] ?: 0.0
                val t = m["t"] ?: 0.0
                if (t < 0) CalcResult("", "", "", "Time t must be ≥ 0 s.")
                else {
                    val v = u + a * t
                    CalcResult(
                        expressionSteps = "v = $u + ($a × $t) = $u + ${fmt(a * t)}",
                        resultText = "${fmt(v)} m/s",
                        unitCheck = "[L T⁻¹] + [L T⁻²][T] = [L T⁻¹] ✓"
                    )
                }
            }
        ),
        FormulaCalculatorSpec(
            key = "kinematics_s",
            title = "Displacement (s = ut + ½at²)",
            formulaDisplay = "s = u·t + ½a·t²",
            condition = "Uniform acceleration; returns net displacement (not distance if reversed).",
            fields = listOf(
                CalcField("u", "Initial velocity (u)", "m/s", "0"),
                CalcField("a", "Acceleration (a)", "m/s²", "9.8"),
                CalcField("t", "Time (t)", "s", "2")
            ),
            evaluate = { m ->
                val u = m["u"] ?: 0.0
                val a = m["a"] ?: 0.0
                val t = m["t"] ?: 0.0
                if (t < 0) CalcResult("", "", "", "Time t must be ≥ 0 s.")
                else {
                    val s = u * t + 0.5 * a * t * t
                    CalcResult(
                        expressionSteps = "s = ($u × $t) + 0.5 × $a × $t² = ${fmt(u * t)} + ${fmt(0.5 * a * t * t)}",
                        resultText = "${fmt(s)} m",
                        unitCheck = "[L] + [L] = [L] ✓"
                    )
                }
            }
        ),
        FormulaCalculatorSpec(
            key = "projectile_range",
            title = "Projectile Range (R = u² sin2θ / g)",
            formulaDisplay = "R = (u² · sin 2θ) / g",
            condition = "Same launch & landing elevation; no air drag.",
            fields = listOf(
                CalcField("u", "Launch speed (u)", "m/s", "20"),
                CalcField("theta", "Angle (θ)", "deg", "45"),
                CalcField("g", "Gravity (g)", "m/s²", "9.8")
            ),
            evaluate = { m ->
                val u = m["u"] ?: 0.0
                val th = m["theta"] ?: 0.0
                val g = m["g"] ?: 9.8
                when {
                    u < 0 -> CalcResult("", "", "", "Speed u cannot be negative.")
                    g <= 0 -> CalcResult("", "", "", "Gravity g must be > 0.")
                    th <= 0 || th >= 90 -> CalcResult("", "", "", "Choose angle strictly between 0° and 90°.")
                    else -> {
                        val rad = 2.0 * th * PI / 180.0
                        val r = u * u * sin(rad) / g
                        val h = (u * sin(th * PI / 180.0)).let { it * it } / (2.0 * g)
                        CalcResult(
                            expressionSteps = "R = (${fmt(u)}² × sin(${fmt(2 * th)}°)) / $g  |  Max H = ${fmt(h)} m",
                            resultText = "${fmt(r)} m",
                            unitCheck = "[L² T⁻²] / [L T⁻²] = [L] ✓"
                        )
                    }
                }
            }
        ),
        FormulaCalculatorSpec(
            key = "newton_force",
            title = "Net Force (F = ma)",
            formulaDisplay = "F = m · a",
            condition = "Constant mass, inertial frame, v ≪ c.",
            fields = listOf(
                CalcField("m", "Mass (m)", "kg", "5"),
                CalcField("a", "Acceleration (a)", "m/s²", "3")
            ),
            evaluate = { m ->
                val mass = m["m"] ?: 0.0
                val a = m["a"] ?: 0.0
                if (mass <= 0) CalcResult("", "", "", "Mass must be > 0 kg.")
                else CalcResult(
                    expressionSteps = "F = $mass × $a",
                    resultText = "${fmt(mass * a)} N",
                    unitCheck = "[M][L T⁻²] = [M L T⁻²] (N) ✓"
                )
            }
        ),
        FormulaCalculatorSpec(
            key = "kinetic_energy",
            title = "Kinetic Energy (K = ½mv²)",
            formulaDisplay = "K = ½ m v²",
            condition = "Non-relativistic speeds (v ≪ 3×10⁸ m/s).",
            fields = listOf(
                CalcField("m", "Mass (m)", "kg", "2"),
                CalcField("v", "Speed (v)", "m/s", "10")
            ),
            evaluate = { m ->
                val mass = m["m"] ?: 0.0
                val v = m["v"] ?: 0.0
                if (mass <= 0) CalcResult("", "", "", "Mass must be > 0 kg.")
                else CalcResult(
                    expressionSteps = "K = 0.5 × $mass × ($v)²",
                    resultText = "${fmt(0.5 * mass * v * v)} J",
                    unitCheck = "[M][L² T⁻²] = [M L² T⁻²] (J) ✓"
                )
            }
        ),
        FormulaCalculatorSpec(
            key = "pendulum_period",
            title = "Pendulum Period (T = 2π√(L/g))",
            formulaDisplay = "T = 2π √(L / g)",
            condition = "Small amplitude (θ ≤ 5°) approximation.",
            fields = listOf(
                CalcField("L", "Effective length (L)", "m", "1.0"),
                CalcField("g", "Gravity (g)", "m/s²", "9.81")
            ),
            evaluate = { m ->
                val l = m["L"] ?: 0.0
                val g = m["g"] ?: 9.81
                if (l <= 0 || g <= 0) CalcResult("", "", "", "Both L and g must be positive.")
                else {
                    val t = 2.0 * PI * sqrt(l / g)
                    CalcResult(
                        expressionSteps = "T = 2π × √($l / $g) = 6.283 × ${fmt(sqrt(l / g))}",
                        resultText = "${fmt(t)} s",
                        unitCheck = "√([L]/[L T⁻²]) = [T] (s) ✓"
                    )
                }
            }
        ),
        FormulaCalculatorSpec(
            key = "coulomb_force",
            title = "Coulomb Force (F = kq₁q₂/r²)",
            formulaDisplay = "F = 8.99×10⁹ · |q₁q₂| / r²",
            condition = "Stationary point charges in vacuum (charges entered in μC).",
            fields = listOf(
                CalcField("q1", "Charge q₁", "μC", "2"),
                CalcField("q2", "Charge q₂", "μC", "3"),
                CalcField("r", "Separation (r)", "m", "0.3")
            ),
            evaluate = { m ->
                val q1 = m["q1"] ?: 0.0
                val q2 = m["q2"] ?: 0.0
                val r = m["r"] ?: 0.0
                if (r <= 0) CalcResult("", "", "", "Separation r must be > 0 m.")
                else {
                    val f = 8.99e9 * abs(q1 * 1e-6 * q2 * 1e-6) / (r * r)
                    val type = if (q1 * q2 > 0) "repulsive" else if (q1 * q2 < 0) "attractive" else "zero"
                    CalcResult(
                        expressionSteps = "F = 8.99×10⁹ × |${q1}×10⁻⁶ × ${q2}×10⁻⁶| / $r² ($type)",
                        resultText = "${fmt(f)} N",
                        unitCheck = "[N·m²/C²][C²]/[m²] = N ✓"
                    )
                }
            }
        ),
        FormulaCalculatorSpec(
            key = "electric_power",
            title = "Electric Power (P = V²/R)",
            formulaDisplay = "P = V² / R",
            condition = "Steady ohmic resistive load across potential V.",
            fields = listOf(
                CalcField("V", "Voltage (V)", "V", "220"),
                CalcField("R", "Resistance (R)", "Ω", "484")
            ),
            evaluate = { m ->
                val v = m["V"] ?: 0.0
                val r = m["R"] ?: 0.0
                if (r <= 0) CalcResult("", "", "", "Resistance R must be > 0 Ω.")
                else {
                    val p = v * v / r
                    val i = v / r
                    CalcResult(
                        expressionSteps = "P = ${v}² / $r  |  Current I = ${fmt(i)} A",
                        resultText = "${fmt(p)} W",
                        unitCheck = "[V² / Ω] = W (J/s) ✓"
                    )
                }
            }
        ),
        FormulaCalculatorSpec(
            key = "ideal_gas_p",
            title = "Ideal Gas Law (P = nRT / V)",
            formulaDisplay = "P = (n · 0.0821 · T) / V",
            condition = "R = 0.0821 L·atm/(mol·K). Low pressure, high T.",
            fields = listOf(
                CalcField("n", "Moles (n)", "mol", "1"),
                CalcField("T", "Temperature (T)", "K", "273.15"),
                CalcField("V", "Volume (V)", "L", "22.4")
            ),
            evaluate = { m ->
                val n = m["n"] ?: 0.0
                val t = m["T"] ?: 0.0
                val v = m["V"] ?: 0.0
                if (n < 0 || t <= 0 || v <= 0) CalcResult("", "", "", "Enter n ≥ 0, T > 0 K, V > 0 L.")
                else {
                    val p = n * 0.08206 * t / v
                    CalcResult(
                        expressionSteps = "P = ($n × 0.08206 × $t) / $v",
                        resultText = "${fmt(p)} atm",
                        unitCheck = "mol · (L·atm/(mol·K)) · K / L = atm ✓"
                    )
                }
            }
        ),
        FormulaCalculatorSpec(
            key = "nernst_cell",
            title = "Nernst EMF (at 298 K)",
            formulaDisplay = "E = E° − (0.0591 / n) · log₁₀(Q)",
            condition = "T = 298 K (25°C). Enter Q > 0.",
            fields = listOf(
                CalcField("e0", "Standard E°", "V", "1.10"),
                CalcField("n", "Electrons (n)", "mol e⁻", "2"),
                CalcField("Q", "Quotient (Q)", "ratio", "10")
            ),
            evaluate = { m ->
                val e0 = m["e0"] ?: 0.0
                val n = m["n"] ?: 2.0
                val q = m["Q"] ?: 1.0
                if (n <= 0 || q <= 0) CalcResult("", "", "", "Both n and Q must be strictly > 0.")
                else {
                    val logQ = log10(q)
                    val e = e0 - (0.0591 / n) * logQ
                    CalcResult(
                        expressionSteps = "E = $e0 − (0.0591 / $n) × ${fmt(logQ)}",
                        resultText = "${fmt(e)} V",
                        unitCheck = "V − V = V ✓"
                    )
                }
            }
        ),
        FormulaCalculatorSpec(
            key = "quadratic_roots",
            title = "Quadratic Solver (ax²+bx+c = 0)",
            formulaDisplay = "x = (−b ± √(b² − 4ac)) / 2a",
            condition = "Real coefficient quadratic with a ≠ 0.",
            fields = listOf(
                CalcField("a", "Coeff (a)", "", "1"),
                CalcField("b", "Coeff (b)", "", "-5"),
                CalcField("c", "Coeff (c)", "", "6")
            ),
            evaluate = { m ->
                val a = m["a"] ?: 1.0
                val b = m["b"] ?: 0.0
                val c = m["c"] ?: 0.0
                if (abs(a) < 1e-12) CalcResult("", "", "", "Coefficient a cannot be zero.")
                else {
                    val d = b * b - 4.0 * a * c
                    if (d >= 0) {
                        val r1 = (-b + sqrt(d)) / (2.0 * a)
                        val r2 = (-b - sqrt(d)) / (2.0 * a)
                        CalcResult(
                            expressionSteps = "Δ = ${fmt(d)} ≥ 0  |  Sum = ${fmt(-b / a)}, Prod = ${fmt(c / a)}",
                            resultText = "x₁ = ${fmt(r1)},  x₂ = ${fmt(r2)}",
                            unitCheck = "Real roots (${if (d == 0.0) "equal" else "distinct"}) ✓"
                        )
                    } else {
                        val real = -b / (2.0 * a)
                        val imag = sqrt(-d) / abs(2.0 * a)
                        CalcResult(
                            expressionSteps = "Δ = ${fmt(d)} < 0  |  Complex conjugate pair",
                            resultText = "${fmt(real)} ± ${fmt(imag)}i",
                            unitCheck = "No real intersections ✓"
                        )
                    }
                }
            }
        )
    )

    fun byKey(key: String): FormulaCalculatorSpec? = all.firstOrNull { it.key == key }

    private fun fmt(v: Double): String {
        return when {
            abs(v) >= 1e5 || (abs(v) > 0 && abs(v) < 1e-3) -> String.format("%.3e", v)
            abs(v - v.toLong()) < 1e-6 -> v.toLong().toString()
            else -> String.format("%.3f", v).trimEnd('0').trimEnd('.')
        }
    }
}
