#!/usr/bin/env python3
"""Prueba de humo en un emulador: instala el APK y recorre lo esencial con adb.

Uso: python3 tools/probar_en_emulador.py ruta/al/app-debug.apk

Escribe en el registro los textos de cada pantalla. No sustituye a probar en un teléfono:
no juzga cómo se ve la app.
"""
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

PACKAGE = "com.amaranto.app"
ACTIVITY = PACKAGE + "/.MainActivity"
MARK = "HolaAmaranto"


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


def main(apk):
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
    print("TODO CORRECTO")


def has(label):
    return any(label in (text, description) for text, description, _ in screen())


if __name__ == "__main__":
    try:
        main(sys.argv[1])
    except Exception:
        try:
            show("Pantalla al fallar")
            print(adb("logcat", "-d", "-v", "brief", "AndroidRuntime:E", "*:S", check=False))
        finally:
            raise
