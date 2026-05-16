package utils;

import java.util.List;

import classes.Ahorro;
import classes.Contrato;
import classes.Egreso;
import classes.Ingreso;
import classes.Inversion;

public final class LogicaApp {
    private LogicaApp() {
    }

    public static void agregarIngreso(List<Ingreso> ingresos, List<Egreso> egresos, Ingreso ingreso) {
        if (ingreso == null) {
            return;
        }

        ingresos.add(ingreso);

        Egreso impuesto = ingreso.getImpuestos();
        if (impuesto != null) {
            egresos.add(impuesto);
        }
    }

    public static void agregarEgreso(List<Egreso> egresos, Egreso egreso) {
        if (egreso == null) {
            return;
        }
        egresos.add(egreso);
    }

    public static void procesarPagosContratos(List<Contrato> contratos, int fecha, List<Ingreso> ingresos, List<Egreso> egresos,
            List<Ahorro> ahorros, List<Inversion> inversiones) {
        for (Contrato contratoActual : contratos) {
            if (contratoActual == null) {
                continue;
            }

            if (!ContratoUtils.contratoEstaVigente(contratoActual, fecha)) {
                continue;
            }

            try {
                Ingreso pagoContrato = contratoActual.hacerPago(fecha);
                if (pagoContrato != null) {
                    // El pago de contrato ocurre al inicio del año (y su impuesto también)
                    agregarIngreso(ingresos, egresos, pagoContrato);
                }
            } catch (IllegalArgumentException e) {
                // Ignorar pagos inválidos; el contrato no aplica a este año.
            }
        }
    }
}
