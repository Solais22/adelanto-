#!/usr/bin/env python3
"""Toma capturas de las pantallas principales de Amaranto en un emulador.

Uso: python3 tools/capturas_en_emulador.py ruta/al/app-debug.apk carpeta-de-salida

Cada paso es independiente: si una pantalla no se encuentra, se anota en el registro y se sigue
con la siguiente, para que siempre salga el mayor número posible de capturas.
"""
import os
import sys
import time

# Se reutilizan las funciones de adb y de lectura de pantalla de la prueba de humo.
sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from probar_en_emulador import adb, find, has, screen, show, start, tap, PACKAGE  # noqa: E402

salida = ""


def shot(name):
    """Guarda una captura de la pantalla actual como [name].png."""
    time.sleep(2)
    data = adb_bytes("exec-out", "screencap", "-p")
    with open(os.path.join(salida, name + ".png"), "wb") as file:
        file.write(data)
    print(f"Captura {name}.png ({len(data)} bytes)")


def adb_bytes(*args):
    import subprocess
    return subprocess.run(["adb", *args], capture_output=True, timeout=180, check=True).stdout


def step(title, action):
    """Ejecuta [action]; si falla lo anota y sigue."""
    try:
        action()
    except Exception as error:  # noqa: BLE001 - se quiere seguir con las demás pantallas
        print(f"!!! {title}: {error}")
        try:
            show(f"pantalla tras el fallo en {title}")
        except Exception:  # noqa: BLE001
            pass


def tap_containing(fragment):
    """Toca el primer nodo cuyo texto contiene [fragment]."""
    for text, description, (x1, y1, x2, y2) in screen():
        if fragment.lower() in (text or description).lower():
            adb("shell", "input", "tap", str((x1 + x2) // 2), str((y1 + y2) // 2))
            time.sleep(3)
            return
    show(f"no hay nada con {fragment!r}")
    raise AssertionError(f"No hay nada con {fragment!r}")


def main(apk, folder):
    global salida
    salida = folder
    os.makedirs(folder, exist_ok=True)
    adb("install", "-r", apk)
    # Modo claro de datos mínimos: sin animaciones para que las capturas salgan estables.
    for key in ("window_animation_scale", "transition_animation_scale", "animator_duration_scale"):
        adb("shell", "settings", "put", "global", key, "0", check=False)
    start()
    step("inicio", lambda: shot("inicio"))

    def plantillas():
        tap_containing("Plantillas")
        shot("plantillas")
        adb("shell", "input", "keyevent", "BACK")
        time.sleep(2)

    step("plantillas", plantillas)

    def informe():
        tap_containing("Informe")
        time.sleep(4)
        find("Guardado")

    step("abrir un informe", informe)
    step("editor", lambda: shot("editor"))

    for tab in ("Insertar", "Diseño", "Revisión", "Inicio"):
        def pestaña(tab=tab):
            tap(tab)
            shot("pestana-" + tab.lower().replace("ñ", "n").replace("ó", "o"))
        step(f"pestaña {tab}", pestaña)

    def tabla():
        tap("Insertar")
        tap("Insertar tabla")
        tap("Insertar")  # cierra el panel para ver la hoja con la tabla
        time.sleep(2)
        shot("tabla")

    step("tabla", tabla)

    def biblioteca():
        adb("shell", "input", "keyevent", "BACK")
        time.sleep(3)
        tap("Biblioteca")
        shot("biblioteca")

    step("biblioteca", biblioteca)
    print("Capturas hechas:", sorted(os.listdir(folder)))


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
