#!/usr/bin/env bash
# Espera a que GitHub termine con el último commit pusheado y revisa el Release: que sea la versión
# de gradle.properties, la más nueva, con el identificador y la firma de siempre.
set -euo pipefail
cd "$(dirname "$0")/.."
export ANDROID_HOME="${ANDROID_HOME:-$HOME/android-sdk}"
repo=repos/tervaskanto90/LifeCounterWatch
version=$(sed -n 's/^vidas.versionName=//p' gradle.properties)
codigo=$(sed -n 's/^vidas.versionCode=//p' gradle.properties)
commit=$(git rev-parse HEAD)

for _ in $(seq 1 90); do
  estado=$(gh api "$repo/actions/runs?head_sha=$commit&per_page=1" --jq '.workflow_runs[0] | "\(.status) \(.conclusion) \(.html_url)"')
  case "$estado" in completed*) break ;; esac
  sleep 10
done
echo "$estado"
case "$estado" in "completed success"*) ;; *) exit 1 ;; esac

[ "$(gh api "$repo/releases/latest" --jq .tag_name)" = "v$version" ] || { echo "El último Release no es v$version"; exit 1; }
apk=$(mktemp -d)/app.apk
curl -sSfL -o "$apk" "https://github.com/tervaskanto90/LifeCounterWatch/releases/download/v$version/TerCounter-$version.apk"
herramientas="$ANDROID_HOME/build-tools/37.0.0"
esperada=$(openssl x509 -in firma/certificado.pem -outform DER | sha256sum | cut -d' ' -f1)
# Se guarda la salida entera antes de buscar: con "| grep -q" el programa a veces se corta y da falsa alarma.
firma=$("$herramientas/apksigner" verify --print-certs "$apk" 2> /dev/null)
datos=$("$herramientas/aapt2" dump badging "$apk" 2> /dev/null)
[[ "$firma" == *"$esperada"* ]] || { echo "La firma no es la de siempre"; exit 1; }
[[ "$datos" == *"name='io.github.tervaskanto90.lifecounter' versionCode='$codigo' versionName='$version'"* ]] || { echo "El APK no es $version ($codigo)"; exit 1; }
echo "v$version publicada, con la firma y el identificador de siempre"
