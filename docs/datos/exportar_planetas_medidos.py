"""Regenera src/main/resources/datos/planetas-medidos.csv, los datos con los que aprende ModeloMasaRadio.

Qué hace: de la tabla pscomppars de NASA Exoplanet Archive se queda con los planetas de masa medida
          (pl_bmassprov = "Mass") y radio medido (sin "CALCULATED_VALUE" en pl_rade_reflink, la misma regla
          que PlanetaNasa.radioEstimado()), y escribe nombre, radio y masa en unidades terrestres.
De dónde: el CSV que devuelve la NASA (la orden está en el README, apartado "El margen del peso").
Adónde:   el CSV de src/main/resources/datos, que se lee al arrancar la aplicación.
Por qué:  el modelo se entrena con una copia fija, así que el pasaporte no espera a la NASA y las pruebas
          dan siempre lo mismo. Solo usa la biblioteca estándar de Python 3.

Uso: python docs/datos/exportar_planetas_medidos.py pscomppars.csv src/main/resources/datos/planetas-medidos.csv
"""
import csv
import sys


def numero(valor):
    try:
        return float(valor)
    except (TypeError, ValueError):
        return None


def main(entrada, salida):
    with open(entrada, newline="", encoding="utf-8") as fichero:
        filas = list(csv.DictReader(fichero))

    medidos = []
    for fila in filas:
        radio, masa = numero(fila["pl_rade"]), numero(fila["pl_bmasse"])
        radio_medido = "calculated" not in (fila["pl_rade_reflink"] or "").lower()
        if fila["pl_bmassprov"] == "Mass" and radio_medido and radio and masa and radio > 0 and masa > 0:
            # ModeloMasaRadio separa los campos por comas: un nombre con coma rompería la fila
            if "," in fila["pl_name"]:
                sys.exit("Nombre con coma, hay que cambiar el formato: " + fila["pl_name"])
            medidos.append((fila["pl_name"], radio, masa))
    medidos.sort()

    with open(salida, "w", newline="", encoding="utf-8") as fichero:
        fichero.write("nombre,radio,masa\n")
        for nombre, radio, masa in medidos:
            fichero.write(f"{nombre},{radio:g},{masa:g}\n")
    print(len(medidos), "planetas con masa y radio medidos")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
