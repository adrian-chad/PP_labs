package org.busfactory;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        BusListStorage listStorage = new BusListStorage();
        BusMapStorage mapStorage = new BusMapStorage();
        FileHandler fileHandler = FileHandler.getInstance("buses.txt", "errors.log");
        XmlHandler xmlHandler = new XmlHandler("buses.xml");
        JsonHandler jsonHandler = new JsonHandler("buses.json");

        SwingUtilities.invokeLater(() -> {
            BusFactoryGUI gui = new BusFactoryGUI(listStorage, mapStorage, fileHandler, xmlHandler, jsonHandler);
            gui.launch();
        });
    }
