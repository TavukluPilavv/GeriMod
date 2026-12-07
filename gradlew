#!/bin/sh
set -e

APP_HOME=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
GRADLE_OPTS="$GRADLE_OPTS -Dorg.gradle.appname=gradlew"

if command -v gradle >/dev/null 2>&1; then
    exec gradle "$@"
fi

WRAPPER_JAR="$APP_HOME/gradle/wrapper/gradle-wrapper.jar"
if [ -f "$WRAPPER_JAR" ]; then
    exec java $GRADLE_OPTS -classpath "$WRAPPER_JAR" org.gradle.wrapper.GradleWrapperMain "$@"
fi

echo "Hata: gradle veya gradle-wrapper.jar bulunamadi." >&2
exit 1
