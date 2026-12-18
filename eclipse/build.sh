#!/bin/sh
set -eu
cd "$(dirname "$0")"
: "${ECLIPSE_PLUGINS:?Set ECLIPSE_PLUGINS to the Eclipse plug-ins directory}"
mkdir -p build/classes dropins
javac -proc:none --release 17 -encoding UTF-8 -cp "$ECLIPSE_PLUGINS/*" -d build/classes src/lab/names/*.java
jar cfm dropins/lab.names_1.0.0.jar META-INF/MANIFEST.MF plugin.xml -C build/classes .
