package classes;

public class Transaccion {
    private int monto;
    private String descripcion;
    private int fecha;// debe especificarse en el año en el que se realiza la transacción. Ej: Si se realiza en el 6to año, se ingresa 6.

    public Transaccion(int monto, String descripcion, int fecha) {
        if(monto <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a 0.");
        }
        if(descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción no puede ser nula o vacía.");
        }
        if(fecha <= 0) {
            throw new IllegalArgumentException("La fecha debe ser mayor a 0.");
        }
        this.monto = monto;
        this.descripcion = descripcion;
        this.fecha = fecha;
    }
    public double getMonto() {
        return monto;
    }
    public String getDescripcion() {
        return descripcion;
    }

    public int getFecha() {
        return fecha;
    }
}
