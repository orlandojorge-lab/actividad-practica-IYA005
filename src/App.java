import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.Scanner;
import javax.swing.*;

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

    public static final String ANSI_RED = "\u001B[31m"; // Color rojo para la terminal.
    public static final String ANSI_GREEN = "\u001B[32m"; // Color verde para la terminal.

    public static final String ANSI_PURPLE = "\u001B[35m"; // Color púrpura para la terminal.

    public static final String ANSI_RESET = "\u001B[0m"; // Resetea el color de la terminal.

    private static ArrayList<Ingreso> ingresos = new ArrayList<>();
    private static ArrayList<Egreso> egresos = new ArrayList<>();
    private static ArrayList<Contrato> contratos = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);

    private static double saldoActual = 0;
    private static int fechaActual = 1;

    private static ArrayList<Ahorro> ahorros = new ArrayList<>();
    private static double ahorroTotal = 0;

    private static ArrayList<Inversion> inversiones = new ArrayList<>();

    private static java.util.IdentityHashMap<Ingreso, Boolean> ingresosDistribuidos = new java.util.IdentityHashMap<>();

    private static void actualizarAhorroTotal() {
        ahorroTotal = AhorroUtils.calcularAhorroTotalAlAnio(ahorros, fechaActual);
    }

    private static void distribuirIngresoAhorroEInversion(Ingreso ing) {
        if (ing == null) { // Si el ingreso es nulo, no se distribuye.
            return;
        }

        if (ing.getFecha() > fechaActual) { // Si la fecha del ingreso es mayor a la fecha actual, no se distribuye.
            return;
        }

        if (ingresosDistribuidos.containsKey(ing)) { // Si el ingreso ya fue distribuido, no se distribuye.
            return;
        }

        double montoAhorro = ing.calcularMontoAhorro();
        if (montoAhorro > 0) { // Si el monto de ahorro es mayor a 0, se agrega a ahorros.
            ahorros.add(new Ahorro(montoAhorro, ing.getFecha()));
        }

        double montoInversion = ing.calcularMontoInversion();
        if (montoInversion > 0) { // Si el monto de inversión es mayor a 0, se agrega a inversiones.
            inversiones.add(new Inversion(montoInversion, ing.getFecha()));
        }

        ingresosDistribuidos.put(ing, true);
    }

    private static void procesarInicioDeAnio(int anio) {
        // 1) Cobrar contratos del anio (si falta)
        for (Contrato c : contratos) {
            if (c == null) {
                continue;
            }
            if (!ContratoUtils.contratoEstaVigente(c, anio)) {
                continue;
            }

            boolean yaCobrado = false;
            for (Ingreso ing : ingresos) {
                if (ing == null) {
                    continue;
                }
                if (ing.getFecha() == anio && ing.getTipoIngreso() == Ingreso.TipoIngreso.CONTRATO
                        && ing.getContrato() == c) {
                    yaCobrado = true;
                    break;
                }
            }

            if (!yaCobrado) {
                try {
                    Ingreso pago = c.hacerPago(anio);
                    if (pago != null) {
                        LogicaApp.agregarIngreso(ingresos, egresos, pago);
                    }
                } catch (IllegalArgumentException e) {
                    // ignorar
                }
            }
        }

        // 2) Bonos por logros del anio
        procesarBonosDelAnio(anio);

        // 3) Multa por faltas del anio (solo contratos de equipo)
        procesarMultaAutomaticaDelAnio(anio);

        // 4) Rendimiento inversiones del anio (antes de depositar inversiones del mismo
        // anio)
        procesarRendimientoInversionesDelAnio(anio);

        // 5) Donacion anual del anio
        procesarDonacionDelAnio(anio);

        // 6) Distribuir ahorro/inversion de ingresos del anio
        for (Ingreso ing : ingresos) {
            if (ing == null) {
                continue;
            }
            if (ing.getFecha() == anio) {
                distribuirIngresoAhorroEInversion(ing);
            }
        }
    }

    private static void mostrarAhorroDelAnio() {

        double depositado = AhorroUtils.calcularAhorrosDepositadosHastaAnio(ahorros, fechaActual);
        System.out.println(ANSI_PURPLE + "Ahorro depositado hasta el año " + fechaActual + ": " + fmt2(depositado) + ANSI_RESET);
        System.out.println(ANSI_PURPLE + "Ahorro acumulado (con rendimiento) al año " + fechaActual + ": " + fmt2(ahorroTotal) + ANSI_RESET);

        double invertido = InversionUtils.calcularInversionDepositadaHastaAnio(inversiones, fechaActual);
        System.out.println(ANSI_PURPLE + "Capital invertido depositado hasta el año " + fechaActual + ": " + fmt2(invertido) + ANSI_RESET);
    }

    private static void procesarBonosDelAnio(int anio) {
        // Bonos porcentuales sobre el valor del contrato del anio
        boolean goleador = FinanzasUtils.fueCampeonGoleadorEnAnio(anio);
        boolean campeonEquipo = FinanzasUtils.fueCampeonEnAnio(anio);

        if (goleador || campeonEquipo) {
            for (Ingreso ing : new ArrayList<>(ingresos)) {
                if (ing == null) {
                    continue;
                }
                if (ing.getFecha() != anio) {
                    continue;
                }
                if (ing.getTipoIngreso() != Ingreso.TipoIngreso.CONTRATO) {
                    continue;
                }
                if (ing.getContrato() == null) {
                    continue;
                }

                if (goleador) {
                    double montoBono = ing.getMonto() * 0.05;
                    String desc = "Bono campeon goleador (5%) - " + ing.getDescripcion();
                    registrarIngresoSiNoExiste(Ingreso.TipoIngreso.BONO, montoBono, desc, anio);
                }

                if (campeonEquipo) {
                    double montoBono = ing.getMonto() * 0.10;
                    String desc = "Bono campeon con equipo (10%) - " + ing.getDescripcion();
                    registrarIngresoSiNoExiste(Ingreso.TipoIngreso.BONO, montoBono, desc, anio);
                }
            }
        }

        // Bonos fijos
        if (FinanzasUtils.fueBotaDePlataEnAnio(anio)) {
            registrarIngresoSiNoExiste(Ingreso.TipoIngreso.BONO, 20000.0, "Bono bota de plata", anio);
        }

        if (FinanzasUtils.fueCampeonContinentalEnAnio(anio)) {
            registrarIngresoSiNoExiste(Ingreso.TipoIngreso.BONO, 40000.0, "Bono campeon continental (pais)", anio);
        }

    }

    private static void registrarIngresoSiNoExiste(Ingreso.TipoIngreso tipo, double monto, String descripcion,
            int fecha) {
        if (monto <= 0) { // Si el monto es menor o igual a 0, no se agrega el ingreso.
            return;
        }

        for (Ingreso existing : ingresos) { // Se recorren los ingresos existentes.
            if (existing == null) {
                continue;
            }
            if (existing.getFecha() == fecha && existing.getTipoIngreso() == tipo
                    && descripcion.equals(existing.getDescripcion()) && existing.getMonto() == monto) {
                return;
            }
        }

        ingresos.add(new Ingreso(tipo, monto, descripcion, fecha)); // Se agrega el ingreso.
    }

    private static double calcularValorContratosEquipoBrutoEnAnio(int anio) {
        double total = 0;
        for (Contrato c : contratos) {
            if (c == null) {
                continue;
            }
            if (!(c instanceof ContratoEquipo)) {
                continue;
            }
            if (!ContratoUtils.contratoEstaVigente(c, anio)) {
                continue;
            }
            total += c.getPagosAnuales();
        }
        return total;
    }

    private static void procesarMultaAutomaticaDelAnio(int anio) {
        if (!FinanzasUtils.huboMultaEnAnio(anio)) {
            return;
        }

        String desc = "Multa por falta del año " + anio;
        for (Egreso egr : egresos) {
            if (egr == null) {
                continue;
            }
            if (egr.getFecha() == anio && egr.getTipoEgreso() == Egreso.TipoEgreso.MULTAS
                    && desc.equals(egr.getDescripcion())) {
                return;
            }
        }

        double base = calcularValorContratosEquipoBrutoEnAnio(anio);
        double monto = base * 0.05;
        if (monto <= 0) {
            return;
        }

        Egreso multa = new Egreso(Egreso.TipoEgreso.MULTAS, monto, desc, anio);
        multa.setPorcentaje(0.05);
        egresos.add(multa);
    }

    private static void procesarRendimientoInversionesDelAnio(int anio) {
        // Evitar duplicar rendimiento del mismo anio
        String desc = "Ganancia por inversiones del año " + anio;
        for (Ingreso ing : ingresos) {
            if (ing == null) {
                continue;
            }
            if (ing.getFecha() == anio && ing.getTipoIngreso() == Ingreso.TipoIngreso.INVERSION
                    && desc.equals(ing.getDescripcion())) {
                return;
            }
        }

        double ganancia = InversionUtils.calcularGananciaInicioRealDelAnio(inversiones, anio);

        if (ganancia == 0) {
            return;
        }

        Ingreso ingresoInversion = new Ingreso(Ingreso.TipoIngreso.INVERSION, ganancia, desc, anio);
        ingresos.add(ingresoInversion);

        // Capitaliza (reinvertir)
        inversiones.add(new Inversion(ganancia, anio));
    }

    private static void procesarDonacionDelAnio(int anio) {
        String desc = "Donación anual del año " + anio;
        for (Egreso egr : egresos) {
            if (egr == null) {
                continue;
            }
            if (egr.getFecha() == anio && egr.getTipoEgreso() == Egreso.TipoEgreso.DONACIONES
                    && desc.equals(egr.getDescripcion())) {
                return;
            }
        }

        double ingresosNetosAcumulados = FinanzasUtils.calcularIngresosNetosAcumuladosHastaAnio(ingresos, anio);

        if (ingresosNetosAcumulados <= 0) {
            return;
        }

        double porcentajeDonacion = 0.05;
        if (FinanzasUtils.fueCampeonEnAnio(anio)) {
            porcentajeDonacion += 0.03;
        }

        double montoDonacion = ingresosNetosAcumulados * porcentajeDonacion;
        if (montoDonacion <= 0) {
            return;
        }

        Egreso donacion = new Egreso(Egreso.TipoEgreso.DONACIONES, montoDonacion, desc, anio);
        donacion.setPorcentaje(porcentajeDonacion);
        egresos.add(donacion);
    }

    private static void avanzarAnio() {
        if (fechaActual >= 12) {
            mostrarEstado();
            System.out.println("El jugador se retira al finalizar el año 12.");
            return;
        }

        fechaActual++;
        procesarInicioDeAnio(fechaActual);

        saldoActual = FinanzasUtils.calcularSaldoAlAnio(ingresos, egresos, fechaActual);
        actualizarAhorroTotal();

        mostrarAhorroDelAnio();
    }

    private static void retrocederAnio() {
        if (fechaActual == 1) {
            System.out.println(ANSI_RED + "No se puede retroceder al año anterior." + ANSI_RESET);
            return;
        }

        int anioObjetivo = fechaActual - 1;

        fechaActual = anioObjetivo;

        procesarInicioDeAnio(fechaActual);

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

            System.out.println(
                    "El restante disponible para gastar es: " + fmt2(ingreso.calcularDisponibilidadFinanciera()));
            System.out.println("El dinero destinado a gastos de manutención es: "
                    + fmt2(ingreso.getPorcentajeGastosManutencion() * ingreso.getMonto()));
            System.out.println(
                    "El dinero destinado a ahorro es: " + fmt2(ingreso.getPorcentajeAhorro() * ingreso.getMonto()));
            System.out.println("El dinero destinado a inversión es: "
                    + fmt2(ingreso.getPorcentajeInversion() * ingreso.getMonto()));
            System.out.println();

            return ingreso;
        } catch (IllegalArgumentException e) {
            System.out.println(ANSI_RED + "Error al registrar el ingreso: " + e.getMessage() + ANSI_RESET);
            return null;
        }
    }

    public static Egreso registrarEgreso() {
        try {
            System.out.println("Tipos de egresos disponibles:");
            System.out.println("  1. Multas (5% del valor del contrato de equipo del año).");
            System.out.println("  2. Lesiones (15% de ganancias de contratos del año).");
            System.out.println("  3. Inversiones.");
            System.out.println(ANSI_PURPLE + "*".repeat(30) + ANSI_RESET);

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
                    System.out.println(ANSI_RED + "No hay ganancias de contratos para ese año o son insuficientes; no se registra egreso por lesión." + ANSI_RESET);
                    return null;
                }

                String descripcionEgreso = EntradaUtils.leerLineaNoVacia(scanner,
                        "Ingrese la descripción del egreso: ");
                Egreso egreso = new Egreso(TipoEgreso.LESIONES, montoLesion, descripcionEgreso, fechaEgreso);
                egreso.setPorcentaje(0.15);
                return egreso;
            }

            if (tipoEgreso == TipoEgreso.MULTAS) {
                int fechaEgreso = EntradaUtils.leerEnteroMinimo(scanner, "Ingrese la fecha del egreso: ", 1);
                double base = calcularValorContratosEquipoBrutoEnAnio(fechaEgreso);
                double montoMulta = base * 0.05;

                if (montoMulta <= 0) {
                    System.out.println(ANSI_RED + "No hay contratos de equipo vigentes en ese año; no se registra multa." + ANSI_RESET);
                    return null;
                }

                String descripcionEgreso = EntradaUtils.leerLineaNoVacia(scanner,
                        "Ingrese la descripción del egreso: ");
                Egreso egreso = new Egreso(TipoEgreso.MULTAS, montoMulta, descripcionEgreso, fechaEgreso);
                egreso.setPorcentaje(0.05);
                return egreso;
            }

            double montoEgreso = EntradaUtils.leerEnteroMinimo(scanner, "Ingrese el monto del egreso: ", 1);
            String descripcionEgreso = EntradaUtils.leerLineaNoVacia(scanner, "Ingrese la descripción del egreso: ");
            int fechaEgreso = EntradaUtils.leerEnteroMinimo(scanner, "Ingrese la fecha del egreso: ", 1);

            return new Egreso(tipoEgreso, montoEgreso, descripcionEgreso, fechaEgreso);

        } catch (IllegalArgumentException e) {
            System.out.println(ANSI_RED + "Error al registrar el egreso: " + e.getMessage() + ANSI_RESET);
            return null;
        }
    }

    public static Contrato registrarContrato() {

        try {
            System.out.println("¿Qué tipo de contrato deseas registrar?");
            System.out.println("1. Contrato con un equipo.");
            System.out.println("2. Contrato de Publicidad.");

            String opcion = EntradaUtils.leerLineaNoVacia(scanner, "Ingresa el tipo de contrato (1 o 2): ");

            double montoContrato = EntradaUtils.leerEnteroMinimo(scanner, "Ingrese los pagos anuales del contrato: ",
                    1);
            String descripcionContrato = EntradaUtils.leerLineaNoVacia(scanner,
                    "Ingrese la descripción del contrato: ");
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
            System.out.println();
            System.out.println(ANSI_RED + "Error al registrar el contrato: " + e.getMessage() + ANSI_RESET);
            return null;
        }
    }

    public static void mostrarContratos() {
        if (contratos.isEmpty()) {
            System.out.println(ANSI_RED + "No hay contratos registrados." + ANSI_RESET);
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

    public static double calcularIngresosTotales(int fecha) {
        double ingresosTotales = 0;
        for (Ingreso ing : ingresos) {
            if (ing == null) {
                continue;
            }
            if (ing.getFecha() > fechaActual) {
                continue;
            }

            ingresosTotales += ing.getMonto();
        }
        return ingresosTotales;
    }

    public static double calcularEgresosTotales(int fecha) {
        double egresosTotales = 0;
        for (Egreso ing : egresos) {
            if (ing == null) {
                continue;
            }
            if (ing.getFecha() > fechaActual) {
                continue;
            }

            egresosTotales += ing.getMonto();
        }
        return egresosTotales;
    }

    public static Object[][] getIngresosData() {
        ArrayList<Object[]> rows = new ArrayList<>();
        for (Ingreso ing : ingresos) {
            if (ing == null) {
                continue;
            }
            if (ing.getFecha() > fechaActual) {
                continue;
            }
            rows.add(new Object[] { ing.getTipoIngreso(), ing.getDescripcion(), ing.getMonto(), ing.getFecha(),
                    ing.getPorcentajeAhorro(), ing.getPorcentajeInversion(), ing.getPorcentajeGastosManutencion() });
        }
        return rows.toArray(new Object[0][]);
    }

    public static Object[][] getEgresosData() {
        ArrayList<Object[]> rows = new ArrayList<>();
        for (Egreso egr : egresos) {
            if (egr == null) {
                continue;
            }
            if (egr.getFecha() > fechaActual) {
                continue;
            }
            rows.add(new Object[] { egr.getTipoEgreso(), egr.getDescripcion(), egr.getMonto(), egr.getFecha() });
        }
        return rows.toArray(new Object[0][]);
    }

    private static JPanel vboxPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        return panel;
    }

    private static void addVSpace(JPanel panel, int px) {
        panel.add(Box.createVerticalStrut(px));
    }

    private static JLabel centeredLabel(String text, Font font) {
        JLabel label = new JLabel(text);
        label.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        label.setFont(font);
        return label;
    }

    private static JPanel crearPanelResumen(Font fuenteRegular, Font fuenteTitulo) {
        JPanel resumenAnio = vboxPanel();
        resumenAnio.setAlignmentX(JComponent.CENTER_ALIGNMENT);

        resumenAnio.add(centeredLabel("Resumen del Año " + fechaActual, fuenteTitulo));
        addVSpace(resumenAnio, 10);

        double inversionesAcumuladas = InversionUtils.calcularInversionDepositadaHastaAnio(inversiones, fechaActual);
        String[] filas = new String[] {
                "Ingresos Totales: " + fmt2(calcularIngresosTotales(fechaActual)) + " €",
                "Egresos Totales: " + fmt2(calcularEgresosTotales(fechaActual)) + " €",
                "Saldo Disponible: " + fmt2(saldoActual) + " €",
                "Ahorro Acumulado: " + fmt2(ahorroTotal) + " €",
                "Inversiones Acumuladas: " + fmt2(inversionesAcumuladas) + " €",
                "Patrimonio Total: " + fmt2(saldoActual + ahorroTotal + inversionesAcumuladas) + " €"
        };

        for (String fila : filas) {
            resumenAnio.add(centeredLabel(fila, fuenteRegular));
            addVSpace(resumenAnio, 10);
        }

        // reemplaza el ultimo espacio de 10 por el de 30 del diseño original
        resumenAnio.remove(resumenAnio.getComponentCount() - 1);
        addVSpace(resumenAnio, 30);

        return resumenAnio;
    }

    private static JPanel crearSeccionTabla(String titulo, Object[][] data, String[] columnNames,
            Font fuenteRegular, Font fuenteNegrita, Font fuenteTitulo, Dimension scrollSize) {

        JTable table = new JTable(data, columnNames);
        table.setFont(fuenteRegular);
        table.getTableHeader().setFont(fuenteNegrita);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setPreferredSize(scrollSize);

        JPanel seccionPanel = vboxPanel();
        seccionPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        seccionPanel.add(centeredLabel(titulo, fuenteTitulo));
        addVSpace(seccionPanel, 10);
        seccionPanel.add(scrollPane);

        return seccionPanel;
    }

    public static void mostrarEstado() {
        JFrame frame = new JFrame("Estado de Cuentas"); // Ventana principal

        Font fuenteRegular = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
        Font fuenteNegrita = new Font(Font.SANS_SERIF, Font.BOLD, 14);
        Font fuenteTitulo = new Font(Font.SERIF, Font.BOLD, 22);

        JPanel panel = vboxPanel();
        addVSpace(panel, 20);

        JPanel resumenAnio = crearPanelResumen(fuenteRegular, fuenteTitulo);
        panel.add(resumenAnio);
        addVSpace(panel, 20);

        JPanel cuentasPanel = new JPanel();
        cuentasPanel.setLayout(new GridLayout(2, 1, 0, 50));
        cuentasPanel.setAlignmentX(Component.CENTER_ALIGNMENT);

        String[] columnNamesIngresos = new String[] { "Tipo", "Descripción", "Monto", "Año", "% Ahorro",
                "% Inversión", "% Manutención" };
        String[] columnNamesEgresos = new String[] { "Tipo", "Descripción", "Monto", "Año" };

        Dimension tableSize = new Dimension(900, 300);
        cuentasPanel.add(crearSeccionTabla("Ingresos", getIngresosData(), columnNamesIngresos,
                fuenteRegular, fuenteNegrita, fuenteTitulo, tableSize));
        cuentasPanel.add(crearSeccionTabla("Egresos", getEgresosData(), columnNamesEgresos,
                fuenteRegular, fuenteNegrita, fuenteTitulo, tableSize));

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 0, 0));
        centerPanel.add(cuentasPanel);

        panel.add(centerPanel);
        addVSpace(panel, 20);

        frame.add(panel);
        frame.setSize(1000, 1100);
        frame.setLocationRelativeTo(null);
        frame.setVisible(true);

        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                frame.dispose();
            }
        });
    }

    public static void main(String[] args) throws Exception {

        System.out.println(ANSI_GREEN + "Bienvenido al sistema de control de finanzas personales." + ANSI_RESET);

        boolean running = true;
        procesarInicioDeAnio(fechaActual);
        saldoActual = FinanzasUtils.calcularSaldoAlAnio(ingresos, egresos, fechaActual);
        actualizarAhorroTotal();

        while (running) {
            if (saldoActual < 0) {
                System.out.println(ANSI_RED + "El saldo actual es negativo: " + saldoActual + "." + ANSI_RESET);
                mostrarEstado();
            }

            System.out.println("\n");
            System.out.println("Fecha actual: " + fechaActual);

            System.out.println("*".repeat(30));
            System.out.println(ANSI_PURPLE + "Saldo actual: " + fmt2(saldoActual) + ANSI_RESET);
            System.out.println(ANSI_PURPLE + "Ahorro acumulado (con rendimiento): " + fmt2(ahorroTotal) + ANSI_RESET);
            System.out.println(ANSI_PURPLE + "Capital invertido depositado: "
                    + fmt2(InversionUtils.calcularInversionDepositadaHastaAnio(inversiones, fechaActual)) + ANSI_RESET);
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

                    LogicaApp.agregarIngreso(ingresos, egresos, ingreso);
                    procesarInicioDeAnio(fechaActual);
                    saldoActual = FinanzasUtils.calcularSaldoAlAnio(ingresos, egresos, fechaActual);
                    actualizarAhorroTotal();
                    System.out.println(ANSI_GREEN + "Ingreso registrado exitosamente." + ANSI_RESET);
                    break;

                case "2":// Egresos
                    Egreso egreso = registrarEgreso();
                    if (egreso == null) {
                        break;
                    }

                    LogicaApp.agregarEgreso(egresos, egreso);
                    saldoActual = FinanzasUtils.calcularSaldoAlAnio(ingresos, egresos, fechaActual);
                    actualizarAhorroTotal();
                    System.out.println(ANSI_GREEN + "Egreso registrado exitosamente." + ANSI_RESET);
                    break;

                case "3": // Contratos
                    Contrato contrato = registrarContrato();
                    if (contrato == null) {
                        break;
                    }

                    contratos.add(contrato);

                    // Al registrar un contrato, procesamos el inicio del año actual para cobrar si
                    // corresponde
                    procesarInicioDeAnio(fechaActual);

                    saldoActual = FinanzasUtils.calcularSaldoAlAnio(ingresos, egresos, fechaActual);
                    actualizarAhorroTotal();
                    System.out.println(ANSI_GREEN + "Contrato registrado exitosamente." + ANSI_RESET);
                    break;

                case "4":// Ver estados financieros
                    mostrarEstado();
                    break;

                case "5":// contratos vigentes
                    mostrarContratos();
                    break;

                case "6": // Avanzar año
                    avanzarAnio();
                    break;

                case "7": // Retroceder año
                    retrocederAnio();
                    break;

                case "8": // Salir
                    running = false;
                    scanner.close();
                    System.exit(0);
                    break;

                default:
                    System.out.println(ANSI_RED + "Opción inválida. Intenta de nuevo." + ANSI_RESET);
                    break;
            }
        }
        scanner.close();
    }

}
