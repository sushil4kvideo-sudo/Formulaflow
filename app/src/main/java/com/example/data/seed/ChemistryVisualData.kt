package com.example.data.seed

/**
 * Scientifically accurate Chemistry Visual Learning catalog powering the dedicated
 * Chemistry Visual Lab (Organic Flowcharts, Named Reactions, Reagent Matrix,
 * Inorganic Visual Charts, and Physical Chemistry Visual Diagrams).
 */

data class ReactionNode(
    val id: String,
    val label: String,
    val formula: String,
    val molKey: String,          // benzene, phenol, alcohol, aldehyde, ketone, acid, haloalkane, alkene, amine, nitro, ester, amide
    val nx: Float,               // Normalized x on flowchart canvas (0..1)
    val ny: Float,               // Normalized y on flowchart canvas (0..1)
    val detailEn: String,
    val detailHi: String
)

data class ReactionEdge(
    val fromId: String,
    val toId: String,
    val reagent: String,
    val condition: String,
    val reactionTypeEn: String,
    val reactionTypeHi: String,
    val mistakeEn: String,
    val mistakeHi: String
)

data class ReactionFlowchart(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val subtitleEn: String,
    val subtitleHi: String,
    val nodes: List<ReactionNode>,
    val edges: List<ReactionEdge>
)

data class NamedReactionVisual(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val categoryEn: String,
    val categoryHi: String,
    val reactantMol: String,
    val reactantLabel: String,
    val reagent: String,
    val conditions: String,
    val productMol: String,
    val productLabel: String,
    val mechanismEn: String,
    val mechanismHi: String,
    val trickEn: String,
    val trickHi: String,
    val exceptionEn: String,
    val exceptionHi: String,
    val examRelevance: String = "JEE Main & Adv"
)

data class ReagentEntry(
    val id: String,
    val groupKey: String, // OXIDIZING, REDUCING, DEHYDRATING, SUBSTITUTION, ADDITION, ELECTRO_NUCLEO
    val name: String,
    val formula: String,
    val transformationEn: String,
    val transformationHi: String,
    val selectivityEn: String,
    val selectivityHi: String,
    val limitationEn: String,
    val limitationHi: String
)

data class InorganicVisualModule(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val canvasKey: String, // chem_lab_periodic, chem_lab_cft, chem_lab_vsepr, chem_lab_salt
    val summaryEn: String,
    val summaryHi: String,
    val keyPointsEn: List<String>,
    val keyPointsHi: List<String>
)

data class PhysicalVisualModule(
    val id: String,
    val titleEn: String,
    val titleHi: String,
    val equation: String,
    val canvasKey: String, // chem_lab_daniell, graph_maxwell_boltzmann, diagram_carnot_pv, chem_lab_kinetics, chem_lab_colligative
    val insightEn: String,
    val insightHi: String,
    val trickEn: String,
    val trickHi: String
)

object ChemistryVisualData {

    val flowcharts: List<ReactionFlowchart> = listOf(
        ReactionFlowchart(
            id = "flow_aliphatic",
            titleEn = "Aliphatic Functional Group Map",
            titleHi = "ऐलिफैटिक क्रियात्मक समूह मानचित्र",
            subtitleEn = "Alcohol ↔ Alkene ↔ Haloalkane ↔ Aldehyde → Acid → Ester",
            subtitleHi = "ऐल्कोहॉल ↔ ऐल्कीन ↔ हैलोऐल्केन ↔ ऐल्डिहाइड → अम्ल → एस्टर",
            nodes = listOf(
                ReactionNode("alc", "1° Alcohol", "R–CH₂OH", "alcohol", 0.50f, 0.20f,
                    "Central hub of aliphatic conversions: oxidizes to aldehyde/acid, dehydrates to alkene, converts to haloalkane.",
                    "ऐलिफैटिक रूपांतरण का मुख्य केंद्र: ऑक्सीकरण से ऐल्डिहाइड/अम्ल, निर्जलीकरण से ऐल्कीन, प्रतिस्थापन से हैलोऐल्केन।"),
                ReactionNode("ald", "Aldehyde", "R–CHO", "aldehyde", 0.20f, 0.48f,
                    "Gives Tollens' (silver mirror) and Fehling's positive test. Readily undergoes nucleophilic addition.",
                    "टॉलेन (रजत दर्पण) व फेहलिंग परीक्षण देता है। नाभिकरागी योग आसानी से देता है।"),
                ReactionNode("acid", "Carboxylic Acid", "R–COOH", "acid", 0.20f, 0.80f,
                    "Stronger acid than phenol (res. stabilized carboxylate). Forms esters, acid chlorides & amides.",
                    "फीनॉल से प्रबल अम्ल (अनुनाद स्थायी कार्बोक्सिलेट)। एस्टर, अम्ल क्लोराइड व ऐमाइड बनाता है।"),
                ReactionNode("ester", "Ester", "R–COOR'", "ester", 0.55f, 0.82f,
                    "Sweet-smelling derivative prepared by Fischer esterification (reversible, driven by water removal).",
                    "फिशर एस्टरीकरण द्वारा बनता है (उत्क्रमणीय; जल हटाने पर उत्पाद बढ़ता है)।"),
                ReactionNode("hal", "Haloalkane", "R–CH₂X", "haloalkane", 0.82f, 0.24f,
                    "Undergoes SN1/SN2 substitution with nucleophiles or E2 elimination with alcoholic KOH.",
                    "नाभिकरागी के साथ SN1/SN2 प्रतिस्थापन या ऐल्कोहॉलिक KOH के साथ E2 विलोपन।"),
                ReactionNode("alk", "Alkene", "R–CH=CH₂", "alkene", 0.82f, 0.56f,
                    "Hydrates via Markovnikov (H₃O⁺) or anti-Markovnikov (HBO) back to alcohols.",
                    "मार्कोवनिकॉफ़ (H₃O⁺) या एंटी-मार्कोवनिकॉफ़ (HBO) से वापस ऐल्कोहॉल बनाता है।")
            ),
            edges = listOf(
                ReactionEdge("alc", "ald", "PCC / Cu, 573 K", "CH₂Cl₂, mild", "Controlled Oxidation", "नियंत्रित ऑक्सीकरण",
                    "Using KMnO₄ or Jones reagent skips aldehyde and forms acid directly.",
                    "KMnO₄ या जोन्स अभिकर्मक से ऐल्डिहाइड पर न रुककर सीधे अम्ल बनता है।"),
                ReactionEdge("ald", "acid", "K₂Cr₂O₇ / H⁺", "or Tollens'", "Oxidation", "ऑक्सीकरण",
                    "Ketones resist mild oxidation; only strong agents cleave C–C bonds.",
                    "कीटोन मंद ऑक्सीकरण नहीं देते; केवल प्रबल ऑक्सीकारक C–C बंध तोड़ते हैं।"),
                ReactionEdge("acid", "ester", "R'OH / H₂SO₄", "reflux, Δ", "Fischer Esterification", "फिशर एस्टरीकरण",
                    "The –OH leaves from the ACID, and –H leaves from the ALCOHOL (O¹⁸ isotope proof).",
                    "–OH अम्ल से निकलता है और –H ऐल्कोहॉल से (O¹⁸ प्रमाण)।"),
                ReactionEdge("alc", "hal", "SOCl₂", "Pyridine (Darzen)", "Nucleophilic Substitution", "नाभिकरागी प्रतिस्थापन",
                    "SOCl₂ gives pure R–Cl because byproducts SO₂ & HCl are gases!",
                    "SOCl₂ शुद्ध R–Cl देता है क्योंकि SO₂ और HCl गैस बनकर उड़ जाती हैं।"),
                ReactionEdge("hal", "alk", "alc. KOH", "heat (Δ)", "E2 β-Elimination", "E2 β-विलोपन",
                    "Do not confuse: aq. KOH gives alcohol (SN2), alc. KOH gives alkene (E2)!",
                    "ध्यान रखें: जलीय KOH ऐल्कोहॉल देता है, ऐल्कोहॉलिक KOH ऐल्कीन!"),
                ReactionEdge("alk", "alc", "1. BH₃·THF  2. H₂O₂/OH⁻", "HBO", "Anti-Markovnikov Hydration", "एंटी-मार्कोवनिकॉफ़ जलयोजन",
                    "Syn-addition with NO carbocation rearrangement!",
                    "सिन-योग होता है और कार्बोकैटायन पुनर्विन्यास नहीं होता।"),
                ReactionEdge("alc", "alk", "conc. H₂SO₄", "443 K", "Dehydration (E1)", "निर्जलीकरण (E1)",
                    "At 413 K with excess alcohol, major product is ETHER instead of alkene!",
                    "413 K व अधिक ऐल्कोहॉल पर मुख्य उत्पाद ईथर बनता है, ऐल्कीन नहीं!")
            )
        ),
        ReactionFlowchart(
            id = "flow_aromatic",
            titleEn = "Benzene & Aromatic Hub Map",
            titleHi = "बेंजीन व ऐरोमैटिक रूपांतरण मानचित्र",
            subtitleEn = "Nitration, Halogenation, Alkylation, Aniline → Diazonium Salt",
            subtitleHi = "नाइट्रीकरण, हैलोजेनीकरण, ऐल्किलीकरण, ऐनिलीन → डाइऐज़ोनियम लवण",
            nodes = listOf(
                ReactionNode("ben", "Benzene", "C₆H₆", "benzene", 0.50f, 0.22f,
                    "Aromatic 6π-electron ring. Favors Electrophilic Substitution (EAS) to preserve aromaticity.",
                    "ऐरोमैटिक 6π इलेक्ट्रॉन वलय। ऐरोमैटिकता बनाए रखने के लिए इलेक्ट्रॉनरागी प्रतिस्थापन (EAS) देता है।"),
                ReactionNode("nit", "Nitrobenzene", "C₆H₅NO₂", "nitro", 0.18f, 0.50f,
                    "–NO₂ is a strong deactivating meta-director. Does NOT undergo Friedel-Crafts reactions!",
                    "–NO₂ प्रबल निष्क्रियकारी मेटा-निर्देशक समूह है। यह फ्रीडेल-क्राफ्ट अभिक्रिया नहीं देता!"),
                ReactionNode("ani", "Aniline", "C₆H₅NH₂", "amine", 0.18f, 0.82f,
                    "Strongly activating o/p-director. Protect –NH₂ via acetylation before nitration/bromination.",
                    "प्रबल सक्रियकारी o/p-निर्देशक। नाइट्रीकरण से पहले एसिटिलीकरण द्वारा सुरक्षा आवश्यक।"),
                ReactionNode("chl", "Chlorobenzene", "C₆H₅Cl", "chlorobenzene", 0.82f, 0.50f,
                    "Partial C–Cl double bond character resists SN1/SN2. Needs Dow's harsh conditions (623 K, 300 atm).",
                    "आंशिक C–Cl द्विबंध के कारण SN1/SN2 कठिन। डाउ प्रक्रम में 623 K व 300 atm चाहिए।"),
                ReactionNode("phe", "Phenol", "C₆H₅OH", "phenol", 0.82f, 0.82f,
                    "Weakly acidic (res. stabilized phenoxide). Undergoes Kolbe, Reimer-Tiemann & white ppt with Br₂/H₂O.",
                    "दुर्बल अम्ल। कोल्बे, राइमर-टीमन और Br₂/H₂O के साथ श्वेत अवक्षेप देता है।")
            ),
            edges = listOf(
                ReactionEdge("ben", "nit", "conc. HNO₃ + H₂SO₄", "323–333 K", "EAS Nitration", "EAS नाइट्रीकरण",
                    "Active electrophile is nitronium ion (NO₂⁺), generated by protonation of HNO₃.",
                    "सक्रिय इलेक्ट्रॉनरागी नाइट्रोनियम आयन (NO₂⁺) है।"),
                ReactionEdge("nit", "ani", "Sn / HCl or Fe / HCl", "then NaOH", "Reduction", "अपचयन",
                    "Fe/HCl is preferred industrially because only small catalytic HCl is needed.",
                    "Fe/HCl औद्योगिक रूप से बेहतर है क्योंकि इसमें बहुत कम HCl चाहिए।"),
                ReactionEdge("ben", "chl", "Cl₂ / anhyd. FeCl₃", "dark, 310 K", "EAS Halogenation", "EAS हैलोजेनीकरण",
                    "In sunlight (no catalyst), benzene gives BHC (addition) instead of chlorobenzene!",
                    "सूर्य के प्रकाश में क्लोरोबेंजीन की जगह योगात्मक BHC बनता है!"),
                ReactionEdge("chl", "phe", "NaOH (aq)", "623 K, 300 atm", "Dow's Process", "डाउ प्रक्रम",
                    "Acidify sodium phenoxide with HCl afterward to liberate free phenol.",
                    "अंत में HCl से अम्लीकरण करने पर मुक्त फीनॉल प्राप्त होता है।"),
                ReactionEdge("ani", "phe", "1. NaNO₂/HCl (0–5°C)  2. H₂O/Δ", "via C₆H₅N₂⁺Cl⁻", "Diazotization → Hydrolysis", "डाइऐज़ोटीकरण → जल-अपघटन",
                    "Keep diazotization strictly at 0–5 °C or the salt decomposes to phenol prematurely!",
                    "डाइऐज़ोटीकरण 0–5 °C पर ही करें, वरना लवण समय से पहले अपघटित हो जाएगा!")
            )
        )
    )

    val namedReactions: List<NamedReactionVisual> = listOf(
        NamedReactionVisual(
            id = "nr_aldol",
            nameEn = "Aldol Condensation",
            nameHi = "ऐल्डॉल संघनन",
            categoryEn = "C–C Bond Formation",
            categoryHi = "C–C बंध निर्माण",
            reactantMol = "aldehyde",
            reactantLabel = "2 R–CH₂–CHO (with α-H)",
            reagent = "dil. NaOH",
            conditions = "then Δ (heat)",
            productMol = "alkene",
            productLabel = "α,β-Unsaturated Aldehyde",
            mechanismEn = "Enolate ion attacks carbonyl carbon → β-hydroxy aldehyde (aldol) → dehydration on heating.",
            mechanismHi = "इनोलेट आयन कार्बोनिल कार्बन पर आक्रमण → β-हाइड्रॉक्सी ऐल्डिहाइड → गर्म करने पर जल निष्कासन।",
            trickEn = "MUST have α-Hydrogen! Remember: 'Aldol has α-H; Cannizzaro Cannot have α-H'.",
            trickHi = "α-हाइड्रोजन अनिवार्य है! ट्रिक: 'Aldol में α-H है; Cannizzaro में बिल्कुल नहीं'।",
            exceptionEn = "HCHO and C₆H₅CHO lack α-H, so they give Cannizzaro instead of self-aldol.",
            exceptionHi = "HCHO और C₆H₅CHO में α-H नहीं होता, अतः ये कैनिज़ारो देते हैं।"
        ),
        NamedReactionVisual(
            id = "nr_cannizzaro",
            nameEn = "Cannizzaro Reaction",
            nameHi = "कैनिज़ारो अभिक्रिया",
            categoryEn = "Disproportionation",
            categoryHi = "असमानुपातन अभिक्रिया",
            reactantMol = "aldehyde",
            reactantLabel = "2 HCHO (no α-H)",
            reagent = "conc. NaOH (50%)",
            conditions = "298 K",
            productMol = "alcohol",
            productLabel = "CH₃OH + HCOONa",
            mechanismEn = "Nucleophilic attack of OH⁻ followed by slow hydride (H⁻) transfer (RDS) to the second aldehyde.",
            mechanismHi = "OH⁻ का आक्रमण और फिर दूसरे ऐल्डिहाइड को हाइड्राइड (H⁻) स्थानांतरण (RDS)।",
            trickEn = "One gets Reduced (alcohol), one gets Oxidized (acid salt). Think '50% NaOH splits 50–50'.",
            trickHi = "एक अणु अपचयित (ऐल्कोहॉल) और एक ऑक्सीकृत (लवण) होता है।",
            exceptionEn = "Crossed Cannizzaro with HCHO always oxidizes HCHO into formate ion!",
            exceptionHi = "क्रॉस कैनिज़ारो में HCHO सदैव फॉर्मेट आयन में ऑक्सीकृत होता है!"
        ),
        NamedReactionVisual(
            id = "nr_reimer_tiemann",
            nameEn = "Reimer–Tiemann Reaction",
            nameHi = "राइमर–टीमन अभिक्रिया",
            categoryEn = "Aromatic Formylation",
            categoryHi = "ऐरोमैटिक फॉर्माइलीकरण",
            reactantMol = "phenol",
            reactantLabel = "Phenol (C₆H₅OH)",
            reagent = "CHCl₃ + aq. NaOH",
            conditions = "340 K, then H⁺",
            productMol = "aldehyde",
            productLabel = "Salicylaldehyde (o-major)",
            mechanismEn = "Electrophile is neutral dichlorocarbene (:CCl₂) attacking the electron-rich phenoxide ring.",
            mechanismHi = "इलेक्ट्रॉनरागी उदासीन डाइक्लोरोकार्बीन (:CCl₂) है जो फीनॉक्साइड वलय पर आक्रमण करता है।",
            trickEn = "Ortho is MAJOR here because of intramolecular H-bonding (chelation) between –OH and –CHO.",
            trickHi = "ऑर्थो मुख्य उत्पाद है क्योंकि –OH और –CHO के बीच अंतःअणुक H-बंध बनता है।",
            exceptionEn = "Using CCl₄ instead of CHCl₃ yields Salicylic Acid instead of Salicylaldehyde.",
            exceptionHi = "CHCl₃ के स्थान पर CCl₄ लेने पर सैलिसिलिक अम्ल प्राप्त होता है।"
        ),
        NamedReactionVisual(
            id = "nr_kolbe",
            nameEn = "Kolbe's Reaction",
            nameHi = "कोल्बे अभिक्रिया",
            categoryEn = "Aromatic Carboxylation",
            categoryHi = "ऐरोमैटिक कार्बोक्सिलीकरण",
            reactantMol = "phenol",
            reactantLabel = "Sodium Phenoxide",
            reagent = "1. CO₂  2. H⁺",
            conditions = "400 K, 4–7 atm",
            productMol = "acid",
            productLabel = "Salicylic Acid (2-hydroxybenzoic)",
            mechanismEn = "Weak electrophile CO₂ attacks strongly activated phenoxide ion at the ortho position.",
            mechanismHi = "दुर्बल इलेक्ट्रॉनरागी CO₂ सक्रिय फीनॉक्साइड आयन के ऑर्थो स्थान पर जुड़ता है।",
            trickEn = "Kolbe = CO₂ adds 'K'arboxyl group → Salicylic Acid (precursor to Aspirin!).",
            trickHi = "कोल्बे = CO₂ जुड़कर –COOH बनाता है → सैलिसिलिक अम्ल (एस्पिरिन का स्रोत!)।",
            exceptionEn = "Phenol itself reacts poorly; converting to Na-phenoxide boosts nucleophilicity.",
            exceptionHi = "साधारण फीनॉल धीरे अभिक्रिया करता है; Na-फीनॉक्साइड अधिक सक्रिय होता है।"
        ),
        NamedReactionVisual(
            id = "nr_hofmann",
            nameEn = "Hofmann Bromamide Degradation",
            nameHi = "हॉफमैन ब्रोमैमाइड निम्नीकरण",
            categoryEn = "Step-Down Amine Prep.",
            categoryHi = "एक कार्बन कम ऐमीन निर्माण",
            reactantMol = "amide",
            reactantLabel = "R–CONH₂",
            reagent = "Br₂ + 4 NaOH (aq)",
            conditions = "Δ (warm)",
            productMol = "amine",
            productLabel = "R–NH₂ (1° Amine, −1 C)",
            mechanismEn = "Intramolecular migration of R group to electron-deficient nitrene-like center → isocyanate → hydrolysis.",
            mechanismHi = "R समूह का नाइट्रोजन पर पुनर्विन्यास → आइसोसायनेट मध्यवर्ती → जल-अपघटन से 1° ऐमीन।",
            trickEn = "'CO' disappears completely! Product has ONE LESS carbon and retains exact stereochemistry (retention).",
            trickHi = "–CO समूह गायब हो जाता है! उत्पाद में 1 कार्बन कम होता है और त्रिविम विन्यास सुरक्षित रहता है।",
            exceptionEn = "Only primary amides (RCONH₂) give pure 1° amines.",
            exceptionHi = "केवल प्राथमिक ऐमाइड (RCONH₂) शुद्ध 1° ऐमीन देते हैं।"
        ),
        NamedReactionVisual(
            id = "nr_gabriel",
            nameEn = "Gabriel Phthalimide Synthesis",
            nameHi = "गैब्रियल थैलिमाइड संश्लेषण",
            categoryEn = "Pure 1° Aliphatic Amine",
            categoryHi = "शुद्ध 1° ऐलिफैटिक ऐमीन",
            reactantMol = "haloalkane",
            reactantLabel = "Phthalimide + 1° R–X",
            reagent = "1. alc. KOH  2. R–X  3. NaOH",
            conditions = "SN2 pathway",
            productMol = "amine",
            productLabel = "Pure 1° R–NH₂",
            mechanismEn = "Potassium phthalimide acts as clean SN2 nucleophile with alkyl halide followed by alkaline hydrolysis.",
            mechanismHi = "पोटैशियम थैलिमाइड का ऐल्किल हैलाइड पर SN2 आक्रमण, फिर क्षारीय जल-अपघटन।",
            trickEn = "Zero secondary/tertiary amine contamination — super clean route to 1° aliphatic amines.",
            trickHi = "2° या 3° ऐमीन की अशुद्धि नहीं मिलती — बिल्कुल शुद्ध 1° ऐलिफैटिक ऐमीन बनती है।",
            exceptionEn = "CANNOT prepare Aniline (aryl halides do NOT undergo SN2 substitution!).",
            exceptionHi = "ऐनिलीन नहीं बनाई जा सकती क्योंकि ऐरिल हैलाइड SN2 अभिक्रिया नहीं देते!"
        ),
        NamedReactionVisual(
            id = "nr_sandmeyer",
            nameEn = "Sandmeyer Reaction",
            nameHi = "सैंडमेयर अभिक्रिया",
            categoryEn = "Diazonium Substitution",
            categoryHi = "डाइऐज़ोनियम प्रतिस्थापन",
            reactantMol = "amine",
            reactantLabel = "Ar–N₂⁺Cl⁻",
            reagent = "Cu₂Cl₂/HCl or Cu₂Br₂/HBr",
            conditions = "or CuCN / KCN",
            productMol = "chlorobenzene",
            productLabel = "Ar–Cl / Ar–Br / Ar–CN",
            mechanismEn = "Free-radical substitution displacing excellent leaving group N₂ gas.",
            mechanismHi = "मुक्त-मूलक प्रतिस्थापन जिसमें N₂ गैस के रूप में बाहर निकल जाती है।",
            trickEn = "Sandmeyer uses Cu(I) SALTS (CuCl, CuBr, CuCN). Using Cu POWDER is Gattermann!",
            trickHi = "सैंडमेयर में Cu(I) लवण (CuCl/CuBr/CuCN) लेते हैं; Cu चूर्ण लेने पर गैटरमैन कहलाता है!",
            exceptionEn = "For Ar–I, just warm with KI (no Cu salt needed). For Ar–F, use Balz-Schiemann (HBF₄).",
            exceptionHi = "Ar–I के लिए केवल KI के साथ गर्म करें; Ar–F के लिए HBF₄ (बाल्ज़-शीमैन)।"
        ),
        NamedReactionVisual(
            id = "nr_williamson",
            nameEn = "Williamson Ether Synthesis",
            nameHi = "विलियमसन ईथर संश्लेषण",
            categoryEn = "SN2 Ether Formation",
            categoryHi = "SN2 ईथर निर्माण",
            reactantMol = "haloalkane",
            reactantLabel = "R–O⁻Na⁺ + 1° R'–X",
            reagent = "SN2 attack",
            conditions = "dry, warm",
            productMol = "ester",
            productLabel = "R–O–R' (Ether)",
            mechanismEn = "Alkoxide ion displaces halide ion via backside SN2 mechanism.",
            mechanismHi = "ऐल्कॉक्साइड आयन द्वारा हैलाइड आयन का SN2 पृष्ठ-आक्रमण प्रतिस्थापन।",
            trickEn = "ALWAYS keep the Alkyl Halide 1° (primary)! Make the bulky side your alkoxide (R–O⁻Na⁺).",
            trickHi = "हैलाइड हमेशा 1° (प्राथमिक) रखें! भारी समूह को ऐल्कॉक्साइड (R–O⁻Na⁺) बनाएँ।",
            exceptionEn = "Using 3° alkyl halide gives ALKENE (E2 elimination) instead of ether!",
            exceptionHi = "3° ऐल्किल हैलाइड लेने पर ईथर की बजाय ऐल्कीन (E2 विलोपन) बनता है!"
        ),
        NamedReactionVisual(
            id = "nr_friedel",
            nameEn = "Friedel–Crafts Alkylation / Acylation",
            nameHi = "फ्रीडेल–क्राफ्ट ऐल्किलीकरण / एसिलीकरण",
            categoryEn = "EAS C–C Coupling",
            categoryHi = "EAS C–C युग्मन",
            reactantMol = "benzene",
            reactantLabel = "Benzene (C₆H₆)",
            reagent = "R–Cl or RCOCl",
            conditions = "anhyd. AlCl₃",
            productMol = "ketone",
            productLabel = "Alkylbenzene / Ketone",
            mechanismEn = "AlCl₃ creates carbocation R⁺ or acylium ion R–C⁺=O which attacks benzene ring.",
            mechanismHi = "AlCl₃ कार्बोकैटायन R⁺ या एसिलियम आयन R–C⁺=O बनाता है जो वलय पर जुड़ता है।",
            trickEn = "Acylation is cleaner than alkylation: NO carbocation rearrangement and NO poly-substitution!",
            trickHi = "एसिलीकरण बेहतर है क्योंकि इसमें न पुनर्विन्यास होता है और न बहु-प्रतिस्थापन!",
            exceptionEn = "FAILS with strong deactivators (–NO₂) AND Aniline (AlCl₃ binds –NH₂ lone pair!).",
            exceptionHi = "–NO₂ युक्त वलय और ऐनिलीन (AlCl₃ लवण बनाता है) यह अभिक्रिया नहीं देते!"
        ),
        NamedReactionVisual(
            id = "nr_rosenmund",
            nameEn = "Rosenmund Reduction",
            nameHi = "रोज़ेनमुंड अपचयन",
            categoryEn = "Selective Reduction",
            categoryHi = "चयनात्मक अपचयन",
            reactantMol = "acid",
            reactantLabel = "Acyl Chloride (R–COCl)",
            reagent = "H₂ / Pd–BaSO₄",
            conditions = "poisoned catalyst",
            productMol = "aldehyde",
            productLabel = "Aldehyde (R–CHO)",
            mechanismEn = "Catalytic hydrogenation deliberately poisoned by BaSO₄ so it stops right at aldehyde.",
            mechanismHi = "BaSO₄ से विषैला किया गया उत्प्रेरक अपचयन को ऐल्डिहाइड पर ही रोक देता है।",
            trickEn = "BaSO₄ = Brake! Stops R–COCl at R–CHO instead of dropping down to alcohol.",
            trickHi = "BaSO₄ ब्रेक का काम करता है — ऐल्कोहॉल बनने से पहले ही ऐल्डिहाइड पर रोक देता है।",
            exceptionEn = "Cannot prepare formaldehyde (HCOCl is unstable at room temperature).",
            exceptionHi = "इससे फॉर्मेल्डिहाइड नहीं बना सकते क्योंकि HCOCl अस्थायी होता है।"
        )
    )

    val reagents: List<ReagentEntry> = listOf(
        ReagentEntry("rg_pcc", "OXIDIZING", "PCC", "C₅H₅NH⁺CrO₃Cl⁻",
            "1° Alcohol → Aldehyde; 2° Alcohol → Ketone", "1° ऐल्कोहॉल → ऐल्डिहाइड; 2° → कीटोन",
            "Mild anhydrous reagent — stops cleanly at aldehyde.", "मंद निर्जल अभिकर्मक — ऐल्डिहाइड पर रुकता है।",
            "Does not touch alkenes or over-oxidize to acids.", "ऐल्कीन या अम्ल नहीं बनाता।"),
        ReagentEntry("rg_kmno4", "OXIDIZING", "Alk. / Acidic KMnO₄", "KMnO₄ / H⁺ or OH⁻, Δ",
            "1° Alcohol / Alk. side chain → –COOH", "1° ऐल्कोहॉल / ऐल्किल शृंखला → –COOH",
            "Strong oxidizer; converts toluene/ethylbenzene to benzoic acid.", "प्रबल ऑक्सीकारक; टॉलुईन को बेंज़ोइक अम्ल बनाता है।",
            "Needs at least 1 benzylic H on aromatic side chain.", "बेंज़ाइलिक H न हो तो ऑक्सीकरण नहीं होता।"),
        ReagentEntry("rg_tollens", "OXIDIZING", "Tollens' Reagent", "[Ag(NH₃)₂]⁺ OH⁻",
            "Aldehyde → Carboxylate + Ag↓ (Silver mirror)", "ऐल्डिहाइड → कार्बोक्सिलेट + Ag↓ (रजत दर्पण)",
            "Distinguishes aldehydes from ketones (α-hydroxy ketones positive).", "ऐल्डिहाइड और कीटोन में अंतर करने हेतु।",
            "Too weak to oxidize simple alcohols or ordinary ketones.", "साधारण कीटोन को ऑक्सीकृत नहीं करता।"),
        ReagentEntry("rg_lialh4", "REDUCING", "LiAlH₄ (LAH)", "LiAlH₄ in dry ether",
            "Reduces RCHO, RCOR', RCOOH, RCOOR', RCONH₂, RCN", "ऐल्डिहाइड, कीटोन, अम्ल, एस्टर, ऐमाइड, नाइट्राइल सभी का अपचयन",
            "Most powerful hydride donor in JEE organic syllabus.", "JEE सिलेबस का सबसे प्रबल हाइड्राइड दाता।",
            "Reacts violently with water/alcohol! Never reduces isolated C=C.", "जल से विस्फोटक अभिक्रिया; सामान्य C=C का अपचयन नहीं।"),
        ReagentEntry("rg_nabh4", "REDUCING", "NaBH₄", "NaBH₄ in MeOH/H₂O",
            "Reduces ONLY Aldehydes, Ketones & Acyl Chlorides", "केवल ऐल्डिहाइड, कीटोन व ऐसिल क्लोराइड का अपचयन",
            "Gentle and chemoselective — leaves esters, acids & nitro intact!", "चयनशील — एस्टर, अम्ल व नाइट्रो को नहीं छूता!",
            "Cannot reduce carboxylic acids, esters, or amides.", "अम्ल, एस्टर या ऐमाइड का अपचयन नहीं करता।"),
        ReagentEntry("rg_dibal", "REDUCING", "DIBAL-H", "AlH(i-Bu)₂, −78°C",
            "R–CN or R–COOR' → Aldehyde (R–CHO)", "नाइट्राइल या एस्टर → ऐल्डिहाइड (R–CHO)",
            "Stops cleanly at aldehyde at low temperature.", "कम ताप पर ऐल्डिहाइड पर रुकता है।",
            "At room temp / excess it reduces further to 1° alcohol.", "अधिक मात्रा में 1° ऐल्कोहॉल बना देता है।"),
        ReagentEntry("rg_h2so4", "DEHYDRATING", "Conc. H₂SO₄", "H₂SO₄, 443 K / 413 K",
            "Alcohol → Alkene (443 K) or Ether (413 K)", "ऐल्कोहॉल → ऐल्कीन (443 K) या ईथर (413 K)",
            "Follows Saytzeff rule (more substituted alkene major).", "सैत्ज़ेफ नियम का पालन करता है।",
            "E1 carbocation rearrangements are common!", "कार्बोकैटायन पुनर्विन्यास संभव!"),
        ReagentEntry("rg_alckoh", "DEHYDRATING", "Alcoholic KOH", "KOH / EtOH, Δ",
            "Haloalkane → Alkene (E2 elimination)", "हैलोऐल्केन → ऐल्कीन (E2 विलोपन)",
            "Anti-periplanar β-elimination yielding Saytzeff alkene.", "एंटी-पेरीप्लेनर β-विलोपन।",
            "Aq. KOH instead performs SN2 substitution to alcohol.", "जलीय KOH लेने पर ऐल्कोहॉल बनता है।"),
        ReagentEntry("rg_socl2", "SUBSTITUTION", "Thionyl Chloride", "SOCl₂ + Pyridine",
            "R–OH → R–Cl + SO₂↑ + HCl↑", "R–OH → R–Cl + SO₂↑ + HCl↑",
            "Best method for pure alkyl chlorides (gaseous byproducts).", "शुद्ध ऐल्किल क्लोराइड हेतु सर्वोत्तम विधि।",
            "Does not convert phenols to chlorobenzene.", "फीनॉल को क्लोरोबेंजीन में नहीं बदलता।"),
        ReagentEntry("rg_hbo", "ADDITION", "BH₃·THF / H₂O₂, OH⁻", "Hydroboration-Oxidation",
            "Alkene → Anti-Markovnikov Alcohol", "ऐल्कीन → एंटी-मार्कोवनिकॉफ़ ऐल्कोहॉल",
            "Syn-addition, ZERO carbocation rearrangement!", "सिन-योग, कोई पुनर्विन्यास नहीं!",
            "Use oxymercuration-demercuration for Markovnikov without shift.", "मार्कोवनिकॉफ़ हेतु OM-DM प्रयोग करें।"),
        ReagentEntry("rg_ozon", "ADDITION", "O₃ / Zn, H₂O", "Reductive Ozonolysis",
            "Alkene cleaves C=C into 2 C=O carbonyls", "ऐल्कीन C=C टूटकर 2 कार्बोनिल (C=O) बनाता है",
            "Classic JEE puzzle tool for locating double bonds.", "द्विबंध की स्थिति खोजने का प्रमुख JEE उपकरण।",
            "Oxidative ozonolysis (H₂O₂) gives carboxylic acids.", "H₂O₂ लेने पर अम्ल प्राप्त होता है।"),
        ReagentEntry("rg_en", "ELECTRO_NUCLEO", "NO₂⁺ / R⁺ vs CN⁻ / OH⁻", "Key E⁺ & Nu⁻ Pairs",
            "E⁺ accepts e⁻ (NO₂⁺, Br⁺, :CCl₂); Nu⁻ donates e⁻ (CN⁻, RO⁻)", "E⁺ इलेक्ट्रॉन लेता है; Nu⁻ इलेक्ट्रॉन देता है",
            "Ambident Nu⁻: CN⁻ gives R–CN (ionic), AgCN gives R–NC (covalent).", "CN⁻ → R–CN, जबकि AgCN → R–NC (आइसोसायनाइड)।",
            "Check solvent: polar aprotic (DMSO/acetone) speeds SN2!", "ध्रुवीय अप्रोटिक विलायक SN2 को तेज़ करता है!")
    )

    val inorganicModules: List<InorganicVisualModule> = listOf(
        InorganicVisualModule(
            id = "inorg_periodic",
            titleEn = "Periodic Trends & JEE Exceptions",
            titleHi = "आवर्त प्रवृत्तियाँ व प्रमुख JEE अपवाद",
            canvasKey = "chem_lab_periodic",
            summaryEn = "Visual arrow map for Atomic Radius, Ionization Enthalpy (IE₁), Electron Affinity (EA) & Electronegativity (EN).",
            summaryHi = "परमाणु त्रिज्या, आयनन एन्थैल्पी (IE₁), इलेक्ट्रॉन लब्धि एन्थैल्पी और विद्युत ऋणात्मकता का तीर-मानचित्र।",
            keyPointsEn = listOf(
                "IE₁ exception: Be > B (full 2s²) and N > O (half-filled 2p³).",
                "Electron Affinity exception: Cl > F (less inter-electronic repulsion in 3p).",
                "Atomic Radius: d-block contraction & Lanthanoid contraction make Zr ≈ Hf (160 vs 159 pm)."
            ),
            keyPointsHi = listOf(
                "IE₁ अपवाद: Be > B (पूर्ण 2s²) तथा N > O (अर्ध-भरित 2p³)।",
                "इलेक्ट्रॉन लब्धि अपवाद: Cl > F (3p में कम इलेक्ट्रॉनिक प्रतिकर्षण)।",
                "लैंथेनॉइड संकुचन के कारण Zr ≈ Hf की त्रिज्या लगभग बराबर होती है।"
            )
        ),
        InorganicVisualModule(
            id = "inorg_cft",
            titleEn = "Crystal Field Splitting (Octahedral vs Tetrahedral)",
            titleHi = "क्रिस्टल क्षेत्र विभाजन (अष्टफलकीय बनाम चतुष्फलकीय)",
            canvasKey = "chem_lab_cft",
            summaryEn = "Energy splitting of 5 degenerate d-orbitals in strong vs weak ligand fields (Spectrochemical series).",
            summaryHi = "प्रबल व दुर्बल लिगेंड क्षेत्र में 5 d-कक्षकों का ऊर्जा विभाजन (स्पेक्ट्रमीरासायनिक श्रेणी)।",
            keyPointsEn = listOf(
                "Octahedral: t₂g (−0.4Δ₀) lower, e_g (+0.6Δ₀) higher. Pairing if Δ₀ > P.",
                "Tetrahedral: e (−0.6Δ_t) lower, t₂ (+0.4Δ_t) higher. Δ_t ≈ (4/9)Δ₀ → usually high-spin!",
                "Spectrochemical order: I⁻ < Br⁻ < Cl⁻ < F⁻ < OH⁻ < H₂O < NH₃ < en < CN⁻ < CO."
            ),
            keyPointsHi = listOf(
                "अष्टफलकीय: t₂g (−0.4Δ₀) नीचे, e_g (+0.6Δ₀) ऊपर। Δ₀ > P होने पर युग्मन।",
                "चतुष्फलकीय: e (−0.6Δ_t) नीचे, t₂ (+0.4Δ_t) ऊपर। Δ_t ≈ (4/9)Δ₀ (प्रायः उच्च-स्पिन)।",
                "प्रबलता क्रम: I⁻ < Cl⁻ < F⁻ < H₂O < NH₃ < en < CN⁻ < CO।"
            )
        ),
        InorganicVisualModule(
            id = "inorg_vsepr",
            titleEn = "VSEPR Geometry & Lone-Pair Bending",
            titleHi = "VSEPR ज्यामिति और एकाकी युग्म विचलन",
            canvasKey = "chem_tetrahedral",
            summaryEn = "LP–LP > LP–BP > BP–BP repulsion bends bond angles systematically from ideal shapes.",
            summaryHi = "LP–LP > LP–BP > BP–BP प्रतिकर्षण से बंध कोण आदर्श मान से घटता जाता है।",
            keyPointsEn = listOf(
                "CH₄ (0 LP): 109.5° Tetrahedral → NH₃ (1 LP): 107° Pyramidal → H₂O (2 LP): 104.5° Bent.",
                "SF₆ (sp³d²): 90° Octahedral; XeF₄ (4 BP + 2 LP): Square Planar.",
                "PCl₅ (sp³d): Axial bonds are longer & weaker than equatorial bonds."
            ),
            keyPointsHi = listOf(
                "CH₄ (0 LP): 109.5° → NH₃ (1 LP): 107° → H₂O (2 LP): 104.5°।",
                "SF₆ (sp³d²): अष्टफलकीय; XeF₄ (4 BP + 2 LP): वर्ग समतलीय।",
                "PCl₅ में अक्षीय बंध भूमध्यरेखीय बंधों से लंबे और दुर्बल होते हैं।"
            )
        ),
        InorganicVisualModule(
            id = "inorg_salt",
            titleEn = "Qualitative Analysis Flame & Group Colors",
            titleHi = "गुणात्मक विश्लेषण ज्वाला व समूह रंग",
            canvasKey = "chem_lab_salt",
            summaryEn = "Essential visual reference for JEE cation precipitation groups & characteristic flame test colors.",
            summaryHi = "JEE धनायन अवक्षेपण समूह और प्रमुख ज्वाला परीक्षण रंगों का त्वरित दृश्य चार्ट।",
            keyPointsEn = listOf(
                "Group I (dil. HCl): Pb²⁺, Ag⁺, Hg₂²⁺ (white chlorides).",
                "Group II (H₂S + HCl): Cu²⁺/Pb²⁺ (black), Cd²⁺ (yellow), As³⁺ (yellow).",
                "Flame tests: Na⁺ golden yellow, K⁺ lilac, Ca²⁺ brick red, Sr²⁺ crimson, Ba²⁺ apple green, Cu²⁺ bluish-green."
            ),
            keyPointsHi = listOf(
                "समूह I (तनु HCl): Pb²⁺, Ag⁺, Hg₂²⁺ (श्वेत क्लोराइड)।",
                "समूह II (H₂S + HCl): Cu²⁺/Pb²⁺ (काला), Cd²⁺ (पीला)।",
                "ज्वाला रंग: Na⁺ सुनहरा पीला, K⁺ बैंगनी, Ca²⁺ ईंट जैसा लाल, Ba²⁺ सेब जैसा हरा।"
            )
        )
    )

    val physicalModules: List<PhysicalVisualModule> = listOf(
        PhysicalVisualModule(
            id = "phys_daniell",
            titleEn = "Daniell Electrochemical Cell",
            titleHi = "डेनियल विद्युत-रासायनिक सेल",
            equation = "E^\\circ_{cell} = E^\\circ_{cathode} - E^\\circ_{anode} = +1.10\\text{ V}",
            canvasKey = "chem_lab_daniell",
            insightEn = "Zn oxidizes at Anode (−, Left); Cu²⁺ reduces at Cathode (+, Right). Salt bridge (KCl/KNO₃) preserves electrical neutrality.",
            insightHi = "Zn बाएँ एनोड (−) पर ऑक्सीकृत होता है; Cu²⁺ दाएँ कैथोड (+) पर अपचयित होता है। लवण सेतु (KCl) विद्युत उदासीनता बनाए रखता है।",
            trickEn = "LOAN: Left • Oxidation • Anode • Negative. Electrons flow Zn → Cu through wire; current flows Cu → Zn!",
            trickHi = "LOAN: Left • Oxidation • Anode • Negative। इलेक्ट्रॉन Zn → Cu जाते हैं; धारा Cu → Zn!"
        ),
        PhysicalVisualModule(
            id = "phys_maxwell",
            titleEn = "Maxwell–Boltzmann Speed Distribution",
            titleHi = "मैक्सवेल–बोल्ट्ज़मैन चाल वितरण",
            equation = "v_{mp} < v_{avg} < v_{rms} \\quad (1 : 1.128 : 1.224)",
            canvasKey = "graph_maxwell_boltzmann",
            insightEn = "Raising temperature flattens the curve and shifts the peak to the right — more molecules clear the activation energy barrier!",
            insightHi = "ताप बढ़ाने पर वक्र चपटा होकर दाईं ओर खिसकता है — अधिक अणु सक्रियण ऊर्जा अवरोध पार करते हैं!",
            trickEn = "Order from lowest to highest: 'Most < Mean < RMS' (alphabetic M–M–R gives 2 < 8/π < 3 under √RT/M).",
            trickHi = "क्रम याद रखें: √2 < √(8/π) < √3 (v_mp < v_avg < v_rms)।"
        ),
        PhysicalVisualModule(
            id = "phys_kinetics",
            titleEn = "Zero, 1st & 2nd Order Kinetics Curves",
            titleHi = "शून्य, प्रथम और द्वितीय कोटि बलगतिकी ग्राफ़",
            equation = "k = \\frac{2.303}{t} \\log \\frac{[A]_0}{[A]}",
            canvasKey = "chem_lab_kinetics",
            insightEn = "Plot straight lines to prove order: Zero → [A] vs t; First → ln[A] vs t; Second → 1/[A] vs t.",
            insightHi = "सीधी रेखा से कोटि पहचानें: शून्य → [A] बनाम t; प्रथम → ln[A] बनाम t; द्वितीय → 1/[A] बनाम t।",
            trickEn = "Half-life scaling: t½ ∝ [A]₀^(1−n). Only 1st order (n=1) has constant half-life!",
            trickHi = "अर्ध-आयु संबंध: t½ ∝ [A]₀^(1−n)। केवल प्रथम कोटि की अर्ध-आयु नियत रहती है!"
        ),
        PhysicalVisualModule(
            id = "phys_thermo",
            titleEn = "Thermodynamic PV Cycle & Work",
            titleHi = "ऊष्मागतिकी P–V चक्र और कार्य",
            equation = "\\eta = 1 - \\frac{T_C}{T_H}, \\quad \\Delta G = \\Delta H - T\\Delta S",
            canvasKey = "diagram_carnot_pv",
            insightEn = "Area inside a P–V loop equals net work. Spontaneous reactions require ΔG < 0 (entropy + enthalpy balance).",
            insightHi = "P–V चक्र का क्षेत्रफल कुल कार्य के बराबर होता है। स्वतः अभिक्रिया के लिए ΔG < 0 आवश्यक है।",
            trickEn = "If ΔH < 0 and ΔS > 0, ΔG is ALWAYS negative → spontaneous at ALL temperatures!",
            trickHi = "यदि ΔH < 0 और ΔS > 0, तो अभिक्रिया सभी तापमानों पर स्वतः प्रवर्तित होती है!"
        )
    )
}
