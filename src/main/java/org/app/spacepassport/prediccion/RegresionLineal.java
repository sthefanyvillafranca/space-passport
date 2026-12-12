package org.app.spacepassport.prediccion;

// La recta y = a + b·x que mejor pasa por unos puntos (mínimos cuadrados) y sigma, cuánto se apartan
// de ella los puntos de media. No sabe nada de planetas: es el algoritmo, y ficha/ModeloMasaRadio
// lo usa con los datos de la NASA. Todo lo que "aprende" son estos tres números por recta
public record RegresionLineal(double a, double b, double sigma) {

    public static RegresionLineal ajustar(double[] x, double[] y) {
        int n = x.length;
        if (n < 3 || y.length != n) {
            throw new IllegalArgumentException("Hacen falta al menos 3 puntos, cada uno con su x y su y");
        }
        double mediaX = media(x);
        double mediaY = media(y);

        double covarianza = 0;
        double varianzaX = 0;
        for (int i = 0; i < n; i++) {
            covarianza += (x[i] - mediaX) * (y[i] - mediaY);
            varianzaX += (x[i] - mediaX) * (x[i] - mediaX);
        }
        if (varianzaX == 0) {
            throw new IllegalArgumentException("Si todas las x son iguales no hay una recta");
        }
        // La pendiente que hace mínima la suma de los restos al cuadrado; la recta pasa por el punto medio
        double b = covarianza / varianzaX;
        double a = mediaY - b * mediaX;

        double sumaRestos = 0;
        for (int i = 0; i < n; i++) {
            double resto = y[i] - predecir(a, b, x[i]);
            sumaRestos += resto * resto;
        }
        // n - 2 y no n: a y b ya se han sacado de estos mismos puntos
        return new RegresionLineal(a, b, Math.sqrt(sumaRestos / (n - 2)));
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
