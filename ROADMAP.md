# Little Scholar 2.0 — Implementation Roadmap

Repository: https://github.com/mdoewilliam28-maker/Little-scholar

## Product direction

Build an offline-first, child-friendly learning platform for the Tanzanian primary-school context. Preserve current lessons, timetable, games, rewards, progress and settings while introducing a reliable expandable practice engine, adaptive learning and the additional features below.

## Product decisions
- Question generation: template-based generation plus optional AI-generated questions.
- Difficulty: adaptive per learner and per topic.
- Offline-first: core lessons, template questions, progress, revision and downloaded content work without internet.
- AI is optional: when unavailable, the app falls back to validated local content and templates.
- Child safety and privacy: no public chat, public learner profiles or unsupervised social features. AI tutor responses must be age-appropriate and curriculum-grounded. Never embed AI provider secrets in the APK.
- Curriculum: map content to the current Tanzania Institute of Education syllabus and verify assessment alignment before describing question sets as comprehensive or official.

## Priority order and phases

### Phase 0 — Stabilise and protect the existing app
1. Retain the current working baseline and preserve the application ID and launcher icon.
2. Add unit tests for scoring, persistence, question validation and adaptive difficulty.
3. Refactor the large MainActivity.kt into feature, data, domain/engine and UI packages without changing behaviour.
4. Migrate structured learning data from ad-hoc preferences into Room; retain simple preferences in DataStore or SharedPreferences as appropriate.
5. Add schema versioning and safe migrations so existing learner progress is not lost.
**Exit criteria:** current screens work; existing learner records survive an upgrade; tests pass.

### Phase 1 — Endless Practice Engine (highest priority)
1. Define typed models for subjects, topics, learning objectives, questions, choices, explanations, difficulty, source and validation status.
2. Build deterministic template generators for arithmetic, grammar, vocabulary, science classification and other mapped topics.
3. Add validation for answer correctness, unambiguous wording, plausible distractors, bounds, duplicate detection and topic/difficulty tagging.
4. Build a session engine that selects unseen or due-for-revision questions and tracks attempts.
5. Implement adaptive difficulty independently for each topic, using accuracy, recent attempts and hints; avoid changing difficulty on tiny samples.
6. Add Mistake Notebook, spaced revision and Daily Knowledge Challenge.
7. Make template generation work fully offline.
**Exit criteria:** sessions produce fresh valid variations; progress persists; offline practice and adaptive topic levels work.

### Phase 2 — Core learning experience
1. Build Infinite Practice with subject/topic selection, difficulty indicator, feedback and explanations.
2. Expand the question bank in curriculum-mapped batches; label original practice content clearly.
3. Add Examination Centre with timed practice, marking, review and saved results.
4. Improve Flashcards, Writing Studio, Vocabulary Builder and Reading Academy.
5. Add Smart Study Planner and Learning Calendar based on mastery and learner-selected goals.
**Exit criteria:** supported topics have reviewed learning objectives and meaningful practice; exams and revision use the shared validated question engine.

### Phase 3 — AI Personal Tutor and AI question generation
1. Create a secure server-side AI gateway; the Android client must never contain provider API keys.
2. Send only the minimum necessary topic/question context; do not send learner names or unnecessary personal data.
3. Constrain AI output to a typed schema and validate it before display.
4. Tutor flow: learner asks a learning question, tutor explains in age-appropriate steps, checks understanding and offers hints rather than simply giving away homework answers.
5. Generate topic-specific questions and explanations, then validate, deduplicate and tag them before adding them to a reviewable question pool.
6. Add rate limits, cost controls, timeout handling, safe template fallback and a clear offline state.
7. Add adult controls for enabling AI features.
**Exit criteria:** AI features use a protected backend, fail safely and never block offline learning.

### Phase 4 — Scholar Mascot and motivation
1. Create an original, lightweight mascot with a small set of expressions and animations.
2. Use it for onboarding, hints, encouragement, lesson introductions and achievement celebrations.
3. Respect reduced-motion settings and provide a quiet/minimal mode.
4. Keep rewards focused on learning progress rather than pressure, streak anxiety or excessive screen time.
**Exit criteria:** mascot assets are consistent, lightweight and optional; app remains usable without animation.

### Phase 5 — Quiz Arena
1. Add solo timed challenges, subject rounds, personal-best challenges and daily tournaments against a local target score.
2. Use the shared question engine and validated question pool.
3. Add accessible timers, pause rules and review after each round.
4. Defer real-time multiplayer and public leaderboards until privacy, moderation and account security are designed.
**Exit criteria:** arena works offline in solo mode and results are recorded in learner progress.

### Phase 6 — Virtual Laboratory and Explore Tanzania
1. Build safe guided simulations for selected science concepts such as states of matter, simple circuits and plant growth; label them clearly as simulations.
2. Never ask learners to perform hazardous experiments or handle dangerous materials.
3. Create curated, curriculum-reviewed learning cards and interactive maps for Tanzanian regions, physical geography, heritage, history and environment.
4. Cache text and lightweight diagrams for offline access; record sources and review dates for factual content.
**Exit criteria:** simulations are safe and educational; Tanzania content is checked against reliable sources and usable offline after download.

### Phase 7 — Scan and Solve
1. Add camera/gallery input with explicit user action and clear permission explanations.
2. Use on-device or privacy-reviewed OCR to extract a question; let the learner correct recognition errors.
3. Initially support printed mathematics text and clearly defined problem formats; expand after accuracy testing.
4. Provide guided steps and concept explanations, not just final answers.
5. Process images on-device where possible; do not retain or upload images by default. Disclose and obtain appropriate consent for any server processing.
**Exit criteria:** scanned text is editable before solving; uncertain OCR is flagged; privacy controls are tested.

### Phase 8 — Scholar Passport and Parent PDF Reports
1. Create a private local record of completed topics, milestones, badges and earned certificates.
2. Certificates describe genuine app milestones and must not imply official school or NECTA accreditation.
3. Generate PDF reports locally with selected date range, topics studied, practice attempts, accuracy, strengths and revision suggestions.
4. Let an adult preview and explicitly share/export reports; do not expose learner data by default.
5. Provide English and Kiswahili report options where translations are reviewed.
**Exit criteria:** passport and reports use stored results, export reliably and disclose no unnecessary personal data.

### Phase 9 — Quality, accessibility and release
1. Test Android 7+ compatibility and specifically Android 12 on the target device class.
2. Test offline behaviour, low-memory devices, interrupted downloads and database migrations.
3. Add scalable text, readable contrast, TalkBack labels, suitable touch targets and reduced motion.
4. Add crash reporting only with appropriate privacy controls and adult consent where required.
5. Run regression tests across lessons, timetable, games, rewards, settings and progress.
6. Produce a signed release build separately from the debug APK; verify package, version, icon and install/upgrade behaviour.

## Suggested technical modules
- data/: Room entities, DAOs, migrations, repositories and content sources.
- domain/: learner progress, mastery, study planning and scoring rules.
- engine/: template generation, validation, deduplication, adaptive difficulty and spaced revision.
- features/practice/, features/tutor/, features/arena/, features/lab/, features/explore/, features/scan/, features/passport/, features/reports/.
- ui/: shared Compose components, navigation, theme and accessibility helpers.
- A separate secure backend for AI requests; no secrets in Android source or build artifacts.

## Delivery strategy
Ship in small, verifiable milestones. Each milestone should have tests and a successful debug APK before the next major feature is merged. The first release milestone is Phases 0–2; AI and the additional experience features follow in the priority order above. Do not label the app curriculum-complete until the topic map and question bank have been independently reviewed.

## Acceptance checklist
- Existing app features and stored progress are preserved.
- Offline template questions are expandable and varied.
- Adaptive difficulty is per topic and explainable.
- AI services are optional, protected and validated.
- All new features have loading, empty, error and offline states.
- Child privacy, safe content, accessibility and data export are tested.
- Every APK is built from the exact committed source revision and install-verified.