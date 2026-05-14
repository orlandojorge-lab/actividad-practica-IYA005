package utils;

import java.util.Scanner;

public final class EntradaUtils {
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
            System.out.println("Entrada inválida. Intenta de nuevo.");
        }
    }

    public static int leerEnteroMinimo(Scanner scanner, String prompt, int min) {
        while (true) {
            String raw = leerLinea(scanner, prompt).trim();
            try {
                int value = Integer.parseInt(raw);
                if (value < min) {
                    System.out.println("El valor debe ser mayor o igual a " + min + ".");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Debes ingresar un número.");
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
                System.out.println("Entrada inválida. Debes ingresar un número o presionar Enter.");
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
                    System.out.println("El porcentaje debe estar entre 0 y 100.");
                    continue;
                }
                return p;
            } catch (NumberFormatException e) {
                System.out.println("Entrada inválida. Debes ingresar un número (0 a 100) o Enter.");
            }
        }
    }
}
