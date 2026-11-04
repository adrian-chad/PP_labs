package org.busfactory;

import org.w3c.dom.*;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.*;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class XmlHandler {
    private final String xmlFilePath;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");

    public XmlHandler(String xmlFilePath) {
        this.xmlFilePath = xmlFilePath;
        this.dateFormat.setLenient(false);
    }

    // Запись списка автобусов в XML (DOM)
    public void writeToXml(List<Bus> buses) {
        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.newDocument();

            // Корневой элемент <buses>
            Element rootElement = doc.createElement("buses");
            doc.appendChild(rootElement);

            for (Bus bus : buses) {
                Element busElement = doc.createElement("bus");
                busElement.setAttribute("id", String.valueOf(bus.getId()));
                rootElement.appendChild(busElement);

                appendChildElement(doc, busElement, "busType", bus.getBusType());
                appendChildElement(doc, busElement, "model", bus.getModel());
                appendChildElement(doc, busElement, "passengerCapacity", String.valueOf(bus.getPassengerCapacity()));
                appendChildElement(doc, busElement, "enginePower", String.valueOf(bus.getEnginePower()));
                appendChildElement(doc, busElement, "manufactureDate", dateFormat.format(bus.getManufactureDate()));
                appendChildElement(doc, busElement, "price", String.valueOf(bus.getPrice()));
            }

            // Форматирование с отступами и запись в файл
            TransformerFactory transformerFactory = TransformerFactory.newInstance();
            Transformer transformer = transformerFactory.newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty("{http://apache.org}indent-amount", "4");

            DOMSource source = new DOMSource(doc);
            StreamResult result = new StreamResult(new File(xmlFilePath));
            transformer.transform(source, result);

            System.out.println("Данные успешно сохранены в XML: " + xmlFilePath);
        } catch (Exception e) {
            System.err.println("Ошибка записи в XML: " + e.getMessage());
        }
    }

    // Чтение списка автобусов из XML (DOM)
    public List<Bus> readFromXml() {
        List<Bus> buses = new ArrayList<>();
        File xmlFile = new File(xmlFilePath);

        if (!xmlFile.exists()) {
            System.err.println("XML-файл не найден: " + xmlFilePath);
            return buses;
        }

        try {
            DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            DocumentBuilder builder = factory.newDocumentBuilder();
            Document doc = builder.parse(xmlFile);
            doc.getDocumentElement().normalize();

            NodeList nodeList = doc.getElementsByTagName("bus");

            for (int i = 0; i < nodeList.getLength(); i++) {
                Node node = nodeList.item(i);
                if (node.getNodeType() == Node.ELEMENT_NODE) {
                    Element element = (Element) node;
                    try {
                        int id = Integer.parseInt(element.getAttribute("id"));
                        String type = getTagValue("busType", element);
                        String model = getTagValue("model", element);
                        int capacity = Integer.parseInt(getTagValue("passengerCapacity", element));
                        int power = Integer.parseInt(getTagValue("enginePower", element));
                        Date date = dateFormat.parse(getTagValue("manufactureDate", element));
                        double price = Double.parseDouble(getTagValue("price", element));

                        if (id <= 0 || capacity <= 0 || power <= 0 || price < 0 || type.isEmpty() || model.isEmpty()) {
                            throw new IllegalArgumentException("Некорректные значения полей в XML");
                        }

                        buses.add(new Bus(id, type, model, capacity, power, date, price));
                    } catch (Exception e) {
                        System.err.println("Ошибка чтения элемента <bus> #" + (i + 1) + " в XML: " + e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Ошибка парсинга XML-файла: " + e.getMessage());
        }

        return buses;
    }

    private void appendChildElement(Document doc, Element parent, String tagName, String value) {
        Element elem = doc.createElement(tagName);
        elem.appendChild(doc.createTextNode(value));
        parent.appendChild(elem);
    }

    private String getTagValue(String tagName, Element element) {
        NodeList list = element.getElementsByTagName(tagName);
        if (list.getLength() > 0 && list.item(0).getFirstChild() != null) {
            return list.item(0).getTextContent().trim();
        }
        return "";
    }
}
