# find-java.sh — make Java usable in this terminal, using the copy that comes with Android Studio.
#
# Android Studio brings its own Java, but a terminal (or an AI coding tool) doesn't know where it is, so
# ./gradlew and keytool can fail with "Unable to locate a Java Runtime" or "JAVA_HOME is not set".
# Run this first, in the same terminal or the same command, from the repo's root folder:
#
#   . scripts/find-java.sh && (cd android && ./gradlew installDebug)
#
# It keeps a Java that already works. Otherwise it looks in the usual Android Studio install folders and sets
# JAVA_HOME and PATH. Checked on macOS; the Windows (Git Bash) and Linux folders below are the usual ones but
# have not been tried. If Android Studio is somewhere else, set JAVA_HOME to its "jbr" folder yourself.
# make-key.sh and release.sh run this by themselves.

toolbox_java_ok() { [ -x "$1/bin/java" ] && "$1/bin/java" -version >/dev/null 2>&1; }

if [ -n "${JAVA_HOME:-}" ] && toolbox_java_ok "$JAVA_HOME"; then
  export PATH="$JAVA_HOME/bin:$PATH"   # JAVA_HOME already points at a working Java; use its keytool too
elif [ -z "${JAVA_HOME:-}" ] && java -version >/dev/null 2>&1 && keytool -help >/dev/null 2>&1; then
  :   # java on the PATH works (on macOS /usr/bin/java is only a stub that fails when no Java is installed)
else
  toolbox_found=""
  for toolbox_dir in \
    "/Applications/Android Studio.app/Contents/jbr/Contents/Home" \
    "$HOME/Applications/Android Studio.app/Contents/jbr/Contents/Home" \
    "/Applications/Android Studio Preview.app/Contents/jbr/Contents/Home" \
    "/c/Program Files/Android/Android Studio/jbr" \
    "$(cygpath -u "${LOCALAPPDATA:-}" 2>/dev/null)/Programs/Android Studio/jbr" \
    "/opt/android-studio/jbr" \
    "/usr/local/android-studio/jbr" \
    "$HOME/android-studio/jbr" \
    "/snap/android-studio/current/jbr"; do
    if toolbox_java_ok "$toolbox_dir"; then toolbox_found=$toolbox_dir; break; fi
  done
  if [ -n "$toolbox_found" ]; then
    export JAVA_HOME="$toolbox_found"
    export PATH="$JAVA_HOME/bin:$PATH"
    echo "Using the Java that comes with Android Studio: $JAVA_HOME"
  else
    echo "No working Java found. Install a JDK 17 or newer (README: \"Without Android Studio\")." >&2
    echo "If you have Android Studio (it includes Java) somewhere unusual, set JAVA_HOME to its \"jbr\" folder." >&2
    unset toolbox_found toolbox_dir
    return 1 2>/dev/null || exit 1
  fi
  unset toolbox_found toolbox_dir
fi
unset -f toolbox_java_ok
