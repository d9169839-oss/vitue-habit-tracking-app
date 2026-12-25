package com.kryphralabs.virtue.habittracker.domain.model.program.catalog

/** One day of a plan as things to do: a plain name and a few short steps to tick off. */
data class ProgramSession(val title: String, val steps: List<String>)

/**
 * The words people see for every plan. Schedules already saved on phones and in the cloud keep their
 * original titles, so sessions are looked up by those titles and nothing stored has to change.
 */
object ProgramSessions {
    private const val TITLE_SEPARATOR = " • "

    private val restDay = ProgramSession(
        title = "Rest day",
        steps = emptyList()
    )

    /** Finds the session for a scheduled activity from its stored title, or null for unknown titles. */
    fun find(templateId: String, storedTitle: String, isRestDay: Boolean = false): ProgramSession? {
        if (isRestDay) return restDay
        return byTemplate[templateId]?.get(storedTitle.substringAfterLast(TITLE_SEPARATOR))
    }

    /** The sessions of a plan in the order they repeat. */
    fun forTemplate(templateId: String): List<ProgramSession> = byTemplate[templateId]?.values?.toList().orEmpty()

    fun summary(templateId: String): String? = summaries[templateId]

    private val summaries = mapOf(
        "home-strength-60" to "Build strength at home with short, steady sessions.",
        "weight-habits-90" to "Move more, eat well and keep your muscle.",
        "stamina-60" to "Walk, jog or ride your way to more energy.",
        "movement-30" to "Loosen stiff joints with gentle daily movement.",
        "fitness-wellness-60" to "Easy walks, stretches and better evenings.",
        "mindful-30" to "Simple ways to settle a busy mind.",
        "cbt-sleep-30" to "Small evening habits for better sleep.",
        "gratitude-30" to "Notice more of what is going well.",
        "dopamine-detox-30" to "Scroll less and choose where your attention goes.",
        "personal-development-30" to "Plan less, start sooner, finish more.",
        "grooming-30" to "Look and feel ready in a few minutes a day.",
        "skincare-30" to "A short morning and evening routine for your skin."
    )

    private fun sessions(vararg entries: Pair<String, ProgramSession>) = linkedMapOf(*entries)
    private fun day(title: String, vararg steps: String) = ProgramSession(title, steps.toList())

    private val byTemplate: Map<String, Map<String, ProgramSession>> = mapOf(
        "home-strength-60" to sessions(
            "Upper Body Push & Anterior Core" to day("Push day", "Warm up for 3 minutes", "Do 3 sets of push-ups", "Do 3 sets of overhead presses", "Hold a plank 3 times"),
            "Lower Body Quad & Glute Drive" to day("Leg day", "Warm up for 3 minutes", "Do 3 sets of squats", "Do 3 sets of split squats", "Stretch your thighs"),
            "Upper Body Pull & Scapular Density" to day("Pull day", "Warm up for 3 minutes", "Do 3 sets of rows", "Do 3 sets of reverse flys", "Stretch your upper back"),
            "Posterior Chain Hinge & Hamstrings" to day("Back of legs", "Warm up for 3 minutes", "Do 3 sets of glute bridges", "Do 3 sets of hip hinges", "Stretch your hamstrings"),
            "Full-Body Hypertrophy & Metabolic Pump" to day("Full body", "Warm up for 3 minutes", "Do squats, then push-ups", "Do rows, then lunges", "Repeat 3 times"),
            "Structural Symmetry & Unilateral Strength" to day("One side at a time", "Warm up for 3 minutes", "Do 3 single-arm row sets", "Do 3 single-leg bridge sets", "Balance on each leg")
        ),
        "weight-habits-90" to sessions(
            "Full-Body Muscle Retention & Protein Anchor" to day("Full body and protein", "Do 2 sets of push-ups", "Do 2 sets of squats", "Do 2 sets of rows", "Eat protein with your first meal"),
            "NEAT Step Surge & Core Stability" to day("Walk after a meal", "Walk for 20 minutes after eating", "Hold a side plank each side", "Do 2 sets of dead bugs"),
            "Lower Body Metabolic Resistance" to day("Leg circuit", "Do 10 lunges each side", "Do 10 slow squats", "Do 12 glute bridges", "Rest a minute, then repeat"),
            "Upper Body Density & Satiety Check-In" to day("Upper body and vegetables", "Do 3 sets of push-ups", "Do 3 sets of rows", "Fill half your plate with vegetables"),
            "Low-Impact Fat-Oxidation & Mobility Flow" to day("Easy walk and stretch", "Walk at a chatting pace", "Stretch the front of your hips", "Open your chest and upper back"),
            "Metabolic Reset & Sleep Recovery Audit" to day("Slow down and sleep", "Move gently for 10 minutes", "Pick tonight's bedtime", "Leave 8 hours for sleep")
        ),
        "stamina-60" to sessions(
            "Zone 2 Nasal Aerobic Base" to day("Easy pace", "Walk or ride at chatting pace", "Breathe through your nose", "Finish feeling you could do more"),
            "Aerobic Threshold Tempo Intervals" to day("Steady pushes", "Warm up for 5 minutes", "Go faster for 4 minutes", "Slow down for 2 minutes", "Repeat 3 times"),
            "Cardio-Respiratory Endurance & Cadence" to day("Find your rhythm", "Start slowly for 5 minutes", "Breathe in for 4 steps", "Breathe out for 4 steps", "Keep that rhythm"),
            "VO2 Max Conditioning Bouts" to day("Short bursts", "Warm up for 5 minutes", "Push for 90 seconds", "Recover for 2 minutes", "Repeat 4 times"),
            "Long Steady-State Vitality Session" to day("Long and easy", "Pick a route you like", "Keep a comfortable pace", "Drink some water after"),
            "Active Flush & Parasympathetic Cooldown" to day("Recovery walk", "Walk slowly for 10 minutes", "Breathe in for 4 seconds", "Breathe out for 8 seconds", "Repeat for 5 minutes")
        ),
        "movement-30" to sessions(
            "Cervical, Shoulder & Thoracic CARs" to day("Neck and shoulders", "Circle your neck slowly", "Roll your shoulders 10 times", "Twist your upper back each way"),
            "Hip Capsule, 90/90 & Ankle Dorsiflexion" to day("Hips and ankles", "Switch your hips side to side", "Hold a deep squat", "Push each knee toward a wall"),
            "Spinal Segmentation & Posterior Chain" to day("Loosen your back", "Do 10 cat-cows", "Stretch the front of your hips", "Reach for your toes gently"),
            "Single-Leg Balance & Proprioception" to day("Balance", "Stand on one leg barefoot", "Reach forward, side and back", "Lift your toes 15 times"),
            "Full-Body Fascial Unwinding Flow" to day("Whole-body flow", "Lunge and twist each side", "Shift side to side in a squat", "Stretch each side of your ribs"),
            "Deep Tissue Recovery & Vagal Reset" to day("Slow stretch", "Lie down and open your chest", "Hold each stretch for 90 seconds", "Breathe out longer than in")
        ),
        "fitness-wellness-60" to sessions(
            "Morning Sunlight Walk & Hydration Anchor" to day("Morning walk", "Drink a glass of water", "Step outside within an hour", "Walk for 10 minutes"),
            "Postural Decompression & Desk Reset" to day("Desk reset", "Stand up and open your chest", "Do 10 wall angels", "Walk briskly for 10 minutes"),
            "Conversational Stride & Nasal Breathing" to day("Easy walk", "Walk at an easy pace", "Breathe through your nose", "Notice three things around you"),
            "Lower-Body Circulation & Hip Unloading" to day("Wake up your legs", "Stand up and sit down 10 times", "Raise your heels 15 times", "Stretch the front of your hips"),
            "Core Bracing & Balance Foundations" to day("Core and balance", "Hold a bird-dog each side", "Do 10 glute bridges", "Stand heel to toe"),
            "Evening Wind-Down Stretch & Sleep Prep" to day("Evening stretch", "Dim the lights", "Stretch the backs of your legs", "Stretch your upper back")
        ),
        "mindful-30" to sessions(
            "Deep Reset Breathing & Vagal Braking" to day("Double breath in", "Sit somewhere comfortable", "Breathe in twice through your nose", "Breathe out slowly", "Repeat 5 times"),
            "5-4-3-2-1 Exteroceptive Sensory Anchor" to day("Five senses", "Name 5 things you see", "Name 4 things you feel", "Name 3 things you hear", "Take one slow breath"),
            "CBT 3-Column Thought Record & Distortion Audit" to day("Question a worry", "Write what happened", "Write what you fear", "Write what you know is true"),
            "ACT Cognitive Defusion ('Leaves on a Stream')" to day("Let a thought pass", "Pick one worry", "Say \"I notice the thought that…\"", "Picture it floating away"),
            "Progressive Muscle Relaxation (Jacobson PMR)" to day("Tense and release", "Tense your shoulders for 5 seconds", "Let go for 10 seconds", "Repeat with hands, stomach and legs"),
            "Scheduled Worry Window & Container Closure" to day("Worry time", "Set a timer for 5 minutes", "Write every worry down", "Circle one you can act on", "Close the notebook")
        ),
        "cbt-sleep-30" to sessions(
            "Morning Photon Anchor & Fixed Wake Time" to day("Same wake-up time", "Get up at your usual time", "Go outside within an hour", "Set tomorrow's alarm the same"),
            "Adenosine Protection & 10-Hour Caffeine Cutoff" to day("Earlier last coffee", "Pick your last coffee time", "Switch to water after that", "Skip the late nap"),
            "Constructive Worry & Open-Loop Brain Dump" to day("Empty your head", "Write tomorrow's top 3 tasks", "Write down anything on your mind", "Leave the paper outside the bedroom"),
            "Thermal Core-Drop & Lux Dimming Ritual" to day("Slow evening", "Dim the lights", "Take a warm shower", "Keep the bedroom cool"),
            "Stimulus Control & The 20-Minute Rule" to day("Bed is for sleep", "Charge your phone away from bed", "Put a paper book nearby", "If you can't sleep, get up"),
            "Cognitive Shuffling (Serial Diverse Imagining)" to day("Word game for sleep", "Pick a simple word", "Picture things for each letter", "Start again if your mind wanders")
        ),
        "gratitude-30" to sessions(
            "Seligman's 'Three Good Things' & Causal Analysis" to day("Three good things", "Write 3 good moments from today", "Note what made each one happen"),
            "Savoring Walk & Sensory Amplification" to day("Enjoy one thing", "Pick a drink, song or view", "Give it 5 quiet minutes", "Notice what you like about it"),
            "Micro-Appreciation Message (Relational Oxytocin)" to day("Say thank you", "Think of someone who helped", "Send them a short message", "Name one thing they did"),
            "Self-Compassion Break (Replacing the Inner Critic)" to day("Be a friend to yourself", "Think of a recent mistake", "Write what you'd tell a friend", "Read it back to yourself"),
            "Subtraction Visualization ('Mental Contrasting')" to day("Imagine it gone", "Pick an everyday comfort", "Imagine a day without it", "Enjoy that you have it"),
            "Silver-Lining & Coping Strength Audit" to day("What it taught you", "Pick a hard moment this week", "Write how you got through", "Name one strength you used")
        ),
        "dopamine-detox-30" to sessions(
            "First-Hour Fast from Cheap Dopamine" to day("Phone-free morning", "Leave your phone where it is", "Do one thing without it", "Wait 45 minutes before any feed"),
            "The 'One-Sec' Breath Friction Pause" to day("One breath first", "Stop before opening an app", "Take one slow breath", "Ask what you came for"),
            "90-Second Urge Surfing (Marlatt MBRP)" to day("Wait out the urge", "Notice when you want to scroll", "Set a 90-second timer", "Watch the feeling pass"),
            "Grayscale & Environmental Friction Audit" to day("Make scrolling harder", "Move one app off your home screen", "Log out of one feed", "Turn your screen gray tonight"),
            "Unstimulated Boredom Tolerance Walk" to day("A quiet walk", "Leave your headphones at home", "Walk for 10 minutes", "Let your mind wander"),
            "Effort-Before-Reward Dopamine Pairing" to day("Effort first", "Choose tonight's treat", "Finish one real task first", "Enjoy the treat without guilt")
        ),
        "personal-development-30" to sessions(
            "Implementation Intentions (If-Then Planning)" to day("Plan when and where", "Pick today's one priority", "Choose a time and place", "Write the first small step"),
            "The 5-Minute Friction-Breaker Sprint" to day("Just five minutes", "Pick a task you're avoiding", "Set a timer for 5 minutes", "Stop or keep going"),
            "Single-Tasking & Attention Residue Audit" to day("One thing at a time", "Close every extra tab", "Put your phone in another room", "Work on one task only"),
            "Eisenhower Triage & Boundary Setting" to day("Choose what matters", "List today's tasks", "Circle the two that matter", "Say no to one thing"),
            "Identity-Based Habit Reinforcement" to day("Keep one promise", "Make one small promise", "Keep it today", "Write down that you did"),
            "Shutdown Ritual & Zeigarnik Loop Closure" to day("End the day well", "Look at what you finished", "Write tomorrow's first step", "Close your work for today")
        ),
        "grooming-30" to sessions(
            "Oral Microbiome & Morning Freshness Protocol" to day("Fresh start", "Brush for 2 minutes", "Floss", "Rinse your face"),
            "Evening Wardrobe & EDC Staging" to day("Ready for tomorrow", "Lay out your clothes", "Put your shoes by the door", "Pack your bag"),
            "Hair, Facial Hair & Edge Maintenance" to day("Hair check", "Comb or style your hair", "Tidy your brows or beard", "Check your neckline"),
            "Hands, Nails & Detail Grooming Check" to day("Hands and nails", "Trim your nails", "Clean under them", "Use hand cream"),
            "Posture, Footwear & Fabric Refresh" to day("Clothes and shoes", "Wipe your shoes", "Hang up or steam one item", "Stand tall for a minute"),
            "Bathroom Counter Reset & Tool Sanitization" to day("Clean counter", "Rinse your razor and brushes", "Wipe the sink and mirror", "Refill what's running out")
        ),
        "skincare-30" to sessions(
            "AM Two-Finger Broad-Spectrum SPF Shield" to day("Morning sunscreen", "Rinse with lukewarm water", "Put on a light moisturizer", "Apply sunscreen to face and neck"),
            "PM 60-Second Gentle Emulsifying Cleanse" to day("Evening cleanse", "Massage cleanser for 60 seconds", "Rinse with lukewarm water", "Pat your face dry"),
            "Transepidermal Water Loss (TEWL) Lock-In" to day("Moisturize right away", "Wash your face", "Pat it almost dry", "Moisturize within a minute"),
            "Pillowcase & Touch-Hygiene Reset" to day("Clean what touches your face", "Change your pillowcase", "Wipe your phone screen", "Keep your hands off your face"),
            "Skin Barrier Reactivity & Hydration Audit" to day("Check your skin", "Look at your skin in daylight", "If it's sore, skip exfoliating", "Use a gentle moisturizer"),
            "Lip, Neck & Periorbital Barrier Care" to day("Lips and neck", "Moisturize down your neck", "Pat a little around your eyes", "Put on lip balm")
        )
    )
}
