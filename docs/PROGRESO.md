# Progreso

## Etapa 0: el camino (en curso)

**Hecho**

- App mínima para Wear OS que muestra el número de versión en grande.
- Capturas en pantalla redonda sin emulador, en 408 px (41 mm) y 456 px (45 mm).
- GitHub Actions compila, prueba, firma y publica el Release.
- Guía de instalación desde el teléfono: `docs/INSTALAR.md`.
- Secreto `CLAVE_FIRMA` cargado y Release 0.0.1 publicado y firmado.

**Pendiente**

- Instalar 0.0.1 y después 0.0.2 encima, en el reloj y desde el teléfono. Con eso termina la etapa.

## Cómo se publica una versión

1. Subir `vidas.versionName` y `vidas.versionCode` en `gradle.properties`.
2. Escribir `docs/releases/<versión>.md` con las tres líneas de qué probar.
3. Hacer push. Si esa versión no tiene Release y está el secreto, se publica sola.

## Decisiones

- **Identificador fijo:** `io.github.tervaskanto90.lifecounter`. No depende del nombre.
- **Firma:** la clave privada es solo de pruebas y vive en el secreto `CLAVE_FIRMA`. En el repo está solo el certificado (`firma/certificado.pem`), que es público. Si la clave se pierde, hay que desinstalar para cambiarla: GitHub no deja volver a leer un secreto.
- **Capturas:** Roborazzi con Robolectric, como en los ejemplos oficiales de Google para Wear OS.
- **App para instalar:** Wear Installer 2, con Bugjaeger de respaldo. Falta confirmarla en Wear OS 7.1.

## Lo que descubrimos

- El build `CP4A.261205.006` es Wear OS 7.1 (Android 17).
- En Wear OS 7, girar la muñeca es el gesto oficial de "volver". Hay que bloquearlo durante la partida para que no saque de la app. La documentación indica registrar ese gesto sin hacer nada (Etapa 1).
- Google desaconseja usar ese gesto oficial para otra cosa. El cambio de contador de la Etapa 4 va con un giro propio, leído del giroscopio.
- Deslizar hacia la derecha es "volver" en Wear OS. Conviene cambiar de contador deslizando en vertical (Etapa 3).
- Una app para Android 16 o más nuevo sigue visible con la muñeca baja, y se puede actualizar solo una vez por minuto. Para no volver a la carátula hace falta una Ongoing Activity o, desde Wear OS 7, una Live Update (Etapa 1).
- Instalar por depuración inalámbrica (ADB) no pide la verificación de desarrolladores de Google.
- Compose 1.13 obliga a compilar contra Android 37.1 o más nuevo. Se usa 37.2.
