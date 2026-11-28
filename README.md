# ADELANTO · Entrega 1

Interfaz de vidrio, componentes, rebote, navegación y pantallas con datos de ejemplo, sobre el
modelo de documento y el motor de la etapa 2.1.

> El código Android **todavía no se ha compilado con Gradle**. La lógica de Kotlin puro sí se
> compiló y probó. Ver "Comprobado y por comprobar".

## Módulos

```
app/                    actividad, navegación, barras flotantes, transición al editor
core/model/             documento inmutable (Kotlin puro)
core/engine/            Editor, comandos e historial (Kotlin puro)
core/designsystem/      tokens, tema, vidrio, rebote, componentes e iconos
core/ui/                piezas que unen datos y diseño (filas de documento, pestañas)
data/                   modelos, repositorio de ejemplo y preferencias (DataStore)
feature/home/           Inicio
feature/library/        Biblioteca
feature/templates/      Plantillas
feature/settings/       Ajustes, Apariencia, Edición, Acerca de y laboratorio (solo debug)
feature/editor/         hoja vacía, destino de la transición compartida
build-logic/            complementos de convención
gradle/libs.versions.toml
.github/workflows/      compilación del APK en GitHub
tools/verificar.sh      compila y prueba sin Gradle la lógica que no usa Android
```

`core/layout` y `core/docx` se crearán cuando tengan contenido (maquetación y archivos Word).

## Obtener el APK

### Con GitHub (sin computadora potente)

1. Crea un repositorio en GitHub y sube **el contenido** de esta carpeta a la raíz, incluida la
   carpeta oculta `.github`.
2. Abre la pestaña **Actions** y entra en "Compilar APK". Se ejecuta al subir cambios; también
   puedes pulsar **Run workflow**.
3. Al terminar, descarga **ADELANTO-apk** (un `.zip` con `app-debug.apk`) e instálalo en el
   teléfono. Android pedirá permiso para instalar apps de origen desconocido.
4. Si falla, descarga **registro-de-compilacion** y compártelo para corregir los errores.

### Con Android Studio

Abre la carpeta, espera la sincronización y ejecuta la app. Necesitas una versión compatible con
Android Gradle Plugin 9.5 y el SDK 37.1. Por terminal:

```
./gradlew assembleDebug testDebugUnitTest :core:model:test :core:engine:test
```

El wrapper se generó con Gradle 8.14.3 y apunta a la distribución 9.9.2. Para actualizar también el
`.jar` del wrapper: `./gradlew wrapper`.

## Qué probar en el teléfono

| Dónde | Prueba | Resultado esperado |
|---|---|---|
| Cualquier lista | Arrastrar más allá del borde y soltar | Se estira con resistencia y vuelve con un rebote |
| Ajustes > Apariencia | Apagar "Rebote al desplazar" | Vuelve el efecto normal de Android |
| Ajustes del sistema | Activar "Quitar animaciones" | Sin rebote ni animaciones de resorte |
| Apariencia | Arrastrar "Transparencia del vidrio" | Cambian en vivo las barras y las hojas |
| Apariencia | Arrastrar "Velocidad de animación" | Cambian la píldora, las transiciones y el rebote |
| Apariencia | Cambiar tema, acento, estilo y AMOLED; reabrir la app | Los cambios se conservan |
| Barra inferior | Tocar pestañas | La píldora se desliza y se estira |
| Inicio o Biblioteca | Desplazar rápido hacia abajo y luego subir | Las barras se ocultan y reaparecen |
| Biblioteca | Menú de un documento (pulsación larga) | Renombrar, duplicar, favorito, papelera con "Deshacer" |
| Documento | Abrirlo y usar el gesto Atrás | La miniatura se transforma en la hoja y regresa |
| Ajustes > Laboratorio | Solo en la versión debug | Rebote, píldora y deslizadores juntos |
| Accesibilidad | TalkBack y tamaño de letra grande | Controles anunciados y nada cortado |

Los datos son de ejemplo y viven en memoria: al cerrar la app los documentos vuelven al estado
inicial. Las preferencias sí se guardan.

## El vidrio y `HazeState`

- Cada pantalla (`GlassScaffold`) marca su fondo y su lista como **origen** del desenfoque. La
  barra superior contraída y las hojas lo **consumen** (`BackdropConsumer`).
- `AdelantoApp` marca el `NavHost` como origen; la barra inferior y la mini barra lo consumen.
- El estado se pasa con un `CompositionLocal`. Ningún efecto lee un origen que lo contenga.
- Las tarjetas dentro de listas no desenfocan: usan relleno translúcido.
- Android 11 o anterior: relleno más opaco, sin desenfoque.

## Rebote

`BounceOverscrollEffect` implementa `OverscrollEffect` (API estable) y se activa para toda la app con
`LocalOverscrollFactory` en `AdelantoTheme`. La resistencia usa c = 0,55 y al soltar vuelve con un
resorte.

## Motor de documentos (etapa 2.1)

```kotlin
val editor = Editor()
editor.execute("edit.insertText", CommandArgs.Text("Hola"))
editor.execute("select.all")
editor.execute("format.bold")
editor.commandState("format.bold").toggle   // ToggleState.ON
editor.execute("edit.undo")
editor.registry.search("negrita")            // buscador de comandos
```

La interfaz solo debe leer `editor.state` y llamar a `editor.execute`. `Editor` no es seguro entre
hilos.

| Prefijo | Comandos |
|---|---|
| `select.` | set, all, word, sentence, paragraph |
| `edit.` | insertText, newParagraph, deleteBackward, deleteForward, copy, cut, paste, findNext, replace, replaceAll, undo, redo |
| `format.` | bold, italic, underline, strikethrough, superscript, subscript, fontFamily, fontSize, color, highlight, clear, copy, paste, uppercase, lowercase, capitalize |
| `para.` | alignLeft, alignCenter, alignRight, justify, indentIncrease, indentDecrease, lineSpacing, spaceBefore, spaceAfter, indentStart, indentEnd, firstLineIndent, bullets, numbering, letters, restartNumbering |
| `style.` | apply, create, update |
| `insert.` | table, image, pageBreak |
| `table.` | insertRowBelow, insertColumnRight, deleteRow, deleteColumn, delete, mergeCells, splitCell, shading, borders, headerRow |
| `image.` | resize, rotate, crop, wrap, altText |
| `layout.` | pageSetup, portrait, landscape, header, footer, pageNumbers |
| `review.` | acceptAll, rejectAll, accept, reject |

Decisiones:

- Las medidas van en twips; el tamaño de fuente, en medios puntos (como en OOXML).
- Los offsets cuentan puntos de código. Borrar elimina un grafema completo.
- `DocPosition` añade `cell` a `(blockIndex, offset)` para situar el cursor dentro de una tabla.
- Escribir de corrido una palabra es un paso de deshacer; una pausa de más de 1 s o un cambio de
  selección cierra el grupo. Máximo 200 pasos.
- El autoformato de listas ("- ", "1. ", "a) ") se deshace por separado.

## Comprobado y por comprobar

Comprobado:

- 191 pruebas con el compilador de Kotlin (74 del modelo, 81 del motor, 36 de lógica de la app).
- El código Android no tiene errores de sintaxis, y sus importaciones de AndroidX y Haze existen en
  las firmas publicadas (las de AndroidX, tomadas de la rama principal, no de cada versión exacta).

Sin comprobar hasta compilar y ejecutar: compilación y avisos de Gradle, generación de código de
Hilt, aspecto real del desenfoque, orígenes de desenfoque anidados, sensación del rebote, transición
compartida, gesto Atrás predictivo, TalkBack y rendimiento.

## Limitaciones actuales

- El editor es una hoja vacía; el texto llega en la etapa 2.2.
- Compartir, Guardado y archivos, Copia de seguridad, Registros y el apoyo al desarrollo muestran
  un aviso: llegan en etapas posteriores o no están configurados.
- Room todavía no se usa.
- No hay tablas anidadas. Los límites de grafema no cubren las reglas de sílabas hangul ni índicas.
- Al abrir otro documento se conserva el portapapeles interno, pero sus referencias a listas y
  estilos pertenecen al documento de origen.
- El control de cambios al escribir y los comentarios llegan en la etapa 3.1; los comandos de
  archivo, en la 2.4; las macros, en la 3.3.
- El nombre de paquete es `com.adelanto`; se puede cambiar.
