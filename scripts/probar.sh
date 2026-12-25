#!/usr/bin/env bash
# Lo mismo que corre GitHub: todas las pruebas, las capturas y el APK final.
# Al terminar junta las capturas en build/capturas-41mm.png y build/capturas-45mm.png.
set -euo pipefail
cd "$(dirname "$0")/.."
export ANDROID_HOME="${ANDROID_HOME:-$HOME/android-sdk}"
rm -rf app/build/capturas
./gradlew :reglas:test recordRoborazziDebug assembleRelease --continue --console=plain
python3 scripts/hoja.py
