package classes;

public class Ahorro {
    private double montoDepositado;
    private int fechaDeposito;

    public Ahorro(double montoDepositado, int fechaDeposito) {
        if (montoDepositado <= 0) {
            throw new IllegalArgumentException("El monto depositado debe ser mayor a 0.");
        }
        if (fechaDeposito <= 0) {
            throw new IllegalArgumentException("La fecha del deposito debe ser mayor a 0.");
        }
        this.montoDepositado = montoDepositado;
        this.fechaDeposito = fechaDeposito;
    }

    public double getMontoDepositado() {
        return montoDepositado;
    }

    public int getFechaDeposito() {
        return fechaDeposito;
    }

    @Override
    public String toString() {
        return "Ahorro{" +
                "montoDepositado=" + montoDepositado +
                ", fechaDeposito=" + fechaDeposito +
                '}';
    }
}
