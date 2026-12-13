package org.app.spacepassport.prediccion;

// La recta y = a + b·x que mejor pasa por unos puntos (mínimos cuadrados) y sigma, cuánto se apartan
// de ella los puntos de media. No sabe nada de planetas: es el algoritmo, y ficha/ModeloMasaRadio
// lo usa con los datos de la NASA. Todo lo que "aprende" son estos tres números por recta
public record RegresionLineal(double a, double b, double sigma) {

    public static RegresionLineal ajustar(double[] x, double[] y) {
        int cantidadPuntos = x.length;
        double mediaX;
        double mediaY;
        double covarianza = 0;
        double varianzaX = 0;
        double pendiente;
        double interseccion;
        double sumaResiduosCuadrados = 0;
        double residuo;
        double sigma;

        if (cantidadPuntos < 3 || y.length != cantidadPuntos) {
            throw new IllegalArgumentException("Hacen falta al menos 3 puntos, cada uno con su x y su y");
        }
        mediaX = media(x);
        mediaY = media(y);

        for (int indice = 0; indice < cantidadPuntos; indice++) {
            covarianza += (x[indice] - mediaX) * (y[indice] - mediaY);
            varianzaX += (x[indice] - mediaX) * (x[indice] - mediaX);
        }
        if (varianzaX == 0) {
            throw new IllegalArgumentException("Si todas las x son iguales no hay una recta");
        }
        // La pendiente que hace mínima la suma de los restos al cuadrado; la recta pasa por el punto medio
        pendiente = covarianza / varianzaX;
        interseccion = mediaY - pendiente * mediaX;

        for (int indice = 0; indice < cantidadPuntos; indice++) {
            residuo = y[indice] - predecir(interseccion, pendiente, x[indice]);
            sumaResiduosCuadrados += residuo * residuo;
        }
        // Se descuentan dos grados de libertad porque la pendiente y la intersección se ajustan con estos puntos.
        sigma = Math.sqrt(sumaResiduosCuadrados / (cantidadPuntos - 2));
        return new RegresionLineal(interseccion, pendiente, sigma);
    }

    public double predecir(double x) {
        return predecir(a, b, x);
    }

    private static double predecir(double a, double b, double x) {
        return a + b * x;
    }

    private static double media(double[] valores) {
        double suma = 0;
        for (double valor : valores) {
            suma += valor;
        }
        return suma / valores.length;
    }
}
