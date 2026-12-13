"""Regenera src/main/resources/datos/planetas-medidos.csv, los datos con los que aprende ModeloMasaRadio.

Qué hace: de la tabla pscomppars de NASA Exoplanet Archive se queda con los planetas de masa medida
          (pl_bmassprov = "Mass") y radio medido (sin "CALCULATED_VALUE" en pl_rade_reflink, la misma regla
          que PlanetaNasa.radioEstimado()), y escribe nombre, radio y masa en unidades terrestres.
          Deja fuera los límites (pl_bmasselim y pl_radelim distintos de 0): "como mucho 9,1 Tierras" no es una
          masa, y contados como medidas casi doblaban el margen de los rocosos. Y, como Chen & Kipping (2017),
          solo las medidas precisas: masa y radio al menos 3 veces mayores que su error. Si no, el margen mediría
          sobre todo cuánto fallan las medidas, no cuánto cambian los planetas.
De dónde: el CSV que devuelve la NASA (la orden está en el README, apartado "El margen del peso").
Adónde:   el CSV de src/main/resources/datos, que se lee al arrancar la aplicación.
Por qué:  el modelo se entrena con una copia fija, así que el pasaporte no espera a la NASA y las pruebas
          dan siempre lo mismo. Solo usa la biblioteca estándar de Python 3.

Uso: python docs/datos/exportar_planetas_medidos.py pscomppars.csv src/main/resources/datos/planetas-medidos.csv
"""
import csv
import sys


PRECISION_MINIMA = 3


def numero(valor):
    try:
        return float(valor)
    except (TypeError, ValueError):
        return None


# Sin límite: 0. La NASA deja la columna vacía en algunas filas; vacía tampoco es un límite
def es_limite(valor):
    return valor not in ("", "0", None)


# Valor / error >= 3, con el mayor de los dos errores (+ y -). Sin error no se puede saber: fuera
def preciso(valor, error_superior, error_inferior):
    errores = [abs(error) for error in (numero(error_superior), numero(error_inferior)) if error is not None]
    return bool(errores) and max(errores) > 0 and valor / max(errores) >= PRECISION_MINIMA


def main(entrada, salida):
    with open(entrada, newline="", encoding="utf-8") as fichero:
        filas = list(csv.DictReader(fichero))

    medidos = []
    for fila in filas:
        radio, masa = numero(fila["pl_rade"]), numero(fila["pl_bmasse"])
        radio_medido = "calculated" not in (fila["pl_rade_reflink"] or "").lower()
        sin_limites = not es_limite(fila["pl_bmasselim"]) and not es_limite(fila["pl_radelim"])
        if (fila["pl_bmassprov"] == "Mass" and radio_medido and sin_limites
                and radio and masa and radio > 0 and masa > 0
                and preciso(masa, fila["pl_bmasseerr1"], fila["pl_bmasseerr2"])
                and preciso(radio, fila["pl_radeerr1"], fila["pl_radeerr2"])):
            # ModeloMasaRadio separa los campos por comas: un nombre con coma rompería la fila
            if "," in fila["pl_name"]:
                sys.exit("Nombre con coma, hay que cambiar el formato: " + fila["pl_name"])
            medidos.append((fila["pl_name"], radio, masa))
    medidos.sort()

    with open(salida, "w", newline="", encoding="utf-8") as fichero:
        fichero.write("nombre,radio,masa\n")
        for nombre, radio, masa in medidos:
            fichero.write(f"{nombre},{radio:g},{masa:g}\n")
    print(len(medidos), "planetas con masa y radio medidos, sin límites y al menos a 3 sigma")


if __name__ == "__main__":
    main(sys.argv[1], sys.argv[2])
