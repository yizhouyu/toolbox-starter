# Toolbox · a starting point for your own Android app

[中文](README.md)

A starting point for an Android app that lives only on your own phone: a shell (home screen, settings) holding a few small tools, not published to any app store. Made for people who want to build small things for themselves with an AI coding tool and have never written Android code.

Android only. It does not work on iPhone.

<p>
<img src="docs/screenshots/home-en.png" width="200" alt="Home">
<img src="docs/screenshots/counter-en.png" width="200" alt="Counter">
<img src="docs/screenshots/settings-en.png" width="200" alt="Settings">
<img src="docs/screenshots/home-dark-en.png" width="200" alt="Home (dark)">
</p>

## What is in it

- **The shell**: the home screen lists the tools, the settings screen shows the version. Light or dark follows the phone. Chinese or English follows the phone's language; any other language shows Chinese (to make English the default, swap the `values` and `values-en` folders).
- **An example tool, "Counter"**: one big number, tap to add one, kept on the phone across restarts. It is also the template for new tools: copy it and change it into yours.
- **Automatic updates (optional, step 2)**: publish a new version and the app on your phone says "Version x is available". One tap installs it.
- **[AGENTS.md](AGENTS.md)**: instructions for AI coding tools. Give the repository to one and say "add a tool that tracks how much water I drink"; it follows the file.

Each tool is its own module under `android/` (`feature-*`). Tools cannot see each other, so you can change one without touching another's code.

## Step 1: install it on your phone

Free. You need a computer (Mac, Windows or Linux) and a USB cable that carries data. The first time takes about half an hour, mostly downloads.

### With Android Studio (recommended)

1. Download and install Android Studio from <https://developer.android.com/studio>. Open it and let the setup wizard install the default components.
2. Get this repository: **Code → Download ZIP** at the top of the page and unzip it, or `git clone`.
3. In Android Studio click **Open** and choose the **`android`** folder inside the repository (not the repository itself). Wait until the sync at the bottom right finishes; the first one downloads a lot.
4. Turn on USB debugging on the phone: **Settings → About phone**, tap "Build number" 7 times to enable developer options; then **Settings → System → Developer options**, turn on "USB debugging". Menus differ a little between phone makers.
5. Connect the phone with the cable. When the phone asks "Allow USB debugging?", tap Allow.
6. In Android Studio pick your phone at the top and click the green ▶ (Run). "Toolbox" appears on the phone: open it → Counter → tap the number.

No Android phone? Try it in an emulator first: create a virtual phone in Android Studio's **Device Manager**, then click ▶.

### From the command line

You need JDK 17 or newer and the [Android command-line tools](https://developer.android.com/studio#command-line-tools-only) (with `platforms;android-37.1`, `build-tools` and `platform-tools` installed). Put `sdk.dir=<path to the Android SDK>` in `android/local.properties` (or set `ANDROID_HOME`), connect the phone as in steps 4 and 5 above, then:

```
cd android
./gradlew installDebug
```

### Good to know

- This build is signed with the debug key the Android SDK made on this computer. On another computer, or after step 2 switches to your own key, you have to uninstall the app from the phone first, and its data (the count, for example) goes with it. Android's own backup sometimes brings it back; do not count on it.
- If you want to rename the app, see "Rename" below, preferably before you start using it.

## Add your own tool

Easiest: open the repository in an AI coding tool (Claude Code, Codex, Cursor, …) and say "add a ___ tool, following AGENTS.md". It copies the counter module, renames it, puts it on the home screen and builds.

By hand: the steps are in [AGENTS.md, "Add a tool"](AGENTS.md#add-a-tool). Copy `android/feature-counter`, replace every `counter` in the copy with the new tool's name, write its texts, and add one line in each of three places (`settings.gradle.kts`, `app/build.gradle.kts`, `Tools.kt`).

## Rename

- **The name under the icon**: `app_name` in `android/app/src/main/res/values/strings.xml` (Chinese) and `values-en/strings.xml` (English).
- **The app's identity (applicationId)**: `applicationId = "com.example.toolbox"` in `android/app/build.gradle.kts`. Change it to something of your own, for example `io.github.yourname.toolbox` (lowercase letters, digits and dots). The package name `com.example.toolbox` in the code can stay.
  - Do it before you rely on the app: after a change the phone treats it as a different app; the old one and its data stay until you remove them.
  - With a name of your own, it will not clash with anyone else's when Google asks you to register it (see "Google's developer verification" below).

## Step 2 (optional): automatic updates

Afterwards, one command publishes a new version; the app on your phone says "Version x is available", you tap Update and confirm once in a system dialog. No cable. Free.

### How it works

- `scripts/release.sh` builds an APK signed with your key, computes its sha256 checksum, writes it with the version into `update.json`, and uploads both files to the Releases of your GitHub repository.
- Whenever the app comes to the front (at most once an hour) it reads `update.json`. If there is a newer version, the home screen and settings show it.
- Tapping Update downloads the APK. If the checksum does not match, the file is deleted and nothing is installed. If it matches, the file goes to Android's installer, which asks you to confirm. Android also checks that the new APK is signed with the same key as the installed app, and refuses it otherwise.

So there is no server and no sign-in. The price: **the APK and `update.json` are public**; anyone with the link can download your app. Never put passwords or tokens into the app. To keep your code private, create a second, public, empty repository just for the releases (see 3 below).

The scripts below run in a terminal on Mac and Linux. On Windows, use the Git Bash that comes with [Git](https://git-scm.com/) (these two scripts have not been tried on Windows).

### 1. Make your own signing key

```
scripts/make-key.sh
```

It creates `~/toolbox-key/release.jks` and writes its password into `android/keystore.properties`. Neither goes into git.

**Back up both files now**, somewhere you trust (a password manager, a USB stick, a private cloud drive). Without the key, the app already on your phone can never be updated again; you can only uninstall and reinstall, losing its data. Nobody can recover a lost key for you.

The copy from step 1 has a different signature: uninstall it from the phone first.

### 2. Set up GitHub

1. A GitHub account (free), with this repository in your own account (public).
2. Install the GitHub command-line tool [gh](https://cli.github.com/) and run `gh auth login`.

### 3. Tell the app where updates are

Edit `android/gradle.properties`:

```
updateUrl=https://github.com/<your-user>/<repo>/releases/latest/download/update.json
```

To keep the code private: make the repository private, create a second, public, empty one (for example `<repo>-releases`) and use that one's name in the line above. `release.sh` uploads to whichever repository `updateUrl` names.

Without GitHub: `updateUrl` can be any `https://` address that serves the file directly; put the two files `release.sh` writes into the same folder.

### 4. Install once with the cable

```
cd android
./gradlew installRelease
```

This copy knows where to look for updates. From now on no cable is needed.

### 5. Publish a new version

```
scripts/release.sh "what changed"
git commit -am "Release"
```

It raises the version, runs the unit tests, builds and uploads. To see what it would make without uploading: `DRY_RUN=1 scripts/release.sh "…"`; the files are in `dist/`.

### 6. The first update on the phone

1. Open the app. The home screen shows "Version x is available".
2. The first time, the button says Allow: tap it, Android opens "Install unknown apps" for this app, turn the switch on, go back.
3. Tap Update. Android asks "Do you want to update this app?": tap Update.
4. Play Protect may say it blocked the app because it has not seen an app from this developer before (the app is not in a store). Open "More details" and choose "Install anyway". The exact wording differs between phones.
5. The app closes when it is done. Open it again: it is the new version, with its data.

## Google's developer verification

(Summarised from Google's own pages on 29 December 2026. This may change; the official pages are what counts.)

- Google requires Android apps to be registered by developers who have verified their identity. It starts on **30 September 2026** in **Brazil, Indonesia, Singapore and Thailand**, and rolls out **globally from 2027**. It applies to "certified Android devices" (practically every phone with Google Play). ([overview](https://developer.android.com/developer-verification), [March 2026 blog post, updated 29 September 2026](https://android-developers.googleblog.com/2026/03/android-developer-verification-rolling-out-to-all-developers.html))
- The 30 September 2026 stage covers only installs from a few participating stores (Google Play, Samsung, Xiaomi, OPPO, vivo, HONOR and others). The FAQ says that if users sideload your app, "these new verification requirements won't apply to your app yet". ([FAQ](https://developer.android.com/developer-verification/guides/faq))
- Installing over USB / adb (step 1) **needs no verification**: "Apps installed using ADB won't require verification." (same FAQ)
- There is a **free** route for personal use:
  - A "limited distribution account": free, no government ID, distribution to up to 50 devices that have explicitly authorized it; it needs a Google account with 2-Step Verification, a Google payments profile and a contact email. ([limited distribution](https://developer.android.com/developer-verification/guides/limited-distribution))
  - On the phone side, an "advanced flow": after a one-time setup (developer mode, a restart, a one-day wait, then fingerprint or PIN), apps from unverified developers can be installed. ([FAQ](https://developer.android.com/developer-verification/guides/faq))
- Not clear yet: the limited distribution page says package names not registered in time "will no longer be installable on certified Android devices in those regions", which is broader than the FAQ; and no page says whether an app updating itself (step 2) counts as sideloading. If you live in one of those countries, or once the rules reach yours, the safe choice is to register your package name with the free limited distribution account. That is why "Rename" suggests an `applicationId` of your own.

## Troubleshooting

- **Build fails, SDK not found**: on the command line, `android/local.properties` needs `sdk.dir`, or set `ANDROID_HOME`. Opening the `android` folder once in Android Studio writes it for you.
- **Install fails with INSTALL_FAILED_UPDATE_INCOMPATIBLE**: the phone has the app already, signed with another key. Uninstall it and install again; its data is lost.
- **Update says the checksum does not match**: `update.json` and the APK are not from the same `release.sh` run. Run `release.sh` again.

## Licence

[MIT](LICENSE). Use it and change it as you like. The libraries it uses (Jetpack Compose, Material icons, the Gradle wrapper) are under the Apache 2.0 licence.
