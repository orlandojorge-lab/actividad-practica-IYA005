package classes;

public abstract class Contrato {
    private double pagosAnuales;
    private String descripcion;
    private int fechaFirmaContrato;// debe especificarse en el año en el que se firma el contrato. Ej: Si se firmo
                                   // en el 6to año, se ingresa 6.
    private int fechaFinalizacionContrato;// debe especificarse en el año en el que finaliza el contrato. Ej: Si
                                          // finaliza en el 12vo año, se ingresa 12.

    private int pagosRestantes;

    public Contrato(double montoAnual, String descripcion, int fechaFirmaContrato, int fechaFinalizacionContrato) {
        if (fechaFirmaContrato > fechaFinalizacionContrato) {
            throw new IllegalArgumentException(
                    "La fecha de firma del contrato es mayor a la fecha de finalización del contrato.");
        } else if (montoAnual <= 0) {
            throw new IllegalArgumentException("El monto anual debe ser mayor a 0.");
        }

        this.pagosAnuales = montoAnual;
        this.descripcion = descripcion;
        this.fechaFirmaContrato = fechaFirmaContrato;
        this.fechaFinalizacionContrato = fechaFinalizacionContrato;
        this.pagosRestantes = (fechaFinalizacionContrato - fechaFirmaContrato) + 1;
    }

    public Ingreso hacerPago(int fecha) {
        if (fecha < fechaFirmaContrato || fecha > fechaFinalizacionContrato) {
            throw new IllegalArgumentException(
                    "La fecha de pago debe ser mayor o igual a la fecha de firma del contrato y menor o igual a la fecha de finalización del contrato.");
        }

        if (pagosRestantes <= 0) {
            return null;
        }

        pagosRestantes--;
        String descripcionPago = "Pago anual del contrato - " + descripcion;
        return new Ingreso(Ingreso.TipoIngreso.CONTRATO, pagosAnuales, descripcionPago, fecha);
    }

    public double getPagosAnuales() {
        return pagosAnuales;
    }

    public int getPagosRestantes() {
        return pagosRestantes;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getFechaFirmaContrato() {
        return fechaFirmaContrato;
    }

    public int getFechaFinalizacionContrato() {
        return fechaFinalizacionContrato;
    }

    public int getAnualidadesRestantes() {
        return pagosRestantes;
    }

}