#!/bin/sh
# Compila dist/modpack-updater-1.2.0.jar (solo necesita JDK 21).
set -e
rm -rf build && mkdir -p build/stubs build/classes dist
javac --release 21 -d build/stubs $(find stubs -name '*.java')
javac --release 21 -cp build/stubs -d build/classes $(find src/main/java -name '*.java')
cp src/main/resources/fabric.mod.json build/classes/
jar --create --file dist/modpack-updater-1.2.0.jar -C build/classes .
