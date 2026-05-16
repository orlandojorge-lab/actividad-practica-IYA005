package classes;

public abstract class Contrato {
    private double pagosAnuales;
    private String descripcion;
    private int fechaFirmaContrato;// debe especificarse en el año en el que se firma el contrato. Ej: Si se firmo
                                   // en el 6to año, se ingresa 6.
    private int fechaFinalizacionContrato;// debe especificarse en el año en el que finaliza el contrato. Ej: Si
                                          // finaliza en el 12vo año, se ingresa 12.

    private int pagosRestantes;

    private int pagosRealizados = 0;

    private double porcentajeAhorro = 0;
    private double porcentajeInversion = 0;
    private double porcentajeGastosManutencion = 0;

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

    public void setPorcentajes(double porcentajeAhorro, double porcentajeInversion, double porcentajeGastosManutencion) {
        if (porcentajeAhorro < 0 || porcentajeInversion < 0 || porcentajeGastosManutencion < 0) {
            throw new IllegalArgumentException("Los porcentajes deben ser positivos.");
        }

        if (porcentajeAhorro > 1 || porcentajeInversion > 1 || porcentajeGastosManutencion > 1) {
            throw new IllegalArgumentException("Los porcentajes deben estar entre 0 y 1.");
        }

        if (porcentajeAhorro + porcentajeInversion + porcentajeGastosManutencion > 1) {
            throw new IllegalArgumentException("La suma de porcentajes no debe superar el 100%.");
        }

        this.porcentajeAhorro = porcentajeAhorro;
        this.porcentajeInversion = porcentajeInversion;
        this.porcentajeGastosManutencion = porcentajeGastosManutencion;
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
        pagosRealizados++;
        String descripcionPago = "Pago anual del contrato - " + descripcion;
        Ingreso ingreso = new Ingreso(Ingreso.TipoIngreso.CONTRATO, pagosAnuales, descripcionPago, fecha);
        ingreso.setContrato(this);

        if (porcentajeAhorro > 0 || porcentajeInversion > 0 || porcentajeGastosManutencion > 0) {
            ingreso.setPorcentajes(porcentajeAhorro, porcentajeInversion, porcentajeGastosManutencion);
        }

        return ingreso;
    }

    public double getPagosAnuales() {
        return pagosAnuales;
    }

    public double getPorcentajeAhorro() {
        return porcentajeAhorro;
    }

    public double getPorcentajeInversion() {
        return porcentajeInversion;
    }

    public double getPorcentajeGastosManutencion() {
        return porcentajeGastosManutencion;
    }

    public int getPagosRestantes() {
        return pagosRestantes;
    }

    public int getPagosRealizados() {
        return pagosRealizados;
    }

    public void restaurarPagos(int pagosRestantes, int pagosRealizados) {
        this.pagosRestantes = pagosRestantes;
        this.pagosRealizados = pagosRealizados;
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