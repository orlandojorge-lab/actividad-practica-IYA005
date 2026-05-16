package utils;

import java.util.List;

import classes.Inversion;

public final class InversionUtils {
    private InversionUtils() {
    }

    public static double rendimientoInversionParaAnio(int anio) {
        if (anio <= 1) {
            return 0.0;
        }
        if (anio == 2) {
            return 0.04;
        }
        if (anio >= 3 && anio <= 9) {
            return 0.08;
        }
        if (anio == 10) {
            return 0.01;
        }
        if (anio == 11 || anio == 12) {
            return 0.05;
        }

        // El ejercicio solo llega hasta el año 12.
        return 0.0;
    }

    public static double calcularInversionDepositadaHastaAnio(List<Inversion> inversiones, int anio) {
        double total = 0;
        for (Inversion inv : inversiones) {
            if (inv == null) {
                continue;
            }
            if (inv.getFechaDeposito() <= anio) {
                total += inv.getMontoDepositado();
            }
        }
        return total;
    }

    public static double calcularCapitalInvertidoAlInicioDelAnio(List<Inversion> inversiones, int anio) {
        double capital = 0;
        for (Inversion inv : inversiones) {
            if (inv == null) {
                continue;
            }
            if (inv.getFechaDeposito() <= anio) {
                capital += inv.getMontoDepositado();
            }
        }
        return capital;
    }

    public static double calcularCapitalInvertidoAlInicioRealDelAnio(List<Inversion> inversiones, int anio) {
        int anioBase = anio - 1;
        if (anioBase < 1) {
            return 0;
        }

        double capital = 0;
        for (Inversion inv : inversiones) {
            if (inv == null) {
                continue;
            }
            if (inv.getFechaDeposito() <= anioBase) {
                capital += inv.getMontoDepositado();
            }
        }
        return capital;
    }

    public static double calcularGananciaOPerdidaAnual(List<Inversion> inversiones, int anio) {
        double capitalInicio = calcularCapitalInvertidoAlInicioDelAnio(inversiones, anio);
        double rendimiento = rendimientoInversionParaAnio(anio);
        return capitalInicio * rendimiento;
    }

    public static double calcularGananciaInicioRealDelAnio(List<Inversion> inversiones, int anio) {
        double capitalInicio = calcularCapitalInvertidoAlInicioRealDelAnio(inversiones, anio);
        double rendimiento = rendimientoInversionParaAnio(anio);
        return capitalInicio * rendimiento;
    }
}
