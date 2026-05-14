import java.util.ArrayList;
import java.util.Scanner;

import classes.Contrato;
import classes.ContratoEquipo;
import classes.Equipo;
import classes.ContratoPublicidad;
import classes.Egreso;
import classes.Ingreso;
import classes.Ahorro;
import classes.Inversion;
import classes.Egreso.TipoEgreso;
import classes.Ingreso.TipoIngreso;
import utils.InversionUtils;
import utils.LogicaApp;
import utils.FinanzasUtils;
import utils.EntradaUtils;
import utils.AhorroUtils;
import utils.ContratoUtils;

public class App {
    private static String fmt2(double value) {
        return String.format(java.util.Locale.US, "%.2f", value);
    }

    private static ArrayList<Ingreso> ingresos = new ArrayList<>();
    private static ArrayList<Egreso> egresos = new ArrayList<>();
    private static ArrayList<Contrato> contratos = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);

    private static double saldoActual = 0;
    private static int fechaActual = 1;

    private static ArrayList<Ahorro> ahorros = new ArrayList<>();
    private static double ahorroTotal = 0;

    private static ArrayList<Inversion> inversiones = new ArrayList<>();

    private static void actualizarAhorroTotal() {
        ahorroTotal = AhorroUtils.calcularAhorroTotalAlAnio(ahorros, fechaActual);
    }

    private static void mostrarAhorroDelAnio() {
        double depositado = AhorroUtils.calcularAhorrosDepositadosHastaAnio(ahorros, fechaActual);
        System.out.println("Ahorro depositado hasta el año " + fechaActual + ": " + fmt2(depositado));
        System.out.println("Ahorro acumulado (con rendimiento) al año " + fechaActual + ": " + fmt2(ahorroTotal));

        double invertido = InversionUtils.calcularInversionDepositadaHastaAnio(inversiones, fechaActual);
        System.out.println("Capital invertido depositado hasta el año " + fechaActual + ": " + fmt2(invertido));
    }

    private static void procesarRendimientoInversionesDelAnioQueSeCierra() {
        double ganancia = InversionUtils.calcularGananciaOPerdidaAnual(inversiones, fechaActual);

        if (ganancia == 0) {
            return;
        }

        Ingreso ingresoInversion = new Ingreso(Ingreso.TipoIngreso.INVERSION, ganancia,
                "Ganancia por inversiones del año " + fechaActual, fechaActual);
        ingresos.add(ingresoInversion);

        inversiones.add(new Inversion(ganancia, fechaActual));
    }

    private static void procesarDonacionDelAnioQueSeCierra() {
        double ingresosNetosAcumulados = FinanzasUtils.calcularIngresosNetosAcumuladosHastaAnio(ingresos, fechaActual);

        if (ingresosNetosAcumulados <= 0) {
            return;
        }

        double porcentajeDonacion = 0.05;
        if (FinanzasUtils.fueCampeonEnAnio(fechaActual)) {
            porcentajeDonacion += 0.03;
        }

        double montoDonacion = ingresosNetosAcumulados * porcentajeDonacion;
        if (montoDonacion <= 0) {
            return;
        }

        Egreso donacion = new Egreso(Egreso.TipoEgreso.DONACIONES, montoDonacion,
                "Donación anual del año " + fechaActual, fechaActual);
        donacion.setPorcentaje(porcentajeDonacion);
        egresos.add(donacion);
    }

    private static void avanzarAnio() {
        if (fechaActual >= 12) {
            System.out.println("No se puede avanzar más allá del año 12.");
            return;
        }

        // Primero se registran los movimientos del año que se cierra
        procesarRendimientoInversionesDelAnioQueSeCierra();
        procesarDonacionDelAnioQueSeCierra();

        fechaActual++;

        LogicaApp.procesarPagosContratos(contratos, fechaActual, ingresos, egresos, ahorros, inversiones);
        saldoActual = FinanzasUtils.calcularSaldoAlAnio(ingresos, egresos, fechaActual);
        actualizarAhorroTotal();

        mostrarAhorroDelAnio();
    }

    private static void retrocederAnio() {
        if (fechaActual == 1) {
            System.out.println("No se puede retroceder al año anterior.");
            return;
        }

        fechaActual--;
        saldoActual = FinanzasUtils.calcularSaldoAlAnio(ingresos, egresos, fechaActual);
        actualizarAhorroTotal();

        mostrarAhorroDelAnio();
    }


    public static Ingreso registrarIngreso() {
        try {
            System.out.println("Tipos de ingresos disponibles:");
            System.out.println("  1. Contrato.");
            System.out.println("  2. Bono.");
            System.out.println("  3. Ahorro.");
            System.out.println("  4. Inversión.");
            System.out.println("*".repeat(30));

            String opcion = EntradaUtils.leerLineaNoVacia(scanner, "Ingresa tu tipo de ingreso: ");

            TipoIngreso tipoIngreso = switch (opcion) {
                case "1" -> TipoIngreso.CONTRATO;
                case "2" -> TipoIngreso.BONO;
                case "3" -> TipoIngreso.AHORRO;
                case "4" -> TipoIngreso.INVERSION;
                default -> throw new IllegalArgumentException("Tipo de ingreso no válido.");
            };

            double montoIngreso = EntradaUtils.leerEnteroMinimo(scanner, "Ingrese el monto del ingreso: ", 1);
            String descripcionIngreso = EntradaUtils.leerLineaNoVacia(scanner, "Ingrese la descripción del ingreso: ");
            int fechaIngreso = EntradaUtils.leerEnteroMinimo(scanner, "Ingrese la fecha del ingreso: ", 1);

            Ingreso ingreso = new Ingreso(tipoIngreso, montoIngreso, descripcionIngreso, fechaIngreso);

            if (tipoIngreso == TipoIngreso.CONTRATO || tipoIngreso == TipoIngreso.BONO) {
                double porcentajeAhorro = EntradaUtils.leerPorcentajeOpcional01(scanner,
                        "Ingrese el porcentaje de ahorro del ingreso (0 a 100, por defecto 0%): ");
                double porcentajeInversion = EntradaUtils.leerPorcentajeOpcional01(scanner,
                        "Ingrese el porcentaje de inversión del ingreso (0 a 100, por defecto 0%): ");
                double porcentajeGastosManutencion = EntradaUtils.leerPorcentajeOpcional01(scanner,
                        "Ingrese el porcentaje de gastos de manutención del ingreso (0 a 100, por defecto 0%): ");

                if (porcentajeAhorro > 0 || porcentajeInversion > 0 || porcentajeGastosManutencion > 0) {
                    ingreso.setPorcentajes(porcentajeAhorro, porcentajeInversion, porcentajeGastosManutencion);
                }
            }


            System.out.println("El restante disponible para gastar es: " + fmt2(ingreso.calcularDisponibilidadFinanciera()));
            System.out.println("El dinero destinado a gastos de manutención es: "
                    + fmt2(ingreso.getPorcentajeGastosManutencion() * ingreso.getMonto()));
            System.out.println("El dinero destinado a ahorro es: " + fmt2(ingreso.getPorcentajeAhorro() * ingreso.getMonto()));
            System.out.println("El dinero destinado a inversión es: " + fmt2(ingreso.getPorcentajeInversion() * ingreso.getMonto()));
            System.out.println();

            return ingreso;
        } catch (IllegalArgumentException e) {
            System.out.println("Error al registrar el ingreso: " + e.getMessage());
            return null;
        }
    }

    public static Egreso registrarEgreso() {
        try {
            System.out.println("Tipos de egresos disponibles:");
            System.out.println("  1. Multas.");
            System.out.println("  2. Lesiones (15% de ganancias de contratos del año).");
            System.out.println("  3. Inversiones.");
            System.out.println("*".repeat(30));

            String opcion = EntradaUtils.leerLineaNoVacia(scanner, "Ingresa tu tipo de egreso: ");

            TipoEgreso tipoEgreso = switch (opcion) {
                case "1" -> TipoEgreso.MULTAS;
                case "2" -> TipoEgreso.LESIONES;
                case "3" -> TipoEgreso.INVERSION;
                default -> throw new IllegalArgumentException("Tipo de egreso no válido.");
            };

            if (tipoEgreso == TipoEgreso.LESIONES) {
                int fechaEgreso = EntradaUtils.leerEnteroMinimo(scanner, "Ingrese la fecha del egreso: ", 1);
                double gananciasContratos = FinanzasUtils.calcularGananciasContratosDelAnio(ingresos, fechaEgreso);
                double montoLesion = gananciasContratos * 0.15;

                if (montoLesion <= 0) {
                    System.out.println(
                            "No hay ganancias de contratos para ese año o son insuficientes; no se registra egreso por lesión.");
                    return null;
                }

                String descripcionEgreso = EntradaUtils.leerLineaNoVacia(scanner, "Ingrese la descripción del egreso: ");
                Egreso egreso = new Egreso(TipoEgreso.LESIONES, montoLesion, descripcionEgreso, fechaEgreso);
                egreso.setPorcentaje(0.15);
                return egreso;
            }

            double montoEgreso = EntradaUtils.leerEnteroMinimo(scanner, "Ingrese el monto del egreso: ", 1);
            String descripcionEgreso = EntradaUtils.leerLineaNoVacia(scanner, "Ingrese la descripción del egreso: ");
            int fechaEgreso = EntradaUtils.leerEnteroMinimo(scanner, "Ingrese la fecha del egreso: ", 1);

            return new Egreso(tipoEgreso, montoEgreso, descripcionEgreso, fechaEgreso);
        } catch (IllegalArgumentException e) {
            System.out.println("Error al registrar el egreso: " + e.getMessage());
            return null;
        }
    }

    public static Contrato registrarContrato() {

        try {
            System.out.println("¿Qué tipo de contrato deseas registrar?");
            System.out.println("1. Contrato con un equipo.");
            System.out.println("2. Contrato de Publicidad.");

            String opcion = EntradaUtils.leerLineaNoVacia(scanner, "Ingresa el tipo de contrato (1 o 2): ");

            double montoContrato = EntradaUtils.leerEnteroMinimo(scanner, "Ingrese los pagos anuales del contrato: ", 1);
            String descripcionContrato = EntradaUtils.leerLineaNoVacia(scanner, "Ingrese la descripción del contrato: ");
            int fechaContrato = EntradaUtils.leerEnteroMinimo(scanner, "Ingrese la fecha de firma del contrato: ", 1);

            int duracionEnAnios = EntradaUtils.leerEnteroOpcional(scanner,
                    "Ingrese cuantos años durará el contrato (presione enter para 1 año): ", 1);
            if (duracionEnAnios < 1) {
                throw new IllegalArgumentException("La duración debe ser mayor o igual a 1.");
            }

            int fechaFinalizacion = fechaContrato + duracionEnAnios - 1;

            switch (opcion) {
                case "1":
                    String nombreEquipo = EntradaUtils.leerLineaNoVacia(scanner, "Ingrese el nombre del equipo: ");

                    return new ContratoEquipo(new Equipo(nombreEquipo), montoContrato,
                            descripcionContrato, fechaContrato,
                            fechaFinalizacion);

                case "2":
                    return new ContratoPublicidad(montoContrato, descripcionContrato,
                            fechaContrato, fechaFinalizacion);

                default:
                    throw new IllegalArgumentException("Tipo de contrato no válido.");

            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error al registrar el contrato: " + e.getMessage());
            return null;
        }
    }

    public static void mostrarContratos() {
        if (contratos.isEmpty()) {
            System.out.println("No hay contratos registrados.");
            System.out.println();
            return;
        }

        System.out.println("Contratos:");
        int numero = 1;
        for (Contrato contr : contratos) {
            if (contr.getFechaFirmaContrato() > fechaActual) {
                continue;
            }

            System.out.println("Contrato #" + numero + ":");
            numero++;

            if (contr instanceof ContratoEquipo) {
                ContratoEquipo contratoEquipo = (ContratoEquipo) contr;
                System.out.println("Contrato firmado con el equipo: " + contratoEquipo.getEquipo().getNombre());
            } else {
                System.out.println("Contrato de Publicidad");
            }

            System.out.println(
                    "Estado: " + (contr.getFechaFinalizacionContrato() < fechaActual ? "Finalizado" : "Vigente"));
            System.out.println("Descripción: " + contr.getDescripcion());
            System.out.println("Pagos Anuales: " + contr.getPagosAnuales());
            System.out.println("Pagos Restantes: " + contr.getPagosRestantes());
            System.out.println("Fecha de firma: " + contr.getFechaFirmaContrato());
            System.out.println("Fecha de finalización: " + contr.getFechaFinalizacionContrato());
            System.out.println();
        }
    }

    public static boolean contratoEstaVigente(Contrato contrato) {
        return ContratoUtils.contratoEstaVigente(contrato, fechaActual);
    }

    public static void mostrarEstado() {

        System.out.println("*".repeat(30));
        System.out.println("Estado financiero del año " + fechaActual);
        System.out.println();

        System.out.println("Ingresos: ");
        if (ingresos.isEmpty()) {
            System.out.println("No hay ingresos registrados.");
        } else {
            for (Ingreso ing : ingresos) {
                if (ing == null)
                    continue;
                if (ing.getFecha() > fechaActual)
                    continue;
                System.out.println("    Tipo de Ingreso: " + ing.getTipoIngreso());
                System.out.println("    Ingreso: " + ing.getDescripcion());
                System.out.println("    Monto: " + fmt2(ing.getMonto()));
                System.out.println("    Fecha: " + ing.getFecha());
                System.out.println("    Porcentaje de ahorro: " + ing.getPorcentajeAhorro());
                System.out.println("    Porcentaje de inversión: " + ing.getPorcentajeInversion());
                System.out.println("    Porcentaje de gastos de manutención: " + ing.getPorcentajeGastosManutencion());
                System.out.println();
            }
        }

        System.out.println("Egresos: ");
        if (egresos.isEmpty()) {
            System.out.println("No hay egresos registrados.");
        } else {
            for (Egreso egr : egresos) {
                if (egr == null)
                    continue;
                if (egr.getFecha() > fechaActual)
                    continue;
                System.out.println(egr);
            }
        }

        System.out.println("Saldo Actual: " + fmt2(saldoActual));
        System.out.println();
    }

    public static void main(String[] args) throws Exception {

        System.out.println("Bienvenido al sistema de control de finanzas personales.");

        boolean running = true;
        saldoActual = FinanzasUtils.calcularSaldoAlAnio(ingresos, egresos, fechaActual);
        actualizarAhorroTotal();

        while (running) {
            if (saldoActual < 0) {
                System.out.println("El saldo actual es negativo: " + saldoActual + ".");
                mostrarEstado();
            }

            System.out.println("\n");
            System.out.println("Fecha actual: " + fechaActual);

            System.out.println("*".repeat(30));
            System.out.println("Saldo actual: " + fmt2(saldoActual));
            System.out.println("Ahorro acumulado (con rendimiento): " + fmt2(ahorroTotal));
            System.out.println("Capital invertido depositado: "
                    + fmt2(InversionUtils.calcularInversionDepositadaHastaAnio(inversiones, fechaActual)));
            System.out.println("*".repeat(30));
            System.out.println();

            System.out.println("¿Qué deseas hacer?");
            System.out.println("1. Ingresar un ingreso.");
            System.out.println("2. Ingresar un egreso.");
            System.out.println("3. Ingresar un contrato.");
            System.out.println("4. Ver el estado de las finanzas.");
            System.out.println("5. Ver contratos vigentes.");
            System.out.println("6. Avanzar al siguiente año.");
            System.out.println("7. Retroceder al año anterior.");
            System.out.println("8. Salir.");
            System.out.println("*".repeat(30));

            String opcion = EntradaUtils.leerLinea(scanner, "Ingresa tu opción: ").trim();
            System.out.println();

            switch (opcion) {
                case "1": // ingresos
                    Ingreso ingreso = registrarIngreso();
                    if (ingreso == null) {
                        break;
                    }

                    LogicaApp.agregarIngreso(ingresos, egresos, ahorros, inversiones, ingreso);
                    saldoActual = FinanzasUtils.calcularSaldoAlAnio(ingresos, egresos, fechaActual);
                    actualizarAhorroTotal();
                    System.out.println("Ingreso registrado exitosamente.");
                    break;

                case "2":// Egresos
                    Egreso egreso = registrarEgreso();
                    if (egreso == null) {
                        break;
                    }

                    LogicaApp.agregarEgreso(egresos, egreso);
                    saldoActual = FinanzasUtils.calcularSaldoAlAnio(ingresos, egresos, fechaActual);
                    actualizarAhorroTotal();
                    System.out.println("Egreso registrado exitosamente.");
                    break;

                case "3": // Contratos
                    Contrato contrato = registrarContrato();
                    if (contrato == null) {
                        break;
                    }

                    contratos.add(contrato);

                    if (contratoEstaVigente(contrato)) {
                        try {
                            Ingreso pagoContrato = contrato.hacerPago(fechaActual);
                            if (pagoContrato != null) {
                                LogicaApp.agregarIngreso(ingresos, egresos, ahorros, inversiones, pagoContrato);
                            }
                        } catch (IllegalArgumentException e) {
                            // Ignorar si no aplica a este año.
                        }
                    }

                    saldoActual = FinanzasUtils.calcularSaldoAlAnio(ingresos, egresos, fechaActual);
                    actualizarAhorroTotal();
                    System.out.println("Contrato registrado exitosamente.");
                    break;

                case "4":// estados financieros
                    mostrarEstado();
                    break;

                case "5":// contratos vigentes
                    mostrarContratos();
                    break;

                case "6": // Avanzar año
                    avanzarAnio();
                    break;

                case "7":
                    retrocederAnio();
                    break;

                case "8":
                    running = false;
                    break;

                default:
                    System.out.println("Opción inválida. Intenta de nuevo.");
                    break;
            }
        }
        scanner.close();
    }

}
