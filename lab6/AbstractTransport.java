package org.busfactory;

import java.util.Date;

public abstract class AbstractTransport {
    protected int id;
    protected String model;
    protected Date manufactureDate;
    protected double price;

    public AbstractTransport() {}

    public AbstractTransport(int id, String model, Date manufactureDate, double price) {
        this.id = id;
        this.model = model;
        this.manufactureDate = manufactureDate;
        this.price = price;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public Date getManufactureDate() { return manufactureDate; }
    public void setManufactureDate(Date manufactureDate) { this.manufactureDate = manufactureDate; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public abstract String toFileString();
}
