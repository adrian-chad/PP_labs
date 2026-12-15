package org.busfactory;

import java.util.Date;

public class ConcreteBusBuilder implements BusBuilder {
    private Bus bus;

    public ConcreteBusBuilder() {
        this.reset();
    }

    @Override
    public void reset() {
        this.bus = new Bus();
    }

    @Override
    public void setId(int id) {
        bus.setId(id);
    }

    @Override
    public void setBusType(String busType) {
        bus.setBusType(busType);
    }

    @Override
    public void setModel(String model) {
        bus.setModel(model);
    }

    @Override
    public void installSeats(int passengerCapacity) {
        bus.setPassengerCapacity(passengerCapacity);
    }

    @Override
    public void installEngine(int enginePower) {
        bus.setEnginePower(enginePower);
    }

    @Override
    public void setManufactureDate(Date date) {
        bus.setManufactureDate(date);
    }

    @Override
    public void setPrice(double price) {
        bus.setPrice(price);
    }

    @Override
    public Bus getResult() {
        Bus finishedBus = this.bus;
        this.reset();
        return finishedBus;
    }
}
