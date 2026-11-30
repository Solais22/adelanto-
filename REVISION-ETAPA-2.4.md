# Revisión de la etapa 2.4

La etapa se entrega en cuatro partes. Este documento se completa con cada una.

| Parte | Qué entra | Estado |
|---|---|---|
| 1. Guardado | Guardado real, estado a la vista, título editable, papelera, estados vacíos y de error | Hecha |
| 2. Word | Abrir y guardar `.docx` (`core:docx`) | Pendiente |
| 3. PDF | Exportar, compartir, imprimir, propiedades | Pendiente |
| 4. Plantillas | Plantillas con contenido, imágenes, `.txt`, `.md` y `.html` | Pendiente |

## Parte 1: guardado

### Cómo funciona

- El índice de documentos (nombre, fecha, páginas, favorito, papelera) está en una base de datos
  Room 3.
- El contenido de cada documento va en un archivo propio, no dentro de la base de datos: Android no
  puede leer filas de más de unos 2 MB y un documento largo puede pasarlos. Las instrucciones
  pedían la instantánea en Room; esta es la diferencia.
- Cada archivo se escribe aparte y se cambia por el anterior de una vez, así un cierre a medias no
  deja un documento incompleto.
- Se guarda como mucho 1,5 segundos después de escribir, y al salir del documento o de la app.
- El formato del archivo es propio (`DocumentCodec`) y conserva todo el modelo. Si el modelo gana
  un campo, una prueba falla hasta que el formato lo incluya.
- Un archivo dañado se avisa al abrirlo y no se sobrescribe.
- Lo de la papelera se borra a los 30 días; la limpieza ocurre al abrir la Biblioteca.

### Comprobado

- 317 pruebas de lógica, entre ellas ida y vuelta del formato, archivos dañados, papelera,
  autoguardado y cambios simultáneos.
- En un emulador de Android 14 (`tools/probar_en_emulador.py`, en GitHub Actions): crear un
  documento, escribir, cerrar la app a la fuerza, reabrir, guardar al salir sin esperar, mandar a
  la papelera y restaurar. El mismo recorrido confirmó que las píldoras de la cinta muestran su
  rótulo.

### Sin comprobar

- En un teléfono real.
- La apariencia de las pantallas nuevas: la prueba lee textos, no mira la imagen.
- Una caída de la app justo mientras escribe, y un teléfono sin espacio.

### Pendiente de esta parte

- No hay «historial» de versiones ni «propiedades» del documento (van en la parte 3).
- No hay recuperación con aviso «Recuperar documento»: con el guardado continuo, lo último escrito
  está al reabrir, salvo el último segundo y medio si el sistema cierra la app de golpe.
- Los documentos de ejemplo ya no aparecen: la app empieza vacía.
