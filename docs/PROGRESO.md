# Progreso

## Etapa 0: el camino (terminada)

- App mínima, capturas redondas sin emulador (408 px y 456 px), firma fija y Releases desde GitHub Actions.
- La 0.0.2 se instaló en el reloj desde el teléfono, con GeminiMan WearOS Manager.

## Etapa 1: una vida (0.1.0 publicada, falta probarla en el reloj)

**Hecho**

- Reglas en Kotlin puro (`reglas/`): la partida es una lista de eventos y se guarda como texto.
- Commander 40, Clásica 20 u otro número. Corona y toque, acumulado que se confirma solo a los 1,5 segundos, deshacer, historial y partida nueva con confirmación.
- La partida se guarda en cada cambio confirmado y al salir.
- Con la muñeca baja queda solo el número, en gris sobre negro. Deslizar o girar la muñeca no cierra la app durante la partida.
- Se actualiza sola desde los Releases de GitHub (`Actualizador.kt`, `BuscarActualizacion.kt`).
- La 0.1.1 es igual a la 0.1.0: sirvió para comprobar que se instala sola.

**Pendiente: solo se puede comprobar en la muñeca**

- Sensibilidad de la corona (`PIXELES_POR_PUNTO` en `Corona.kt`) y fuerza del tic.
- Que no vuelva a la carátula y que el giro de muñeca no la cierre.

## Etapa 2: dos jugadores (0.2.0)

- En el inicio se elige **1 jugador** o **2 jugadores**, y queda recordado.
- El rival va arriba y yo abajo, cada uno con su color. Tocar el lado apagado solo lo elige; la corona y los toques cambian el lado elegido.
- Vibración distinta y número en rojo al llegar a cero.
- El inicio entra con letra gruesa, y **Actualizar sola** explica dónde se da el permiso.
- Las partidas guardadas con versiones anteriores siguen después de actualizar.
- Arreglado: si se cerraba y reabría la app justo mientras guardaba, se podía perder el último cambio.

## Etapa 3: otros contadores (0.3.0)

- Deslizando hacia arriba o abajo se pasa entre veneno, vida y daño de comandante. Hacia el costado sigue siendo "volver".
- Con un jugador en Commander hay tres comandantes rivales; con dos, el del otro. La Clásica lleva solo vida y veneno.
- El daño de comandante baja la vida en el mismo paso, y deshacer revierte las dos cosas.
- Aviso en rojo, con vibración distinta, a los 21 del mismo comandante, 10 de veneno o vida 0.
- La corona la recibe la página a la vista. Puesta alrededor de todas las páginas, no respondía hasta deslizar una vez.

## Etapa 4: girar la muñeca (0.4.0)

- Experimental y apagado por defecto. Se prende en **Ajustes**, desde el inicio o el menú de la partida, con tres sensibilidades y un lugar para probarlo.
- Una ida y vuelta rápida, con el brazo quieto antes y después, pasa al contador siguiente. Nunca cambia un número.
- Usa el giroscopio directo. El gesto propio de Wear OS significa "volver", y Google pide no darle otro uso.
- El sensor solo mide con la pantalla activa y la partida o los Ajustes a la vista.
- Los límites se probaron con movimientos simulados. Falta ajustarlos con el uso real, sobre todo al barajar.
- Descubierto: animar el pase entre páginas que no son vecinas se corta, porque cada página toma el foco de la corona al cruzarla.

## Estética y animaciones (0.5.0)

- Aro en el borde: la vida que queda respecto del inicio, o cuánto falta para perder por veneno o comandante. Con dos jugadores, medio aro para cada uno.
- Letra Barlow Condensed (licencia libre OFL, copia en `app/src/main/assets/licencias`): los números entran un 40 % más altos.
- El número salta al cambiar, el lado tocado destella, lo acumulado cae hacia el número y las pantallas cambian con una transición corta. Al perder, el borde late en rojo tres veces.
- En bajo consumo no hay aro ni animaciones: solo los números.
- Ícono nuevo: el aro de dos colores con una T.
- Descubierto: los estilos de texto de Wear traen su propia letra, y `defaultFontFamily` no los cambia. Hay que copiar cada estilo.

## Actualización a la vista (0.5.1)

- El inicio muestra si hay una versión nueva y la instala con un toque (`Novedades.kt`).

## Sin ícono al salir (0.5.2)

- El aviso de "partida en curso" (Ongoing Activity) deja un ícono en la carátula. Ahora está solo mientras se usa la app: al salir se quita, y al volver a entrar reaparece. La partida queda guardada igual.
- Si la app deja de verse porque se apagó la pantalla, el aviso se queda: sin él, el reloj volvería a la carátula en medio de la partida.
- Descubierto: `MainActivity` no se puede abrir en Robolectric, porque `rememberAmbientModeManager` usa clases que solo están en el reloj. Lo que dependa de entrar y salir va en una función aparte, como `AvisoMientrasSeUsa`.

## Quién empieza y dados (0.6.0)

- Al empezar de a dos se sortea quién arranca y lo dice en el medio, sin sumar toques, hasta el primer cambio. No se guarda con la partida: si el reloj cierra la app antes de ese cambio, deja de decirlo.
- En el menú, **Dados** tira un dado de 6, una moneda o uno de 20. No toca la partida.
- Dados y Ajustes van lado a lado para que los últimos cambios se sigan viendo sin deslizar.
- Descubierto: en la línea del medio, un texto más ancho que el lugar libre achica el botón del menú. "Empieza el rival" va con letra más chica por eso.

## Película, historial y compañía (0.7.0)

- **Terminar**, en el menú cuando hay cambios, dibuja la vida alrededor del reloj (`PantallaFinal.kt`, cuentas en `Resumen.kt`). Ahí se anota si ganó y se pide revancha. **Partida nueva** sigue descartando sin anotar.
- **Historial** (`historial.txt`): un renglón por partida, con la partida entera adentro. Un renglón roto no arrastra a los demás. Guarda las últimas 300, solo en el reloj.
- **Mazo:** cinco juegos de colores (`Tema.kt`), que también separan el historial. El nombre queda guardado: no cambiarlo.
- **Impuesto:** es un contador más, una página arriba del veneno. No hace perder ni baja la vida.
- **Hora de inicio:** renglón opcional `empezo` en el archivo de la partida. Las guardadas antes no lo tienen y se leen igual; ahí no se muestra el tiempo.
- **Latido:** con un cuarto de la vida inicial o menos. Nunca en bajo consumo.
- **Sentir la vida** con dos dedos apoyados: en el reloj no funcionó. Se cambió en la 0.7.1.
- **Dictar:** usa la pantalla de dictado del reloj, sin permiso nuevo para la app. Se pide que no use internet, pero el reloj puede mandar el audio a Google: por eso viene apagado y lo dice en Ajustes. Siempre se confirma con un toque.

## El agente de mejoras

- Cada dos días busca ideas en apps parecidas, hace una mejora y publica una versión. Sus reglas están en [AGENTE.md](AGENTE.md) y la lista de ideas en [mejoras.md](mejoras.md).
- Trabaja en la rama `claude/agente-tercounter`.
- `scripts/`: preparar una máquina nueva, probar todo y verificar un Release.

## Cómo se publica una versión

1. Subir `vidas.versionName` y `vidas.versionCode` en `gradle.properties`.
2. Escribir `docs/releases/<versión>.md` con las tres líneas de qué probar.
3. Hacer push. Si esa versión no tiene Release y está el secreto, se publica sola.

## Decisiones

- **Nombre:** TerCounter, desde la 0.2.0. Antes, "Vidas".
- **Etapas sin espera:** desde el 25/12/2026 las etapas se publican una detrás de otra, sin esperar la prueba en el reloj.
- **Identificador fijo:** `io.github.tervaskanto90.lifecounter`. No depende del nombre.
- **Firma:** la clave privada es solo de pruebas y vive en el secreto `CLAVE_FIRMA`. En el repo está solo el certificado (`firma/certificado.pem`), que es público. Si la clave se pierde, hay que desinstalar para cambiarla: GitHub no deja volver a leer un secreto.
- **Capturas:** Roborazzi con Robolectric, como en los ejemplos oficiales de Google para Wear OS.
- **App para instalar:** GeminiMan WearOS Manager, confirmada en el Pixel Watch 3 con Wear OS 7.1.
- **Actualización sola:** la app consulta el último Release y se instala encima con el instalador de Android, sin Play Store ni servidor propio. Android exige la misma firma. Necesita que el repo siga siendo público: si pasa a privado, deja de encontrar versiones.
- **Cuándo se actualiza:** una vez por día mientras carga, y al salir sin partida en curso. El inicio también busca al abrirse y muestra **Actualizar a…**; con la app a la vista solo se instala si lo tocan, porque instalar la cierra. Jugar no usa internet.

## Lo que descubrimos

- El build `CP4A.261205.006` es Wear OS 7.1 (Android 17).
- En Wear OS 7, girar la muñeca es el gesto oficial de "volver". Hay que bloquearlo durante la partida para que no saque de la app. La documentación indica registrar ese gesto sin hacer nada (Etapa 1).
- Google desaconseja usar ese gesto oficial para otra cosa. El cambio de contador de la Etapa 4 va con un giro propio, leído del giroscopio.
- Deslizar hacia la derecha es "volver" en Wear OS. Conviene cambiar de contador deslizando en vertical (Etapa 3).
- Una app para Android 16 o más nuevo sigue visible con la muñeca baja, y se puede actualizar solo una vez por minuto. Para no volver a la carátula hace falta una Ongoing Activity o, desde Wear OS 7, una Live Update (Etapa 1).
- Instalar por depuración inalámbrica (ADB) no pide la verificación de desarrolladores de Google.
- Compose 1.13 obliga a compilar contra Android 37.1 o más nuevo. Se usa 37.2.
- La conexión del reloj usa el puerto que muestra Depuración inalámbrica, no el 5555.
- Una app puede actualizarse a sí misma sin preguntar si tiene permiso para instalar apps, declara `UPDATE_PACKAGES_WITHOUT_USER_ACTION` y apunta a un Android reciente. La documentación no dice nada de relojes, pero en el Pixel Watch 3 funciona.
- Google va a extender en 2027 la verificación de desarrolladores a todas las apps. Instalar por ADB queda exento, pero la actualización sola podría dejar de andar. Hoy la documentación habla solo de teléfonos y tablets. Si llega al reloj, hay una cuenta gratuita para hasta 50 dispositivos.
- En el Pixel Watch 3 con Wear OS 7.1, el pedido de Android para abrir "Instalar apps desconocidas" (`ACTION_MANAGE_UNKNOWN_APP_SOURCES`) lleva a los ajustes generales. El permiso se da una vez por ADB con `appops`, desde GeminiMan, y se conserva al actualizar.
- **Confirmado en el reloj:** la 0.1.0 se actualizó sola a la 0.1.1, sin Play Store y sin instalar a mano.
- La 0.1.1 no se actualizó sola a tiempo: solo buscaba al salir del inicio o cargando, sin mostrar nada, y con la pantalla apagada el reloj posterga ese trabajo. Desde la 0.5.1 el inicio lo muestra y la búsqueda al salir tiene prioridad.
- Para saber si el reloj ya bajó una versión se puede mirar el contador de descargas del APK en el Release. Hay que restar una de los robots y una por cada corrida de `scripts/verificar-version.sh`.
- El reloj puede tener activado el texto en negrita, que ensancha las letras. Hay capturas con letra gruesa para controlarlo.

## Sentir la vida, de nuevo (0.7.1)

- En el reloj, los dos dedos de la 0.7.0 no hicieron vibrar la vida. No se sabe si fallaba el gesto o la vibración, así que se cambiaron los dos.
- Ahora es **un dedo quieto en el medio** (`DondeToca` en `Piezas.kt`). En los costados, mantener apretado sigue yendo de a cinco.
- La vibración usa `USAGE_ACCESSIBILITY`: Android apaga las de uso "tocar" cuando está apagado el ajuste de vibrar al tocar. Ninguna de las dos vibra con el ahorro de batería. Las cortas pasaron de 70 a 100 ms.
- Se enciende una luz detrás del número. Si hay luz y no vibra, el problema es la vibración; si no hay luz, es el gesto.
- En Ajustes, **Sentir la vida** vibra 23 para probarlo sin gesto.
- Falta saber si en la muñeca se siente y se cuenta bien.

## Cuántos rivales (0.8.0)

- En el inicio, con un jugador, un toque pasa de 1 a 5 rivales y queda recordado. De siempre eran 3 y sigue siendo así si no se toca.
- No suma toques para empezar: está más abajo, después de **Otro número**. La Clásica sigue sin comandantes.
- La cantidad ya se guardaba con cada partida, así que las viejas se leen igual y la revancha la respeta.
- Cada tema tiene cinco colores de comandante. Los dos últimos se parecen un poco a otros: el número del rival ayuda.
