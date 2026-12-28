# AGENTS.md

## Purpose

Keyfather is a password manager for Android. It is an early-stage app. Logins are stored in one AES-GCM encrypted file, whose key the Android Keystore releases only after the user authenticates. Losing the phone or removing its screen lock loses the logins, unless they were exported: export writes a file encrypted with a passphrase, and import reads it. Do not handle real credentials until export, import and autofill have been tried on a phone.

## Structure

```
app/src/main/java/com/keyfather/app/   App code
  autofill/                            Filling logins into other apps: service, chooser and matching
  backup/                              Export and import screens and their state
  lock/                                Lock screen, its state and the unlock prompt
  settings/                            Settings page, the pages it opens and the stored settings
  theme/                               Colour schemes and the stored theme choice
  ui/                                  Design system: spacing and shared parts
  vault/                               Saved logins, add form and app picker
    storage/                           Encryption, Keystore key, the vault file and exported files
app/src/debug/                         Design system previews for Android Studio
app/src/test/                          JVM unit tests
app/src/main/res/                      Android resources
  raw/browsers.txt                     Browsers trusted to report a page's address
app/build.gradle.kts                   App build config
gradle/libs.versions.toml              Dependency versions
.githooks/                             Commit message and pre-commit checks
```

## Design system

Material 3 sets the look. Use the parts in `ui/` before adding new ones.

- Colours, shapes and text styles come from `MaterialTheme`, never fixed values. Fixed colours belong only in `theme/`.
- Backgrounds: `background` for screens, `surfaceContainer` for cards and popups, `surfaceContainerHighest` for the circles behind entry icons.
- Gaps and paddings come from `Spacing`. The edge of a screen is `Spacing.large`. Sizes of things stay where they are used.
- Screens: `BrandLayout` in front of the lock, `ScreenHeader` behind it. All but the vault list have its back arrow.
- Text: `SectionTitle` for groups, `SupportingText` for help and detail, `EmptyState` where a list has nothing to show.
- Content: `AppCard` for tappable cards, `AppTextField` for typing, `RadioRow` for one choice of several, `SwitchRow` for on or off.
- Popups are `PopupOverlay`, never a dialog or menu window, which would bring up the privacy cover.
- Buttons: `Button` for the main action, `OutlinedButton` or `OutlinedActionIcon` for secondary actions, `TextButton` for Cancel and Close, `ActionIcon` inside fields and rows. The floating button is only for adding a login.
- Actions that delete something use the `error` colour and ask first in a `PopupOverlay`.
- Icons are Material vector drawables (`ic_*`), not typed characters. An icon that stands alone needs a `contentDescription`.
- Things that can be tapped are at least 48 dp and clipped to a theme shape, so the ripple is too.
- Add new parts to `DesignSystemPreviews.kt` (debug only). `DesignSystemRulesTest` checks some of these rules.

## Language and tooling

- Kotlin (JVM 17 target) for all app code and tests.
- Jetpack Compose for UI; no XML layouts. Screen state lives in ViewModels.
- Gradle Kotlin DSL (`*.gradle.kts`) for build files; dependencies declared via the version catalog (`libs.*`).
- Style: ktlint with `ktlint_official` (see `.editorconfig`). Format with `./gradlew ktlintFormat`.
- Line endings LF, UTF-8, final newline, no trailing whitespace.
- Commits follow Conventional Commits: `type(scope): description`, with types `build, chore, ci, docs, feat, fix, perf, refactor, revert, style, test`.
- Build and test: `./gradlew assembleDebug testDebugUnitTest` (Windows: `.\gradlew.bat`). Needs a JDK via `JAVA_HOME` (Android Studio's bundled JBR works).
- Enable hooks once per clone: `git config core.hooksPath .githooks`.
