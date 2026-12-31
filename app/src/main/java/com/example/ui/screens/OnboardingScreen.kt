package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ExamTrack
import com.example.ui.LocalAppStrings
import com.example.ui.components.NeuButton
import com.example.ui.components.NeuCard
import com.example.ui.components.NeuIconButton
import com.example.ui.components.NeuPillBadge
import com.example.ui.components.NeuWell
import com.example.ui.theme.NeuTheme

@Composable
fun OnboardingScreen(
    initialLanguage: String = "en",
    onLanguageChange: (String) -> Unit = {},
    onFinish: (name: String, exam: String, classLevel: String, subjects: Set<String>, language: String) -> Unit
) {
    val neu = NeuTheme.colors
    val s = LocalAppStrings.current
    var step by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var selectedExam by remember { mutableStateOf(ExamTrack.JEE_MAIN) }
    var selectedClass by remember { mutableStateOf("BOTH") }
    var selectedSubjects by remember { mutableStateOf(setOf("Physics", "Chemistry", "Mathematics")) }
    var selectedLanguage by remember(initialLanguage) { mutableStateOf(initialLanguage) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(neu.base)
            .safeDrawingPadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top bar with back & step dots
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (step > 0) {
                    NeuIconButton(
                        onClick = { step-- },
                        icon = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Previous step"
                    )
                } else {
                    Spacer(Modifier.size(48.dp))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) { idx ->
                        val active = idx == step
                        Box(
                            modifier = Modifier
                                .height(8.dp)
                                .width(if (active) 26.dp else 8.dp)
                                .clip(CircleShape)
                                .background(
                                    if (active) neu.physicsAccent else neu.shadow.copy(alpha = 0.5f)
                                )
                        )
                    }
                }
                Spacer(Modifier.size(48.dp))
            }

            Spacer(Modifier.height(16.dp))

            AnimatedContent(
                targetState = step,
                label = "onboardingStep",
                modifier = Modifier.fillMaxWidth()
            ) { current ->
                when (current) {
                    0 -> WelcomeStep(
                        name = name,
                        onNameChange = { name = it },
                        selectedLanguage = selectedLanguage,
                        onLanguageSelect = { lang ->
                            selectedLanguage = lang
                            onLanguageChange(lang)
                        }
                    )
                    1 -> ExamClassStep(
                        selectedExam = selectedExam,
                        onExamSelect = { selectedExam = it },
                        selectedClass = selectedClass,
                        onClassSelect = { selectedClass = it }
                    )
                    else -> SubjectsStep(
                        selectedSubjects = selectedSubjects,
                        onToggle = { sub ->
                            selectedSubjects = if (sub in selectedSubjects && selectedSubjects.size > 1) {
                                selectedSubjects - sub
                            } else {
                                selectedSubjects + sub
                            }
                        }
                    )
                }
            }

            Spacer(Modifier.weight(1f, fill = true))
            Spacer(Modifier.height(24.dp))

            NeuButton(
                onClick = {
                    if (step < 2) step++
                    else onFinish(name, selectedExam, selectedClass, selectedSubjects, selectedLanguage)
                },
                filledAccent = true,
                accentColor = neu.physicsAccent,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(if (step < 2) "onboarding_next_button" else "onboarding_start_button"),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                Text(
                    text = if (step < 2) s.continueBtn else s.startScrollingBtn,
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun WelcomeStep(
    name: String,
    onNameChange: (String) -> Unit,
    selectedLanguage: String,
    onLanguageSelect: (String) -> Unit
) {
    val neu = NeuTheme.colors
    val s = LocalAppStrings.current
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_onboarding_hero)
    } else null

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        NeuCard(
            cornerRadius = 28.dp,
            elevation = 8.dp,
            contentPadding = PaddingValues(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            AsyncImage(
                model = R.drawable.img_onboarding_hero,
                contentDescription = "FormulaFlow visual illustration",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(22.dp))
            )
        }
        Spacer(Modifier.height(18.dp))
        // Language Selector right on welcome screen
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            NeuButton(
                onClick = { onLanguageSelect("en") },
                selected = selectedLanguage == "en",
                accentColor = neu.physicsAccent,
                modifier = Modifier
                    .weight(1f)
                    .testTag("onboarding_lang_en"),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                Text("English", style = MaterialTheme.typography.labelLarge)
            }
            NeuButton(
                onClick = { onLanguageSelect("hi") },
                selected = selectedLanguage == "hi",
                accentColor = neu.streakAccent,
                modifier = Modifier
                    .weight(1f)
                    .testTag("onboarding_lang_hi"),
                contentPadding = PaddingValues(vertical = 12.dp)
            ) {
                Text("हिंदी (देवनागरी)", style = MaterialTheme.typography.labelLarge)
            }
        }
        Spacer(Modifier.height(16.dp))
        NeuPillBadge(
            text = s.onboardingTag,
            accentColor = neu.physicsAccent,
            leadingIcon = Icons.Rounded.AutoAwesome
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = s.appName,
            style = MaterialTheme.typography.displayLarge,
            color = neu.textPrimary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(8.dp))
        Text(
            text = s.onboardingDesc,
            style = MaterialTheme.typography.bodyLarge,
            color = neu.textSecondary,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(20.dp))
        NeuWell(
            modifier = Modifier.fillMaxWidth(),
            cornerRadius = 18.dp,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
        ) {
            BasicTextField(
                value = name,
                onValueChange = onNameChange,
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = neu.textPrimary),
                cursorBrush = SolidColor(neu.physicsAccent),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("onboarding_name_input"),
                decorationBox = { inner ->
                    if (name.isEmpty()) {
                        Text(
                            text = if (s.isHindi) "आपका नाम (वैकल्पिक)" else "Your first name (optional)",
                            style = MaterialTheme.typography.bodyLarge,
                            color = neu.textMuted
                        )
                    }
                    inner()
                }
            )
        }
    }
}

@Composable
private fun ExamClassStep(
    selectedExam: String,
    onExamSelect: (String) -> Unit,
    selectedClass: String,
    onClassSelect: (String) -> Unit
) {
    val neu = NeuTheme.colors
    val s = LocalAppStrings.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = if (s.isHindi) "अपनी परीक्षा चुनें" else "Choose your exam track",
            style = MaterialTheme.typography.headlineLarge,
            color = neu.textPrimary
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (s.isHindi)
                "अलग-अलग NTA JEE मेन और JEE एडवांस्ड सिलेबस मैपिंग से हर कार्ड प्रासंगिक रहता है।"
            else
                "Separate NTA JEE Main & JEE Advanced syllabus mappings keep every card relevant.",
            style = MaterialTheme.typography.bodyMedium,
            color = neu.textSecondary
        )
        Spacer(Modifier.height(18.dp))

        val exams = listOf(
            Triple(
                ExamTrack.JEE_MAIN,
                s.examDisplay(ExamTrack.JEE_MAIN),
                if (s.isHindi) "आधिकारिक NTA नवीनतम सिलेबस • 534+ मुख्य फ़ॉर्मूले" else "Official NTA latest syllabus • 534+ core formulas"
            ),
            Triple(
                ExamTrack.JEE_ADVANCED,
                s.examDisplay(ExamTrack.JEE_ADVANCED),
                if (s.isHindi) "पूर्ण JEE एडवांस्ड गहराई • बहु-अवधारणा व प्रूफ़" else "Full JEE Advanced depth • Multi-concept & proofs"
            )
        )
        exams.forEach { (key, title, desc) ->
            val selected = selectedExam == key
            NeuCard(
                onClick = { onExamSelect(key) },
                accentColor = if (selected) neu.physicsAccent else null,
                elevation = if (selected) 2.dp else 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 7.dp)
                    .testTag("exam_option_$key")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(title, style = MaterialTheme.typography.titleLarge, color = neu.textPrimary)
                        Spacer(Modifier.height(3.dp))
                        Text(desc, style = MaterialTheme.typography.bodySmall, color = neu.textSecondary)
                    }
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (selected) neu.physicsAccent else neu.divider,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(26.dp))
        Text(
            text = if (s.isHindi) "कक्षा चुनें" else "Academic Class",
            style = MaterialTheme.typography.titleLarge,
            color = neu.textPrimary
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val classes = if (s.isHindi) {
                listOf("11" to "कक्षा 11", "12" to "कक्षा 12", "BOTH" to "11 + 12")
            } else {
                listOf("11" to "Class 11", "12" to "Class 12", "BOTH" to "11 + 12")
            }
            classes.forEach { (key, label) ->
                NeuButton(
                    onClick = { onClassSelect(key) },
                    selected = selectedClass == key,
                    accentColor = neu.physicsAccent,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("class_option_$key"),
                    contentPadding = PaddingValues(vertical = 14.dp, horizontal = 8.dp)
                ) {
                    Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun SubjectsStep(
    selectedSubjects: Set<String>,
    onToggle: (String) -> Unit
) {
    val neu = NeuTheme.colors
    val s = LocalAppStrings.current
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = if (s.isHindi) "अपने विषय चुनें" else "Pick your subjects",
            style = MaterialTheme.typography.headlineLarge,
            color = neu.textPrimary
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = if (s.isHindi)
                "हर विषय का अपना अलग रंग है ताकि रील्स, लाइब्रेरी और प्रगति आसानी से समझ आएँ।"
            else
                "Each subject has its own subtle color identity across reels, library, and analytics.",
            style = MaterialTheme.typography.bodyMedium,
            color = neu.textSecondary
        )
        Spacer(Modifier.height(20.dp))

        val items = listOf(
            Triple(
                "Physics",
                if (s.isHindi) "यांत्रिकी, विद्युत चुंबकत्व, प्रकाशिकी व आधुनिक भौतिकी (~213)" else "Mechanics, EM, Optics & Modern Physics (~213)",
                Icons.Rounded.ElectricBolt
            ),
            Triple(
                "Chemistry",
                if (s.isHindi) "संरचनाएँ, नामित अभिक्रियाएँ, भौतिक व अकार्बनिक (~180)" else "Structures, Named Reactions, Physical & Inorganic (~180)",
                Icons.Rounded.Science
            ),
            Triple(
                "Mathematics",
                if (s.isHindi) "कलन, बीजगणित, निर्देशांक, सदिश व प्रायिकता (~141)" else "Calculus, Algebra, Coordinate, Vectors & Probability (~141)",
                Icons.Rounded.Calculate
            )
        )
        items.forEach { (subject, subtitle, icon) ->
            val selected = subject in selectedSubjects
            val accent = neu.subjectAccent(subject)
            NeuCard(
                onClick = { onToggle(subject) },
                accentColor = if (selected) accent else null,
                elevation = if (selected) 2.dp else 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
                    .testTag("subject_option_$subject")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(accent.copy(alpha = if (neu.isDark) 0.24f else 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(s.subjectDisplay(subject), style = MaterialTheme.typography.titleLarge, color = neu.textPrimary)
                        Spacer(Modifier.height(2.dp))
                        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = neu.textSecondary)
                    }
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = if (selected) accent else neu.divider,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}
