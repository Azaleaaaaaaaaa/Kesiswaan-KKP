#!/bin/sh
DIR="$(cd "$(dirname "$0")" && pwd)"
WRAPPER_JAR="$DIR/.mvn/wrapper/maven-wrapper.jar"

if [ ! -f "$WRAPPER_JAR" ]; then
    echo "[ERROR] Maven wrapper jar tidak ditemukan di $WRAPPER_JAR"
    exit 1
fi

exec java "-Dmaven.multiModuleProjectDirectory=$DIR" -cp "$WRAPPER_JAR" org.apache.maven.wrapper.MavenWrapperMain "$@"