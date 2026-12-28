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
  theme/                               Brand colours of the logos
  vault/                               Saved logins, their details, the form, app picker and sharing
    storage/                           Encryption, Keystore key, the vault file and exported files
app/src/debug/                         Previews of the screens for Android Studio
app/src/test/                          JVM unit tests
app/src/main/res/                      Android resources
  raw/browsers.txt                     Browsers trusted to report a page's address
app/build.gradle.kts                   App build config
docs/images/                           Pictures in the readme
licenses/                              Licences of bundled files
gradle/libs.versions.toml              Dependency versions
.githooks/                             Commit message and pre-commit checks
```

## Design system

The rules, theme and shared parts live in the `design-system` repo, which has to be next to this one: `../design-system`. Read
`../design-system/design/DESIGN.md` before changing a screen. Its library (`com.architavd.designsystem`) is built together with the app.

- Change a shared part or value there, not here. It then changes in every app that uses it.
- `BrandLayout` is used through `KeyfatherBrand`, in front of the lock. All pages but the vault list have a back arrow.
- Popups must be `PopupOverlay`: a dialog or menu window would bring up the privacy cover.
- Never set `allowAutofill` on an `AppTextField`: what is typed here must not reach another autofill service.
- Entry icons are `EntryIcon`: a logo on its brand colour, also for websites in `WebsiteLogos.kt`, or else a letter on a theme colour. Brand colours are the only fixed colours, in `theme/`.
- Add new screens to `ScreenPreviews.kt` (debug only). `DesignSystemRulesTest` checks that screens follow some of the rules.

## Language and tooling

- Kotlin (JVM 17 target) for all app code and tests.
- Jetpack Compose for UI; no XML layouts. Screen state lives in ViewModels.
- Gradle Kotlin DSL (`*.gradle.kts`) for build files; dependencies declared via the version catalog (`libs.*`).
- Style: ktlint with `ktlint_official` (see `.editorconfig`). Format with `./gradlew ktlintFormat`.
- Line endings LF, UTF-8, final newline, no trailing whitespace.
- Commits follow Conventional Commits: `type(scope): description`, with types `build, chore, ci, docs, feat, fix, perf, refactor, revert, style, test`.
- Build and test: `./gradlew assembleDebug testDebugUnitTest` (Windows: `.\gradlew.bat`). Needs a JDK via `JAVA_HOME` (Android Studio's bundled JBR works).
- Enable hooks once per clone: `git config core.hooksPath .githooks`.
