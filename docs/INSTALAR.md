# Instalar en el reloj desde el teléfono

Todo se hace con el reloj y el teléfono. Va el nombre en español y, entre paréntesis, en inglés.
Los nombres en español del reloj pueden variar un poco.

## Una sola vez

**En el reloj**

1. Conectá el reloj al mismo Wi-Fi que el teléfono.
2. Ajustes (Settings) → Sistema (System) → Información (About) → Versiones (Versions).
3. Tocá 7 veces **Número de compilación** (Build number). Si pide el PIN, ponelo.
4. Volvé a Ajustes → **Opciones para desarrolladores** (Developer options).
5. Prendé **Depuración ADB** (ADB debugging).
6. Entrá en **Depuración inalámbrica** (Wireless debugging) y prendela. Si pregunta, elegí permitir siempre en esta red (Always allow on this network).

**En el teléfono**

7. Instalá **Wear Installer 2** (de freepoc) desde Play Store y abrila.
8. Escribí la **dirección IP** que muestra el reloj en Depuración inalámbrica (los números antes de los dos puntos) y tocá **Done**.
9. Menú de la app → **Pair with watch** → **Enable**.
10. En el reloj, dentro de Depuración inalámbrica, tocá **Vincular dispositivo nuevo** (Pair new device). Aparecen un código de 6 números y un puerto de 5.
11. En el teléfono escribí el código, un espacio y el puerto. Por ejemplo: `123456 37123`. Tocá **Done**. Tiene que decir **Pairing successful**.

## Cada versión

1. En el teléfono, abrí la página de **Releases** del repo y bajá `Vidas-….apk`. No lo abras: es para el reloj.
2. En el reloj, prendé **Depuración inalámbrica** y dejá esa pantalla abierta.
3. En Wear Installer 2, revisá la IP. Si pide un puerto, es el de esa pantalla (los números después de los dos puntos), no el de vincular.
4. **Custom APK** → elegí `Vidas-….apk` → **Install**.
5. Buscá **Vidas** en la lista de apps del reloj y abrila.
6. Al terminar, apagá **Depuración inalámbrica**: gasta batería.

No desinstales la versión anterior: la nueva va encima y así no se pierde la partida.

## Si algo falla

- **No conecta:** el puerto cambia cada vez que apagás y prendés la Depuración inalámbrica. Volvé a mirarlo.
- **Sigue sin conectar:** algunos Wi-Fi no dejan que los aparatos se vean entre sí. Prendé la zona Wi-Fi del teléfono y conectá el reloj ahí.
- **Dice que no está vinculado:** repetí los pasos 9 a 11.
- **Otro error al instalar:** sacale una captura y pasámela, sin desinstalar nada.
