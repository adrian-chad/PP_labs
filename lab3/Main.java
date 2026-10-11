package org.busfactory;

public class Main {
    public static void main(String[] args) {
        BusListStorage listStorage = new BusListStorage();
        BusMapStorage mapStorage = new BusMapStorage();
        FileHandler fileHandler = new FileHandler("buses.txt", "errors.log");

        ConsoleMenu menu = new ConsoleMenu(listStorage, mapStorage, fileHandler);
        menu.start();
    }
}
