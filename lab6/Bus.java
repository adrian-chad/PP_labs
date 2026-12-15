package org.busfactory;

import java.text.SimpleDateFormat;
import java.util.Date;

public class Bus extends AbstractTransport {
    private String busType; // Городской, Междугородний, Туристический, Школьный
    private int passengerCapacity;
    private int enginePower;

    public Bus() {
        super();
    }

    public Bus(int id, String busType, String model, int passengerCapacity, int enginePower, Date manufactureDate, double price) {
        super(id, model, manufactureDate, price);
        this.busType = busType;
        this.passengerCapacity = passengerCapacity;
        this.enginePower = enginePower;
    }

    public String getBusType() { return busType; }
    public void setBusType(String busType) { this.busType = busType; }

    public int getPassengerCapacity() { return passengerCapacity; }
    public void setPassengerCapacity(int passengerCapacity) { this.passengerCapacity = passengerCapacity; }

    public int getEnginePower() { return enginePower; }
    public void setEnginePower(int enginePower) { this.enginePower = enginePower; }

    @Override
    public String toString() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
        String dateStr = (manufactureDate != null) ? sdf.format(manufactureDate) : "не указана";
        return String.format("Bus [ID=%d | Тип=%s | Модель=%s | Мест=%d | Мощность=%d л.с. | Дата=%s | Цена=%.2f]",
                id, busType, model, passengerCapacity, enginePower, dateStr, price);
    }

    @Override
    public String toFileString() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd.MM.yyyy");
        String dateStr = (manufactureDate != null) ? sdf.format(manufactureDate) : "01.01.1970";
        return id + ";" + busType + ";" + model + ";" + passengerCapacity + ";" + enginePower + ";" + dateStr + ";" + price;
    }
}
