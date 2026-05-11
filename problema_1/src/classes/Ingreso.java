package classes;


public class Ingreso extends Transaccion {
    private double porcentajeAhorro = 0;
    private double porcentajeInversion = 0;
    private double porcentajeGastosManutencion = 0;

    public Ingreso(int monto, String descripcion, int fecha, double porcentajeAhorro, double porcentajeInversion, double porcentajeGastosManutencion) {
        super(monto, descripcion, fecha);
        this.porcentajeAhorro = porcentajeAhorro;
        this.porcentajeInversion = porcentajeInversion;
        this.porcentajeGastosManutencion = porcentajeGastosManutencion;
    }
    
    public double calcularAhorro() {
        return this.getMonto() * this.porcentajeAhorro;
    }
    public double calcularInversion() {
        return this.getMonto() * this.porcentajeInversion;
    }
    public double calcularGastosManutencion() {
        return this.getMonto() * this.porcentajeGastosManutencion;
    }
    public void setPorcentajeAhorro(double porcentajeAhorro) {
        this.porcentajeAhorro = porcentajeAhorro;
    }
    public void setPorcentajeInversion(double porcentajeInversion) {
        this.porcentajeInversion = porcentajeInversion;
    }
    public void setPorcentajeGastosManutencion(double porcentajeGastosManutencion) {
        this.porcentajeGastosManutencion = porcentajeGastosManutencion;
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
    @Override
    public String toString() {
        return "Ingresos [monto=" + this.getMonto() + ", descripcion=" + this.getDescripcion() + ", fecha=" + this.getFecha() + "]";
    }
}
