package org.busfactory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class BusFactoryTest {
    private BusListStorage listStorage;
    private BusMapStorage mapStorage;
    private Date sampleDate;

    @BeforeEach
    void setUp() throws Exception {
        FileHandler.resetInstance();
        listStorage = new BusListStorage();
        mapStorage = new BusMapStorage();
        sampleDate = new SimpleDateFormat("dd.MM.yyyy").parse("15.05.2024");
    }

    @Test
    void testSingletonFileHandler() {
        FileHandler instance1 = FileHandler.getInstance("file1.txt", "log1.log");
        FileHandler instance2 = FileHandler.getInstance("file2.txt", "log2.log");

        // Паттерн Singleton гарантирует возврат одного и того же объекта
        assertSame(instance1, instance2);
    }

    @Test
    void testBusBuilderAndDirector() {
        BusBuilder builder = new ConcreteBusBuilder();
        BusFactoryDirector director = new BusFactoryDirector();

        // Сборка типового городского автобуса через Директора
        director.constructCityBus(builder, 10, "МАЗ-203", sampleDate, 155000.0);
        Bus cityBus = builder.getResult();

        assertEquals(10, cityBus.getId());
        assertEquals("Городской", cityBus.getBusType());
        assertEquals("МАЗ-203", cityBus.getModel());
        assertEquals(100, cityBus.getPassengerCapacity());
        assertEquals(280, cityBus.getEnginePower());

        // Ручная пошаговая сборка через Builder
        builder.setId(13);
        builder.setBusType("Междугородний");
        builder.setModel("Неман-4204");
        builder.installSeats(35);
        builder.installEngine(210);
        builder.setManufactureDate(sampleDate);
        builder.setPrice(95000.0);
        Bus customBus = builder.getResult();

        assertEquals(13, customBus.getId());
        assertEquals("Неман-4204", customBus.getModel());
        assertEquals(35, customBus.getPassengerCapacity());
        assertEquals(210, customBus.getEnginePower());
    }

    @Test
    void testAddUpdateDeleteAndSort() {
        BusBuilder builder = new ConcreteBusBuilder();
        BusFactoryDirector director = new BusFactoryDirector();

        director.constructCityBus(builder, 2, "МАЗ-203", sampleDate, 150000);
        Bus b1 = builder.getResult();

        director.constructSchoolBus(builder, 1, "ПАЗ-32053", sampleDate, 55000);
        Bus b2 = builder.getResult();

        listStorage.add(b1);
        listStorage.add(b2);
        mapStorage.add(b1);
        mapStorage.add(b2);

        // Проверка сортировки по цене (Comparator + Lambda)
        listStorage.sortByPrice();
        assertEquals(1, listStorage.getAll().get(0).getId());

        // Проверка обновления (Update)
        director.constructSchoolBus(builder, 1, "ПАЗ-Обновленный", sampleDate, 60000);
        Bus updated = builder.getResult();
        assertTrue(listStorage.update(1, updated));
        assertEquals("ПАЗ-Обновленный", listStorage.getById(1).getModel());

        // Проверка удаления (Delete)
        assertTrue(mapStorage.delete(2));
        assertNull(mapStorage.getById(2));
    }

    @Test
    void testTxtValidationAndLogging(@TempDir Path tempDir) throws Exception {
        Path txtFile = tempDir.resolve("test_buses.txt");
        Path logFile = tempDir.resolve("test_errors.log");

        String content = """
                10;Городской;МАЗ-203;100;280;15.04.2023;145000.50
                -5;Городской;ОшибкаID;100;280;15.04.2023;145000.50
                12;Туристический;ОшибкаДаты;45;250;32.13.2025;180000.00
                """;
        Files.writeString(txtFile, content);

        FileHandler handler = FileHandler.getInstance(txtFile.toString(), logFile.toString());
        List<Bus> result = handler.readFromFile();

        // Должна прочитаться только 1 валидная запись, а 2 ошибочные попасть в лог
        assertEquals(1, result.size());
        assertEquals(10, result.get(0).getId());
        assertTrue(Files.exists(logFile));
        assertTrue(Files.readString(logFile).contains("ОШИБКА"));
    }

    @Test
    void testXmlAndJsonSerialization(@TempDir Path tempDir) {
        BusBuilder builder = new ConcreteBusBuilder();
        builder.setId(101);
        builder.setBusType("Туристический");
        builder.setModel("Неман-420434");
        builder.installSeats(29);
        builder.installEngine(185);
        builder.setManufactureDate(sampleDate);
        builder.setPrice(98000);
        Bus bus = builder.getResult();

        List<Bus> sourceList = List.of(bus);

        // Тест XML (DOM)
        String xmlPath = tempDir.resolve("buses.xml").toString();
        XmlHandler xmlHandler = new XmlHandler(xmlPath);
        xmlHandler.writeToXml(sourceList);
        List<Bus> fromXml = xmlHandler.readFromXml();
        assertEquals(1, fromXml.size());
        assertEquals("Неман-420434", fromXml.get(0).getModel());

        // Тест JSON (Gson)
        String jsonPath = tempDir.resolve("buses.json").toString();
        JsonHandler jsonHandler = new JsonHandler(jsonPath);
        jsonHandler.writeToJson(sourceList);
        List<Bus> fromJson = jsonHandler.readFromJson();
        assertEquals(1, fromJson.size());
        assertEquals(98000, fromJson.get(0).getPrice());
    }

    @Test
    void testMd5AndAesEncryption() {
        // Проверка MD5 хэширования пароля
        String hash = CryptoHandler.hashPasswordMD5("secret123");
        assertTrue(CryptoHandler.verifyPassword("secret123", hash));
        assertFalse(CryptoHandler.verifyPassword("wrongPass", hash));

        // Проверка AES шифрования и расшифровки с ключом
        String original = "101;Городской;МАЗ-203;100;280;15.04.2023;145000.50";
        String key = "MySuperSecretKey";

        String encrypted = CryptoHandler.encryptText(original, key);
        assertNotEquals(original, encrypted);

        String decrypted = CryptoHandler.decryptText(encrypted, key);
        assertEquals(original, decrypted);

        // Попытка расшифровки неверным ключом должна выбросить исключение
        assertThrows(RuntimeException.class, () -> CryptoHandler.decryptText(encrypted, "WrongKey"));
    }

    @Test
    void testZipAndJarArchiving(@TempDir Path tempDir) throws Exception {
        Path file1 = tempDir.resolve("a.txt");
        Path file2 = tempDir.resolve("b.txt");
        Files.writeString(file1, "data1");
        Files.writeString(file2, "data2");

        String zipPath = tempDir.resolve("archive.zip").toString();
        String jarPath = tempDir.resolve("archive.jar").toString();

        ArchiveHandler.packToZip(List.of(file1.toString(), file2.toString()), zipPath);
        ArchiveHandler.packToJar(List.of(file1.toString(), file2.toString()), jarPath);

        assertTrue(new File(zipPath).exists() && new File(zipPath).length() > 0);
        assertTrue(new File(jarPath).exists() && new File(jarPath).length() > 0);
    }
}
