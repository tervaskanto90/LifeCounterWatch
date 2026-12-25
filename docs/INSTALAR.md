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

7. Abrí **GeminiMan WearOS Manager** (de Play Store).
8. Tocá **REQUEST WATCH NETWORK ADDRESS** para que traiga la dirección del reloj. Si no la trae, escribí la que muestra el reloj en Depuración inalámbrica.
9. En el reloj, dentro de Depuración inalámbrica, tocá **Vincular dispositivo nuevo** (Pair new device). Aparecen un código de 6 números y un puerto.
10. Copiá ese código y ese puerto en la app del teléfono para vincular.

## Instalar

1. En el teléfono, abrí la página de **Releases** del repo y bajá `Vidas-….apk`. No lo abras: es para el reloj.
2. En el reloj, prendé **Depuración inalámbrica** y dejá esa pantalla abierta.
3. En la app, poné la IP y el puerto de **esa** pantalla y tocá **CONNECT**. No uses el puerto 5555 ni el de vincular.
4. Tocá **Install APK file** y elegí `Vidas-….apk`.
5. Al terminar, apagá **Depuración inalámbrica**: gasta batería.

No desinstales la versión anterior: la nueva va encima y así no se pierde la partida.

## Que se actualice sola (desde la 0.1.0, una sola vez)

El botón **Actualizar sola** del reloj abre los ajustes generales, porque el Pixel Watch 3 no lleva directo a ese permiso. Se da desde el teléfono:

1. Conectá GeminiMan con el reloj, igual que para instalar.
2. En GeminiMan, buscá la opción para ejecutar comandos (**ADB shell**), pegá esta línea y ejecutala:

   ```
   appops set io.github.tervaskanto90.lifecounter REQUEST_INSTALL_PACKAGES allow
   ```

   Si no la toma, probá con `adb shell ` adelante. Si sale bien, lo normal es que no muestre ningún mensaje.
3. Abrí **Vidas** en el reloj, sin una partida en curso. Si arriba dice el número de versión en lugar de **Actualizar sola**, quedó activado.

Desde ahí busca versiones nuevas una vez por día mientras el reloj carga, y también cuando salís de la app sin una partida en curso. Necesita que el reloj tenga internet en ese momento, por Wi-Fi o a través del teléfono. Nunca se instala mientras la tenés abierta.

Si el reloj no la deja instalarse en silencio, vas a ver el aviso **Hay una versión nueva**: tocalo y confirmá.

## Si algo falla

- **"Wireless debugging is disabled on the watch":** prendé Depuración inalámbrica en el reloj. Si se apaga sola, revisá que el reloj siga conectado al Wi-Fi.
- **No conecta:** el puerto cambia cada vez que apagás y prendés la Depuración inalámbrica. Volvé a mirarlo.
- **Sigue sin conectar:** algunos Wi-Fi no dejan que los aparatos se vean entre sí. Prendé la zona Wi-Fi del teléfono y conectá el reloj ahí.
- **Dice que no está vinculado:** repetí los pasos 9 y 10.
- **Otro error al instalar:** sacale una captura y pasámela, sin desinstalar nada.
