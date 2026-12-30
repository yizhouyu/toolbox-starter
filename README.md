# Toolbox starter

Your own Android app, just for your phone. It has a home screen, a settings screen and one example tool. You add the tools you want, most easily by asking an AI coding assistant. You build it on your computer and publish it on your own GitHub page; the phone installs it from there in its browser, and after that the app updates itself. No cable, no app store, no server.

- **Who it's for:** people who want to build small tools for themselves and have never written an Android app.
- **What you need:** a computer (Mac, Windows or Linux), an Android phone and a free GitHub account. Everything is free.
- **Terminal:** the steps are a few commands in a terminal. An AI coding tool (Claude Code, Codex, Cursor…) can run them for you; each step below has a sentence you can say to it.
- **Time:** roughly an hour the first time, mostly downloading Android Studio (our estimate; the downloads weren't timed). In our test, on a computer that already had the build's downloads, publishing took under a minute, installing from the phone's browser about 4 minutes and the first update about 3.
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
- **Updates without a cable.** Publish a new version and the app tells you. One tap installs it.
- **[AGENTS.md](AGENTS.md)**, instructions for AI coding tools. Open the repo in one and say "add a tool that tracks how much water I drink". It follows the file. It can run most of the steps below for you, too.

Each tool is its own module in `android/` (`feature-*`). Tools can't see each other's code, so changing one doesn't break another.

## Put it on your phone

Steps marked **(you)** need you: an AI tool can't log in for you, keep your backups or tap on your phone. The rest you can type yourself or hand to an AI coding tool with the sentence given. So far this has been tested on the Android emulator (Android 16) only, not on a real phone.

### 1. Install three programs (you)

- [Android Studio](https://developer.android.com/studio). Open it once and go through its setup with the defaults, then close it. You don't need to open this project in it: it's only here for the two things building an app needs, Java and the Android SDK, and the scripts find both by themselves.
- [Git](https://git-scm.com/downloads). On Windows it brings **Git Bash**: run the commands below in Git Bash.
- The [GitHub CLI](https://cli.github.com/) (`gh`). Then make a free account on [GitHub](https://github.com) if you don't have one, and run `gh auth login` in a terminal. It logs you in through the browser.

Why Android Studio, when you won't use it? It's the one download that gets you Java and the SDK and accepts the SDK licences for you. Without it you'd install a JDK and the Android command-line tools by hand and set them up ([see below](#without-android-studio)). It's also what you'd use for the [other way, with a USB cable](#other-way-with-a-usb-cable).

### 2. Get your own copy on GitHub

Download this repo (**Code → Download ZIP**) and unzip it. Open a terminal in the unzipped folder, the one with `README.md` in it: on a Mac, type `cd ` (with a space) in Terminal, drag the folder onto the window and press Enter; on Windows, right-click inside the folder and pick **Open Git Bash here**. Then:

```
git config --global user.name "Your Name"
git config --global user.email "$(gh api user --jq '"\(.id)+\(.login)@users.noreply.github.com"')"
git init -b main
git add .
git commit -m "My toolbox"
gh repo create my-toolbox --public --source=. --push
```

- The second line sets your commit email to the private address GitHub gives you (it ends in `@users.noreply.github.com`), because anyone can read the email in a public repo. Without it, Git may quietly use your computer's user name and machine name.
- The last line makes a new public repo, here called `my-toolbox`, and uploads your folder. It has to be public, or the phone can't download from it. (To keep your code private, see [Keep your code private](#keep-your-code-private).)
- Used `git clone` instead of the ZIP? Run `git remote remove origin` first.

With an AI tool (after `gh auth login`), say: **"Put this folder on my GitHub as a new public repo called my-toolbox, following the README."**

### 3. Make your signing key

Android only installs an update if it's signed with the same key as the app on the phone. Make yours once:

```
scripts/make-key.sh
```

This creates `~/toolbox-key/release.jks` and saves its password in `android/keystore.properties`. `.gitignore` keeps both out of git.

**(you) Back up both files now**, somewhere safe: a password manager, a USB stick, a private cloud folder. If you lose the key, you can never update the app on your phone again. You'd have to uninstall it and lose its data. Nobody can recover the key for you.

### 4. Tell the app where to look for updates

In `android/gradle.properties`, set this line, with your GitHub user name and repo name:

```
updateUrl=https://github.com/<your-user>/my-toolbox/releases/latest/download/update.json
```

If you forget, step 5 stops and prints the line for your repo.

Steps 3 and 4 with an AI tool, say: **"Make my signing key and set updateUrl for my GitHub repo, following the README."**

Want your own app name or ID? Do it now, before step 5: see [Rename it](#rename-it).

### 5. Publish it

```
scripts/release.sh "First version"
git commit -am "Release 1.1"
git push
```

The script raises the version number (1.0 → 1.1), runs the tests, builds the app with your key and uploads it to your repo's **Releases** page, together with a small `update.json` that the app reads. The text in quotes is what the app shows as "what's new". If anything fails, the version number is put back and you can run it again. The first time it also downloads what the build needs, which can take several minutes (not timed). To try it without uploading, run `DRY_RUN=1 scripts/release.sh "…"`; the files land in `dist/`.

With an AI tool, say: **"Publish a new version with the note 'First version'."**

### 6. Install it on your phone (you)

On the phone, in Chrome (other browsers work much the same):

1. Open `github.com/<your-user>/my-toolbox/releases/latest`. `release.sh` printed this address too.
2. Under **Assets**, tap `toolbox-1.1.apk`. Chrome downloads it (about 9 MB) and says **File downloaded**. Tap **Open**, then tap the file in the list.
3. The first time, Android says "For your security, your phone currently isn't allowed to install unknown apps from this source." Tap **Settings**, turn on **Allow from this source**, and go back. Then tap the file again; it doesn't carry on by itself.
4. "Do you want to install this app?" Tap **Install**.
5. Google Play Protect steps in, because it hasn't seen your app before (it isn't in a store): **App scan recommended**. Tap **More details**, then **Install without scanning**. (If you tap **Scan app** instead, it may end with **Harmful app blocked**, as it did in our test. **More details → Install anyway** still installs it.)
6. "App installed." Tap **Open**. The Toolbox icon is on your phone now.

So you allowed two things: Chrome may install apps (asked once), and Play Protect lets this app through.

### 7. Add a tool, publish, update

1. Add a tool. With an AI tool, say: **"Add a tool that tracks how much water I drink, following AGENTS.md."** (Any tool you like; more in [Add a tool](#add-a-tool).)
2. Publish it, as in step 5: `scripts/release.sh "Water tool"`, then commit and push. Or say: **"Publish a new version with the note 'Water tool'."**
3. **(you)** On the phone:
   1. Open the app. The home screen says "Version 1.2 is available". The app checks at most once an hour, so right after you publish, go to **Settings** and tap **Check**.
   2. The first time, the button says **Allow**. Tap it, turn on **Allow from this source** for Toolbox, and go back. The button now says **Update**.
   3. Tap **Update**. Android asks "Do you want to update this app?" Tap **Update**.
   4. Play Protect shows **App scan recommended** again: **More details → Install without scanning**, as when you installed it. (In our test, **Scan app** ended with **Harmful app blocked**; **More details → Install anyway** installed it.)
   5. The app closes when it's done. Open it again: it's the new version, and your data is still there.

   From the second update on, you skip step 2. (We only tested the first update.)

That's the loop from now on: change something, publish, tap **Update**.

## Add a tool

The easy way: open the repo in an AI coding tool and say "add a ___ tool, following AGENTS.md". It copies the counter, renames it, adds it to the home screen and checks that it builds. Then publish it (step 5) and update the app on your phone.

By hand: follow [Add a tool in AGENTS.md](AGENTS.md#add-a-tool). In short, copy `android/feature-counter`, replace every `counter` in the copy with your tool's name, write its texts, and add one line in each of three files (`settings.gradle.kts`, `app/build.gradle.kts`, `Tools.kt`).

## Rename it

- **The name under the icon:** `app_name` in `android/app/src/main/res/values/strings.xml` (English) and `values-zh/strings.xml` (Chinese).
- **The app's ID:** `applicationId = "com.example.toolbox"` in `android/app/build.gradle.kts`. Change it to your own, like `io.github.yourname.toolbox` (lowercase letters, digits and dots). The package names in the code can stay as they are.
  - Change it before your first release (step 5). A new ID later makes a separate app on your phone. The old one stays, with its data, until you delete it.
  - Your own ID won't clash with anyone else's if Google asks you to register it (see [Google's developer verification](#googles-developer-verification)).

## How the updates work

- `scripts/release.sh` builds the app, signed with your own key. It writes the version and the file's sha256 checksum into `update.json`, and uploads both files to your GitHub repo's Releases.
- Each time the app comes to the front (at most once an hour), it reads `update.json`. If there's a newer version, the home screen and settings say so.
- When you tap **Update**, the app downloads the new version and checks the checksum. If it doesn't match, the file is deleted and nothing is installed. If it matches, Android's installer takes over and asks you to confirm. Android also refuses any update that isn't signed with the same key as the app on your phone.

So you don't need a server or a login. The trade-off: **the app file and `update.json` are public.** Anyone with the link can download your app, so never put passwords or tokens in it.

### Keep your code private

Make your repo private, create a second, empty public repo (say `my-toolbox-releases`), and put that one in `updateUrl`. `release.sh` uploads to whichever repo `updateUrl` names, and the phone downloads from there.

### Not using GitHub

`updateUrl` can be any `https://` address that serves the file directly. Run `release.sh` and put both files it makes in `dist/` into that one folder. The script tells you which.

## Other way: with a USB cable

Handy for trying the app before you set up GitHub, or for quick tests while you build a tool. It needs Android Studio and a USB cable that carries data.

1. In Android Studio, click **Open** and pick the **`android`** folder inside the repo (not the repo itself). Wait for the sync in the bottom right to finish.
2. On your phone, turn on USB debugging. Go to **Settings → About phone** and tap **Build number** 7 times. Then go to **Settings → System → Developer options** and turn on **USB debugging**. The menus vary a little between phone makers.
3. Plug the phone into the computer. When the phone asks "Allow USB debugging?", tap **Allow**.
4. In Android Studio, pick your phone at the top and click the green **▶ Run** button. "Toolbox" appears on your phone.

No Android phone? Make a virtual one in Android Studio's **Device Manager**, then click ▶. After a change, click **▶ Run** again: it installs over the old one and keeps your data.

From a terminal instead of Android Studio, in the repo folder: `. scripts/find-java.sh && (cd android && ./gradlew installDebug)`. (`find-java.sh` finds the Java inside Android Studio. It has been tried on a Mac only, not on Windows or Linux.)

**If you then switch to the no-cable way:** an app you installed with ▶ Run *before* you made your key (step 3) is signed with a temporary debug key from your computer, the same if you build on another computer. Android won't install your own key's version over it, so uninstall it from the phone first, and its data (like the count) goes with it. Do the switch early, before the app holds anything you care about. Once you have your key, ▶ Run uses it too, and the two ways install over each other.

## Google's developer verification

*Checked against Google's own pages on 30 December 2026. Rules may change; Google's pages are what counts.*

- Google now wants Android apps on "certified Android devices" (nearly every phone with Google Play) to be registered by a developer who has verified their identity. The first stage took effect on **30 September 2026** in **Brazil, Indonesia, Singapore and Thailand**, for apps installed from participating app stores (Google Play, Samsung, Xiaomi, OPPO, vivo, HONOR and others). Google says it will roll this out **worldwide in 2027**, with no date yet. ([Overview](https://developer.android.com/developer-verification), [blog post from March 2026, updated 29 September 2026](https://android-developers.googleblog.com/2026/03/android-developer-verification-rolling-out-to-all-developers.html))
- Apps you install yourself, like this one, aren't covered yet. Google's FAQ: "If you distribute your app through other stores, or if users sideload your app directly, these new verification requirements won't apply to your app yet." ([FAQ](https://developer.android.com/developer-verification/guides/faq))
- Installing over a USB cable (the [other way](#other-way-with-a-usb-cable)) **needs no verification.** The FAQ: "Apps installed using ADB won't require verification."
- There's a **free** option for personal use:
  - A "limited distribution account" costs nothing and needs no ID. You can share apps with up to 50 devices that have agreed to it. You need a Google account with 2-Step Verification, a Google payments profile and a contact email. ([Limited distribution](https://developer.android.com/developer-verification/guides/limited-distribution))
  - On the phone, an "advanced flow" lets you install apps from unverified developers after a one-time setup: turn on developer mode, restart, wait a day, then confirm with your fingerprint or PIN. ([FAQ](https://developer.android.com/developer-verification/guides/faq))
- What it means here: the FAQ also says "Unregistered apps can only be installed or updated when the advanced flow is enabled or by using ADB." Once the rules cover sideloaded apps where you live, installing from the browser and updating in the app will need either your app's ID registered (the free account is enough) or the advanced flow turned on. Installing over a USB cable keeps working. Google's pages don't say how the first stage has gone so far. That's why [Rename it](#rename-it) suggests an ID of your own.

## If something goes wrong

- **The terminal says "Unable to locate a Java Runtime" or "JAVA_HOME is not set".** The scripts look for the Java inside Android Studio in its usual places. If yours is somewhere else, set `JAVA_HOME` to its `jbr` folder. To run `./gradlew` yourself, start with `. scripts/find-java.sh && ` as shown in [Other way](#other-way-with-a-usb-cable).
- **The build says it can't find the SDK.** The build looks for the SDK where Android Studio puts it. If yours is somewhere else, set `ANDROID_HOME` or put `sdk.dir=<path>` in `android/local.properties`.
- **The phone won't install it over the app that's there (`INSTALL_FAILED_UPDATE_INCOMPATIBLE`, or a message that the app can't be installed).** The phone already has the app, signed with a different key. Uninstall it and install again. Its data is lost.
- **The update says the checksum doesn't match.** `update.json` and the app file came from different `release.sh` runs. Run `release.sh` again.
- **The app doesn't show the new version.** Go to **Settings** and tap **Check**. Right after publishing, GitHub can take a minute.

### Without Android Studio

You need JDK 17 or newer and the [Android command-line tools](https://developer.android.com/studio#command-line-tools-only). Accept the licences with `sdkmanager --licenses`, and set `ANDROID_HOME` to the SDK folder (or put `sdk.dir=<path>` in `android/local.properties`). The build downloads the rest of the SDK it needs.

## License

[MIT](LICENSE). Use it and change it however you like. The libraries it uses (Jetpack Compose, Material icons, the Gradle wrapper) are under the Apache 2.0 license.
