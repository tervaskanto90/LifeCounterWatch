#!/usr/bin/env bash
# Deja una máquina nueva de la nube lista para compilar y probar. Se puede correr varias veces.
set -euo pipefail
export ANDROID_HOME="${ANDROID_HOME:-$HOME/android-sdk}"
herramientas="$ANDROID_HOME/cmdline-tools/latest"

if [ ! -x "$herramientas/bin/sdkmanager" ]; then
  base=https://dl.google.com/android/repository
  paquete=$(curl -sSfL "$base/repository2-3.xml" | grep -oE 'commandlinetools-linux-[0-9]+_latest.zip' | sort -t- -k3 -n -u | tail -1)
  temporal=$(mktemp -d)
  curl -sSfL -o "$temporal/herramientas.zip" "$base/$paquete"
  unzip -q "$temporal/herramientas.zip" -d "$temporal"
  mkdir -p "$ANDROID_HOME/cmdline-tools"
  mv "$temporal/cmdline-tools" "$herramientas"
  rm -r "$temporal"
fi

yes 2> /dev/null | "$herramientas/bin/sdkmanager" --licenses > /dev/null 2>&1 || true
"$herramientas/bin/sdkmanager" "platforms;android-37.2" "build-tools;37.0.0" > /dev/null

# Maven Central suele rechazar a la nube por exceso de pedidos: se usa el espejo de Google.
mkdir -p "$HOME/.gradle/init.d"
cat > "$HOME/.gradle/init.d/espejo.init.gradle.kts" <<'GRADLE'
val espejo = "https://maven-central.storage-download.googleapis.com/maven2/"
fun RepositoryHandler.usarEspejo() = all {
    if (this is MavenArtifactRepository && url.toString().contains("repo.maven.apache.org")) setUrl(espejo)
}
beforeSettings {
    pluginManagement.repositories.usarEspejo()
    dependencyResolutionManagement.repositories.usarEspejo()
}
GRADLE

python3 -c "import PIL" 2> /dev/null || pip install -q pillow
echo "Listo. SDK en $ANDROID_HOME"
