package org.busfactory;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.*;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class JsonHandler {
    private final String jsonFilePath;
    private final Gson gson;

    public JsonHandler(String jsonFilePath) {
        this.jsonFilePath = jsonFilePath;
        this.gson = new GsonBuilder()
                .setDateFormat("dd.MM.yyyy")
                .setPrettyPrinting()
                .create();
    }

    // Запись списка автобусов в JSON
    public void writeToJson(List<Bus> buses) {
        try (Writer writer = new OutputStreamWriter(new FileOutputStream(jsonFilePath), StandardCharsets.UTF_8)) {
            gson.toJson(buses, writer);
            System.out.println("Данные успешно сохранены в JSON: " + jsonFilePath);
        } catch (IOException e) {
            System.err.println("Ошибка записи в JSON: " + e.getMessage());
        }
    }

    // Чтение списка автобусов из JSON
    public List<Bus> readFromJson() {
        List<Bus> validBuses = new ArrayList<>();
        File file = new File(jsonFilePath);

        if (!file.exists()) {
            System.err.println("JSON-файл не найден: " + jsonFilePath);
            return validBuses;
        }

        try (Reader reader = new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8)) {
            Type busListType = new TypeToken<List<Bus>>() {}.getType();
            List<Bus> parsed = gson.fromJson(reader, busListType);

            if (parsed != null) {
                for (Bus bus : parsed) {
                    if (isValidBus(bus)) {
                        validBuses.add(bus);
                    } else {
                        System.err.println("Некорректный объект в JSON пропущен: " + bus);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Ошибка чтения JSON-файла: " + e.getMessage());
        }

        return validBuses;
    }

    private boolean isValidBus(Bus bus) {
        return bus != null
                && bus.getId() > 0
                && bus.getBusType() != null && !bus.getBusType().isBlank()
                && bus.getModel() != null && !bus.getModel().isBlank()
                && bus.getPassengerCapacity() > 0
                && bus.getEnginePower() > 0
                && bus.getManufactureDate() != null
                && bus.getPrice() >= 0;
    }
}
