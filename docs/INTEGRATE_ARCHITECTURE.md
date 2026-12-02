# INTEGRATE Architecture & Verification Reference

INTEGRATE is an offline-first Android calculus and mathematics learning environment built with Kotlin, Jetpack Compose, Material 3, Room, DataStore, and a custom symbolic/numerical computation engine.

## Module Structure (`app/src/main/java/com/example/integrate/`)

- **`core/math/`**: Recursive-descent expression parser (`MathParser`), algebraic simplifier (`MathSimplifier`), step-by-step symbolic differentiation (`SymbolicDifferentiator`), elementary antiderivative engine (`SymbolicIntegrator`), numerical integration/limits/roots (`NumericalCalculus`), and domain-aware equivalence checker (`EquivalenceChecker`).
- **`core/latex/`**: Native Compose LaTeX tokenizer (`LatexParser`) and renderer (`MathText` / `MathDisplayCard` / `MathRichText`) supporting `\frac`, `\sqrt`, `\int`, `\sum`, `\lim`, superscripts, subscripts, Greek letters, and calculus symbols without WebView overhead.
- **`core/handwriting/`**: Ink canvas (`MathHandwritingWorkspace`) with stroke serialization and `LocalGeometricStrokeRecognizer` (an experimental local geometric stroke classifier for basic digits/operators/superscripts with explicit manual correction fallback).
- **`core/graph/`**: Interactive pan/zoom 2D plotter (`InteractiveGraph2DCanvas`) supporting tangent lines, secant lines, Riemann rectangles, Taylor overlays, and vector/complex field visualizer (`VectorAndComplexCanvas`), plus a real-time shaded 3D `z = f(x, y)` painter's-algorithm surface renderer (`Surface3DCanvas`).
- **`domain/curriculum/`**: 4-level pedagogical curriculum (L1 Intuitive -> L2 Visual -> L3 Formal -> L4 Rigor & Proofs) across Strands A (Foundations) through I (Complex Analysis).
- **`domain/evaluation/` & `domain/exercise/`**: Symbolic/numerical answer checker (`AnswerEvaluator`) detecting equivalent notation, sign flips, missing `+ C`, constant scale mismatches, and line-by-line derivation breaks, paired with parametric exercise generation (`ExerciseGenerator`).
- **`core/database/` & `core/datastore/` & `domain/mastery/`**: Local Room persistence (`TopicMasteryEntity`, `ExerciseAttemptEntity`, `NotebookEntryEntity`, `TutorMessageEntity`), DataStore preferences, and weighted adaptive mastery computation (`MasteryCalculator`).
- **`core/ai/`**: `HybridAiTutorRepository` combining deterministic offline symbolic solving (`OfflineSymbolicTutorEngine`) across 8 tutoring modes with an optional user-configured OpenAI-compatible HTTP endpoint when Local-Only Mode is disabled.
- **`feature/`**: `HomeScreen`, `CurriculumScreen`, `LessonScreen`, `PracticeScreen`, `LabScreen`, `NotebookScreen`, `TutorScreen`, `ProgressScreen`, and `SettingsScreen`, coordinated by `IntegrateApp` (bottom `NavigationBar` on phones, `NavigationRail` on >= 600dp tablets/landscape).

## Feature Status Classification

| Component | Status | Notes |
| --- | --- | --- |
| Symbolic Differentiation & AST Simplifier | Implemented & Unit Tested | Covers sum, product, quotient, chain, trig, inverse trig, hyperbolic, exp, log, power rules |
| Symbolic Integration (Elementary) & Simpson / Riemann / Newton | Implemented & Unit Tested | Elementary closed forms + arbitrary numerical verification |
| Domain-Aware Equivalence & Multi-Line Step Checker | Implemented & Unit Tested | Detects missing `+ C`, sign flips, constant factors, domain mismatch |
| 4-Level Curriculum (Strands A–I) & Interactive 2D/3D Labs | Implemented | Offline Compose Canvas + 20 curated/parametric modules |
| Room & DataStore Persistence + Adaptive Mastery | Implemented & Robolectric Tested | Zero hardcoded telemetry; reflects real logged attempts |
| Handwriting Canvas & Geometric Classifier | Experimental Heuristic | No neural OCR bundled; low confidence prompts manual formula review |
| Offline Symbolic Tutor | Implemented (Deterministic CAS + Templates) | Real symbolic step solutions + structured explanations; not an LLM |
| Firebase AI Logic Cloud Integration | Not Provisioned | `google-services.json` absent; optional custom HTTP endpoint available in Settings |

## Build & CI

- Local build: `gradle assembleDebug` (or `compile_applet`)
- Local JVM + Robolectric tests: `gradle :app:testDebugUnitTest`
- GitHub Actions CI: `.github/workflows/build-apk.yml` automatically builds `app-debug.apk` on push/PR/dispatch and uploads it as `INTEGRATE-debug-apk`.
