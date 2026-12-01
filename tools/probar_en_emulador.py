#!/usr/bin/env python3
"""Prueba de humo en un emulador: instala el APK y recorre lo esencial con adb.

Uso: python3 tools/probar_en_emulador.py ruta/al/app-debug.apk

Escribe en el registro los textos de cada pantalla. No sustituye a probar en un teléfono:
no juzga cómo se ve la app.
"""
import io
import os
import re
import subprocess
import sys
import tempfile
import time
import xml.etree.ElementTree as ET
import zipfile

PACKAGE = "com.amaranto.app"
ACTIVITY = PACKAGE + "/.MainActivity"
MARK = "HolaAmaranto"
WORD_MARK = "TextoDeWord"
WORD_NAME = "informe_prueba.docx"
WORD_MIME = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
DOWNLOADS = "/sdcard/Download"


def adb(*args, check=True):
    result = subprocess.run(["adb", *args], capture_output=True, timeout=180)
    if check and result.returncode != 0:
        raise RuntimeError(f"adb {' '.join(args)}: {result.stderr.decode(errors='replace')}")
    return result.stdout.decode(errors="replace")


def screen():
    """Nodos visibles con texto o descripción: (texto, descripción, (x1, y1, x2, y2))."""
    for _ in range(6):
        adb("shell", "rm", "-f", "/sdcard/pantalla.xml", check=False)
        adb("shell", "uiautomator", "dump", "/sdcard/pantalla.xml", check=False)
        xml = adb("exec-out", "cat", "/sdcard/pantalla.xml", check=False)
        if xml.startswith("<?xml"):
            nodes = []
            for node in ET.fromstring(xml).iter("node"):
                text, description = node.get("text", ""), node.get("content-desc", "")
                if text or description:
                    bounds = tuple(map(int, re.findall(r"-?\d+", node.get("bounds", ""))))
                    nodes.append((text, description, bounds))
            return nodes
        time.sleep(2)
    raise RuntimeError("No se pudo leer la pantalla")


def show(title):
    print(f"--- {title}")
    for text, description, (x1, y1, x2, y2) in screen():
        label = text or f"[{description}]"
        print(f"    {label!r} {x2 - x1}x{y2 - y1} en {x1},{y1}")


def alive(step):
    log = adb("logcat", "-d", "-v", "brief", "AndroidRuntime:E", "*:S", check=False)
    if "FATAL EXCEPTION" in log:
        print(log)
        raise AssertionError(f"La app se cerró con un error ({step})")
    if not adb("shell", "pidof", PACKAGE, check=False).strip():
        raise AssertionError(f"La app no está en marcha ({step})")


def find(label, timeout=20):
    """El primer nodo cuyo texto o descripción es [label]."""
    limit = time.time() + timeout
    while True:
        for text, description, bounds in screen():
            if label in (text, description):
                return bounds
        if time.time() > limit:
            show(f"no aparece {label!r}")
            raise AssertionError(f"No aparece {label!r}")
        time.sleep(1)


def tap(label, long=False):
    x1, y1, x2, y2 = find(label)
    x, y = str((x1 + x2) // 2), str((y1 + y2) // 2)
    if long:
        adb("shell", "input", "swipe", x, y, x, y, "900")
    else:
        adb("shell", "input", "tap", x, y)
    time.sleep(2)


def saved_files():
    names = adb("shell", "run-as", PACKAGE, "ls", "files/documentos", check=False).split()
    return [name for name in names if name.endswith(".amd")]


def start():
    adb("shell", "am", "start", "-W", "-n", ACTIVITY)
    time.sleep(6)


def main(apk, signed_apk=None):
    adb("install", "-r", apk)
    adb("logcat", "-c")
    start()
    alive("al abrir")
    show("Inicio sin documentos")
    find("Todavía no tienes documentos. Elige una plantilla para crear el primero.")

    tap("En blanco")
    time.sleep(3)
    alive("al crear un documento")
    find("Guardado")
    show("Editor recién abierto")

    # La cinta: cada píldora debe enseñar su rótulo.
    for tab in ("Inicio", "Insertar", "Diseño"):
        tap(tab)
        alive(f"en la pestaña {tab}")
        show(f"Pestaña {tab}")
        if tab == "Inicio":
            # En esta pantalla quedan más abajo: se desliza el panel. Los botones de solo
            # icono se anuncian con su nombre.
            adb("shell", "input", "swipe", "540", "2150", "540", "1750", "400")
            time.sleep(2)
            show("Inicio desplazado")
            for name in ("Cambiar a mayúsculas", "Cambiar a minúsculas", "Mayúscula en cada palabra"):
                find(name)
    tap("Diseño")

    tap("Hoja del documento")
    adb("shell", "input", "text", MARK)
    time.sleep(5)
    alive("al escribir")
    show("Después de escribir")
    adb("shell", "input", "keyevent", "BACK")
    time.sleep(3)
    find("Guardado")

    files = saved_files()
    assert len(files) == 1, f"Se esperaba un archivo guardado: {files}"
    content = adb("exec-out", "run-as", PACKAGE, "cat", f"files/documentos/{files[0]}")
    assert MARK in content, "El texto escrito no está en el archivo"
    print("El texto está guardado en", files[0])

    # Cerrar la app del todo y volver a abrirla.
    adb("shell", "am", "force-stop", PACKAGE)
    start()
    alive("al volver a abrir")
    show("Inicio tras cerrar la app")
    tap("Documento sin título")
    time.sleep(3)
    alive("al reabrir el documento")
    find("Guardado")

    # Escribir y salir de la app sin esperar: debe guardarse al pasar a segundo plano.
    tap("Hoja del documento")
    adb("shell", "input", "text", "Adios")
    adb("shell", "input", "keyevent", "HOME")
    time.sleep(2)
    adb("shell", "am", "force-stop", PACKAGE)
    content = adb("exec-out", "run-as", PACKAGE, "cat", f"files/documentos/{files[0]}")
    assert "Adios" in content, "No se guardó al salir de la app"
    print("Guardado al salir: correcto")

    # Papelera.
    start()
    tap("Biblioteca")
    tap("Documento sin título", long=True)
    tap("Mover a la papelera")
    alive("al mandar a la papelera")
    # El chip de la papelera queda fuera de la pantalla: se desliza la fila de filtros.
    for _ in range(4):
        if has("Papelera"):
            break
        _, top, _, bottom = find("Favoritos") if has("Favoritos") else find("Plantillas")
        row = str((top + bottom) // 2)
        adb("shell", "input", "swipe", "900", row, "150", row, "300")
        time.sleep(2)
    tap("Papelera")
    show("Papelera")
    tap("Documento sin título")
    tap("Restaurar")
    alive("al restaurar")
    find("La papelera está vacía.")
    show("Papelera tras restaurar")

    word_tour()
    if signed_apk:
        signed_check(signed_apk)
    print("TODO CORRECTO")


def sample_word_file():
    """Un .docx mínimo con una nota al pie, que Amaranto no conserva y debe avisar."""
    w = "http://schemas.openxmlformats.org/wordprocessingml/2006/main"
    relations = "http://schemas.openxmlformats.org/package/2006/relationships"
    office = "http://schemas.openxmlformats.org/officeDocument/2006/relationships"
    parts = {
        "[Content_Types].xml": (
            '<Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types">'
            '<Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/>'
            '<Default Extension="xml" ContentType="application/xml"/>'
            f'<Override PartName="/word/document.xml" ContentType="{WORD_MIME}.main+xml"/>'
            "</Types>"
        ),
        "_rels/.rels": (
            f'<Relationships xmlns="{relations}">'
            f'<Relationship Id="rId1" Type="{office}/officeDocument" Target="word/document.xml"/>'
            "</Relationships>"
        ),
        "word/document.xml": (
            f'<w:document xmlns:w="{w}"><w:body>'
            f"<w:p><w:r><w:rPr><w:b/></w:rPr><w:t>{WORD_MARK}</w:t></w:r>"
            '<w:r><w:footnoteReference w:id="1"/></w:r></w:p>'
            "</w:body></w:document>"
        ),
    }
    data = io.BytesIO()
    with zipfile.ZipFile(data, "w", zipfile.ZIP_DEFLATED) as archive:
        for name, text in parts.items():
            archive.writestr(name, text)
    return data.getvalue()


def downloads():
    return set(adb("shell", "ls", "-1", DOWNLOADS, check=False).splitlines())


def tap_bounds(bounds):
    x1, y1, x2, y2 = bounds
    adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))
    time.sleep(2)


def go_to_downloads():
    """En el selector de archivos del sistema (en inglés en el emulador)."""
    tap("Show roots")
    tap("Downloads")


def pick_file(name):
    time.sleep(3)
    show("Selector para abrir")
    if not has(name):
        go_to_downloads()
    tap(name)
    time.sleep(4)


def save_in_picker():
    """Pulsa Guardar en el selector y devuelve el contenido del archivo que aparece."""
    time.sleep(3)
    show("Selector para guardar")

    def button():
        return next((b for text, _, b in screen() if text.lower() == "save"), None)

    if button() is None:
        go_to_downloads()
    before = downloads()
    target = button()
    assert target is not None, "El selector no ofrece guardar"
    tap_bounds(target)
    time.sleep(3)
    created = downloads() - before
    assert len(created) == 1, f"Se esperaba un archivo nuevo en Descargas: {created}"
    name = created.pop()
    with tempfile.TemporaryDirectory() as folder:
        local = os.path.join(folder, "salida.docx")
        adb("pull", f"{DOWNLOADS}/{name}", local)
        with zipfile.ZipFile(local) as archive:
            assert archive.testzip() is None, "El archivo guardado está dañado"
            body = archive.read("word/document.xml").decode()
    assert WORD_MARK in body, "El archivo guardado no tiene el texto"
    print("Guardado como Word:", name)


def word_tour():
    """Abrir un .docx con el selector, guardarlo de dos formas y abrirlo desde fuera."""
    with tempfile.TemporaryDirectory() as folder:
        local = os.path.join(folder, WORD_NAME)
        with open(local, "wb") as file:
            file.write(sample_word_file())
        adb("push", local, f"{DOWNLOADS}/{WORD_NAME}")
    adb("shell", "content", "call", "--uri", "content://media", "--method", "scan_volume",
        "--arg", "external_primary", check=False)

    adb("shell", "am", "force-stop", PACKAGE)
    start()
    tap("Menú")
    tap("Abrir un archivo de Word")
    pick_file(WORD_NAME)
    alive("al abrir un archivo de Word")
    show("Archivo de Word abierto")
    find("Se abrió con cambios")
    tap("Entendido")
    find("Guardado")
    files = saved_files()
    assert len(files) == 2, f"Se esperaban dos documentos: {files}"
    contents = [adb("exec-out", "run-as", PACKAGE, "cat", f"files/documentos/{f}") for f in files]
    assert any(WORD_MARK in c for c in contents), "El documento importado no tiene el texto"

    # Desde las opciones del editor.
    tap("Más opciones")
    tap("Guardar como Word (.docx)")
    save_in_picker()
    alive("al guardar desde el editor")

    # Desde otra app, con el editor ya abierto.
    row = adb("shell", "content query --uri content://media/external/file --projection _id "
                       f"--where \"_display_name='{WORD_NAME}'\"")
    found = re.search(r"_id=(\d+)", row)
    assert found, f"El archivo de prueba no está en el índice del teléfono: {row}"
    answer = adb("shell", "am", "start", "-W", "-a", "android.intent.action.VIEW",
                 "-d", f"content://media/external/file/{found.group(1)}", "-t", WORD_MIME,
                 "--grant-read-uri-permission", "-p", PACKAGE)
    print(answer)
    time.sleep(5)
    alive("al abrir desde fuera")
    show("Abierto desde fuera")
    find("Se abrió con cambios")
    tap("Entendido")
    assert len(saved_files()) == 3, f"Se esperaban tres documentos: {saved_files()}"

    # Desde el menú de un documento en la biblioteca.
    tap("Atrás")
    tap("Biblioteca")
    tap("informe_prueba", long=True)
    tap("Guardar como Word (.docx)")
    save_in_picker()
    find("Guardado como Word")
    tap("Entendido")
    alive("al guardar desde la biblioteca")


def signed_check(apk):
    """El APK firmado no permite leer sus archivos; se comprueba que se instala y funciona."""
    adb("uninstall", PACKAGE)
    adb("install", apk)
    adb("logcat", "-c")
    start()
    alive("al abrir el APK firmado")
    tap("En blanco")
    time.sleep(3)
    tap("Hoja del documento")
    adb("shell", "input", "text", MARK)
    time.sleep(5)
    adb("shell", "input", "keyevent", "BACK")
    time.sleep(3)
    alive("al escribir en el APK firmado")
    find("Guardado")
    adb("shell", "am", "force-stop", PACKAGE)
    start()
    tap("Documento sin título")
    time.sleep(3)
    alive("al reabrir en el APK firmado")
    find("Guardado")
    show("APK firmado")
    print("APK firmado: correcto")


def has(label):
    return any(label in (text, description) for text, description, _ in screen())


if __name__ == "__main__":
    try:
        main(*sys.argv[1:3])
    except Exception:
        try:
            show("Pantalla al fallar")
            print(adb("logcat", "-d", "-v", "brief", "AndroidRuntime:E", "*:S", check=False))
        finally:
            raise
