package org.busfactory;

import java.util.Date;

public class BusFactoryDirector {

    // Сборка стандартного городского автобуса
    public void constructCityBus(BusBuilder builder, int id, String model, Date date, double price) {
        builder.reset();
        builder.setId(id);
        builder.setBusType("Городской");
        builder.setModel(model);
        builder.installSeats(100);
        builder.installEngine(280);
        builder.setManufactureDate(date);
        builder.setPrice(price);
    }

    // Сборка туристического лайнера
    public void constructTouristBus(BusBuilder builder, int id, String model, Date date, double price) {
        builder.reset();
        builder.setId(id);
        builder.setBusType("Туристический");
        builder.setModel(model);
        builder.installSeats(45);
        builder.installEngine(360);
        builder.setManufactureDate(date);
        builder.setPrice(price);
    }

    // Сборка школьного автобуса
    public void constructSchoolBus(BusBuilder builder, int id, String model, Date date, double price) {
        builder.reset();
        builder.setId(id);
        builder.setBusType("Школьный");
        builder.setModel(model);
        builder.installSeats(22);
        builder.installEngine(130);
        builder.setManufactureDate(date);
        builder.setPrice(price);
    }
}
