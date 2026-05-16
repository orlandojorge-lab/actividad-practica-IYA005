package utils;

import java.util.List;

import classes.Contrato;
import classes.Ingreso;

public final class ContratoUtils {
    private ContratoUtils() {
    }

    public static boolean contratoEstaVigente(Contrato contrato, int fechaActual) {
        return fechaActual >= contrato.getFechaFirmaContrato() && fechaActual <= contrato.getFechaFinalizacionContrato();
    }

    public static void procesarPagosContratos(List<Contrato> contratos, int fecha, List<Ingreso> ingresosDestino) {
        for (Contrato contrato : contratos) {
            if (contrato == null) {
                continue;
            }

            if (!contratoEstaVigente(contrato, fecha)) {
                continue;
            }

            try {
                Ingreso pago = contrato.hacerPago(fecha);
                if (pago != null) {
                    ingresosDestino.add(pago);
                }
            } catch (IllegalArgumentException e) {
                // Ignorar pagos inválidos
            }
        }
    }
}
