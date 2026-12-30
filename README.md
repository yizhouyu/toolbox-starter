# Toolbox starter

Your own Android app, just for your phone. It has a home screen, a settings screen and one example tool. You add the tools you want, most easily by asking an AI coding assistant. There's no app store and no server, and step 1 needs no account. The optional automatic updates need a free GitHub account.

- **Who it's for:** people who want to build small tools for themselves and have never written an Android app.
- **Step 1 takes roughly 30 minutes** (our estimate, not timed), mostly downloads. It's free. You need a computer and a USB cable.
- **Android only.** It won't run on an iPhone.

[中文说明](README.zh.md)

<p>
<img src="docs/screenshots/home-en.png" width="200" alt="Home screen">
<img src="docs/screenshots/counter-en.png" width="200" alt="The counter tool">
<img src="docs/screenshots/settings-en.png" width="200" alt="Settings">
<img src="docs/screenshots/home-dark-en.png" width="200" alt="Home screen, dark mode">
</p>

*The home screens show two tools. Water was added by following [AGENTS.md](AGENTS.md), as an example; the repo itself comes with only the Counter.*

## What you get

- **A shell.** The home screen lists your tools. Settings shows the version. Dark mode follows your phone. The app is in English, or in Chinese if your phone is set to Chinese.
- **An example tool: a counter.** One big number. Tap it and it goes up by one. The number is saved on the phone, so it's still there after a restart. The counter is also the template for new tools: copy it and turn it into yours.
- **Automatic updates (optional, step 2).** Publish a new version and the app tells you. One tap installs it.
- **[AGENTS.md](AGENTS.md)**, instructions for AI coding tools. Open the repo in one and say "add a tool that tracks how much water I drink". It follows the file.

Each tool is its own module in `android/` (`feature-*`). Tools can't see each other's code, so changing one doesn't break another.

## Step 1: put it on your phone

### With Android Studio (easiest)

1. Install [Android Studio](https://developer.android.com/studio). Open it and accept the default setup.
2. Download this repo: **Code → Download ZIP**, then unzip it. Or use `git clone`.
3. In Android Studio, click **Open** and pick the **`android`** folder inside the repo (not the repo itself). Wait for the sync in the bottom right to finish. The first one downloads a lot.
4. On your phone, turn on USB debugging. Go to **Settings → About phone** and tap **Build number** 7 times. Then go to **Settings → System → Developer options** and turn on **USB debugging**. The menus vary a little between phone makers.
5. Plug the phone into the computer. When the phone asks "Allow USB debugging?", tap **Allow**.
6. In Android Studio, pick your phone at the top and click the green **▶ Run** button. "Toolbox" appears on your phone. Open it, tap **Counter**, tap the number.

No Android phone? Make a virtual one in Android Studio's **Device Manager**, then click ▶.

### From the command line

You need JDK 17 or newer and the [Android command-line tools](https://developer.android.com/studio#command-line-tools-only), with `platforms;android-37.1`, `build-tools` and `platform-tools` installed. Put `sdk.dir=<path to your Android SDK>` in `android/local.properties`, or set `ANDROID_HOME`. Connect the phone as in steps 4 and 5, then run:

```
cd android
./gradlew installDebug
```

If you have Android Studio but no separate Java, the terminal may say "Unable to locate a Java Runtime" or "JAVA_HOME is not set". Android Studio comes with its own Java; this line, run in the repo folder, finds it and then builds:

```
. scripts/find-java.sh && (cd android && ./gradlew installDebug)
```

It looks in the usual places Android Studio is installed. This was checked on a Mac; the Windows (Git Bash) and Linux locations haven't been tried.

### Good to know

- So far this has been tested on the Android emulator (Android 16) only, not on a real phone.
- This build is signed with a debug key that the Android SDK made on your computer. If you build on another computer, or switch to your own key in step 2, you have to uninstall the app from the phone first. Its data (like the count) goes with it.
- Want a different name? See [Rename it](#rename-it). Do it before you start relying on the app.

## Add a tool

The easy way: open the repo in an AI coding tool (Claude Code, Codex, Cursor and so on) and say "add a ___ tool, following AGENTS.md". It copies the counter, renames it, adds it to the home screen and builds the app.

By hand: follow [Add a tool in AGENTS.md](AGENTS.md#add-a-tool). In short, copy `android/feature-counter`, replace every `counter` in the copy with your tool's name, write its texts, and add one line in each of three files (`settings.gradle.kts`, `app/build.gradle.kts`, `Tools.kt`).

Then put the new version on your phone: click **▶ Run** in Android Studio again, or run `./gradlew installDebug`. It installs over the old one and keeps your data.

## Rename it

- **The name under the icon:** `app_name` in `android/app/src/main/res/values/strings.xml` (English) and `values-zh/strings.xml` (Chinese).
- **The app's ID:** `applicationId = "com.example.toolbox"` in `android/app/build.gradle.kts`. Change it to your own, like `io.github.yourname.toolbox` (lowercase letters, digits and dots). The package names in the code can stay as they are.
  - Change it before you rely on the app. A new ID makes a separate app on your phone. The old one stays, with its data, until you delete it.
  - Your own ID won't clash with anyone else's if Google asks you to register it (see [Google's developer verification](#googles-developer-verification)).

## Step 2 (optional): automatic updates

**Before you start:** step 2 switches the app to your own signing key. Android won't install that over the app from step 1, so you'll uninstall the step 1 app first, and its data (like the count) goes with it. It's easiest to do step 2 early, before the app holds anything you care about.

Once this is set up, you run one command to publish a new version. The app on your phone shows "Version x is available". You tap **Update** and confirm once. No cable. It's free.

### How it works

- `scripts/release.sh` builds the app, signed with your own key. It writes the version and the file's sha256 checksum into `update.json`, and uploads both files to your GitHub repo's Releases.
- Each time the app comes to the front (at most once an hour), it reads `update.json`. If there's a newer version, the home screen and settings say so.
- When you tap **Update**, the app downloads the new version and checks the checksum. If it doesn't match, the file is deleted and nothing is installed. If it matches, Android's installer takes over and asks you to confirm. Android also refuses any update that isn't signed with the same key as the app on your phone.

So you don't need a server or a login. The trade-off: **the app file and `update.json` are public.** Anyone with the link can download your app, so never put passwords or tokens in it. If you want to keep your code private, see step 3.

The scripts run in a terminal on Mac and Linux. On Windows, use Git Bash, which comes with [Git](https://git-scm.com/). The scripts find the Java that comes with Android Studio by themselves. They have been tested on a Mac only, not on Windows or Linux.

### 1. Make your own signing key

```
scripts/make-key.sh
```

This creates `~/toolbox-key/release.jks` and saves its password in `android/keystore.properties`. Neither file goes into git.

**Back up both files now**, somewhere safe: a password manager, a USB stick, a private cloud folder. If you lose the key, you can never update the app on your phone again. You'd have to uninstall it and lose its data. Nobody can recover the key for you.

### 2. Put your copy on GitHub

1. Get a free GitHub account. Install [Git](https://git-scm.com/downloads) and the [GitHub CLI](https://cli.github.com/), then run `gh auth login`.
2. Tell Git your name and an email for your commits. Anyone can see this email in a public repo, so use the private address GitHub gives you: on GitHub, go to **Settings → Emails**; it ends in `@users.noreply.github.com`. If you skip this, Git may quietly use your computer's user name and machine name instead.

   ```
   git config --global user.name "Your Name"
   git config --global user.email "12345678+you@users.noreply.github.com"
   ```

3. Turn your folder into a Git repo and put it on GitHub as a new public repo, here called `my-toolbox`. Run this in the unzipped folder, the one with `README.md` in it:

   ```
   git init -b main
   git add .
   git commit -m "My toolbox"
   gh repo create my-toolbox --public --source=. --push
   ```

   Your signing key and its password file stay out: `.gitignore` keeps them out of git. You can check with `git status` before you commit.

   If you used `git clone` in step 1 instead of the ZIP, run `git remote remove origin` first, then only the last line.

### 3. Tell the app where to find updates

In `android/gradle.properties`, set:

```
updateUrl=https://github.com/<your-user>/<repo>/releases/latest/download/update.json
```

Want your code private? Make the repo private, create a second, empty public repo (say `<repo>-releases`), and use that one in the line above. `release.sh` uploads to whichever repo `updateUrl` names.

Not using GitHub? `updateUrl` can be any `https://` address that serves the file directly. Put both files that `release.sh` makes in the same folder.

### 4. Install once with the cable

Uninstall the step 1 app from your phone first (see "Before you start"). Then:

```
cd android
./gradlew installRelease
```

This copy knows where to look for updates. You won't need the cable again.

### 5. Publish a new version

```
scripts/release.sh "Bigger number on the counter"
git commit -am "Release 1.1"
git push
```

The script bumps the version, runs the tests, builds the app and uploads it. The text in quotes is what the app shows under "Version x is available". To try it without uploading anything, run `DRY_RUN=1 scripts/release.sh "…"`; the files land in `dist/`.

### 6. Your first update

1. Open the app. The home screen says "Version x is available". If it doesn't show up right after you publish, go to **Settings** and tap **Check**.
2. The first time, the button says **Allow**. Tap it. Android opens "Install unknown apps" for this app. Turn the switch on and go back.
3. Tap **Update**. Android asks "Do you want to update this app?" Tap **Update**.
4. Google Play Protect will probably step in, because it hasn't seen your app before (it isn't in a store). It may say **App scan recommended**: tap **Scan app**, or tap **More details** and then **Install without scanning**. Or it may say it **blocked** the app: tap **More details**, then **Install anyway**. The wording differs between phones.
5. The app closes when it's done. Open it again: it's the new version, and your data is still there.

## Google's developer verification

*Checked against Google's own pages on 30 December 2026. Rules may change; Google's pages are what counts.*

- Google now wants Android apps on "certified Android devices" (nearly every phone with Google Play) to be registered by a developer who has verified their identity. The first stage took effect on **30 September 2026** in **Brazil, Indonesia, Singapore and Thailand**, for apps installed from participating app stores (Google Play, Samsung, Xiaomi, OPPO, vivo, HONOR and others). Google says it will roll this out **worldwide in 2027**, with no date yet. ([Overview](https://developer.android.com/developer-verification), [blog post from March 2026, updated 29 September 2026](https://android-developers.googleblog.com/2026/03/android-developer-verification-rolling-out-to-all-developers.html))
- Apps you install yourself, like this one, aren't covered yet. Google's FAQ: "If you distribute your app through other stores, or if users sideload your app directly, these new verification requirements won't apply to your app yet." ([FAQ](https://developer.android.com/developer-verification/guides/faq))
- Installing over USB (step 1) **needs no verification.** The FAQ: "Apps installed using ADB won't require verification."
- There's a **free** option for personal use:
  - A "limited distribution account" costs nothing and needs no ID. You can share apps with up to 50 devices that have agreed to it. You need a Google account with 2-Step Verification, a Google payments profile and a contact email. ([Limited distribution](https://developer.android.com/developer-verification/guides/limited-distribution))
  - On the phone, an "advanced flow" lets you install apps from unverified developers after a one-time setup: turn on developer mode, restart, wait a day, then confirm with your fingerprint or PIN. ([FAQ](https://developer.android.com/developer-verification/guides/faq))
- What it means for step 2: the FAQ also says "Unregistered apps can only be installed or updated when the advanced flow is enabled or by using ADB." Once the rules cover sideloaded apps where you live, in-app updates will need either your app's ID registered (the free account is enough) or the advanced flow turned on. Step 1 over USB keeps working. Google's pages don't say how the first stage has gone so far. That's why [Rename it](#rename-it) suggests an ID of your own.

## If something goes wrong

- **The terminal says "Unable to locate a Java Runtime" or "JAVA_HOME is not set".** Run `. scripts/find-java.sh` in the repo folder first, in the same terminal. It finds the Java that comes with Android Studio. See [From the command line](#from-the-command-line).
- **The build says it can't find the SDK.** On the command line, set `sdk.dir` in `android/local.properties` or set `ANDROID_HOME`. Opening the `android` folder once in Android Studio writes the file for you.
- **Install fails with `INSTALL_FAILED_UPDATE_INCOMPATIBLE`.** The phone already has the app, signed with a different key. Uninstall it and install again. Its data is lost.
- **The update says the checksum doesn't match.** `update.json` and the app file came from different `release.sh` runs. Run `release.sh` again.

## License

[MIT](LICENSE). Use it and change it however you like. The libraries it uses (Jetpack Compose, Material icons, the Gradle wrapper) are under the Apache 2.0 license.
