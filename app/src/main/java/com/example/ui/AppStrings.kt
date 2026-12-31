package com.example.ui

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Centralized bilingual UI strings (English & pure Hindi / देवनागरी).
 * Scientific symbols, SI units, and chemical formulas remain internationally standard
 * while titles, chapters, units, explanations, buttons, and UI labels switch cleanly.
 */
data class AppStrings(
    val isHindi: Boolean,
    // Nav tabs
    val navHome: String = if (isHindi) "होम" else "Home",
    val navChemLab: String = if (isHindi) "केम लैब" else "Chem Lab",
    val navLibrary: String = if (isHindi) "लाइब्रेरी" else "Library",
    val navExplore: String = if (isHindi) "सिलेबस" else "Explore",
    val navNotebook: String = if (isHindi) "नोटबुक" else "Notebook",
    val navProgress: String = if (isHindi) "प्रगति" else "Progress",

    // Chemistry Visual Lab & Tricks
    val chemLabTitle: String = if (isHindi) "रसायन विज़ुअल लैब" else "Chemistry Visual Lab",
    val chemLabSubtitle: String = if (isHindi) "फ़्लोचार्ट, नामित अभिक्रियाएँ, अभिकर्मक, अकार्बनिक व भौतिक चार्ट" else "Reaction maps, named reactions, reagents, inorganic & physical charts",
    val tabFlowcharts: String = if (isHindi) "फ़्लोचार्ट" else "Flowcharts",
    val tabNamedRxns: String = if (isHindi) "अभिक्रियाएँ" else "Named Rxns",
    val tabReagents: String = if (isHindi) "अभिकर्मक" else "Reagents",
    val tabInorganic: String = if (isHindi) "अकार्बनिक" else "Inorganic",
    val tabPhysical: String = if (isHindi) "भौतिक" else "Physical",
    val trickLabel: String = if (isHindi) "याद रखने की ट्रिक" else "TRICK",
    val whenToUseLabel: String = if (isHindi) "कब लागू करें" else "When to Use",
    val derivationLabel: String = if (isHindi) "व्युत्पत्ति / तर्क" else "Intuition / Derivation",
    val specialCaseLabel: String = if (isHindi) "विशेष स्थिति व अपवाद" else "Special Case & Exception",
    val mechanismLabel: String = if (isHindi) "क्रियाविधि" else "Mechanism",
    val recognitionTrickLabel: String = if (isHindi) "पहचानने की ट्रिक" else "Recognition Trick",
    val exceptionLabel: String = if (isHindi) "अपवाद / नोट" else "Exception",
    val jeeMistakeLabel: String = if (isHindi) "JEE सामान्य गलती" else "Common JEE Mistake",
    val launchChemReels: String = if (isHindi) "केमिस्ट्री रील्स चलाएँ" else "Launch Chemistry Reels",

    // Common & actions
    val appName: String = "FormulaFlow",
    val languageLabel: String = if (isHindi) "हिंदी" else "EN",
    val greetingPrefix: String = if (isHindi) "नमस्ते," else "Hi,",
    val streakSuffix: String = if (isHindi) "दिन स्ट्रीक" else "d streak",
    val dailyGoalDone: String = if (isHindi) "आज का लक्ष्य पूरा हुआ!" else "Daily goal complete!",
    val cardsRemainingFmt: String = if (isHindi) "आज के लक्ष्य के लिए %d कार्ड बाकी" else "%d cards to hit today's goal",
    val dueLabel: String = if (isHindi) "देय" else "Due",
    val weakLabel: String = if (isHindi) "कमज़ोर" else "Weak",
    val newLabel: String = if (isHindi) "नए" else "New",
    val masteredLabel: String = if (isHindi) "पक्के" else "Mastered",
    val cardsUnit: String = if (isHindi) "फ़ॉर्मूले" else "cards",
    val chaptersUnit: String = if (isHindi) "अध्याय" else "chapters",

    // Home
    val startRandomRevision: String = if (isHindi) "रैंडम रिवीज़न शुरू करें" else "Start Random Revision",
    val weakDeck: String = if (isHindi) "कमज़ोर डेक" else "Weak Deck",
    val daily20: String = if (isHindi) "डेली 20" else "Daily 20",
    val continueTitle: String = if (isHindi) "आगे बढ़ें" else "Continue",
    val lastSpot: String = if (isHindi) "पिछली जगह" else "Last spot",
    val hideMode: String = if (isHindi) "हाइड मोड" else "Hide Mode",
    val recallQuiz: String = if (isHindi) "याददाश्त टेस्ट" else "Recall quiz",
    val yourSubjects: String = if (isHindi) "आपके विषय" else "Your Subjects",
    val classMappedSub: String = if (isHindi) "पूर्ण आधिकारिक JEE मैप्ड सिलेबस (534+ फ़ॉर्मूले)" else "Full mapped JEE syllabus (534+ formulas)",
    val quickDiscovery: String = if (isHindi) "त्वरित डिस्कवरी फ़ीड" else "Quick Discovery Feeds",
    val quickDiscoverySub: String = if (isHindi) "किसी भी सेक्शन पर टैप करें और तुरंत स्क्रॉल करें" else "Tap any collection to jump straight into vertical reels",

    // Subjects
    val physics: String = if (isHindi) "भौतिक विज्ञान" else "Physics",
    val chemistry: String = if (isHindi) "रसायन विज्ञान" else "Chemistry",
    val mathematics: String = if (isHindi) "गणित" else "Mathematics",

    // Reels
    val rememberBtn: String = if (isHindi) "याद है" else "Remember",
    val notRememberBtn: String = if (isHindi) "याद नहीं" else "Not Remember",
    val tapRevealFormula: String = if (isHindi) "फ़ॉर्मूला देखने के लिए टैप करें" else "Tap to Reveal Formula",
    val tapNotesHint: String = if (isHindi) "नोट्स व चर देखने के लिए कार्ड टैप करें" else "Tap card to reveal notes & variables",
    val tapCollapseHint: String = if (isHindi) "नोट्स छिपाने के लिए टैप करें" else "Tap card to collapse notes",
    val swipeNextHint: String = if (isHindi) "अगले कार्ड के लिए ऊपर स्वाइप करें" else "Swipe up for next card",
    val conditionLabel: String = if (isHindi) "शर्त / लागू स्थिति" else "Condition",
    val variablesLabel: String = if (isHindi) "चर व अर्थ" else "Variables",
    val assumptionsLabel: String = if (isHindi) "मान्यताएँ" else "Important Assumptions",
    val exampleLabel: String = if (isHindi) "हल उदाहरण" else "Worked Example",
    val commonMistakeLabel: String = if (isHindi) "सामान्य गलती" else "Common Mistake",
    val relatedLabel: String = if (isHindi) "संबंधित फ़ॉर्मूले" else "Related Formulas",
    val syllabusSourceLabel: String = if (isHindi) "सिलेबस मैपिंग व स्रोत" else "Syllabus Mapping & Source",
    val recallHistoryLabel: String = if (isHindi) "आपका रिवीज़न इतिहास" else "Your Recall History",
    val openCalculator: String = if (isHindi) "इंटरएक्टिव कैलकुलेटर खोलें" else "Open Interactive Calculator",
    val prevNotRemembered: String = if (isHindi) "पिछली बार: याद नहीं था" else "Previously: Not Remembered",
    val prevRemembered: String = if (isHindi) "पिछली बार: याद था" else "Previously: Remembered",
    val improvedLabel: String = if (isHindi) "पिछला: याद नहीं  →  ताज़ा: याद है" else "Previous: Not Remembered  →  Latest: Remembered",

    // Explore
    val exploreTitle: String = if (isHindi) "पूर्ण सिलेबस लाइब्रेरी" else "Syllabus Library",
    val searchHint: String = if (isHindi) "घूर्णी गति, समाकलन, SN1, ऊष्मागतिकी खोजें..." else "Search SN1, Rotational Motion, Integration...",
    val scrollAllMatches: String = if (isHindi) "सभी %d कार्ड रील्स में स्क्रॉल करें" else "Scroll all %d matching cards as Reels",
    val reviseBtn: String = if (isHindi) "दोहराएँ" else "Revise",
    val noMatchesTitle: String = if (isHindi) "कोई मिलता फ़ॉर्मूला नहीं मिला" else "No matching formulas found",
    val noMatchesSub: String = if (isHindi) "फ़िल्टर हटाएँ या कोई अन्य टॉपिक खोजें।" else "Try clearing a filter or searching another topic.",

    // Notebook
    val notebookTitle: String = if (isHindi) "रिवीज़न नोटबुक" else "Revision Notebook",
    val notebookSub: String = if (isHindi) "कमज़ोर फ़ॉर्मूले, बुकमार्क, कस्टम डेक व कैलकुलेटर" else "Weak formulas, bookmarks, custom decks & tools",
    val daily20Title: String = if (isHindi) "डेली 20 चैलेंज" else "Daily 20 Challenge",
    val daily20Sub: String = if (isHindi) "कमज़ोर + देय + नए + रैंडम मिश्रण" else "Weak + Due + New + Random mix",
    val weakNotebookTitle: String = if (isHindi) "कमज़ोर फ़ॉर्मूला नोटबुक" else "Weak Formula Notebook",
    val reviseAll: String = if (isHindi) "सभी दोहराएँ" else "Revise All",
    val bookmarksTitle: String = if (isHindi) "बुकमार्क किए गए फ़ॉर्मूले" else "Bookmarked Formulas",
    val collectionsTitle: String = if (isHindi) "कस्टम कलेक्शन" else "Custom Collections",
    val calculatorsTitle: String = if (isHindi) "फ़ॉर्मूला कैलकुलेटर" else "Formula Calculators",

    // Analytics & Settings
    val progressTitle: String = if (isHindi) "प्रगति व सेटिंग्स" else "Progress & Settings",
    val progressSub: String = if (isHindi) "सटीक याददाश्त आँकड़े और ऑफ़लाइन नियंत्रण" else "Honest recall metrics & offline revision controls",
    val coverageLabel: String = if (isHindi) "सिलेबस कवरेज" else "Coverage",
    val recallRateLabel: String = if (isHindi) "याद रखने की दर" else "Recall Rate",
    val rememberedLabel: String = if (isHindi) "याद रहे" else "Remembered",
    val forgotLabel: String = if (isHindi) "याद नहीं रहे" else "Not Remember",
    val last7Days: String = if (isHindi) "पिछले 7 दिनों की गतिविधि" else "Last 7 Days Activity",
    val revisionCalendar: String = if (isHindi) "रिवीज़न कैलेंडर" else "Revision Calendar",
    val subjectMastery: String = if (isHindi) "विषयवार दक्षता" else "Subject Mastery",
    val generatePdf: String = if (isHindi) "PDF फ़ॉर्मूला शीट बनाएँ व शेयर करें" else "Generate & Share PDF Formula Sheet",
    val studyPrefs: String = if (isHindi) "अध्ययन प्राथमिकताएँ" else "Study Preferences",
    val syllabusLanguage: String = if (isHindi) "सिलेबस व ऐप भाषा" else "Syllabus & App Language",
    val darkThemeTitle: String = if (isHindi) "डार्क न्यूमॉर्फ़िक थीम" else "Dark Neumorphic Theme",
    val dailyReminderTitle: String = if (isHindi) "दैनिक रिवीज़न रिमाइंडर" else "Daily Revision Reminder",
    val offlineReadyFmt: String = if (isHindi) "100% ऑफ़लाइन तैयार — सभी %d फ़ॉर्मूले फ़ोन में सेव" else "100% Offline Ready — All %d cards cached locally",

    // Onboarding
    val onboardingTag: String = if (isHindi) "स्मार्ट स्पेस्ड रिवीज़न" else "SMART SPACED REVISION",
    val onboardingDesc: String = if (isHindi)
        "रील्स की तरह फ़ॉर्मूले, रासायनिक संरचनाएँ, अभिक्रियाएँ और ग्राफ़ स्क्रॉल करें। 'याद है' या 'याद नहीं' टैप करें — SM-2 इंजन हर रिवीज़न अपने आप शेड्यूल करेगा।"
    else
        "Scroll through formulas, chemical structures, reactions, and graphs like reels. Tap Remember or Not Remember — our SM-2 engine schedules every revision automatically.",
    val continueBtn: String = if (isHindi) "आगे बढ़ें" else "Continue",
    val startScrollingBtn: String = if (isHindi) "फ़ॉर्मूले स्क्रॉल करना शुरू करें" else "Start Scrolling Formulas",
) {
    fun subjectDisplay(subject: String): String = when (subject) {
        "Physics" -> physics
        "Chemistry" -> chemistry
        "Mathematics" -> mathematics
        else -> subject
    }

    fun categoryDisplay(category: String): String = when (category) {
        "FORMULA" -> if (isHindi) "फ़ॉर्मूला" else "Formula"
        "STRUCTURE" -> if (isHindi) "संरचना" else "Structure"
        "REACTION" -> if (isHindi) "अभिक्रिया" else "Reaction"
        "GRAPH" -> if (isHindi) "ग्राफ़" else "Graph"
        "CONCEPT" -> if (isHindi) "कॉन्सेप्ट" else "Concept"
        "COMPARISON" -> if (isHindi) "तुलना" else "Compare"
        "UNITS_DIMENSIONS" -> if (isHindi) "मात्रक व विमा" else "Units & Dim."
        "CONSTANT" -> if (isHindi) "नियतांक" else "Constant"
        "EXCEPTION" -> if (isHindi) "अपवाद" else "Exception"
        "IDENTITY" -> if (isHindi) "सर्वसमिका" else "Identity"
        "SHORTCUT" -> if (isHindi) "शॉर्टकट" else "Shortcut"
        else -> category
    }

    fun examDisplay(track: String): String = when (track) {
        "JEE_MAIN" -> if (isHindi) "JEE मेन" else "JEE Main"
        "JEE_ADVANCED" -> if (isHindi) "JEE एडवांस्ड" else "JEE Advanced"
        else -> if (isHindi) "मेन व एडवांस्ड" else "Main & Adv"
    }
}

val LocalAppStrings = staticCompositionLocalOf { AppStrings(isHindi = false) }
