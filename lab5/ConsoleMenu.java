package org.busfactory;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

public class ConsoleMenu {
    private final BusListStorage listStorage;
    private final BusMapStorage mapStorage;
    private final FileHandler fileHandler;
    private final XmlHandler xmlHandler;
    private final JsonHandler jsonHandler;
    private final Scanner scanner;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");

    private Bus readBusFields(int id) {
        BusBuilder builder = new ConcreteBusBuilder();
        BusFactoryDirector director = new BusFactoryDirector();

        System.out.println("Выберите способ сборки на фабрике:");
        System.out.println("1. Типовой Городской автобус (100 мест, 280 л.с.)");
        System.out.println("2. Типовой Туристический автобус (45 мест, 360 л.с.)");
        System.out.println("3. Типовой Школьный автобус (22 места, 130 л.с.)");
        System.out.println("4. Индивидуальная пошаговая сборка");
        System.out.print("Ваш выбор: ");
        String buildChoice = scanner.nextLine().trim();

        String model = readNonEmptyString("Введите модель (например, МАЗ-203): ");
        Date date = readValidDate("Введите дату выпуска (дд.ММ.гггг): ");
        double price = readPositiveDouble("Введите цену: ");

        switch (buildChoice) {
            case "1" -> director.constructCityBus(builder, id, model, date, price);
            case "2" -> director.constructTouristBus(builder, id, model, date, price);
            case "3" -> director.constructSchoolBus(builder, id, model, date, price);
            default -> {
                String type = readNonEmptyString("Введите тип (Городской / Туристический / Школьный): ");
                int capacity = readPositiveInt("Введите вместимость (кол-во мест): ");
                int power = readPositiveInt("Введите мощность двигателя (л.с.): ");

                builder.setId(id);
                builder.setBusType(type);
                builder.setModel(model);
                builder.installSeats(capacity);
                builder.installEngine(power);
                builder.setManufactureDate(date);
                builder.setPrice(price);
            }
        }
        return builder.getResult();
    }


    // MD5-хэш пароля по умолчанию ("admin")
    private static final String ADMIN_PASSWORD_MD5 = CryptoHandler.hashPasswordMD5("admin");

    public ConsoleMenu(BusListStorage listStorage, BusMapStorage mapStorage,
                       FileHandler fileHandler, XmlHandler xmlHandler, JsonHandler jsonHandler) {
        this.listStorage = listStorage;
        this.mapStorage = mapStorage;
        this.fileHandler = fileHandler;
        this.xmlHandler = xmlHandler;
        this.jsonHandler = jsonHandler;
        this.scanner = new Scanner(System.in);
        this.dateFormat.setLenient(false);
    }

    public void start() {
        if (!authenticate()) {
            System.out.println("Доступ запрещён. Программа завершена.");
            return;
        }

        loadDataFromFile();

        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> {
                    System.out.println("\n--- Автобусы в List ---");
                    listStorage.printAllUsingIterator();
                }
                case "2" -> {
                    System.out.println("\n--- Автобусы в SortedMap (сортировка по ID) ---");
                    mapStorage.printAllUsingIterator();
                }
                case "3" -> addBusFromConsole();
                case "4" -> updateBusFromConsole();
                case "5" -> deleteBusFromConsole();
                case "6" -> sortMenu();
                case "7" -> fileHandler.writeToFile(listStorage.getAll());
                case "8" -> loadDataFromFile();
                case "9" -> xmlHandler.writeToXml(listStorage.getAll());
                case "10" -> replaceStoragesData(xmlHandler.readFromXml());
                case "11" -> jsonHandler.writeToJson(listStorage.getAll());
                case "12" -> replaceStoragesData(jsonHandler.readFromJson());
                case "13" -> encryptDataMenu();
                case "14" -> decryptDataMenu();
                case "15" -> archiveDataMenu();
                case "0" -> {
                    running = false;
                    System.out.println("Работа программы завершена.");
                }
                default -> System.out.println("Неверный пункт меню. Попробуйте снова.");
            }
        }
    }

    private boolean authenticate() {
        System.out.println("=== АВТОРИЗАЦИЯ (MD5) ===");
        System.out.println("Хэш эталонного пароля (admin): " + ADMIN_PASSWORD_MD5);
        for (int attempt = 1; attempt <= 3; attempt++) {
            System.out.print("Введите пароль (попытка " + attempt + " из 3): ");
            String input = scanner.nextLine();
            String inputHash = CryptoHandler.hashPasswordMD5(input);
            System.out.println("MD5 введённого пароля: " + inputHash);

            if (CryptoHandler.verifyPassword(input, ADMIN_PASSWORD_MD5)) {
                System.out.println("Авторизация успешна!\n");
                return true;
            }
            System.out.println("Неверный пароль.");
        }
        return false;
    }

    private void printMenu() {
        System.out.println("\n=== ФАБРИКА ПО ИЗГОТОВЛЕНИЮ АВТОБУСОВ ===");
        System.out.println("1.  Показать все автобусы (List + Iterator)");
        System.out.println("2.  Показать все автобусы (SortedMap + Iterator)");
        System.out.println("3.  Добавить новый автобус");
        System.out.println("4.  Редактировать автобус по ID");
        System.out.println("5.  Удалить автобус по ID");
        System.out.println("6.  Сортировка списка (Comparator + Lambda)");
        System.out.println("7.  Сохранить данные в TXT (.txt)");
        System.out.println("8.  Загрузить данные из TXT (.txt)");
        System.out.println("9.  Сохранить данные в XML (.xml)");
        System.out.println("10. Загрузить данные из XML (.xml)");
        System.out.println("11. Сохранить данные в JSON (.json)");
        System.out.println("12. Загрузить данные из JSON (.json)");
        System.out.println("13. Зашифровать файл данных (AES с ключом)");
        System.out.println("14. Расшифровать файл данных (AES с ключом)");
        System.out.println("15. Архивировать файлы данных (ZIP и JAR)");
        System.out.println("0.  Выход");
        System.out.print("Выберите действие: ");
    }

    private void encryptDataMenu() {
        System.out.print("Введите секретный ключ для шифрования (AES): ");
        String key = scanner.nextLine();
        try {
            fileHandler.writeToFile(listStorage.getAll());
            CryptoHandler.encryptFile("buses.txt", "buses.enc", key);
            System.out.println("Файл buses.txt успешно зашифрован в buses.enc!");
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    private void decryptDataMenu() {
        System.out.print("Введите секретный ключ для расшифровки (AES): ");
        String key = scanner.nextLine();
        try {
            CryptoHandler.decryptFile("buses.enc", "buses_decrypted.txt", key);
            System.out.println("Файл buses.enc успешно расшифрован в buses_decrypted.txt!");
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    private void archiveDataMenu() {
        List<String> filesToArchive = List.of("buses.txt", "buses.xml", "buses.json");
        ArchiveHandler.packToZip(filesToArchive, "buses_backup.zip");
        ArchiveHandler.packToJar(filesToArchive, "buses_backup.jar");
    }

    private void loadDataFromFile() {
        listStorage.clear();
        mapStorage.clear();
        List<Bus> loaded = fileHandler.readFromFile();
        for (Bus bus : loaded) {
            listStorage.add(bus);
            mapStorage.add(bus);
        }
        System.out.println("Загружено корректных записей из TXT: " + loaded.size());
    }

    private void replaceStoragesData(List<Bus> buses) {
        if (buses.isEmpty()) {
            System.out.println("Список загруженных данных пуст. Текущие данные в памяти не изменены.");
            return;
        }
        listStorage.clear();
        mapStorage.clear();
        for (Bus bus : buses) {
            listStorage.add(bus);
            mapStorage.add(bus);
        }
        System.out.println("Успешно загружено корректных записей: " + buses.size());
    }

    private void addBusFromConsole() {
        System.out.println("\n--- Добавление автобуса ---");
        int id = readPositiveInt("Введите ID: ");
        if (mapStorage.getById(id) != null) {
            System.out.println("Ошибка: автобус с таким ID уже существует!");
            return;
        }

        Bus bus = readBusFields(id);
        listStorage.add(bus);
        mapStorage.add(bus);
        fileHandler.writeToFile(listStorage.getAll());
        System.out.println("Автобус успешно добавлен!");
    }

    private void updateBusFromConsole() {
        System.out.println("\n--- Редактирование автобуса ---");
        int id = readPositiveInt("Введите ID автобуса для редактирования: ");
        if (mapStorage.getById(id) == null) {
            System.out.println("Автобус с ID " + id + " не найден.");
            return;
        }

        Bus updatedBus = readBusFields(id);
        listStorage.update(id, updatedBus);
        mapStorage.update(id, updatedBus);
        fileHandler.writeToFile(listStorage.getAll());
        System.out.println("Данные автобуса обновлены!");
    }

    private void deleteBusFromConsole() {
        System.out.println("\n--- Удаление автобуса ---");
        int id = readPositiveInt("Введите ID автобуса для удаления: ");
        boolean removedList = listStorage.delete(id);
        boolean removedMap = mapStorage.delete(id);

        if (removedList && removedMap) {
            fileHandler.writeToFile(listStorage.getAll());
            System.out.println("Автобус с ID " + id + " удалён.");
        } else {
            System.out.println("Автобус с ID " + id + " не найден.");
        }
    }

    private void sortMenu() {
        System.out.println("\n--- Сортировка (List) ---");
        System.out.println("1. По цене (по возрастанию)");
        System.out.println("2. По вместимости (по убыванию)");
        System.out.println("3. По модели (по алфавиту)");
        System.out.print("Выберите поле: ");
        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1" -> listStorage.sortByPrice();
            case "2" -> listStorage.sortByCapacityDesc();
            case "3" -> listStorage.sortByModel();
            default -> {
                System.out.println("Неверный выбор.");
                return;
            }
        }
        System.out.println("Список отсортирован:");
        listStorage.printAllUsingIterator();
    }

    private int readPositiveInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                int val = Integer.parseInt(scanner.nextLine().trim());
                if (val > 0) return val;
                System.out.println("Число должно быть больше 0.");
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите целое число.");
            }
        }
    }
    private double readPositiveDouble(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                double val = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
                if (val >= 0) return val;
                System.out.println("Цена не может быть отрицательной.");
            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите корректное число.");
            }
        }
    }
    private String readNonEmptyString(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty() && !input.contains(";")) return input;
            System.out.println("Строка не должна быть пустой или содержать символ ';'.");
        }
    }
    private Date readValidDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return dateFormat.parse(scanner.nextLine().trim());
            } catch (ParseException e) {
                System.out.println("Ошибка: введите дату в формате дд.ММ.гггг (например, 15.05.2024).");
            }
        }
    }
}