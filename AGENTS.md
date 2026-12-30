# AGENTS.md — guide for AI coding tools

This repository is a small Android app that its owner installs only on their own phone(s): a shell with a home
screen and settings, and a few tools, each in its own module. The owner may never have written Android code.
Keep changes small and readable, and explain in plain words what you changed and how to try it.

## Layout

```
android/
  settings.gradle.kts   the list of modules
  gradle.properties     updateUrl (optional automatic updates; empty = off)
  app/                  the shell: MainActivity (navigation), HomeScreen, SettingsScreen, Tools.kt (the tool list),
                        Updater + UpdateFeed + UpdateCard (automatic updates)
  core/                 shared by every tool: Tool (the interface), ToolboxTheme and Type (colours, text sizes),
                        Page / Section / Item / Divider (common screen pieces)
  feature-counter/      the example tool, and the template for new tools
scripts/
  make-key.sh           makes the owner's signing key and android/keystore.properties
  release.sh            builds a signed release, writes update.json, uploads to GitHub Releases (see "Publish")
  find-java.sh          finds a working Java (Android Studio's own if needed); the two scripts above use it
```

Rules the build enforces: `app` depends on `core` and every `feature-*`; a `feature-*` depends only on `core`.
A tool never imports another tool or `app` (it does not compile). Code two tools need goes into `core`.

## Add a tool

Example: the owner asks for "a water tracker". Pick a short lowercase name, here `water`, and copy the counter:

1. `cp -r android/feature-counter android/feature-water`, then delete `android/feature-water/build` if it exists.
2. Inside `android/feature-water/` only, replace `counter` with `water` and `Counter` with `Water` everywhere:
   folder names (`src/main/java/com/example/toolbox/counter/`, the same under `src/test/java/`), file names
   (`CounterTool.kt` → `WaterTool.kt`, …) and file contents. That one rule changes, as needed:
   - the package (`com.example.toolbox.water`) and `namespace` in `build.gradle.kts`;
   - the classes (`WaterTool`, `Water`, `WaterScreen`, `WaterTest`) and the tool's `id = "water"`;
   - the string names (`water_…` in `res/values/strings.xml` and `res/values-zh/strings.xml`). They must be unique
     across all modules, or one module's text silently replaces another's;
   - the storage name (SharedPreferences `"water"`), so the new tool does not share the counter's data.

   Then write the tool's texts (English in `values/`, Chinese in `values-zh/`) and pick an icon from
   `Icons.Rounded` (only `material-icons-core` is included:
   https://developer.android.com/reference/kotlin/androidx/compose/material/icons/Icons).
   `grep -ri counter android/feature-water` must print nothing.
3. `android/settings.gradle.kts`: add `include(":feature-water")`.
4. `android/app/build.gradle.kts`: add `implementation(project(":feature-water"))`.
5. `android/app/src/main/java/com/example/toolbox/Tools.kt`: import `com.example.toolbox.water.WaterTool` and add
   it to `tools`.
6. Now change the copied code into the tool that was asked for. Keep one screen per tool when possible
   (`Tool.Screen`), use `Page` / `Section` / `Item` from `core`, and `MaterialTheme.colorScheme` colours (light and
   dark both work then).
7. Check: `cd android && ./gradlew testDebugUnitTest assembleDebug`. Install with `./gradlew installDebug` when a
   phone or emulator is connected. The tool's card shows on the home screen. Then tell the owner how to get it onto
   their phone: publish a new version (see "Publish") and tap Update in the app. If they use the USB cable
   instead: click ▶ Run in Android Studio again, or `./gradlew installDebug`. Either way the data stays.

## Publish (the owner's phone installs from GitHub Releases, no cable)

The README's "Put it on your phone" is the main way. What you can run for the owner, from the repo's root folder:

- First time only: `scripts/make-key.sh`, then set `updateUrl=https://github.com/<user>/<repo>/releases/latest/download/update.json`
  in `android/gradle.properties` for the GitHub repo this folder is pushed to (`git remote get-url origin`).
  Never make a second key if `android/keystore.properties` exists, and remind the owner to back up both files
  that make-key.sh names.
- Each release: `scripts/release.sh "<what changed, one short line>"`, then `git commit -am "Release <version>"`
  and `git push`. If it fails, it puts the version number back; fix the cause and run it again.
  `DRY_RUN=1 scripts/release.sh "…"` builds without uploading.
- Then tell the owner the phone part (they do it themselves): the first time, open
  `https://github.com/<user>/<repo>/releases/latest` in the phone's browser and install the `.apk`; after that, the
  app shows "Version x is available" (or Settings → Check) and they tap Update.

The owner has to do these themselves: `gh auth login`, backing up the key, and every tap on the phone. Do not create
a GitHub repo, change a repo's visibility or delete releases unless the owner asked for exactly that.

## Conventions

- Every text the user sees is a string resource: English in `values/strings.xml` (the default, shown for every
  language except Chinese), Chinese in `values-zh/strings.xml`. Add both. Names start with the module's prefix
  (`counter_`, `core_`, none for `app`). To support another language, add `values-<code>/strings.xml` (for example
  `values-fr`) in each module.
- Data stays on the phone (SharedPreferences, or files in `context.filesDir`). Logic that can be tested goes into a
  class without Android types, with a JVM unit test next to it (see `Counter` and `CounterTest`).
- New libraries: only from `google()` / `mavenCentral()`, with an open-source licence, and only when the platform
  or the existing ones cannot do it. Say why in the commit message.
- Permissions a tool needs go into that tool's `src/main/AndroidManifest.xml`.

## Tests

```
cd android
./gradlew testDebugUnitTest      # unit tests of all modules (JVM, no phone needed)
./gradlew assembleDebug          # build; the APK is app/build/outputs/apk/debug/app-debug.apk
./gradlew installDebug           # build and install on the connected phone / emulator
```

Run the unit tests and the build before saying a change is done.

If `./gradlew` fails with "Unable to locate a Java Runtime" or "JAVA_HOME is not set", the owner probably has
Android Studio but no separate Java. Run `scripts/find-java.sh` first, in the same shell command, from the repo's
root folder; it uses the Java inside Android Studio:

```
. scripts/find-java.sh && (cd android && ./gradlew testDebugUnitTest assembleDebug)
```

It looks in the usual Android Studio folders on macOS, Windows (Git Bash) and Linux; only the macOS ones have been
tried. If it finds nothing, ask the owner where Android Studio is and set `JAVA_HOME` to its `jbr` folder. Do not
change `gradlew`.

## Do not change (without the owner saying so, and telling them what it costs)

- `applicationId` in `android/app/build.gradle.kts`, once the app is installed for real. A new one installs a
  second, separate app; the old one keeps the data.
- The signing key (`android/keystore.properties` and the `.jks` it points to). An app signed with another key
  cannot update the installed one: the owner would have to uninstall, and the data goes with it.
- Storage formats: SharedPreferences file names and keys (`"counter"` / `"count"`, `"update"`), file names and
  their content. Installed phones have data in them. If a format must change, read the old one and convert it.
- `android:name=".App"` and `.MainActivity` in the manifest.
- `versionCode` only goes up (scripts/release.sh does it). Android refuses to install a lower one over a higher one.

## Secrets

- Never commit `android/keystore.properties`, `*.jks`, `*.keystore`, `local.properties`, passwords, API tokens or
  personal data. `.gitignore` covers the first ones; check `git status` before committing.
- Anything inside the APK is public: with automatic updates the APK is on a public download link. Do not put
  tokens or passwords into the app or into `gradle.properties`. If a tool needs a secret (an API key), it belongs on
  a server the owner controls; ask the owner before adding one.
