# Revisión de la etapa 2.3: cinta de herramientas

Hecha el 29 de noviembre de 2026. La app compila en GitHub Actions; **nada de lo que sigue se ha
visto funcionando en un teléfono**, tampoco su aspecto.

## Criterios de aceptación

| Criterio | Estado |
|---|---|
| Cada botón ejecuta un comando y refleja el estado de la selección | Programado. Las excepciones se listan abajo |
| Las pestañas se parecen a las imágenes | Mismas pestañas en píldoras y panel de vidrio debajo. **Sin comparar en pantalla** |

Excepciones al primer criterio:

- Algunos botones no cambian el documento y por eso no son comandos del motor: abrir una paleta o
  una ventana, buscar, zoom y «Mostrar indicador de zoom».
- Los botones − y + no se apagan al llegar a su límite; ahí no hacen nada.

## Lo pedido en las instrucciones (§13)

| Pestaña | Hecho | No está |
|---|---|---|
| Inicio | Deshacer y rehacer, fuente, tamaño, color, resaltado, B I U S, sub y superíndice, mayúsculas, alineación, listas, sangría, interlineado, espacio antes y después, sangría especial, copiar, pegar y borrar formato, estilos, buscar y reemplazar | Dirección del texto |
| Insertar | Tabla por cuadrícula o con − y +, herramientas de tabla, salto de página, página en blanco, encabezado y pie, número de página, símbolo, fecha y hora | Imagen, forma, cuadro de texto, enlace |
| Diseño | Juegos de estilos, espaciado entre párrafos, color de página | Temas, marca de agua, bordes de página |
| Disposición | Márgenes (cuatro prefijados y a medida), orientación, tamaño (seis y a medida), salto de página, sangría y espaciado | Columnas, saltos de sección, numeración de líneas, guiones |
| Referencias | La pestaña no se muestra | Todo (etapa 3.1) |
| Revisar | Contador de palabras, caracteres y párrafos, del documento y de la selección | Ortografía, comentarios, control de cambios, comparar, restringir |
| Vista | Acercar, alejar, deslizador de 25 % a 500 %, ajustar al ancho, tamaño real, indicador de zoom, panel de navegación por títulos | Lectura, enfoque, reglas, cuadrícula, marcas, modo oscuro del documento |

Solo se ponen botones que funcionan. Lo que falta llegará así: imagen, en la 2.4 (necesita guardar
archivos); referencias y revisión, en la 3.1; formas, cuadros de texto, columnas, marca de agua y
vistas, en la 3.2. El resto todavía no tiene etapa asignada.

## Lo pedido en el PDF

| Punto | Estado |
|---|---|
| Selector de pestañas y panel | Hecho |
| Píldora sobre el teclado con páginas y «más» | Hecho. El número de páginas depende del ancho: en un teléfono de 360 dp salen tres, no dos |
| Barra superior con buscar, ajustar al ancho y deshacer | Hecho; el título editable es de la 2.4 |
| Filas y columnas de tabla y «Insertar tabla» | Hecho |
| Zoom de 25 % a 500 % e interruptor del indicador | Hecho |

## Corregido al revisar el código

- En «Márgenes a medida», aplicar sin cambiar nada movía unas milésimas los márgenes por el
  redondeo a centímetros y dejaban de reconocerse como «Moderados». Ahora un campo sin tocar
  conserva su medida exacta.
- «Rehacer» del menú ⋮ aparecía aunque no hubiera nada que rehacer.
- Faltaba la cuadrícula de tabla de la imagen de referencia.

La revisión la hizo quien escribió el código: la revisión independiente que se intentó se cortó
por el límite de uso y no dio resultados.

## Limitaciones

- Con el teléfono apaisado, la cinta desplegada deja poco sitio a la hoja; se recoge con su flecha.
- Al girar el teléfono la cinta se recoge y las ventanas abiertas se cierran.
- La búsqueda no distingue mayúsculas ni ofrece «palabra completa».
- El encabezado y el pie son texto sin formato, en una línea.
- Cambiar la hoja o los márgenes no reajusta el ancho de tablas e imágenes ya puestas.
- Las fuentes se ven con las letras del teléfono (sin remates, con remates o de ancho fijo).
- Un juego de estilos o un espaciado cambian los estilos; el formato puesto a mano se conserva.

## API nuevas

Todas del BOM de Compose 2026.11.01: `HorizontalPager` y `rememberPagerState`, `FlowRow`,
`LocalWindowInfo.containerSize`, `clearAndSetSemantics` y `KeyboardOptions.keyboardType`.
