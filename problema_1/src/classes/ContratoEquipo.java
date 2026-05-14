package classes;

public class ContratoEquipo extends Contrato {
    private Equipo equipo;
    
    public ContratoEquipo(Equipo equipo,double montoAnual, String descripcion, int fechaFirmaContrato, int fechaFinalizacionContrato) {
        super(montoAnual, descripcion, fechaFirmaContrato, fechaFinalizacionContrato);
        this.equipo = equipo;
    }
    public Equipo getEquipo() {
        return equipo;
    }

    
}
