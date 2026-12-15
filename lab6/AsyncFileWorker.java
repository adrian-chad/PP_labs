package org.busfactory;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class AsyncFileWorker {
    private final XmlHandler xmlHandler;
    private final JsonHandler jsonHandler;

    public AsyncFileWorker(XmlHandler xmlHandler, JsonHandler jsonHandler) {
        this.xmlHandler = xmlHandler;
        this.jsonHandler = jsonHandler;
    }

    // Параллельная запись данных в XML и JSON в двух отдельных потоках Thread
    public void saveXmlAndJsonAsync(List<Bus> buses, Consumer<String> onComplete) {
        List<Bus> snapshot = new ArrayList<>(buses);

        Thread xmlThread = new Thread(() -> {
            xmlHandler.writeToXml(snapshot);
        }, "XML-Writer-Thread");

        Thread jsonThread = new Thread(() -> {
            jsonHandler.writeToJson(snapshot);
        }, "JSON-Writer-Thread");

        // Координатор ждёт завершения обоих потоков и уведомляет GUI
        Thread coordinator = new Thread(() -> {
            long start = System.currentTimeMillis();
            xmlThread.start();
            jsonThread.start();
            try {
                xmlThread.join();
                jsonThread.join();
                long elapsed = System.currentTimeMillis() - start;
                SwingUtilities.invokeLater(() -> onComplete.accept(
                        "Параллельная запись в XML и JSON завершена за " + elapsed + " мс " +
                        "(потоки: " + xmlThread.getName() + ", " + jsonThread.getName() + ")."
                ));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                SwingUtilities.invokeLater(() -> onComplete.accept("Ошибка: потоки записи были прерваны."));
            }
        }, "Save-Coordinator-Thread");

        coordinator.start();
    }

    // Параллельное чтение из XML и JSON в двух отдельных потоках Thread
    public void loadXmlAndJsonAsync(BiResultCallback callback) {
        final List<Bus>[] xmlResult = new List[]{new ArrayList<>()};
        final List<Bus>[] jsonResult = new List[]{new ArrayList<>()};

        Thread xmlReaderThread = new Thread(() -> {
            xmlResult[0] = xmlHandler.readFromXml();
        }, "XML-Reader-Thread");

        Thread jsonReaderThread = new Thread(() -> {
            jsonResult[0] = jsonHandler.readFromJson();
        }, "JSON-Reader-Thread");

        Thread coordinator = new Thread(() -> {
            long start = System.currentTimeMillis();
            xmlReaderThread.start();
            jsonReaderThread.start();
            try {
                xmlReaderThread.join();
                jsonReaderThread.join();
                long elapsed = System.currentTimeMillis() - start;
                SwingUtilities.invokeLater(() -> callback.onLoaded(xmlResult[0], jsonResult[0], elapsed));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Load-Coordinator-Thread");

        coordinator.start();
    }

    @FunctionalInterface
    public interface BiResultCallback {
        void onLoaded(List<Bus> xmlBuses, List<Bus> jsonBuses, long elapsedMs);
    }
}
