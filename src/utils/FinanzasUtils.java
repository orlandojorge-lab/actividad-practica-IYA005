package utils;

import java.util.List;

import classes.Egreso;
import classes.Ingreso;

public final class FinanzasUtils {
    private FinanzasUtils() {
    }

    public static double calcularSaldoAlAnio(List<Ingreso> ingresos, List<Egreso> egresos, int anio) {
        double saldo = 0;

        for (Ingreso ing : ingresos) {
            if (ing == null) {
                continue;
            }
            if (ing.getFecha() <= anio) {
                saldo += ing.calcularDisponibilidadFinanciera();
            }
        }

        for (Egreso egr : egresos) {
            if (egr == null) {
                continue;
            }
            if (egr.getFecha() <= anio) {
                saldo -= egr.getMonto();
            }
        }

        return saldo;
    }

    public static double calcularGananciasContratosDelAnio(List<Ingreso> ingresos, int anio) {
        double total = 0;

        for (Ingreso ing : ingresos) {
            if (ing == null) {
                continue;
            }
            if (ing.getFecha() != anio) {
                continue;
            }
            if (ing.getTipoIngreso() != Ingreso.TipoIngreso.CONTRATO) {
                continue;
            }
            total += ing.calcularDisponibilidadFinanciera();
        }

        return total;
    }

    public static double calcularIngresosNetosAcumuladosHastaAnio(List<Ingreso> ingresos, int anio) {
        double total = 0;

        for (Ingreso ing : ingresos) {
            if (ing == null) {
                continue;
            }
            if (ing.getFecha() <= anio) {
                total += ing.calcularDisponibilidadFinanciera();
            }
        }

        return total;
    }

    public static boolean fueCampeonEnAnio(int anio) {
        return anio == 2 || anio == 5 || anio == 6 || anio == 9;
    }

    public static boolean fueCampeonGoleadorEnAnio(int anio) {
        return anio == 5 || anio == 8 || anio == 10;
    }

    public static boolean fueBotaDePlataEnAnio(int anio) {
        return anio == 5;
    }

    public static boolean fueCampeonContinentalEnAnio(int anio) {
        return anio == 6;
    }

    public static boolean huboMultaEnAnio(int anio) {
        return anio == 2 || anio == 3 || anio == 10;
    }

    public static boolean jugoConSeleccionEnAnio(int anio) {
        return anio == 3 || anio == 4 || anio == 5 || anio == 6 || anio == 7;
    }
}
