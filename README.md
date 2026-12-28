<p align="center">
  <img src="docs/images/hero.jpg" alt="Keyfather, a password manager that stays on your phone. Three phones show the lock screen, the vault and a saved login.">
</p>

# Keyfather

Keyfather is a password manager for Android that keeps your logins encrypted on your phone. There is no account, no
cloud and no master password: it opens with your fingerprint, face or screen lock. It does not have the internet
permission, so it cannot send your logins anywhere by itself.

> [!WARNING]
> Keyfather is at an early stage (0.1.0) and has had no independent security review. Do not trust it with real
> passwords yet.

## Features

### Fill in other apps

Tap a login field in an app or browser, choose **Fill from Keyfather**, unlock and pick a login. The other app gets only
the login you pick. If a login has not been used in that place before, Keyfather asks first, because a fake app or website
would want exactly that.

![The list of logins to fill in for github.com, and the question Keyfather asks before giving it a different login](docs/images/autofill.jpg)

### Make strong passwords

Generate passwords of 8 to 32 characters and choose which types of characters they use. A copied password is cleared
from the clipboard after 30 seconds or 1 minute.

![The password generator settings, and the form for adding a password](docs/images/passwords.jpg)

### Make it yours

Choose light or dark, and one of five colours or the colours of your wallpaper.

![The vault in five colour themes](docs/images/themes.jpg)

### And also

- **Encrypted backups:** export every login to one file that only your passphrase opens, and import it on any phone with
  Keyfather.
- **Several accounts** for the same app or website, kept together, each with its own note.
- **Built-in logos** for popular apps and websites, with nothing downloaded.
- **Sharing** a login through Android's share menu, after a warning that it leaves Keyfather as readable text.

## How your logins are protected

- **Encryption:** all logins are in one file, encrypted with AES-256-GCM.
- **The key:** the file's key is itself encrypted by a key in the Android Keystore. Android releases that one only after
  you unlock, and asks again every time. It uses the phone's separate security chip (StrongBox) if there is one.
- **Locking:** Keyfather locks as soon as it leaves the screen. It blocks screenshots and hides its contents in the list
  of recent apps.
- **Backups:** the key of an exported file comes from your passphrase, through PBKDF2-HMAC-SHA256 with 600,000 rounds.
- **Autofill:** apps are recognised by who signed them, not only by name. Web addresses are believed only from
  [known browsers](app/src/main/res/raw/browsers.txt), and pages without encryption (http) are left out.

> [!IMPORTANT]
> If you lose the phone, uninstall Keyfather or remove the phone's screen lock, the logins on it are gone. Only an
> exported file and its passphrase can bring them back. Android's own backups leave Keyfather out on purpose.

## Try it

There is no release to download yet, so you build it yourself. You need:

- a phone or emulator with Android 16 (API 36) or newer, and a screen lock set up
- [Android Studio](https://developer.android.com/studio) with the Android SDK Platform 37.2

Keyfather is built together with its [design system](https://github.com/ArchitAvd/design-system), which is a repo of its own.
Clone both into the same folder:

```sh
git clone https://github.com/ArchitAvd/design-system.git
git clone https://github.com/ArchitAvd/KeyFather.git
```

Open `design-system/android` in Android Studio once, so that it finds the Android SDK. Then open `KeyFather` in
Android Studio and run it, or use a terminal. `JAVA_HOME` has to point to a JDK; the one that comes with Android Studio
works.

```sh
cd KeyFather
./gradlew installDebug
```

On Windows, use `.\gradlew.bat` instead of `./gradlew`.

To fill in other apps, turn it on in Keyfather under **Settings > Fill in other apps**. Chrome also has a switch of its
own, which that page explains.

## Development

Keyfather is written in Kotlin with Jetpack Compose and Material 3.

| Command | What it does |
| --- | --- |
| `./gradlew assembleDebug testDebugUnitTest` | Builds the app and runs the unit tests |
| `./gradlew ktlintFormat` | Formats the code |
| `git config core.hooksPath .githooks` | Turns on the commit checks, once per clone |

Commit messages follow [Conventional Commits](https://www.conventionalcommits.org). [AGENTS.md](AGENTS.md) describes the
structure of the code. The rules for its look are in the
[design system](https://github.com/ArchitAvd/design-system).

## Credits

The font, icons and logos come from others. [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) lists them with their
licences. Logos are trademarks of their owners, who have no connection to Keyfather.

The pictures above are made from the app's own screens, with made-up logins. The phone frames and status bars were added.
