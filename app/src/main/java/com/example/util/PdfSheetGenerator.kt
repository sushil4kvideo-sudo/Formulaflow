package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.local.LearningCardEntity
import com.example.ui.AppStrings
import java.io.File
import java.io.FileOutputStream

object PdfSheetGenerator {
    fun generateAndShareSheet(
        context: Context,
        title: String,
        subtitle: String,
        cards: List<LearningCardEntity>,
        isHindi: Boolean = false
    ): Result<File> {
        return runCatching {
            val strings = AppStrings(isHindi)
            val doc = PdfDocument()
            val pageWidth = 595 // A4 pt
            val pageHeight = 842
            val margin = 40f

            val titlePaint = Paint().apply {
                color = Color.parseColor("#1A2233")
                textSize = 18f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                isAntiAlias = true
            }
            val subPaint = Paint().apply {
                color = Color.parseColor("#536079")
                textSize = 10f
                isAntiAlias = true
            }
            val headerPaint = Paint().apply {
                color = Color.parseColor("#3461E5")
                textSize = 11.5f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
                isAntiAlias = true
            }
            val exprPaint = Paint().apply {
                color = Color.parseColor("#1A2233")
                textSize = 12f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
                isAntiAlias = true
            }
            val bodyPaint = Paint().apply {
                color = Color.parseColor("#3B4659")
                textSize = 9.5f
                isAntiAlias = true
            }
            val linePaint = Paint().apply {
                color = Color.parseColor("#D2DBE7")
                strokeWidth = 1f
            }

            var pageNum = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
            var canvas = page.canvas
            var y = margin + 12f

            canvas.drawText(title, margin, y, titlePaint)
            y += 16f
            val cardsLbl = if (isHindi) "${cards.size} फ़ॉर्मूले" else "${cards.size} cards"
            val sheetTag = if (isHindi) "FormulaFlow रिवीज़न शीट" else "FormulaFlow Revision Sheet"
            canvas.drawText("$subtitle  •  $cardsLbl  •  $sheetTag", margin, y, subPaint)
            y += 10f
            canvas.drawLine(margin, y, pageWidth - margin, y, linePaint)
            y += 20f

            cards.forEach { card ->
                if (y > pageHeight - 95f) {
                    doc.finishPage(page)
                    pageNum++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                    canvas = page.canvas
                    y = margin + 8f
                    canvas.drawText("$title (p.$pageNum)", margin, y, subPaint)
                    y += 18f
                }

                headerPaint.color = when (card.subject) {
                    "Chemistry" -> Color.parseColor("#734CE0")
                    "Mathematics" -> Color.parseColor("#0E9F75")
                    else -> Color.parseColor("#3461E5")
                }

                val subText = strings.subjectDisplay(card.subject)
                val chapterText = card.displayChapter(isHindi)
                val cardTitleText = card.displayTitle(isHindi)
                canvas.drawText("$subText • $chapterText — $cardTitleText", margin, y, headerPaint)
                y += 15f
                val prettyExpr = sanitizeMathForPdf(card.expression)
                canvas.drawText(prettyExpr.take(85), margin + 8f, y, exprPaint)
                y += 14f
                if (card.secondaryExpression.isNotBlank()) {
                    canvas.drawText(sanitizeMathForPdf(card.secondaryExpression).take(85), margin + 8f, y, bodyPaint)
                    y += 13f
                }
                val cond = card.displayCondition(isHindi)
                if (cond.isNotBlank()) {
                    val notePrefix = if (isHindi) "नोट" else "Note"
                    canvas.drawText("$notePrefix: ${cond.take(92)}", margin + 8f, y, bodyPaint)
                    y += 13f
                }
                canvas.drawLine(margin, y + 2f, pageWidth - margin, y + 2f, linePaint)
                y += 14f
            }

            doc.finishPage(page)

            val outDir = File(context.cacheDir, "sheets").apply { mkdirs() }
            val safeName = title.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
            val outFile = File(outDir, "formulaflow_${safeName.ifBlank { "sheet" }}.pdf")
            FileOutputStream(outFile).use { doc.writeTo(it) }
            doc.close()

            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "$title — FormulaFlow PDF")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooserTitle = if (isHindi) "PDF फ़ॉर्मूला शीट शेयर करें" else "Share Formula Sheet PDF"
            context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
            outFile
        }
    }

    private fun sanitizeMathForPdf(raw: String): String {
        return raw
            .replace(Regex("""\\frac\{([^}]+)\}\{([^}]+)\}"""), "($1)/($2)")
            .replace(Regex("""\\sqrt\{([^}]+)\}"""), "√($1)")
            .replace(Regex("""\\text\{([^}]+)\}"""), "$1")
            .replace(Regex("""\\operatorname\{([^}]+)\}"""), "$1")
            .replace(Regex("""\\xrightarrow\{([^}]+)\}"""), "—[$1]→")
            .replace(Regex("""\\left|\\right|\\,|\\;|\\quad"""), " ")
            .replace("\\vec{", "").replace("\\hat{", "").replace("\\oint", "∮").replace("\\int", "∫")
            .replace("\\sum", "∑").replace("\\sin", "sin").replace("\\cos", "cos").replace("\\tan", "tan")
            .replace("\\log", "log").replace("\\ln", "ln").replace("\\lim", "lim")
            .replace("\\theta", "θ").replace("\\pi", "π").replace("\\omega", "ω").replace("\\gamma", "γ")
            .replace("\\lambda", "λ").replace("\\mu", "μ").replace("\\varepsilon", "ε").replace("\\phi", "φ")
            .replace("\\Delta", "Δ").replace("\\Phi", "Φ").replace("\\Pi", "Π").replace("\\alpha", "α")
            .replace("\\beta", "β").replace("\\tau", "τ").replace("\\nu", "ν").replace("\\circ", "°")
            .replace("\\times", "×").replace("\\cdot", "·").replace("\\pm", "±").replace("\\ge", "≥")
            .replace("\\le", "≤").replace("\\neq", "≠").replace("\\implies", "⇒").replace("\\iff", "⇔")
            .replace("\\rightarrow", "→").replace("\\to", "→").replace("\\infty", "∞").replace("\\approx", "≈")
            .replace("\\max", "max").replace("^{", "^(").replace("_{", "_(").replace("}", ")")
            .replace("{", "").replace("\\", "")
            .replace(Regex("\\s+"), " ")
            .trim()
    }
}
