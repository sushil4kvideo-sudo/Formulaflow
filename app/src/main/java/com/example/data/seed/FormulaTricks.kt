package com.example.data.seed

import com.example.data.local.LearningCardEntity

/**
 * Curated, scientifically sound memory tricks, derivation insights, pattern bridges,
 * when-to-use cues, and special cases for difficult Physics, Chemistry & Math formulas.
 * Kept separate from the Room schema so existing user progress is 100% preserved.
 */
data class FormulaTrick(
    val trickEn: String,
    val trickHi: String,
    val whenToUseEn: String,
    val whenToUseHi: String,
    val derivationEn: String = "",
    val derivationHi: String = "",
    val specialCaseEn: String = "",
    val specialCaseHi: String = "",
    val suggestedDiagramKey: String = ""
) {
    fun trick(isHindi: Boolean) = if (isHindi && trickHi.isNotBlank()) trickHi else trickEn
    fun whenToUse(isHindi: Boolean) = if (isHindi && whenToUseHi.isNotBlank()) whenToUseHi else whenToUseEn
    fun derivation(isHindi: Boolean) = if (isHindi && derivationHi.isNotBlank()) derivationHi else derivationEn
    fun specialCase(isHindi: Boolean) = if (isHindi && specialCaseHi.isNotBlank()) specialCaseHi else specialCaseEn
}

object FormulaTricks {

    private val byCardId: Map<String, FormulaTrick> = mapOf(
        "phy_rot_01" to FormulaTrick(
            trickEn = "Linear → Rotational mirror:\nK = ½mv²  ⟶  K = ½Iω²\nm becomes I (resistance to turning), v becomes ω (spin speed).",
            trickHi = "रेखीय → घूर्णी समानता:\nK = ½mv²  ⟶  K = ½Iω²\nद्रव्यमान (m) बनता है जड़त्व आघूर्ण (I), और वेग (v) बनता है कोणीय वेग (ω)।",
            whenToUseEn = "Use whenever a rigid body rotates about a fixed axis, or add ½mv_cm² for rolling motion.",
            whenToUseHi = "जब कोई दृढ़ पिंड किसी स्थिर अक्ष के परितः घूमता हो; लुढ़कने के लिए ½mv_cm² जोड़ें।",
            derivationEn = "Sum ½m_i(r_iω)² over all particles = ½(Σm_i r_i²)ω² = ½Iω².",
            derivationHi = "सभी कणों की गतिज ऊर्जा का योग ½m_i(r_iω)² = ½(Σm_i r_i²)ω² = ½Iω²।",
            specialCaseEn = "Pure rolling: K_total = ½mv²(1 + k²/R²). Solid sphere has smallest k²/R² = 2/5, so it reaches the bottom first.",
            specialCaseHi = "शुद्ध लुढ़कना: K_total = ½mv²(1 + k²/R²). ठोस गोले के लिए k²/R² = 2/5 न्यूनतम है।",
            suggestedDiagramKey = "diagram_rotational_analog"
        ),
        "phy_kin_01" to FormulaTrick(
            trickEn = "Average acceleration is simply 'change over time'; constant 'a' makes v–t a straight line whose slope is a.",
            trickHi = "नियत त्वरण में v–t ग्राफ़ एक सीधी रेखा होती है जिसकी ढाल a है और y-अंतःखंड u है (y = mx + c)।",
            whenToUseEn = "1D motion with strictly constant acceleration (e.g. free fall ignoring air drag).",
            whenToUseHi = "एकविमीय गति जब त्वरण बिल्कुल नियत हो (जैसे मुक्त पतन)।",
            derivationEn = "Integrate dv/dt = a from 0 to t ⇒ v − u = at.",
            derivationHi = "dv/dt = a का 0 से t तक समाकलन ⇒ v − u = at।",
            specialCaseEn = "If acceleration reverses sign (braking), stop time t_stop = u/|a|."
        ),
        "phy_kin_03" to FormulaTrick(
            trickEn = "Think 'R = u² sin(2θ)/g' — the factor 2θ explains why 45° gives maximum range (sin 90° = 1) and θ & (90°−θ) share the same range!",
            trickHi = "sin(2θ) के कारण θ = 45° पर परास अधिकतम होता है और पूरक कोण θ व (90°−θ) समान परास देते हैं!",
            whenToUseEn = "Ground-to-ground oblique projectile over flat level ground with negligible air resistance.",
            whenToUseHi = "समतल भूमि से प्रक्षेपित प्रक्षेप्य गति जब वायु प्रतिरोध नगण्य हो।",
            derivationEn = "R = u_x · T = (u cosθ)(2u sinθ / g) = u² sin(2θ) / g.",
            derivationHi = "R = u_x · T = (u cosθ)(2u sinθ / g) = u² sin(2θ) / g।",
            specialCaseEn = "At θ = 45°, R_max = u²/g and R_max = 4H_max.",
            specialCaseHi = "θ = 45° पर R_max = u²/g तथा R_max = 4H_max।",
            suggestedDiagramKey = "graph_projectile"
        ),
        "phy_nlm_01" to FormulaTrick(
            trickEn = "Tilt your axes along the incline: mg splits like a wedge — sinθ slides DOWN the slope, cosθ presses INTO the slope.",
            trickHi = "झुकाव के साथ अक्ष घुमाएँ: sinθ ढलान पर नीचे फिसलाता (Slide) है, cosθ सतह से चिपकाता (Normal) है।",
            whenToUseEn = "Blocks sliding, resting, or pulled on an inclined plane with or without friction.",
            whenToUseHi = "घर्षण सहित या रहित नत तल पर गुटके की गति।",
            specialCaseEn = "Block just begins to slide when tanθ = μ_s (angle of repose).",
            specialCaseHi = "गुटका ठीक फिसलना तब शुरू करता है जब tanθ = μ_s हो (विश्राम कोण)।",
            suggestedDiagramKey = "diagram_fbd_incline"
        ),
        "phy_shm_01" to FormulaTrick(
            trickEn = "SHM is the shadow of uniform circular motion! Angular frequency ω sets the clock: v leads x by 90°, a lags x by 180°.",
            trickHi = "SHM एकसमान वृत्तीय गति की परछाई है! वेग विस्थापन से 90° आगे होता है और त्वरण 180° विपरीत (a = −ω²x)।",
            whenToUseEn = "Restoring force strictly proportional to displacement and opposite in sign (small oscillations).",
            whenToUseHi = "जब प्रत्यानयन बल विस्थापन के समानुपाती और विपरीत दिशा में हो।",
            specialCaseEn = "At mean position: |v| = Aω (max), a = 0. At extreme: v = 0, |a| = Aω² (max).",
            specialCaseHi = "माध्य स्थिति पर v अधिकतम (Aω), a = 0। चरम स्थिति पर v = 0, a अधिकतम (Aω²)।",
            suggestedDiagramKey = "graph_shm"
        ),
        "phy_opt_01" to FormulaTrick(
            trickEn = "Think 'Two walls subtract': (μ_lens/μ_med − 1) scales strength, and (1/R₁ − 1/R₂) measures the net curvature difference.",
            trickHi = "लेंस को दो सतहों के अंतर की तरह याद रखें: (μ_लेंस/μ_माध्यम − 1)(1/R₁ − 1/R₂)।",
            whenToUseEn = "Thin spherical lenses in air or immersed in a liquid medium.",
            whenToUseHi = "वायु या किसी द्रव में डूबे पतले गोलीय लेंस की फोकस दूरी निकालने हेतु।",
            specialCaseEn = "If μ_medium > μ_lens, a convex lens behaves as a DIVERGING (concave) lens! Sign convention: R₁ = +R, R₂ = −R for biconvex.",
            specialCaseHi = "यदि द्रव का अपवर्तनांक लेंस से अधिक हो, तो उत्तल लेंस अपसारी की तरह व्यवहार करता है!",
            suggestedDiagramKey = "diagram_lens_ray"
        ),
        "phy_els_01" to FormulaTrick(
            trickEn = "Gauss = 'Count what leaks through the bubble': Φ = Q_in / ε₀. Charges outside cancel out — one line in, one line out.",
            trickHi = "गॉस नियम = 'बंद सतह के अंदर कितना आवेश कैद है?' Φ = Q_in / ε₀। बाहर का आवेश जितना अंदर आता है, उतना बाहर निकल जाता है।",
            whenToUseEn = "High-symmetry charge distributions: spheres, infinite cylinders, infinite flat sheets.",
            whenToUseHi = "सममित आवेश वितरण (गोला, अनंत तार/बेलन, अनंत समतल चादर) के लिए।",
            specialCaseEn = "Inside a hollow conducting shell: E = 0 everywhere, while V = kQ/R (constant, NOT zero!).",
            specialCaseHi = "खोखले चालक गोले के भीतर E = 0, लेकिन विभव V = kQ/R (नियत, शून्य नहीं!)।",
            suggestedDiagramKey = "graph_efield_sphere"
        ),
        "phy_mag_01" to FormulaTrick(
            trickEn = "Thumb = Current (I), Curled fingers = Magnetic Field (B). For a loop, fingers = I, thumb = B at the center!",
            trickHi = "अंगूठा = धारा (I), मुड़ी उँगलियाँ = चुंबकीय क्षेत्र (B)। वृत्ताकार कुंडली के केंद्र के लिए इसे उलट दें!",
            whenToUseEn = "Finding magnetic field magnitude and direction around wires, arcs, and circular loops.",
            whenToUseHi = "सीधे तार, चाप या वृत्ताकार कुंडली से चुंबकीय क्षेत्र निकालने के लिए।",
            specialCaseEn = "Circular arc of angle θ: B = (μ₀I/4πR)·θ. Full loop (θ = 2π) gives μ₀I/2R.",
            specialCaseHi = "कोण θ के चाप के लिए B = (μ₀I/4πR)·θ; पूर्ण वृत्त (2π) के लिए μ₀I/2R।",
            suggestedDiagramKey = "diagram_magnetic_loop"
        ),
        "phy_mod_01" to FormulaTrick(
            trickEn = "Photon paycheck: Energy earned (hν) = Rent to escape metal (φ₀) + Pocket cash left (K_max).",
            trickHi = "फोटॉन की कमाई (hν) = धातु से निकलने का किराया (φ₀) + बची हुई गतिज ऊर्जा (K_max)।",
            whenToUseEn = "Photoelectric emission, stopping potential V₀, and threshold frequency ν₀ problems.",
            whenToUseHi = "प्रकाश विद्युत प्रभाव, निरोधी विभव V₀ और देहली आवृत्ति प्रश्नों के लिए।",
            specialCaseEn = "Slope of K_max vs ν graph is ALWAYS h (universal), regardless of which metal is used!",
            specialCaseHi = "K_max बनाम ν ग्राफ़ की ढाल हमेशा h होती है — यह धातु पर निर्भर नहीं करती।",
            suggestedDiagramKey = "graph_photoelectric"
        ),
        "phy_thm_01" to FormulaTrick(
            trickEn = "Carnot efficiency depends ONLY on temperatures in Kelvin — think '1 − Cold / Hot'. Never plug in Celsius!",
            trickHi = "कार्नो दक्षता केवल केल्विन तापमान पर निर्भर करती है: η = 1 − T_ठंडा / T_गर्म। कभी सेल्सियस न रखें!",
            whenToUseEn = "Ideal reversible cyclic engine operating between two constant-temperature reservoirs.",
            whenToUseHi = "दो नियत ताप स्रोतों के बीच कार्य करने वाला आदर्श उत्क्रमणीय इंजन।",
            specialCaseEn = "No real engine between the same T_C and T_H can exceed Carnot efficiency.",
            specialCaseHi = "समान T_C व T_H के बीच कोई भी वास्तविक इंजन कार्नो से अधिक दक्ष नहीं हो सकता।",
            suggestedDiagramKey = "diagram_carnot_pv"
        ),
        "chm_elc_01" to FormulaTrick(
            trickEn = "Nernst at 298 K: remember '0.059 / n'. More products push Q up, log Q rises, and cell voltage drops!",
            trickHi = "298 K पर '0.059 / n' याद रखें। उत्पाद बढ़ने पर Q बढ़ता है और सेल विभव (E_cell) घटता है!",
            whenToUseEn = "Non-standard concentrations or gas pressures in galvanic cells and half-cell potentials.",
            whenToUseHi = "गैल्वेनिक सेल में अमानक सांद्रता या दाब पर सेल विभव ज्ञात करने हेतु।",
            specialCaseEn = "At equilibrium: E_cell = 0 and log K_eq = nE° / 0.0591.",
            specialCaseHi = "साम्यावस्था पर E_cell = 0 तथा log K_eq = nE° / 0.0591।",
            suggestedDiagramKey = "chem_lab_daniell"
        ),
        "chm_kin_01" to FormulaTrick(
            trickEn = "First-order half-life is independent of starting amount! Remember t½ = 0.693 / k (since ln 2 ≈ 0.693).",
            trickHi = "प्रथम कोटि अर्ध-आयु प्रारंभिक सांद्रता पर निर्भर नहीं करती! याद रखें t½ = 0.693 / k (ln 2 ≈ 0.693)।",
            whenToUseEn = "Radioactive decay and first-order chemical kinetics reactions.",
            whenToUseHi = "रेडियोधर्मी क्षय और प्रथम कोटि अभिक्रियाओं के लिए।",
            specialCaseEn = "t_99.9% ≈ 10 × t½ (because 2¹⁰ = 1024 ≈ 1000) — instant JEE shortcut!",
            specialCaseHi = "t_99.9% ≈ 10 × t½ (क्योंकि 2¹⁰ = 1024 ≈ 1000) — तेज़ JEE शॉर्टकट!"
        ),
        "chm_exc_01" to FormulaTrick(
            trickEn = "Half-filled & full-filled stability wins: Cr (3d⁵4s¹) and Cu (3d¹⁰4s¹) borrow 1 electron from 4s for symmetry + exchange energy.",
            trickHi = "अर्ध-भरित और पूर्ण-भरित कक्षक अधिक स्थायी होते हैं: Cr (3d⁵4s¹) और Cu (3d¹⁰4s¹) 4s से 1 इलेक्ट्रॉन लेते हैं।",
            whenToUseEn = "Electronic configuration, magnetic moment, and oxidation state questions in d-block.",
            whenToUseHi = "d-ब्लॉक के इलेक्ट्रॉनिक विन्यास और चुंबकीय आघूर्ण प्रश्नों के लिए।",
            suggestedDiagramKey = "chem_lab_cft"
        ),
        "mth_cal_04" to FormulaTrick(
            trickEn = "ILATE chooses the first function 'u' (the one that simplifies when differentiated):\nI-nverse, L-og, A-lgebraic, T-rig, E-xponential.",
            trickHi = "ILATE से पहला फलन u चुनें (जिसका अवकलन सरल हो):\nI-प्रतिलोम, L-लघुगणक, A-बीजगणित, T-त्रिकोणमिति, E-चरघातांकी।",
            whenToUseEn = "Integrating a product of two different function types like x·eˣ, x·sin x, or ln x · 1.",
            whenToUseHi = "दो अलग फलनों के गुणनफल का समाकलन करने हेतु (जैसे x·eˣ, x·sin x, ln x)।",
            specialCaseEn = "Bonus shortcut: ∫eˣ[f(x) + f′(x)]dx = eˣf(x) + C — saves huge exam time!",
            specialCaseHi = "तेज़ ट्रिक: ∫eˣ[f(x) + f′(x)]dx = eˣf(x) + C।",
            suggestedDiagramKey = "diagram_integration_area"
        ),
        "mth_trg_01" to FormulaTrick(
            trickEn = "Unit circle anchor: (cos θ, sin θ) are just (x, y) coordinates! 'ASTC — All Students Take Coffee' gives quadrant signs.",
            trickHi = "इकाई वृत्त पर बिंदु के निर्देशांक (cos θ, sin θ) = (x, y) हैं! चतुर्थांश चिह्न के लिए ASTC नियम याद रखें।",
            whenToUseEn = "Trigonometric identities, quadrant signs, and exact angle reductions.",
            whenToUseHi = "त्रिकोणमितीय सर्वसमिकाएँ और कोण रूपांतरण हेतु।",
            suggestedDiagramKey = "diagram_unit_circle"
        ),
        "mth_vec_01" to FormulaTrick(
            trickEn = "Dot measures Alignment (cos θ, scalar). Cross measures Area (sin θ, vector perpendicular via right-hand curl a → b).",
            trickHi = "डॉट गुणनफल = संरेखण (cos θ, अदिश)। क्रॉस गुणनफल = समांतर चतुर्भुज का क्षेत्रफल (sin θ, सदिश लंबवत)।",
            whenToUseEn = "Angle between vectors, area of triangle/parallelogram, and normal vector to a plane.",
            whenToUseHi = "दो सदिशों के बीच कोण, क्षेत्रफल और तल के अभिलंब सदिश के लिए।",
            specialCaseEn = "Remember a × b = −(b × a) — order matters!",
            specialCaseHi = "ध्यान दें: a × b = −(b × a) — क्रम बदलने पर चिह्न बदल जाता है!",
            suggestedDiagramKey = "diagram_vector_cross"
        )
    )

    /**
     * Returns a curated FormulaTrick if available, or intelligently synthesizes an honest,
     * topic-aware learning cue from the card's own verified condition, assumption, and pattern.
     * Never invents fake mnemonics.
     */
    fun forCard(card: LearningCardEntity): FormulaTrick? {
        byCardId[card.id]?.let { return it }

        val expr = card.expression.lowercase()
        val ch = card.chapter.lowercase()
        val sub = card.subject

        // Pattern-based honest structural study tips for key families across all 534 cards
        return when {
            expr.contains("\\frac") && (expr.contains("t") || ch.contains("kinetic")) && sub == "Chemistry" ->
                FormulaTrick(
                    trickEn = "Check the units of rate constant k first — unit of k instantly reveals the reaction order without memorizing formulas!",
                    trickHi = "सबसे पहले वेग स्थिरांक k के मात्रक देखें — मात्रक से अभिक्रिया की कोटि तुरंत पता चलती है!",
                    whenToUseEn = card.condition.ifBlank { "Use for integrated rate law and half-life comparisons." },
                    whenToUseHi = card.conditionHi.ifBlank { "समाकलित वेग नियम और अर्ध-आयु की तुलना में उपयोगी।" },
                    specialCaseEn = "Order n unit of k = (mol L⁻¹)^(1−n) s⁻¹.",
                    specialCaseHi = "n कोटि के लिए k का मात्रक = (mol L⁻¹)^(1−n) s⁻¹।"
                )
            ch.contains("dimension") || card.category == "UNITS_DIMENSIONS" ->
                FormulaTrick(
                    trickEn = "Dimensional homogeneity test: both sides of any valid physics equation must share identical [MᵃLᵇTᶜ] powers.",
                    trickHi = "विमीय समांगता जाँच: किसी भी सही भौतिक समीकरण के दोनों पक्षों की [MᵃLᵇTᶜ] घातें समान होनी चाहिए।",
                    whenToUseEn = card.condition.ifBlank { "Eliminate wrong MCQ options quickly in JEE Main." },
                    whenToUseHi = card.conditionHi.ifBlank { "JEE Main में गलत विकल्प तुरंत हटाने के लिए उपयोगी।" }
                )
            ch.contains("conic") || ch.contains("ellipse") || ch.contains("parabola") || ch.contains("hyperbola") ->
                FormulaTrick(
                    trickEn = "Eccentricity ladder:\ne = 0 (Circle) → 0 < e < 1 (Ellipse) → e = 1 (Parabola) → e > 1 (Hyperbola).",
                    trickHi = "उत्केंद्रता (e) सीढ़ी:\ne = 0 (वृत्त) → 0<e<1 (दीर्घवृत्त) → e = 1 (परवलय) → e > 1 (अतिपरवलय)।",
                    whenToUseEn = card.condition.ifBlank { "Identify conic curves and focus-directrix relations quickly." },
                    whenToUseHi = card.conditionHi.ifBlank { "शंकु परिच्छेद पहचानने और नाभि-नियता संबंधों हेतु।" },
                    suggestedDiagramKey = "graph_conic_ellipse"
                )
            ch.contains("rotat") || expr.contains("i\\omega") || expr.contains("\\tau") ->
                FormulaTrick(
                    trickEn = "Translate linear → rotational: x→θ, v→ω, a→α, m→I, F→τ, p→L. Every linear law carries straight across!",
                    trickHi = "रेखीय → घूर्णी रूपांतरण: x→θ, v→ω, a→α, m→I, F→τ, p→L। हर रेखीय नियम सीधे लागू होता है!",
                    whenToUseEn = card.condition.ifBlank { "Rigid body dynamics about a fixed or instantaneous axis." },
                    whenToUseHi = card.conditionHi.ifBlank { "स्थिर या तात्क्षणिक अक्ष के परितः दृढ़ पिंड की गति।" },
                    suggestedDiagramKey = "diagram_rotational_analog"
                )
            ch.contains("electrochem") || ch.contains("cell") || expr.contains("e^\\circ") ->
                FormulaTrick(
                    trickEn = "LOAN rule for Galvanic cells: Left • Oxidation • Anode • Negative. Electrons always flow Anode → Cathode externally.",
                    trickHi = "गैल्वेनिक सेल के लिए LOAN नियम: Left • Oxidation • Anode • Negative। इलेक्ट्रॉन हमेशा एनोड → कैथोड बहते हैं।",
                    whenToUseEn = card.condition.ifBlank { "Identify cell polarity, electrode reactions, and E°_cell = E°_cathode − E°_anode." },
                    whenToUseHi = card.conditionHi.ifBlank { "एनोड/कैथोड पहचान और E°_cell निकालने के लिए।" },
                    suggestedDiagramKey = "chem_lab_daniell"
                )
            ch.contains("coord") || ch.contains("cft") || expr.contains("\\delta_o") ->
                FormulaTrick(
                    trickEn = "Octahedral CFT splitting: remember 't2g down −0.4, eg up +0.6' (2 orbitals go UP, 3 go DOWN → weighted average stays 0!).",
                    trickHi = "अष्टफलकीय CFT विभाजन: 't2g नीचे −0.4, eg ऊपर +0.6' (2 कक्षक ऊपर, 3 नीचे → औसत शून्य!)।",
                    whenToUseEn = card.condition.ifBlank { "Compare high-spin vs low-spin pairing using Δ_o vs P." },
                    whenToUseHi = card.conditionHi.ifBlank { "उच्च-स्पिन बनाम निम्न-स्पिन संकुलों की तुलना हेतु।" },
                    suggestedDiagramKey = "chem_lab_cft"
                )
            ch.contains("thermo") && sub == "Physics" ->
                FormulaTrick(
                    trickEn = "Sign check: heat absorbed (+Q), work done BY gas (+W) ⇒ ΔU = Q − W. On a P–V loop, clockwise encloses POSITIVE work!",
                    trickHi = "चिह्न जाँच: ऊष्मा ली (+Q), गैस द्वारा कार्य (+W) ⇒ ΔU = Q − W। P–V चक्र में दक्षिणावर्त लूप = धनात्मक कार्य!",
                    whenToUseEn = card.condition.ifBlank { "Cyclic and quasi-static ideal gas processes." },
                    whenToUseHi = card.conditionHi.ifBlank { "आदर्श गैस के चक्रीय और अर्ध-स्थैतिक प्रक्रमों हेतु।" },
                    suggestedDiagramKey = "diagram_carnot_pv"
                )
            card.condition.isNotBlank() || card.commonMistake.isNotBlank() ->
                FormulaTrick(
                    trickEn = buildString {
                        append("Dimension & Limit Check: test extreme values (0, ∞, equal variables) to confirm the expression never violates physics/math.")
                        if (card.assumptions.isNotBlank()) append("\nKey condition: ${card.assumptions}")
                    },
                    trickHi = buildString {
                        append("सीमा व विमा जाँच: चर के चरम मान (0, ∞, समान मान) रखकर समीकरण की शुद्धता परखें।")
                        if (card.assumptionsHi.isNotBlank()) append("\nमुख्य शर्त: ${card.assumptionsHi}")
                    },
                    whenToUseEn = card.condition,
                    whenToUseHi = card.conditionHi
                )
            else -> null
        }
    }

    fun visualKeyForCard(card: LearningCardEntity): String {
        if (card.visualKey.isNotBlank()) return card.visualKey
        return byCardId[card.id]?.suggestedDiagramKey.orEmpty()
    }
}
