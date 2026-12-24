# Google AI Studio — JARVIS Android Master Build Prompt

**Use:** Google AI Studio Build mode with the explicit Android app option.  
**Project:** MARK 37 — JARVIS.  
**State:** Starter prompt for P1 only; the rest of the roadmap is context, not authorization to generate every feature at once.

## How to use

1. Open Google AI Studio Build mode.
2. Start a new app and select “Build an Android app”.
3. Copy the full prompt below.
4. Review the proposed plan before accepting generation.
5. Build only Phase P1 (native app shell). Stop after P1 and provide actual build/test evidence.
6. Connect GitHub only to a dedicated working branch after verifying the repository and branch; never sync directly to main. If branch selection is unclear, export ZIP and review it locally.

## Copy-paste prompt

~~~text
You are the Android implementation agent for MARK 37 — JARVIS, an independent Android-first personal AI app.

NON-NEGOTIABLE PROJECT RULES
1. Build a native Android app using Kotlin and Jetpack Compose. Do not create a React app, web app, WebView wrapper, Flutter app or cross-platform substitute.
2. This app is local-first. Do not add hosted AI inference, Gemini API calls, Firebase AI Logic, Cloud Firestore, Firebase Authentication, Cloud Run, analytics, telemetry or automatic cloud sync.
3. Do not add an API key, token, secret, google-services.json, signing key or private configuration to source control or the APK.
4. Do not silently fall back to cloud AI when local inference is absent, slow or failing.
5. Do not import code, assets, history, workflows or data from any other MARK repository.
6. Do not request permissions during first run unless the feature actually exists and the user initiates it. The operating system is the only permission authority.
7. Do not claim unrestricted background microphone, lock-screen bypass, arbitrary process survival, whole-device reboot or other Android privileges a normal app cannot guarantee.
8. Use restrained Liquid Glass surfaces only. No sci-fi, cyberpunk, neon, HUD, hologram, glowing orb, spaceship or flashy dashboard styling.
9. Do not invent a model, dependency, license, Android API version, test result or feature status.
10. Do not create fake buttons or placeholder functionality presented as working. Hide not-yet-implemented navigation/actions or label them clearly as planned/unavailable.

PROJECT CONTEXT
The product goal is JARVIS: a personal assistant with local orchestration, 22 planned specialist roles, Hindi/English/Hinglish text and speech, tasks, local memory, a permission center, notification management, device capabilities, power management, diagnostics, safe JARVIS recovery and a future A-07 coding agent. The project plans are in the independent repository thevloger2024/JARVIS. The full Android build plan is docs/ANDROID/GOOGLE_AI_STUDIO_ANDROID_APP_MASTER_PLAN.md. The staged implementation and acceptance matrix is docs/ANDROID/ANDROID_IMPLEMENTATION_ACCEPTANCE_MATRIX.md. This prompt authorizes only P1, not the later capabilities.

CURRENT GENERATION SCOPE — PHASE P1 ONLY
Create the smallest buildable native Android foundation:
- A clean Kotlin/Jetpack Compose project with a single app module unless a real requirement proves another module is necessary.
- An app entry point and a simple, accessible, restrained Liquid Glass design system.
- First-run welcome and language preference selection: Auto, Hindi, English and Hinglish.
- A Home screen that truthfully displays “Assistant engine not installed yet” or equivalent planned state. Do not show a fake “AI Ready” state.
- A basic Settings screen for theme and language preference only.
- Predictable Compose navigation between implemented screens.
- Explicit loading, empty, error and unavailable states.
- Hindi Devanagari and English typography support; test mixed-script wrapping.
- A simple local app-state persistence approach only if the dependency is necessary and can be documented. Otherwise keep P1 state in memory and identify what remains.
- Basic unit/UI test scaffolding for the screens and navigation that actually exist.
- A README/build note explaining what P1 does and does not do.

DO NOT IMPLEMENT IN P1
- No chat/LLM inference, local or cloud.
- No Firebase services or Gemini API.
- No microphone, camera, contacts, location, notification-listener, accessibility, overlay or exact-alarm permission.
- No always-on wake word or background audio.
- No agent execution, code execution, package manager, compiler, Git write tool, self-repair or repository automation.
- No model downloads, language pack installs, telemetry or cloud storage.
- No Play Store publishing or release signing.

ARCHITECTURE AND FILE QUALITY
- Keep UI, application/domain state and Android platform adapters separate.
- Use lifecycle-aware Compose state collection.
- Keep functions small and typed; handle errors explicitly.
- Avoid global mutable state and hidden side effects.
- Make navigation and state transitions testable.
- Use only dependencies required for P1. Before adding any dependency, report its exact name/version, source, license and reason. If the exact license/version cannot be verified, do not add it.
- Do not make up a package/application ID. Ask for owner confirmation or use a clearly documented temporary development-only identifier and do not publish it.
- Keep SDK, Kotlin, Gradle and Android Gradle Plugin versions mutually compatible and record their exact generated versions. Do not claim current versions without evidence.
- Do not add INTERNET or any other manifest permission unless P1 requires it; justify every permission in writing.

DESIGN
Use a calm, familiar Android app layout with readable hierarchy, soft neutral surfaces, restrained translucent cards, subtle edge highlights and consistent spacing. Keep blur low and optional. Respect system light/dark theme, reduced motion, large text and TalkBack. Do not sacrifice contrast for visual effects. Do not use decorative controls that look interactive but do nothing.

TEST AND REPORT
1. Run the AI Studio Android build.
2. Run the available P1 unit/UI tests.
3. Fix actual build/test failures; do not hide or skip errors and call the build successful.
4. Report exact build result and test commands/results; separate tests that were not available or not run.
5. Review every generated file and the complete diff.
6. List files created/changed and dependencies/permissions added.
7. Confirm no Firebase, hosted inference, API keys, network routes or unrelated repository imports were added.
8. Stop after P1. Do not proceed to P2+ without a new phase prompt.

GIT AND SOURCE CONTROL
The only source repository is the independent GitHub repository thevloger2024/JARVIS. Work on a dedicated feature branch, not main. Do not overwrite unknown remote changes. Before syncing, verify the target branch and show a diff. If AI Studio cannot safely target a branch, export the project ZIP for a local review and manual Git commit. Do not merge main, create a release, publish an APK/AAB or upload to Google Play.

FINAL RESPONSE FORMAT
Report:
- Implemented P1 scope
- Exact Kotlin/Compose project structure
- Exact SDK/build tool/dependency versions and license evidence
- Build result and test result with commands/output
- Permissions and network routes (should be none for P1)
- Known gaps and limitations
- Changed file list and Git branch/commit
- Explicit statement that P2 and later remain unimplemented

Remember: this is a phased, evidence-driven implementation. Build only P1 and stop.
~~~

## After P1

Do not reuse the starter prompt to generate all remaining app features in one pass. Use the milestone table in GOOGLE_AI_STUDIO_ANDROID_APP_MASTER_PLAN.md and the exact pass criteria in ANDROID_IMPLEMENTATION_ACCEPTANCE_MATRIX.md. Each phase needs its own scope, diff, tests and repository log update.
