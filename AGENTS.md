# AGENTS.md

## Purpose

Keyfather is a password manager for Android. It is an early-stage app: the lock screen is a placeholder and nothing is encrypted yet. Only the theme choice is stored; logins are kept in memory. Do not treat it as secure or handle real credentials until the crypto and storage steps are done.

## Structure

```
app/src/main/java/com/keyfather/app/   App code
  lock/                                Lock screen and its state
  settings/                            Settings page and app theme page
  theme/                               Colour schemes and the stored theme choice
  vault/                               Saved logins, add form and app picker (memory only)
app/src/test/                          JVM unit tests
app/src/main/res/                      Android resources
app/build.gradle.kts                   App build config
gradle/libs.versions.toml              Dependency versions
.githooks/                             Commit message and pre-commit checks
```

## Language and tooling

- Kotlin (JVM 17 target) for all app code and tests.
- Jetpack Compose for UI; no XML layouts. Screen state lives in ViewModels.
- Gradle Kotlin DSL (`*.gradle.kts`) for build files; dependencies declared via the version catalog (`libs.*`).
- Style: ktlint with `ktlint_official` (see `.editorconfig`). Format with `./gradlew ktlintFormat`.
- Line endings LF, UTF-8, final newline, no trailing whitespace.
- Commits follow Conventional Commits: `type(scope): description`, with types `build, chore, ci, docs, feat, fix, perf, refactor, revert, style, test`.
- Build and test: `./gradlew assembleDebug testDebugUnitTest` (Windows: `.\gradlew.bat`). Needs a JDK via `JAVA_HOME` (Android Studio's bundled JBR works).
- Enable hooks once per clone: `git config core.hooksPath .githooks`.
