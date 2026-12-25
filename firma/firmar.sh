#!/usr/bin/env bash
# Firma un APK con la clave fija de pruebas.
# Uso: CLAVE_FIRMA=... firma/firmar.sh entrada.apk salida.apk
# CLAVE_FIRMA es la clave privada (PKCS8 en base64). Nunca se guarda en el repo.
set -euo pipefail

entrada=$1
salida=$2
certificado="$(dirname "$0")/certificado.pem"
herramientas="${ANDROID_HOME:?}/build-tools/37.0.0"

clave=$(mktemp)
trap 'rm -f "$clave"' EXIT
if ! printf '%s' "${CLAVE_FIRMA:?}" | tr -d '[:space:]' | base64 -d > "$clave" 2>/dev/null; then
    echo "::error::CLAVE_FIRMA está incompleta o mal copiada."
    exit 1
fi

# La clave tiene que ser la pareja del certificado: si no, la versión nueva no se instalaría encima.
publica_clave=$(openssl pkey -inform DER -in "$clave" -pubout 2>/dev/null || true)
publica_certificado=$(openssl x509 -in "$certificado" -noout -pubkey)
if [ "$publica_clave" != "$publica_certificado" ]; then
    echo "::error::CLAVE_FIRMA no corresponde a firma/certificado.pem."
    exit 1
fi

"$herramientas/apksigner" sign --key "$clave" --cert "$certificado" --out "$salida" "$entrada"
"$herramientas/apksigner" verify --verbose --print-certs "$salida"
"$herramientas/zipalign" -c -P 16 4 "$salida"
