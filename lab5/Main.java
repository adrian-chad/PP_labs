package org.busfactory;

public class Main {
    public static void main(String[] args) {
        BusListStorage listStorage = new BusListStorage();
        BusMapStorage mapStorage = new BusMapStorage();

        // Получение единственного экземпляра через Singleton
        FileHandler fileHandler = FileHandler.getInstance("buses.txt", "errors.log");
        XmlHandler xmlHandler = new XmlHandler("buses.xml");
        JsonHandler jsonHandler = new JsonHandler("buses.json");

        ConsoleMenu menu = new ConsoleMenu(listStorage, mapStorage, fileHandler, xmlHandler, jsonHandler);
        menu.start();
    }
}
