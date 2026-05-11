
package classes;

public class IngresoContrato extends Ingreso {

    Contrato contrato;

    public IngresoContrato(int monto, String descripcion, int fecha, double porcentajeAhorro, double porcentajeInversion, double porcentajeGastosManutencion, Contrato contrato) {
        super(monto, descripcion, fecha, porcentajeAhorro, porcentajeInversion, porcentajeGastosManutencion);
        this.contrato = contrato;
    }
    public Contrato getContrato() {
        return contrato;
    }
    @Override
    public String toString() {
        return "IngresoContrato [contrato=" + contrato + "]";
    }
    
}