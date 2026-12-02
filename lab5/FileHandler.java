package org.busfactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class FileHandler {
    private static volatile FileHandler instance;

    private final String dataFilePath;
    private final String logFilePath;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");

    // Приватный конструктор запрещает создание объектов через new
    private FileHandler(String dataFilePath, String logFilePath) {
        this.dataFilePath = dataFilePath;
        this.logFilePath = logFilePath;
        this.dateFormat.setLenient(false);
    }

    // Метод получения единственного экземпляра (Double-Checked Locking)
    public static FileHandler getInstance(String dataFilePath, String logFilePath) {
        if (instance == null) {
            synchronized (FileHandler.class) {
                if (instance == null) {
                    instance = new FileHandler(dataFilePath, logFilePath);
                }
            }
        }
        return instance;
    }

    // Перегрузка со значениями по умолчанию
    public static FileHandler getInstance() {
        return getInstance("buses.txt", "errors.log");
    }

    // Метод сброса экземпляра (удобно для изоляции в JUnit тестах)
    static void resetInstance() {
        instance = null;
    }

    public List<Bus> readFromFile() {
        List<Bus> validBuses = new ArrayList<>();
        File file = new File(dataFilePath);

        if (!file.exists()) {
            logError("Файл данных не найден: " + dataFilePath, "N/A");
            return validBuses;
        }

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) continue;

                Bus bus = parseAndValidateLine(line, lineNumber);
                if (bus != null) {
                    validBuses.add(bus);
                }
            }
        } catch (IOException e) {
            logError("Ошибка ввода-вывода при чтении файла: " + e.getMessage(), "N/A");
        }

        return validBuses;
    }

    private Bus parseAndValidateLine(String line, int lineNumber) {
        String[] parts = line.split(";");
        if (parts.length != 7) {
            logError("Строка " + lineNumber + ": неверное количество полей (ожидалось 7)", line);
            return null;
        }

        try {
            int id = Integer.parseInt(parts[0].trim());
            if (id <= 0) throw new IllegalArgumentException("ID должен быть > 0");

            String type = parts[1].trim();
            String model = parts[2].trim();
            if (type.isEmpty() || model.isEmpty()) {
                throw new IllegalArgumentException("Тип и модель не могут быть пустыми");
            }

            int capacity = Integer.parseInt(parts[3].trim());
            if (capacity <= 0 || capacity > 300) {
                throw new IllegalArgumentException("Некорректная вместимость: " + capacity);
            }

            int power = Integer.parseInt(parts[4].trim());
            if (power <= 0) {
                throw new IllegalArgumentException("Мощность должна быть > 0");
            }

            Date date = dateFormat.parse(parts[5].trim());

            double price = Double.parseDouble(parts[6].trim().replace(",", "."));
            if (price < 0) {
                throw new IllegalArgumentException("Цена не может быть отрицательной");
            }

            // Используем Builder даже при чтении из файла
            BusBuilder builder = new ConcreteBusBuilder();
            builder.setId(id);
            builder.setBusType(type);
            builder.setModel(model);
            builder.installSeats(capacity);
            builder.installEngine(power);
            builder.setManufactureDate(date);
            builder.setPrice(price);
            return builder.getResult();

        } catch (NumberFormatException e) {
            logError("Строка " + lineNumber + ": ошибка формата числа (" + e.getMessage() + ")", line);
        } catch (ParseException e) {
            logError("Строка " + lineNumber + ": неверный формат даты (ожидается дд.ММ.гггг)", line);
        } catch (IllegalArgumentException e) {
            logError("Строка " + lineNumber + ": " + e.getMessage(), line);
        }

        return null;
    }

    public void writeToFile(List<Bus> buses) {
        try (BufferedWriter writer = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(dataFilePath), StandardCharsets.UTF_8))) {
            for (Bus bus : buses) {
                writer.write(bus.toFileString());
                writer.newLine();
            }
            System.out.println("Данные успешно сохранены в файл " + dataFilePath);
        } catch (IOException e) {
            logError("Ошибка при записи в файл: " + e.getMessage(), "N/A");
        }
    }

    private void logError(String errorMessage, String badLine) {
        String logEntry = String.format("[%s] ОШИБКА: %s | Некорректная строка: \"%s\"",
                new SimpleDateFormat("dd.MM.yyyy HH:mm:ss").format(new Date()), errorMessage, badLine);

        System.err.println(logEntry);

        try (BufferedWriter logWriter = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(logFilePath, true), StandardCharsets.UTF_8))) {
            logWriter.write(logEntry);
            logWriter.newLine();
        } catch (IOException e) {
            System.err.println("Не удалось записать в лог-файл: " + e.getMessage());
        }
    }
}
