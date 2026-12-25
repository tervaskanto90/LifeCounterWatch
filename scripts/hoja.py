"""Junta todas las capturas de cada tamaño en una sola imagen, para mirarlas de una vez."""
from pathlib import Path

from PIL import Image

raiz = Path(__file__).resolve().parent.parent
(raiz / "build").mkdir(exist_ok=True)
COLUMNAS = 5
MARGEN = 8

for medida in ("41mm", "45mm"):
    archivos = sorted((raiz / "app/build/capturas").glob(f"*-{medida}.png"))
    capturas = [Image.open(a).convert("RGBA") for a in archivos]
    paso = capturas[0].width + MARGEN * 2
    filas = -(-len(capturas) // COLUMNAS)
    hoja = Image.new("RGB", (COLUMNAS * paso, filas * paso), "#777777")
    for i, captura in enumerate(capturas):
        lugar = (i % COLUMNAS * paso + MARGEN, i // COLUMNAS * paso + MARGEN)
        hoja.paste(captura, lugar, captura)
    destino = raiz / f"build/capturas-{medida}.png"
    hoja.save(destino)
    print(destino, len(capturas), "capturas")
