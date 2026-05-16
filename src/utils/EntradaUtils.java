package utils;

import java.util.Scanner;

public final class EntradaUtils {

    public static final String ANSI_RED = "\u001B[31m"; // Color rojo para la terminal.
    public static final String ANSI_GREEN = "\u001B[32m"; // Color verde para la terminal.

    public static final String ANSI_PURPLE = "\u001B[35m"; // Color púrpura para la terminal.

    public static final String ANSI_RESET = "\u001B[0m"; // Resetea el color de la terminal.

    private EntradaUtils() {
    }

    public static String leerLinea(Scanner scanner, String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    public static String leerLineaNoVacia(Scanner scanner, String prompt) {
        while (true) {
            String value = leerLinea(scanner, prompt);
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
            System.out.println(ANSI_RED + "Entrada inválida. Intenta de nuevo." + ANSI_RESET);
        }
    }

    public static int leerEnteroMinimo(Scanner scanner, String prompt, int min) {
        while (true) {
            String raw = leerLinea(scanner, prompt).trim();
            try {
                int value = Integer.parseInt(raw);
                if (value < min) {
                    System.out.println(ANSI_RED + "El valor debe ser mayor o igual a " + min + "." + ANSI_RESET);
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println(ANSI_RED + "Entrada inválida. Debes ingresar un número." + ANSI_RESET);
            }
        }
    }

    public static int leerEnteroOpcional(Scanner scanner, String prompt, int defaultValue) {
        while (true) {
            String raw = leerLinea(scanner, prompt).trim();
            if (raw.isEmpty()) {
                return defaultValue;
            }
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                System.out.println(
                        ANSI_RED + "Entrada inválida. Debes ingresar un número o presionar Enter." + ANSI_RESET);
            }
        }
    }

    public static double leerPorcentajeOpcional01(Scanner scanner, String prompt) {
        while (true) {
            String raw = leerLinea(scanner, prompt).trim();
            if (raw.isEmpty()) {
                return 0.0;
            }
            try {
                double p = Double.parseDouble(raw);
                p = p / 100.0;
                if (p < 0 || p > 1) {
                    System.out.println(ANSI_RED + "El porcentaje debe estar entre 0 y 100." + ANSI_RESET);
                    continue;
                }
                return p;
            } catch (NumberFormatException e) {
                System.out.println(
                        ANSI_RED + "Entrada inválida. Debes ingresar un número (0 a 100) o Enter." + ANSI_RESET);
            }
        }
    }
}
