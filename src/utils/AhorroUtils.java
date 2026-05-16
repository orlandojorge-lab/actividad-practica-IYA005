package utils;

import java.util.List;

import classes.Ahorro;

public final class AhorroUtils {
    private AhorroUtils() {
    }
    

    public static double rendimientoAhorroParaAnio(int anio) {
        return (anio <= 6) ? 0.03 : 0.04;
    }

    public static double calcularAhorrosDepositadosHastaAnio(List<Ahorro> ahorros, int anio) {
        double total = 0;
        for (Ahorro a : ahorros) {
            if (a == null) {
                continue;
            }
            if (a.getFechaDeposito() <= anio) {
                total += a.getMontoDepositado();
            }
        }
        return total;
    }

    public static double calcularAhorroTotalAlAnio(List<Ahorro> ahorros, int anio) {
        double total = 0;

        for (Ahorro a : ahorros) {
            if (a == null) {
                continue;
            }
            if (a.getFechaDeposito() > anio) {
                continue;
            }

            double montoActual = a.getMontoDepositado();
            for (int f = a.getFechaDeposito(); f <= anio - 1; f++) {
                montoActual += montoActual * rendimientoAhorroParaAnio(f);
            }

            total += montoActual;
        }

        return total;
    }
}
