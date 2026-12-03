#!/bin/bash
set -e
cd "$(dirname "$0")"

JAVA17_HOME="/usr/lib/jvm/java-17-openjdk-amd64"

rm -rf build && mkdir build
"$JAVA17_HOME/bin/javac" -cp "lib/*" -d build $(find src -name '*.java')

# usage : ./run.sh [url_api] [debut_url_qr] [dossier_cdn]
"$JAVA17_HOME/bin/java" -Djava.awt.headless=true -cp "build:lib/*" mg.itu.autonome.Main "$@"