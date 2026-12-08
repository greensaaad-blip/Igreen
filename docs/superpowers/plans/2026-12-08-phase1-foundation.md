# Igreen Phase 1 (Foundation) Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** An installable Android APK with placement test, graded lessons (listen, repeat, answer by voice), the technical glossary, spaced review, and the content for the first two levels, all offline and free.

**Architecture:** Two Gradle modules. `core` is pure Kotlin/JVM (content model, answer matching, placement, level gating, spaced review) and is fully unit-tested locally. `app` is the Android UI (Jetpack Compose, Room, sherpa-onnx speech) and depends on `core`; it is built and checked by GitHub Actions, because this container has no Android SDK. Lesson content ships as JSON in `app/src/main/assets/content/`, and `core` tests read the same files.

**Tech Stack:** Kotlin, Jetpack Compose (Material 3), Room, kotlinx.serialization, sherpa-onnx Android AAR (offline speech-to-text and text-to-speech), JUnit 5, GitHub Actions.

**Spec:** `docs/superpowers/specs/2026-12-08-igreen-design.md`

## Global Constraints

- Android only. `minSdk = 26`, `targetSdk = 35`, `compileSdk = 35`. Package `app.igreen`.
- No dependency on Google Play Services, Firebase, or any Google ML Kit artifact. CI fails the build if one appears (Task 1).
- Fully offline after the one-time model download. No analytics, no network calls except the model download.
- No paid services.
- UI copy in formal Arabic, right to left. No long dashes in any text. Learned content in English.
- Reference device: Honor X9c.
- Signing keys and any secrets never enter the repo.
- Commit trailer on every commit:
  `Co-Authored-By: Claude Opus 5.5 <noreply@anthropic.com>`
  `Claude-Session: https://claude.ai/code/session_016fK6E7yRa2GRi8EF1VyuWt`
- Push only to branch `ccr-e1ae88c6-qta3ey`.

## Review Focus

1. **Speech recognizer returns empty or garbage** (silence, noise, heavy accent): no crash; the attempt counts; the screen says «لم أسمعك جيداً، حاول مرة أخرى». Test in Task 3 and Task 6.
2. **Numbers spoken as words vs digits** ("two tons" vs "2 tons", "fifteen percent" vs "15%"): treated as equal. Test in Task 3.
3. **Microphone permission denied:** the lesson continues with the typing fallback instead of blocking. Covered in Task 10 step.
4. **First run with no internet or an interrupted model download:** a clear message, resume on retry, and text-only lessons still open. Test in Task 9 (checksum/partial file logic in core-free helper) and manual check.
5. **App killed mid-lesson:** progress and attempt counts survive (written to Room after each item, not at lesson end). Covered in Task 8 test.

---

### Task 1: Project scaffold, CI, and dependency guard

**Files:**
- Create: `settings.gradle.kts`, `build.gradle.kts`, `gradle.properties`, `gradle/libs.versions.toml`, Gradle wrapper files
- Create: `core/build.gradle.kts`, `core/src/main/kotlin/app/igreen/core/Version.kt`, `core/src/test/kotlin/app/igreen/core/VersionTest.kt`
- Create: `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `app/src/main/kotlin/app/igreen/MainActivity.kt`, `app/src/main/kotlin/app/igreen/ui/theme/Theme.kt`, `app/src/main/res/values/strings.xml`
- Create: `.github/workflows/ci.yml`, `.gitignore`, `README.md`

**Interfaces:**
- Produces: module `:core` (JVM, Kotlin), module `:app` (Android) depending on `:core`; `IgreenTheme { }` composable; CI job names `core-tests` and `android-build`.

- [ ] **Step 1:** Write `VersionTest`: `assertEquals("0.1.0", Version.NAME)`.
- [ ] **Step 2:** Run `gradle :core:test` locally. Expected: FAIL (Version missing).
- [ ] **Step 3:** Add `object Version { const val NAME = "0.1.0" }`. Configure `:core` with JUnit 5.
- [ ] **Step 4:** Run `gradle :core:test`. Expected: PASS.
- [ ] **Step 5:** Android app shell: `MainActivity` with `IgreenTheme`, layout direction forced RTL, a Scaffold with bottom navigation of three tabs: «الدروس», «القاموس», «المراجعة» (empty placeholder screens). App name in `strings.xml`: «آي جرين».
- [ ] **Step 6:** `ci.yml` on push and pull_request: job `core-tests` runs `./gradlew :core:test`; job `android-build` sets up JDK 17 and Android SDK, runs `./gradlew :app:assembleDebug`, uploads the APK as an artifact, then runs `./gradlew :app:dependencies --configuration releaseRuntimeClasspath` and fails if the output matches `com.google.android.gms|com.google.firebase|com.google.mlkit`.
- [ ] **Step 7:** Commit and push. Expected: both CI jobs green; debug APK artifact present.

### Task 2: Content model and loader

**Files:**
- Create: `core/src/main/kotlin/app/igreen/core/content/Model.kt`, `core/src/main/kotlin/app/igreen/core/content/ContentLoader.kt`
- Test: `core/src/test/kotlin/app/igreen/core/content/ContentLoaderTest.kt`

**Interfaces:**
- Produces (all `@Serializable`):
  - `data class Term(val id: String, val en: String, val ar: String, val example: String, val exampleAr: String)`
  - `data class Phrase(val id: String, val en: String, val ar: String, val situation: String)`
  - `data class Turn(val supplier: String, val cueAr: String, val accepted: List<String>, val keywords: List<List<String>>, val hints: List<String>)`. `keywords` is a list of groups; each group is a list of synonyms, and every group must be covered. `hints` is ordered from strongest to weakest.
  - `data class Dialogue(val id: String, val titleAr: String, val long: Boolean, val turns: List<Turn>)`
  - `data class Level(val number: Int, val id: String, val titleAr: String, val terms: List<Term>, val phrases: List<Phrase>, val dialogues: List<Dialogue>)`
  - `object ContentLoader { fun parseLevel(json: String): Level }` (throws `ContentException` with the field path on bad input)

- [ ] **Step 1:** Tests: `parses_minimal_level` (one of each type, fields round-trip); `rejects_turn_without_accepted_answers` (expects `ContentException` whose message contains `turns[0].accepted`); `rejects_duplicate_ids_within_level`.
- [ ] **Step 2:** Run `gradle :core:test`. Expected: FAIL.
- [ ] **Step 3:** Implement with kotlinx.serialization (`ignoreUnknownKeys = false`), then a validation pass for the rules above.
- [ ] **Step 4:** Run. Expected: PASS.
- [ ] **Step 5:** Commit.

### Task 3: Answer matcher

**Files:**
- Create: `core/src/main/kotlin/app/igreen/core/match/Normalizer.kt`, `core/src/main/kotlin/app/igreen/core/match/AnswerMatcher.kt`
- Test: `core/src/test/kotlin/app/igreen/core/match/AnswerMatcherTest.kt`

**Interfaces:**
- Produces:
  - `object Normalizer { fun normalize(text: String): List<String> }` lowercases, strips punctuation, expands contractions (`i'm` to `i am`, `don't` to `do not`), converts number words 0 to 9999 to digits, maps `percent` and `%` to `percent`.
  - `enum class Verdict { GOOD, CLOSE, WRONG, EMPTY }`
  - `data class MatchResult(val verdict: Verdict, val score: Double, val missingGroups: List<Int>)`
  - `object AnswerMatcher { fun match(heard: String, turn: Turn): MatchResult }`

Rule: `EMPTY` when the normalized input has no words. Otherwise `score = 0.6 * keywordCoverage + 0.4 * bestSimilarity`, where `keywordCoverage` is the fraction of keyword groups with at least one synonym present (a synonym may be several words and must appear as a contiguous sequence), and `bestSimilarity` is `1 - wordLevenshtein / max(len)` against the closest accepted answer. `GOOD` when every group is covered and `score >= 0.75`; `CLOSE` when `score >= 0.5`; else `WRONG`.

- [ ] **Step 1:** Tests, using a turn with accepted `["I need two tons", "We need 2 tons please"]` and keyword groups `[["need","want","would like"],["2"],["tons","ton"]]`:
  - `"I need 2 tons."` gives `GOOD`
  - `"we would like two ton"` gives `GOOD`
  - `"I need tons"` gives not `GOOD`, and `missingGroups == [1]`
  - `""` and `"   "` give `EMPTY`
  - `"hello how are you"` gives `WRONG`
  - Normalizer: `"I'm fifteen percent"` gives `["i","am","15","percent"]`; `"two thousand five hundred"` gives `["2500"]`
- [ ] **Step 2:** Run. Expected: FAIL.
- [ ] **Step 3:** Implement.
- [ ] **Step 4:** Run. Expected: PASS.
- [ ] **Step 5:** Commit.

### Task 4: Spaced review scheduler (SM-2)

**Files:**
- Create: `core/src/main/kotlin/app/igreen/core/review/Scheduler.kt`
- Test: `core/src/test/kotlin/app/igreen/core/review/SchedulerTest.kt`

**Interfaces:**
- Produces: `data class Card(val itemId: String, val ease: Double = 2.5, val intervalDays: Int = 0, val reps: Int = 0, val dueEpochDay: Long)`; `object Scheduler { fun review(card: Card, quality: Int, todayEpochDay: Long): Card }` where quality is 0 to 5.

- [ ] **Step 1:** Tests: new card with quality 5 gives interval 1, then 6, then `round(6 * ease)`; quality below 3 resets `reps` to 0 and interval to 1; ease never drops below 1.3; `dueEpochDay == today + intervalDays`.
- [ ] **Step 2:** Run. Expected: FAIL.
- [ ] **Step 3:** Implement standard SM-2.
- [ ] **Step 4:** Run. Expected: PASS.
- [ ] **Step 5:** Commit.

### Task 5: Placement test and difficulty

**Files:**
- Create: `core/src/main/kotlin/app/igreen/core/placement/Placement.kt`
- Test: `core/src/test/kotlin/app/igreen/core/placement/PlacementTest.kt`

**Interfaces:**
- Produces:
  - `enum class Tier { SUPPORTED, STANDARD, CHALLENGE }`. `SUPPORTED` shows all hints and speaks at 0.8 speed; `STANDARD` shows the weakest hint only and speaks at 0.9; `CHALLENGE` shows no hints and speaks at 1.0.
  - `data class PlacementItem(val id: String, val kind: String /* "listen" | "speak" | "meaning" */, val turn: Turn)`
  - `data class PlacementResult(val tier: Tier, val skipBasics: Boolean)`
  - `object Placement { fun evaluate(results: List<Verdict>): PlacementResult }`

Rule: points are GOOD 2, CLOSE 1, other 0, over 12 items (max 24). `< 10` gives SUPPORTED, `10..17` gives STANDARD, `>= 18` gives CHALLENGE. `skipBasics` is true only when the first 4 items (basics) are all GOOD. The result never skips any level other than level 1.

- [ ] **Step 1:** Tests for the three tier boundaries (9, 10, 17, 18 points) and for `skipBasics` true and false.
- [ ] **Step 2:** Run. Expected: FAIL.
- [ ] **Step 3:** Implement.
- [ ] **Step 4:** Run. Expected: PASS.
- [ ] **Step 5:** Commit.

### Task 6: Level gate and attempt rules

**Files:**
- Create: `core/src/main/kotlin/app/igreen/core/progress/Gate.kt`
- Test: `core/src/test/kotlin/app/igreen/core/progress/GateTest.kt`

**Interfaces:**
- Produces:
  - `data class LevelState(val number: Int, val longDialoguePassed: Boolean, val manuallyUnlocked: Boolean)`
  - `object Gate { fun isUnlocked(number: Int, states: List<LevelState>, skipBasics: Boolean): Boolean; fun offerTyping(failedAttempts: Int): Boolean }`

Rules: level 1 is always unlocked. Level N > 1 is unlocked when level N-1 has `longDialoguePassed` or `manuallyUnlocked`, or when N is 2 and `skipBasics`. `offerTyping` is true from 3 failed attempts on the same turn (EMPTY counts as failed).

- [ ] **Step 1:** Tests for each rule, including that a manual unlock of level 3 does not unlock level 5.
- [ ] **Step 2:** Run. Expected: FAIL.
- [ ] **Step 3:** Implement.
- [ ] **Step 4:** Run. Expected: PASS.
- [ ] **Step 5:** Commit.

### Task 7: Content for levels 1 and 2, glossary, and placement items

**Files:**
- Create: `app/src/main/assets/content/level1.json` (Basics: greetings, introducing yourself and the company, numbers, dates, currencies, units)
- Create: `app/src/main/assets/content/level2.json` (Product inquiry: active ingredient, concentration, formulation types EC, WP, SC, WG, SL, packaging, usage)
- Create: `app/src/main/assets/content/placement.json` (12 items: 4 basics, 8 spread over levels 2 to 5)
- Test: `core/src/test/kotlin/app/igreen/core/content/ShippedContentTest.kt`

**Interfaces:**
- Consumes: `ContentLoader.parseLevel`, `AnswerMatcher.match`.

- [ ] **Step 1:** Test reads each file from `../app/src/main/assets/content/` and asserts: parses; per level at least 20 terms, 30 phrases, 3 short dialogues and 1 long dialogue (long has at least 8 turns); every turn has at least 2 accepted answers and at least 1 keyword group; every turn has 3 hints; **every accepted answer matches its own turn as GOOD**; no text contains the characters `—` or `–`; every `ar`, `titleAr`, `cueAr` contains Arabic letters.
- [ ] **Step 2:** Run. Expected: FAIL (files missing).
- [ ] **Step 3:** Write the content. English must be what traders actually say on calls and visits (for example "Could you send me the COA for this batch?", "What's your best price for a full container?"), not textbook sentences. Arabic explanations in formal Arabic. Supplier lines use a neutral international English.
- [ ] **Step 4:** Run. Expected: PASS.
- [ ] **Step 5:** Commit.

### Task 8: Local storage (Room)

**Files:**
- Create: `app/src/main/kotlin/app/igreen/data/` : `IgreenDb.kt`, `Entities.kt`, `Daos.kt`, `ProgressRepository.kt`, `ContentRepository.kt`
- Test: `app/src/test/kotlin/app/igreen/data/ProgressRepositoryTest.kt` (Robolectric, in-memory Room)

**Interfaces:**
- Consumes: `Card`, `LevelState`, `PlacementResult`, `ContentLoader`.
- Produces:
  - `class ContentRepository(assets: AssetManager) { fun level(n: Int): Level; fun levelCount(): Int; fun placementItems(): List<PlacementItem> }`
  - `class ProgressRepository(db: IgreenDb)` with `suspend fun savePlacement(r: PlacementResult)`, `fun placement(): Flow<PlacementResult?>`, `suspend fun markItemDone(levelId: String, itemId: String)`, `suspend fun recordAttempt(turnKey: String, verdict: Verdict): Int` (returns failed attempts so far), `suspend fun resetAttempts(turnKey: String)`, `suspend fun passLongDialogue(level: Int)`, `suspend fun manualUnlock(level: Int)`, `fun levelStates(): Flow<List<LevelState>>`, `suspend fun upsertCard(c: Card)`, `suspend fun dueCards(today: Long): List<Card>`

- [ ] **Step 1:** Tests: `markItemDone` then a new repository on the same db sees it (survives restart); `recordAttempt` with WRONG three times returns 3; a GOOD after `resetAttempts` returns 0; `dueCards` returns only cards with `dueEpochDay <= today`.
- [ ] **Step 2:** Run in CI (`./gradlew :app:testDebugUnitTest`, add to the `android-build` job). Expected: FAIL.
- [ ] **Step 3:** Implement entities `PlacementRow`, `ItemDoneRow(levelId, itemId)`, `AttemptRow(turnKey, failed)`, `LevelRow(number, longPassed, manual)`, `CardRow` mirroring `Card`.
- [ ] **Step 4:** Run in CI. Expected: PASS.
- [ ] **Step 5:** Commit.

### Task 9: Offline speech (sherpa-onnx) and model download

**Files:**
- Create: `app/src/main/kotlin/app/igreen/speech/` : `Speaker.kt`, `Listener.kt`, `SherpaSpeaker.kt`, `SherpaListener.kt`, `ModelStore.kt`
- Create: `core/src/main/kotlin/app/igreen/core/download/DownloadPlan.kt`
- Test: `core/src/test/kotlin/app/igreen/core/download/DownloadPlanTest.kt`

**Interfaces:**
- Produces:
  - `interface Speaker { suspend fun say(text: String, speed: Float) }`
  - `interface Listener { suspend fun listenOnce(maxSeconds: Int = 8): String }` (returns `""` on silence)
  - `data class ModelFile(val name: String, val url: String, val sha256: String, val bytes: Long)`
  - `object DownloadPlan { fun next(files: List<ModelFile>, local: Map<String, Long>, verified: Set<String>): List<ModelFile> }` returns files still to fetch; a file whose local size is below `bytes` resumes; a file at full size but not in `verified` is re-fetched.
  - `class ModelStore(context)` with `fun state(): Flow<ModelState>` where `ModelState` is `Ready | Downloading(percent) | Failed(messageAr) | Missing`.

Choice left to the implementer, within limits: an English streaming speech-to-text model and one English voice from the sherpa-onnx model releases, together at most about 150 MB, chosen for speed on the reference device. Record the chosen file names, URLs, sizes and sha256 in `ModelStore`. The sherpa-onnx AAR comes from its GitHub releases (Apache 2.0) and is vendored via a Gradle download task, not committed.

- [ ] **Step 1:** `DownloadPlanTest`: nothing local gives all files; partial file is returned for resume; complete and verified gives empty list; complete but unverified gives that file.
- [ ] **Step 2:** Run. Expected: FAIL.
- [ ] **Step 3:** Implement `DownloadPlan`, then `ModelStore` (HTTP Range resume, sha256 check), `SherpaSpeaker`, `SherpaListener`.
- [ ] **Step 4:** `gradle :core:test` PASS; CI `android-build` green.
- [ ] **Step 5:** First-run screen: «تجهيز البرنامج لأول مرة» with size and a progress bar; on failure «تعذر التنزيل. تأكد من الاتصال بالإنترنت ثم اضغط إعادة المحاولة.»; a «تخطي الآن» button that opens lessons in text-only mode.
- [ ] **Step 6:** Commit.

### Task 10: Screens

**Files:**
- Create under `app/src/main/kotlin/app/igreen/ui/`: `levels/LevelsScreen.kt`, `placement/PlacementScreen.kt`, `lesson/LessonScreen.kt`, `lesson/DialogueScreen.kt`, `glossary/GlossaryScreen.kt`, `review/ReviewScreen.kt`, `settings/SettingsScreen.kt`, matching `*ViewModel.kt` files, `Nav.kt`

**Interfaces:**
- Consumes: everything above.

Behaviour:
- **First launch:** model download (Task 9), then placement (12 items, «اختبار تحديد المستوى، حوالي 5 دقائق»), then the levels list.
- **Levels list:** the 8 situation titles; locked levels show a lock and «أكمل المحادثة الطويلة في المستوى السابق»; levels 3 to 8 show «قريباً» in this phase.
- **Lesson:** terms and phrases one at a time: play (Speaker), «كرر» records (Listener) and shows the words heard and a verdict; done items are saved immediately.
- **Dialogue:** supplier line plays and shows in English; the Arabic cue shows; hints per tier; mic button; verdict GOOD moves on, CLOSE shows the missing part, WRONG/EMPTY shows «لم أسمعك جيداً، حاول مرة أخرى» for EMPTY or the closest accepted answer for WRONG. After 3 failed attempts a «اكتب بدلاً من الكلام» text field appears. Passing all turns of the long dialogue calls `passLongDialogue`.
- **Microphone permission denied:** show the typing field straight away and a note «يمكنك السماح بالميكروفون من الإعدادات».
- **Glossary:** search by English or Arabic, play pronunciation.
- **Review:** due cards; play, show meaning after tap, self-rate «صعب» (2), «جيد» (4), «سهل» (5).
- **Settings:** re-run placement, manual unlock of the next level with a confirmation, speech speed override.

- [ ] **Step 1:** Implement screens and navigation.
- [ ] **Step 2:** CI green; install the debug APK on the Honor X9c and walk: first run, placement, one lesson, one dialogue with a wrong answer three times, glossary search, review, kill the app mid-lesson and reopen.
- [ ] **Step 3:** Commit.

### Task 11: Signed release APK

**Files:**
- Create: `.github/workflows/release.yml`
- Modify: `app/build.gradle.kts` (release signing from env vars)

- [ ] **Step 1:** On tag `v*`, build `assembleRelease` signed with `IGREEN_KEYSTORE_B64`, `IGREEN_KEYSTORE_PASS`, `IGREEN_KEY_ALIAS`, `IGREEN_KEY_PASS` from repository secrets, and attach `igreen-<version>.apk` to a GitHub Release. The owner creates the keystore and secrets; instructions go in `README.md`, never the key.
- [ ] **Step 2:** Tag `v0.1.0` after owner approval. Expected: release with the APK.
- [ ] **Step 3:** Commit.
