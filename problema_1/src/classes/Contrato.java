package classes;

public class Contrato {
 private int pagosAnuales;
  private String descripcion;
  private int fechaFirmaContrato;// debe especificarse en el año en el que se firma el contrato. Ej: Si se firmo en el 6to año, se ingresa 6.
  private int fechaFinalizacionContrato;// debe especificarse en el año en el que finaliza el contrato. Ej: Si finaliza en el 12vo año, se ingresa 12.

  public Contrato(int pagosAnuales, String descripcion, int fechaFirmaContrato, int fechaFinalizacionContrato) {
      if(fechaFirmaContrato > fechaFinalizacionContrato) {
        throw new IllegalArgumentException("La fecha de firma del contrato es mayor a la fecha de finalización del contrato.");
      } else if (pagosAnuales <= 0) {
        throw new IllegalArgumentException("El número de pagos anuales debe ser mayor a 0.");
      }

      this.pagosAnuales = pagosAnuales;
      this.descripcion = descripcion;
      this.fechaFirmaContrato = fechaFirmaContrato;
      this.fechaFinalizacionContrato = fechaFinalizacionContrato;
  }
    public int getPagosAnuales() {
        return pagosAnuales;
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
    public int getAnualidadesRestantes(int fechaActual ) { // Fecha actual expresada en años (1 = año 1)
        if (fechaActual > fechaFinalizacionContrato) {
            return 0;
        }
        return this.fechaFinalizacionContrato - fechaActual;
    }
    @Override
    public String toString() {
        return "Contrato [anualidades=" + pagosAnuales + ", descripcion=" + descripcion + ", fechaFirmaContrato="
                + fechaFirmaContrato + ", fechaFinalizacionContrato=" + fechaFinalizacionContrato + "]";
    }
}