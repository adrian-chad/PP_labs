package org.busfactory;

import java.util.Date;

public interface BusBuilder {
    void reset();
    void setId(int id);
    void setBusType(String busType);
    void setModel(String model);
    void installSeats(int passengerCapacity);
    void installEngine(int enginePower);
    void setManufactureDate(Date date);
    void setPrice(double price);
    Bus getResult();
}
