package classes;

public class Ingreso extends Transaccion {

    public enum TipoIngreso {
        CONTRATO,
        PUBLICIDAD,
        CAMPEON,
        BONO,
        AHORRO,
        INVERSION
    }

    private TipoIngreso tipoIngreso;
    private Egreso impuestos = null;
    private Contrato contrato = null;

    private double porcentajeIngreso = 0;
    private int montoBono = 0;

    private double porcentajeAhorro = 0;
    private double porcentajeInversion = 0;
    private double porcentajeGastosManutencion = 0;

    public Ingreso(TipoIngreso tipoIngreso, double monto, String descripcion, int fecha) {
        super(monto, descripcion, fecha);
        this.tipoIngreso = tipoIngreso;

        if (tipoIngreso == TipoIngreso.CONTRATO || tipoIngreso == TipoIngreso.PUBLICIDAD) {
            double montoImpuesto = monto * 0.35;
            this.impuestos = new Egreso(Egreso.TipoEgreso.IMPUESTO, montoImpuesto, descripcion, fecha);
            this.impuestos.setPorcentaje(0.35);
        }

    }

    public void setContrato(Contrato contrato) {
        if (super.getFecha() < contrato.getFechaFirmaContrato()) {
            throw new IllegalArgumentException(
                    "La fecha en la que se firmó el contrato no puede ser mayor a la fecha de ingreso del ingreso.");
        }
        if (super.getFecha() > contrato.getFechaFinalizacionContrato()) {
            throw new IllegalArgumentException("El contrato expiró antes de la fecha de ingreso del ingreso.");
        }
        this.contrato = contrato;
    }

    public void setPorcentajeIngreso(double porcentajeIngreso) {
        this.porcentajeIngreso = porcentajeIngreso;
    }

    public void setBono(int monto) {
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a 0.");
        }
        this.montoBono = monto;
    }

    public void setPorcentajes(double porcentajeAhorro, double porcentajeInversion,
            double porcentajeGastosManutencion) {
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

    public TipoIngreso getTipoIngreso() {
        return tipoIngreso;
    }

    public Contrato getContrato() {
        return contrato;
    }

    public double getPorcentajeIngreso() {

        return porcentajeIngreso;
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

    public int getMontoBono() {
        return montoBono;
    }

    public Egreso getImpuestos() {
        return impuestos;
    }

    private double calcularBaseParaDistribucion() {
        double base = getMonto();

        if (impuestos != null) {
            base -= impuestos.getMonto();
        }

        return base;
    }

    public double calcularMontoAhorro() {
        double base = calcularBaseParaDistribucion();
        base -= (base * porcentajeGastosManutencion);
        return base * porcentajeAhorro;
    }

    public double calcularMontoInversion() {
        double base = calcularBaseParaDistribucion();
        base -= (base * porcentajeGastosManutencion);
        base -= (base * porcentajeAhorro);
        return base * porcentajeInversion;
    }

    public double calcularMontoGastosManutencion() {
        double base = calcularBaseParaDistribucion();
        return base * porcentajeGastosManutencion;
    }

    public double calcularDisponibilidadFinanciera() {
        double base = getMonto();

        // El impuesto se registra como egreso separado (TipoEgreso.IMPUESTO)
        base -= (base * porcentajeGastosManutencion);
        base -= (base * porcentajeAhorro);
        base -= (base * porcentajeInversion);

        return base;
    }

}
