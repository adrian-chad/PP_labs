package org.example;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        String inputFile = "input.txt";
        String outputFile = "output.txt";

        try (BufferedReader consoleReader = new BufferedReader(new InputStreamReader(System.in))) {
            System.out.println("Введите первую строку (лексемы, числа, даты ДД:ММ:ГГ, русские слова):");
            String firstLine = consoleReader.readLine();

            System.out.println("Введите вторую строку (символы-разделители без повторений):");
            String delimiters = consoleReader.readLine();

            if (firstLine == null || delimiters == null || delimiters.isEmpty()) {
                System.out.println("Ошибка: строки не должны быть пустыми.");
                return;
            }

            try (BufferedWriter fileWriter = new BufferedWriter(new FileWriter(inputFile))) {
                fileWriter.write(firstLine);
                fileWriter.newLine();
                fileWriter.write(delimiters);
            }

            String readLine1;
            String readDelimiters;
            try (BufferedReader fileReader = new BufferedReader(new FileReader(inputFile))) {
                readLine1 = fileReader.readLine();
                readDelimiters = fileReader.readLine();
            }

            List<String> tokens = StringProcessor.tokenize(readLine1, readDelimiters);
            Double[] doubles = StringProcessor.extractDoubles(tokens);
            Date[] sortedDates = StringProcessor.extractAndSortDates(tokens);
            String withRandom = StringProcessor.insertRandomBeforeFirstDouble(readLine1, tokens, doubles);
            String afterRemoval = StringProcessor.removeShortestDigitToCyrillicSubstring(withRandom);
            String methodsDemo = StringProcessor.demonstrateStringAndBuilderMethods(readLine1, readDelimiters);
            String localeFormatted = StringProcessor.formatLocaleNumbersAndDates(doubles, sortedDates);

            StringBuilder finalOutput = new StringBuilder();
            finalOutput.append("1. Исходная строка: ").append(readLine1).append("\n");
            finalOutput.append("2. Разделители:     ").append(readDelimiters).append("\n");
            finalOutput.append("3. Все лексемы:     ").append(tokens).append("\n");
            finalOutput.append("4. Массив вещественных чисел (Double[]): ").append(Arrays.toString(doubles)).append("\n");
            finalOutput.append("5. После вставки случайного числа: ").append(withRandom).append("\n");
            finalOutput.append("6. После удаления кратчайшей подстроки (цифра...рус.буква): ").append(afterRemoval).append("\n\n");
            finalOutput.append(localeFormatted).append("\n");
            finalOutput.append("--- Демонстрация обязательных методов String/StringBuilder ---\n");
            finalOutput.append(methodsDemo);

            String resultText = finalOutput.toString();
            System.out.println("\n" + resultText);

            try (BufferedWriter outWriter = new BufferedWriter(new FileWriter(outputFile))) {
                outWriter.write(resultText);
            }
            System.out.println("Результаты успешно сохранены в файл " + outputFile);

        } catch (IOException e) {
            System.err.println("Ошибка ввода-вывода при работе с файлами: " + e.getMessage());
        }
    }
}
