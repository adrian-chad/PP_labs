package org.example;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Formatter;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws IOException {
        Locale.setDefault(Locale.US);

        Scanner scanner = new Scanner(System.in);
        System.out.println("=== ВАРИАНТ 1: Простые типы (Scanner) ===");
        System.out.print("Введите любое действительное x: ");
        double x1 = scanner.nextDouble();
        System.out.print("Введите натуральное число k: ");
        int k1 = scanner.nextInt();

        if (k1 <= 0) {
            System.out.println("Ошибка: k должно быть натуральным числом (k > 0).");
            return;
        }

        double resPrimitive = SeriesCalculator.calculatePrimitive(x1, k1);
        double exact1 = Math.exp(x1);

        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("\n=== ВАРИАНТ 2: BigDecimal / BigInteger (BufferedReader) ===");
        System.out.print("Введите любое действительное x: ");
        double x2 = Double.parseDouble(reader.readLine());
        System.out.print("Введите натуральное число k: ");
        int k2 = Integer.parseInt(reader.readLine());

        if (k2 <= 0) {
            System.out.println("Ошибка: k должно быть натуральным числом (k > 0).");
            return;
        }

        BigDecimal resBig = SeriesCalculator.calculateBig(x2, k2);
        double exact2 = Math.exp(x2);

        int precision = k1 + 1;
        int width = precision + 10;

        Formatter fmt = new Formatter();
        fmt.format("\n--- Результаты через Formatter (точность = %d знаков) ---\n", precision);

        fmt.format("Ряд (простые типы): %+0" + width + "." + precision + "f\n", resPrimitive);
        fmt.format("Math.exp(x):        %+0" + width + "." + precision + "f\n", exact1);

        fmt.format("Ряд (BigDecimal):   %(," + width + "." + (k2 + 1) + "f\n", resBig);
        fmt.format("Разница (ошибка):   %-" + width + "." + (k2 + 1) + "f\n", Math.abs(resBig.doubleValue() - exact2));

        long roundedVal = Math.round(resPrimitive);
        BigInteger bigIntVal = BigInteger.valueOf(roundedVal);
        int intVal = bigIntVal.intValue();

        fmt.format("\nОкругленное значение суммы (%d):\n", intVal);
        fmt.format("Восьмеричный вид (флаг #):      %#o\n", intVal);
        fmt.format("Шестнадцатеричный вид (флаг #): %#x\n", intVal);

        System.out.print(fmt.toString());
        fmt.close();

        System.out.println("\n--- Вывод через System.out.println() ---");
        String printlnPattern = "Итог (ширина " + width + ", точность " + precision + "): %" + width + "." + precision + "f";
        System.out.println(String.format(printlnPattern, resPrimitive));
    }
}
