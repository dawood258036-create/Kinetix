package com.example.data.seed

import com.example.data.model.EducationGuide
import com.example.data.model.SupplementInfo

object SeedEducation {

    // Evidence-based, NEVER pushes supplements, NO dosages shown to minors (<18)
    val supplements: List<SupplementInfo> = listOf(
        SupplementInfo(
            id = "sup_protein",
            name = "Protein Supplements (Whey / Plant)",
            purpose = "Convenient concentrated protein option when whole-food meals alone do not cover daily needs.",
            naturalSources = listOf("Dal, Rajma & Chickpeas", "Paneer, Milk & Curd", "Eggs", "Soybean", "Fish & Chicken"),
            potentialRisks = listOf("Digestive bloating if lactose intolerant (whey)", "Poorly regulated powders may contain undeclared additives", "Over-reliance can crowd out fibre and micronutrients"),
            whenToSeekAdvice = "Consult a registered dietitian or physician if you have kidney conditions, dairy allergies, or are under 18.",
            adultEvidenceSummary = "Whole foods should always come first. Adults doing regular strength training sometimes use 1 third-party tested scoop solely as a meal convenience—never as a requirement.",
            minorGuidance = "For users under 18: Do not use protein powders without direct pediatrician or sports dietitian guidance. Meet growth needs with milk, curd, dal, eggs, paneer, nuts, and balanced meals."
        ),
        SupplementInfo(
            id = "sup_multivitamin",
            name = "Vitamin Supplements (Multivitamins)",
            purpose = "Designed only to fill documented dietary gaps when variety is limited—never a substitute for fruits and vegetables.",
            naturalSources = listOf("Seasonal Fruits", "Leafy Green Vegetables", "Whole Grains", "Dairy", "Nuts & Seeds"),
            potentialRisks = listOf("Excess fat-soluble vitamins (A, D, E, K) can accumulate in the body", "False sense of security leading to poor whole-food habits", "Possible medication interactions"),
            whenToSeekAdvice = "Ask a healthcare provider for blood work before choosing targeted vitamins.",
            adultEvidenceSummary = "Most balanced eaters do not need a routine daily multivitamin. Targeted support is recommended only when dietary restrictions or lab tests indicate low levels.",
            minorGuidance = "For users under 18: Vitamin supplementation should only be started by a pediatrician based on clinical need. No self-selected dosages are provided for minors."
        ),
        SupplementInfo(
            id = "sup_minerals",
            name = "Essential Minerals Overview",
            purpose = "Inorganic micronutrients (Calcium, Iron, Zinc, Magnesium, Potassium) essential for bones, oxygen transport, and muscle signaling.",
            naturalSources = listOf("Legumes & Dal", "Dairy", "Seeds & Nuts", "Whole Grains", "Vegetables"),
            potentialRisks = listOf("Excess single minerals can block absorption of others (e.g., high zinc lowers copper)", "Stomach upset if taken on an empty stomach"),
            whenToSeekAdvice = "Always verify mineral deficiencies via a doctor's blood test rather than guessing.",
            adultEvidenceSummary = "Minerals work synergistically in whole foods; targeted single-mineral pills are rarely appropriate without medical oversight.",
            minorGuidance = "For users under 18: Never take adult mineral tablets without medical approval. Prioritize calcium- and iron-rich home-cooked foods."
        ),
        SupplementInfo(
            id = "sup_magnesium",
            name = "Magnesium",
            purpose = "Supports muscle relaxation, nerve function, sleep hygiene, and cellular energy metabolism.",
            naturalSources = listOf("Almonds & Peanuts", "Pumpkin Seeds", "Spinach", "Rajma & Dal", "Whole Wheat"),
            potentialRisks = listOf("Digestive looseness/cramping from high doses", "Risk of buildup in individuals with reduced kidney function"),
            whenToSeekAdvice = "Speak with a doctor if experiencing frequent cramps, persistent insomnia, or kidney concerns.",
            adultEvidenceSummary = "Food-first magnesium from nuts, greens, and legumes is safest and well absorbed. Supplements are only considered under professional advice.",
            minorGuidance = "For users under 18: No supplement dosages are provided. Encourage almonds, peanuts, bananas, greens, and dal."
        ),
        SupplementInfo(
            id = "sup_zinc",
            name = "Zinc",
            purpose = "Important for immune defense, skin/tissue repair, and normal growth.",
            naturalSources = listOf("Chickpeas", "Pumpkin & Sesame Seeds", "Paneer & Curd", "Eggs", "Nuts"),
            potentialRisks = listOf("Nausea and stomach upset", "Chronic excess interferes with copper absorption and immune balance"),
            whenToSeekAdvice = "Consult a healthcare professional before using standalone zinc pills.",
            adultEvidenceSummary = "Short-term clinical support is sometimes prescribed for confirmed deficiency; long-term unmonitored high intake carries real risks.",
            minorGuidance = "For users under 18: Meet zinc needs naturally through legumes, dairy, eggs, and seeds unless prescribed by a pediatrician."
        ),
        SupplementInfo(
            id = "sup_iron",
            name = "Iron",
            purpose = "Critical component of hemoglobin responsible for carrying oxygen to muscles and brain.",
            naturalSources = listOf("Dal & Rajma", "Spinach", "Chickpeas", "Soybean", "Eggs", "Pair with Vitamin C (lemon/amla)"),
            potentialRisks = listOf("Unnecessary iron can cause serious organ iron overload", "Constipation and nausea", "Dangerous if accidentally overdosed by children"),
            whenToSeekAdvice = "NEVER take iron supplements without a blood test (ferritin/hemoglobin) and doctor supervision.",
            adultEvidenceSummary = "Iron is strictly test-first: supplement only if clinically diagnosed as low or anemic.",
            minorGuidance = "For users under 18: Iron tablets must ONLY be given under direct pediatrician prescription and stored safely out of children's reach."
        ),
        SupplementInfo(
            id = "sup_calcium",
            name = "Calcium",
            purpose = "Essential structural mineral for bone density, teeth, and normal muscle contraction.",
            naturalSources = listOf("Milk & Curd", "Paneer", "Ragi", "Sesame Seeds", "Soybean", "Green Leafy Veg"),
            potentialRisks = listOf("Excess pills may contribute to kidney stones in susceptible people", "Can interfere with iron and zinc absorption if taken simultaneously"),
            whenToSeekAdvice = "Check with a physician if dairy-free or concerned about bone health.",
            adultEvidenceSummary = "Food-based calcium paired with safe vitamin D levels is consistently preferred over high-dose tablets.",
            minorGuidance = "For users under 18: Growing bones thrive best on daily dairy, ragi, greens, and weight-bearing play—consult a pediatrician before any pills."
        ),
        SupplementInfo(
            id = "sup_vit_d",
            name = "Vitamin D",
            purpose = "Helps absorb dietary calcium, supports immunity, and maintains muscle strength.",
            naturalSources = listOf("Safe Morning Sunlight", "Fortified Milk", "Egg Yolks", "Fatty Fish", "Mushrooms"),
            potentialRisks = listOf("Fat-soluble—mega-doses without lab tracking can raise blood calcium dangerously"),
            whenToSeekAdvice = "Ask your doctor for a 25(OH)D blood test before starting any vitamin D supplement.",
            adultEvidenceSummary = "Widely under-obtained by indoor workers; safe dosing must be personalized by a clinician based on lab results.",
            minorGuidance = "For users under 18: Encourage safe outdoor play and vitamin D-rich foods; only a pediatrician should prescribe vitamin D drops or tablets."
        ),
        SupplementInfo(
            id = "sup_creatine",
            name = "Creatine",
            purpose = "Naturally occurring compound found in muscles and food that supports short bursts of high-intensity strength.",
            naturalSources = listOf("Fish", "Poultry & Meat", "Body naturally produces small amounts in liver/kidneys"),
            potentialRisks = listOf("Mild water retention in muscles", "Stomach discomfort if under-hydrated or taken in excessive amounts", "Requires consultation with pre-existing kidney issues"),
            whenToSeekAdvice = "Consult a sports physician or doctor before considering creatine—especially if you have kidney history or take medications.",
            adultEvidenceSummary = "Researched in healthy adults doing strength sports, yet completely optional. Consistent sleep, whole-food protein, and progressive training drive most results.",
            minorGuidance = "For users under 18: Do NOT use creatine or muscle-building supplements. Focus on fun skill learning, bodyweight form, adequate sleep, and whole foods."
        )
    )

    val guides: List<EducationGuide> = listOf(
        EducationGuide(
            id = "guide_sleep",
            title = "Why Sleep Is Your Best Recovery Tool",
            category = "Sleep",
            summary = "Muscle repair, immune strength, mood stability, and appetite regulation happen largely while you sleep.",
            readMinutes = 3,
            keyPoints = listOf(
                "Adults generally benefit from 7–9 hours of quality sleep; teenagers need 8–10 hours; children need 9–12 hours.",
                "Dim screens 45 minutes before bed and keep the room cool, dark, and quiet.",
                "A consistent wake-up time anchors your circadian rhythm better than sleeping in late.",
                "Avoid heavy caffeine late in the afternoon so deep restorative sleep stays intact."
            ),
            safetyNote = "If you snore loudly or feel exhausted every morning despite sleeping enough, speak with a healthcare professional."
        ),
        EducationGuide(
            id = "guide_hydration",
            title = "Smart Hydration Habits",
            category = "Hydration",
            summary = "Even mild dehydration reduces focus, joint lubrication, temperature control, and exercise stamina.",
            readMinutes = 2,
            keyPoints = listOf(
                "Drink water steadily across the day rather than gulping large amounts only when thirsty.",
                "Pale straw-yellow urine is a simple, practical sign of healthy hydration.",
                "Increase intake moderately during hot weather or sweaty training sessions.",
                "Water-rich fruits, buttermilk (chaas), lemon water, and dal naturally contribute to hydration."
            ),
            safetyNote = "Do not force extreme water intake—excessive water in short periods can dilute electrolytes."
        ),
        EducationGuide(
            id = "guide_recovery",
            title = "Recovery & Rest Days Matter",
            category = "Recovery",
            summary = "Training creates the stimulus; recovery actually builds strength, endurance, and resilience.",
            readMinutes = 3,
            keyPoints = listOf(
                "Include 1–3 planned rest or light mobility days every week.",
                "Active recovery (easy walking, gentle stretching, Cat-Cow) increases blood flow without strain.",
                "Watch for warning signs of overtraining: persistent irritability, poor sleep, lingering soreness, or dropping performance.",
                "Fuel recovery with balanced carbohydrates, protein, fluids, and vegetables—never skip meals after workouts."
            ),
            safetyNote = "More workouts do not automatically equal better health; sustainable consistency beats extreme intensity."
        ),
        EducationGuide(
            id = "guide_safety",
            title = "Exercise Safety Fundamentals",
            category = "Safety",
            summary = "Respecting form, gradual progression, and pain signals keeps fitness enjoyable for decades.",
            readMinutes = 3,
            keyPoints = listOf(
                "Sharp, pinching, or radiating joint pain means STOP immediately—mild muscle burn is different from pain.",
                "Master clean bodyweight form before adding external resistance.",
                "Progress gradually (add 1–2 reps or small weight increases only when all reps look crisp).",
                "Clear floor space, wear supportive shoes when lifting, and never hold your breath during prolonged effort."
            ),
            safetyNote = "Consult a qualified physician before beginning exercise if you have heart, respiratory, joint, or medical conditions."
        ),
        EducationGuide(
            id = "guide_warmup_cooldown",
            title = "Warm-Up & Cool-Down Essentials",
            category = "Warm-Up",
            summary = "A 5-minute dynamic warm-up protects joints and wakes up muscles before every workout.",
            readMinutes = 2,
            keyPoints = listOf(
                "Warm-Up: 3–5 minutes of light movement (marching, brisk walk) plus dynamic mobility (arm circles, Cat-Cow, lunge rotations).",
                "Avoid long static bouncing stretches on cold muscles before lifting.",
                "Cool-Down: 3–5 minutes of slow breathing and gentle static stretches (20–30 seconds each) while muscles are warm.",
                "Slow nasal exhales signal your nervous system to switch into calm recovery mode."
            ),
            safetyNote = "Stretches should feel like a mild gentle tension—never sharp discomfort."
        ),
        EducationGuide(
            id = "guide_stretching",
            title = "Daily Stretching & Flexibility",
            category = "Stretching",
            summary = "Maintaining easy joint range prevents stiffness from desks, phones, and repetitive training.",
            readMinutes = 2,
            keyPoints = listOf(
                "Focus on frequently tight areas: chest, hip flexors, hamstrings, calves, and upper back.",
                "Hold stretches steadily for 20–30 seconds without bouncing.",
                "Pair gentle mobility work with strength through full comfortable ranges.",
                "Even 5 minutes after dinner or sitting makes a noticeable long-term difference."
            ),
            safetyNote = "Do not force joints past their comfortable natural range."
        ),
        EducationGuide(
            id = "guide_posture",
            title = "Posture & Desk-Body Balance",
            category = "Posture",
            summary = "Your best posture is your next posture—frequent micro-breaks beat rigid sitting.",
            readMinutes = 3,
            keyPoints = listOf(
                "Stand up and roll shoulders back every 30–45 minutes of screen time.",
                "Balance pushing exercises (push-ups, bench) with pulling exercises (rows, face pulls, Y-W pulls).",
                "Keep phone/screen closer to eye level to reduce neck strain.",
                "Strengthening glutes and mid-back supports an effortless, relaxed upright stance."
            ),
            safetyNote = "If you have chronic back or neck numbness, seek evaluation from a physical therapist."
        ),
        EducationGuide(
            id = "guide_habits",
            title = "Building Sustainable Healthy Habits",
            category = "Lifestyle",
            summary = "Long-term wellbeing comes from small repeatable routines—never crash diets or extreme challenges.",
            readMinutes = 3,
            keyPoints = listOf(
                "Start small: 20 minutes of movement 3–4 days/week builds a stronger lifelong habit than burning out in 10 days.",
                "Add nutritious foods (fruits, dal, veggies, curd, water) instead of obsessing over strict restriction.",
                "Celebrate non-scale milestones: better mood, steadier energy, deeper sleep, and cleaner form.",
                "Spend brief daily time outdoors in daylight and stay socially connected."
            ),
            safetyNote = "Avoid restrictive starvation diets or extreme rapid weight-loss plans; nourish your body consistently."
        ),
        EducationGuide(
            id = "guide_youth_safety",
            title = "Safety Guide for Children & Teenagers",
            category = "Youth Safety",
            summary = "Age-appropriate fitness builds confidence, strong bones, coordination, and joyful lifelong habits.",
            readMinutes = 3,
            keyPoints = listOf(
                "Focus on play, bodyweight skill mastery, coordination, mobility, and aerobic fun—never maximal heavy lifts.",
                "Always train with proper adult/coach supervision when using gym equipment.",
                "Prioritize 8–10+ hours of sleep and colorful home-cooked meals to support healthy growth.",
                "Never use weight-loss pills, restrictive diets, or muscle-building supplements during growth years."
            ),
            safetyNote = "If you are under 18, Kinetix automatically flags bodyweight-first recommendations and hides supplement dosage advice."
        )
    )
}
