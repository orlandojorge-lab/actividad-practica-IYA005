import java.util.ArrayList;
import java.util.Scanner;

import classes.*;

public class App {

    public static Ingreso registrarIngreso(Scanner scanner) {
        System.out.print("Ingrese el monto del ingreso: ");
        int montoIngreso = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Ingrese la descripción del ingreso: ");
        String descripcionIngreso = scanner.nextLine();

        System.out.print("Ingrese la fecha del ingreso: ");
        int fechaIngreso = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Ingrese el porcentaje de ahorro del ingreso (0 a 100, por defecto es 0%): ");
        String porcentajeAhorroStr = scanner.nextLine();
        double porcentajeAhorro = porcentajeAhorroStr.isEmpty() ? 0
                : Double.parseDouble(porcentajeAhorroStr) / 100;

        System.out.print("Ingrese el porcentaje de inversión del ingreso (0 a 100, por defecto es 0%): ");
        String porcentajeInversionStr = scanner.nextLine();
        double porcentajeInversion = porcentajeInversionStr.isEmpty() ? 0
                : Double.parseDouble(porcentajeInversionStr) / 100;

        System.out.print(
                "Ingrese el porcentaje de gastos de manutención del ingreso (0 a 100, por defecto es 0%): ");
        String porcentajeGastosManutencionStr = scanner.nextLine();
        double porcentajeGastosManutencion = porcentajeGastosManutencionStr.isEmpty() ? 0
                : Double.parseDouble(porcentajeGastosManutencionStr) / 100;

        Ingreso ingreso = new Ingreso(montoIngreso, descripcionIngreso, fechaIngreso, porcentajeAhorro,
                porcentajeInversion, porcentajeGastosManutencion);
        return ingreso;
    }

    static Egreso registrarEgreso(Scanner scanner) {
        System.out.print("Ingrese el monto del egreso: ");
        int montoEgreso = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Ingrese la descripción del egreso: ");
        String descripcionEgreso = scanner.nextLine();

        System.out.print("Ingrese la fecha del egreso: ");
        int fechaEgreso = scanner.nextInt();
        scanner.nextLine();

        Egreso egreso = new Egreso(montoEgreso, descripcionEgreso, fechaEgreso);
        return egreso;
    }

    public static Contrato registrarContrato(Scanner scanner) {
        System.out.print("Ingrese los pagos anuales del contrato: ");
        int montoContrato = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Ingrese la descripción del contrato: ");
        String descripcionContrato = scanner.nextLine();

        System.out.print("Ingrese la fecha de firma del contrato: ");
        int fechaContrato = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Ingrese cuantos años durará el contrato (presione enter para 1 año): ");
        String pagosAnualesStr = scanner.nextLine();
        int pagosAnuales = pagosAnualesStr.isEmpty() ? 1 : Integer.parseInt(pagosAnualesStr);

        Contrato contrato = new Contrato(montoContrato, descripcionContrato, fechaContrato, pagosAnuales);
        return contrato;
    }

    public static void cargarCuentas(){
        
    }


    
    public static void mostrarEstado(Scanner scanner, ArrayList<Ingreso> ingresos, ArrayList<Egreso> egresos) {
        System.out.println("¿Qué deseas ver?");
        System.out.println("1. Ingresos.");
        System.out.println("2. Egresos.");
        System.out.println("3. Saldo actual.");
        System.out.println("4. Salir.");

        System.out.println("*".repeat(30));
        System.out.print("Ingresa tu opción: ");
        String opt = scanner.nextLine().trim();

        System.out.println();

        switch (opt) {
            case "1":
                System.out.println("Ingresos:");
                if (ingresos.isEmpty()) {
                    System.out.println("No hay ingresos registrados.");
                } else {
                    for (Ingreso ing : ingresos) {
                        System.out.println(ing);
                        System.out.println();

                        
                    }
                }
                break;
            case "2":
                System.out.println("Egresos:");
                if (egresos.isEmpty()) {
                    System.out.println("No hay egresos registrados.");
                } else {
                    for (Egreso egr : egresos) {
                        System.out.println(egr);
                    }
                }
                break;
            case "3":
                double totalIngresos = 0;
                double totalEgresos = 0;
                for (Ingreso ing : ingresos) {
                    totalIngresos += ing.getMonto();
                }
                for (Egreso egr : egresos) {
                    totalEgresos += egr.getMonto();
                }

                System.out.println("Saldo Actual: " + (totalIngresos - totalEgresos));
                break;
            case "4":
                return;
            default:
                System.out.println("Opción inválida. Intenta de nuevo.");
                break;
        }
    }

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        System.out.println("Bienvenido al sistema de control de finanzas personales.");
        ArrayList<Ingreso> ingresos = new ArrayList<>();
        ArrayList<Egreso> egresos = new ArrayList<>();
        ArrayList<Contrato> contratos = new ArrayList<>();

        boolean running = true;
        while (running) {
            System.out.println("¿Qué deseas hacer?");
            System.out.println("1. Ingresar un ingreso.");
            System.out.println("2. Ingresar un egreso.");
            System.out.println("3. Ingresar un contrato.");
            System.out.println("4. Ver el estado de mis finanzas.");
            System.out.println("5. Salir.");
            System.out.println("*".repeat(30));
            System.out.print("Ingresa tu opción: ");
            String opcion = scanner.nextLine().trim();
            System.out.println();

            switch (opcion) {
                case "1":
                    Ingreso ingreso = registrarIngreso(scanner);
                    ingresos.add(ingreso);

                    System.out.println("Ingreso registrado exitosamente.");
                    break;

                case "2":
                    Egreso egreso = registrarEgreso(scanner);
                    egresos.add(egreso);

                    System.out.println("Egreso registrado exitosamente.");
                    break;

                case "3":
                    Contrato contrato = registrarContrato(scanner);
                    contratos.add(contrato);

                    System.out.println("Contrato registrado exitosamente.");
                    break;

                case "4":
                    mostrarEstado(scanner, ingresos, egresos);
                    break;

                case "5":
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
