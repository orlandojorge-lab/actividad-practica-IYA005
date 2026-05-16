package classes;

public class Egreso extends Transaccion {
    public enum TipoEgreso {
        IMPUESTO,
        MULTAS,
        LESIONES,
        DONACIONES,
        INVERSION
    }

    private TipoEgreso tipoEgreso;
    private double porcentaje = 0; // solo se usa cuando el tipo de egreso es impuesto o cobra una penalidad en
                                   // porcentaje.
    private Contrato contrato = null;

    public Egreso(TipoEgreso tipoEgreso, double monto, String descripcion, int fecha) {
        super(monto, descripcion, fecha);
        this.tipoEgreso = tipoEgreso;
    }

    public void setPorcentaje(double porcentaje) {
        if (porcentaje < 0) {
            throw new IllegalArgumentException("El porcentaje no puede ser negativo.");
        }
        this.porcentaje = porcentaje;
    }

    public void setContrato(Contrato contrato) {
        if (super.getFecha() < contrato.getFechaFirmaContrato()) {
            throw new IllegalArgumentException(
                    "La fecha en la que se firmó el contrato no puede ser mayor a la fecha de ingreso del egreso.");
        }
        if (super.getFecha() > contrato.getFechaFinalizacionContrato()) {
            throw new IllegalArgumentException("El contrato expiró antes de la fecha de ingreso del egreso.");
        }
        this.contrato = contrato;
    }

    public TipoEgreso getTipoEgreso() {
        return tipoEgreso;
    }

    public double getPorcentaje() {
        return porcentaje;
    }

    public Contrato getContrato() {
        return contrato;
    }

    @Override
    public String toString() {
        return "Egreso{" +
                "tipo=" + tipoEgreso +
                ", monto=" + String.format(java.util.Locale.US, "%.2f", getMonto()) +
                ", descripcion='" + getDescripcion() + '\'' +
                ", fecha=" + getFecha() +
                '}';
    }

}
