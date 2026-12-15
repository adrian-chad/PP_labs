package org.busfactory;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class BusFactoryGUI extends JFrame {
    private final BusListStorage listStorage;
    private final BusMapStorage mapStorage;
    private final FileHandler fileHandler;
    private final AsyncFileWorker asyncWorker;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy");

    private static final String ADMIN_PASSWORD_MD5 = CryptoHandler.hashPasswordMD5("admin");

    // Элементы формы ввода (Текстовые поля и выпадающий список)
    private JComboBox<String> buildModeCombo;
    private JTextField idField;
    private JTextField typeField;
    private JTextField modelField;
    private JTextField capacityField;
    private JTextField powerField;
    private JTextField dateField;
    private JTextField priceField;

    // Таблица (JTable) и список (JList)
    private DefaultTableModel tableModel;
    private JTable busTable;
    private DefaultListModel<String> mapListModel;
    private JList<String> mapJList;
    private JLabel statusLabel;

    public BusFactoryGUI(BusListStorage listStorage, BusMapStorage mapStorage,
                         FileHandler fileHandler, XmlHandler xmlHandler, JsonHandler jsonHandler) {
        this.listStorage = listStorage;
        this.mapStorage = mapStorage;
        this.fileHandler = fileHandler;
        this.asyncWorker = new AsyncFileWorker(xmlHandler, jsonHandler);
        this.dateFormat.setLenient(false);

        setTitle("Фабрика по изготовлению автобусов (Лабораторная № 6 — Swing & Threads)");
        setSize(1150, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initUI();
    }

    public void launch() {
        if (!showLoginDialog()) {
            JOptionPane.showMessageDialog(null, "Доступ запрещён!", "Ошибка авторизации", JOptionPane.ERROR_MESSAGE);
            System.exit(0);
        }
        loadInitialTxtData();
        setVisible(true);
    }

    // Диалоговое окно авторизации (JOptionPane)
    private boolean showLoginDialog() {
        for (int attempt = 1; attempt <= 3; attempt++) {
            JPasswordField passwordField = new JPasswordField();
            Object[] message = {
                    "Авторизация (MD5). Попытка " + attempt + " из 3:",
                    "Введите пароль (по умолчанию: admin):",
                    passwordField
            };
            int option = JOptionPane.showConfirmDialog(null, message, "Вход в систему", JOptionPane.OK_CANCEL_OPTION);
            if (option != JOptionPane.OK_OPTION) {
                return false;
            }
            String input = new String(passwordField.getPassword());
            if (CryptoHandler.verifyPassword(input, ADMIN_PASSWORD_MD5)) {
                return true;
            }
            JOptionPane.showMessageDialog(null, "Неверный пароль!", "Ошибка", JOptionPane.WARNING_MESSAGE);
        }
        return false;
    }

    private void initUI() {
        setLayout(new BorderLayout(8, 8));

        // 1. ВЕРХНЯЯ ПАНЕЛЬ: Форма добавления/редактирования (Текстовые поля + JComboBox + Кнопки)
        JPanel topPanel = new JPanel(new BorderLayout(5, 5));
        topPanel.setBorder(new TitledBorder("Конструктор автобуса (Builder / Director)"));

        JPanel fieldsPanel = new JPanel(new GridLayout(2, 8, 6, 4));
        buildModeCombo = new JComboBox<>(new String[]{
                "Индивидуальная сборка",
                "Типовой: Городской (100 мест, 280 л.с.)",
                "Типовой: Туристический (45 мест, 360 л.с.)",
                "Типовой: Школьный (22 места, 130 л.с.)"
        });
        idField = new JTextField();
        typeField = new JTextField("Городской");
        modelField = new JTextField("МАЗ-203");
        capacityField = new JTextField("100");
        powerField = new JTextField("280");
        dateField = new JTextField("15.05.2025");
        priceField = new JTextField("150000");

        // Автоподстановка полей при выборе шаблона Director
        buildModeCombo.addActionListener(e -> applyDirectorPreset());

        fieldsPanel.add(new JLabel("Режим сборки:"));
        fieldsPanel.add(new JLabel("ID (>0):"));
        fieldsPanel.add(new JLabel("Тип:"));
        fieldsPanel.add(new JLabel("Модель:"));
        fieldsPanel.add(new JLabel("Мест:"));
        fieldsPanel.add(new JLabel("Мощность (л.с.):"));
        fieldsPanel.add(new JLabel("Дата (дд.ММ.гггг):"));
        fieldsPanel.add(new JLabel("Цена:"));

        fieldsPanel.add(buildModeCombo);
        fieldsPanel.add(idField);
        fieldsPanel.add(typeField);
        fieldsPanel.add(modelField);
        fieldsPanel.add(capacityField);
        fieldsPanel.add(powerField);
        fieldsPanel.add(dateField);
        fieldsPanel.add(priceField);

        JPanel crudButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        JButton addButton = new JButton("Добавить (Builder)");
        JButton updateButton = new JButton("Обновить по ID");
        JButton deleteButton = new JButton("Удалить выбранный");
        JButton clearFormButton = new JButton("Очистить поля");

        addButton.addActionListener(e -> onAddBus());
        updateButton.addActionListener(e -> onUpdateBus());
        deleteButton.addActionListener(e -> onDeleteBus());
        clearFormButton.addActionListener(e -> clearInputFields());

        crudButtonsPanel.add(addButton);
        crudButtonsPanel.add(updateButton);
        crudButtonsPanel.add(deleteButton);
        crudButtonsPanel.add(clearFormButton);

        topPanel.add(fieldsPanel, BorderLayout.CENTER);
        topPanel.add(crudButtonsPanel, BorderLayout.SOUTH);
        add(topPanel, BorderLayout.NORTH);

        // 2. ЦЕНТРАЛЬНАЯ ПАНЕЛЬ: Таблица (JTable) и Список (JList для SortedMap)
        String[] columns = {"ID", "Тип", "Модель", "Мест", "Мощность (л.с.)", "Дата выпуска", "Цена"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        busTable = new JTable(tableModel);
        busTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        busTable.getSelectionModel().addListSelectionListener(e -> fillFieldsFromSelectedRow());

        JScrollPane tableScroll = new JScrollPane(busTable);
        tableScroll.setBorder(new TitledBorder("Список автобусов (BusListStorage — JTable)"));

        mapListModel = new DefaultListModel<>();
        mapJList = new JList<>(mapListModel);
        JScrollPane listScroll = new JScrollPane(mapJList);
        listScroll.setPreferredSize(new Dimension(320, 0));
        listScroll.setBorder(new TitledBorder("SortedMap по ID (JList)"));

        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, tableScroll, listScroll);
        splitPane.setResizeWeight(0.72);
        add(splitPane, BorderLayout.CENTER);

        // 3. НИЖНЯЯ ПАНЕЛЬ: Сортировка, Потоки (Thread) XML/JSON, Шифрование и Архивация
        JPanel bottomContainer = new JPanel(new BorderLayout());
        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        actionsPanel.setBorder(new TitledBorder("Операции, многопоточный ввод/вывод (Thread) и утилиты"));

        JButton sortPriceBtn = new JButton("Сорт: Цена ↑");
        JButton sortCapBtn = new JButton("Сорт: Места ↓");
        JButton sortModelBtn = new JButton("Сорт: Модель А-Я");
        JButton saveTxtBtn = new JButton("Сохранить TXT");
        JButton loadTxtBtn = new JButton("Загрузить TXT");
        JButton asyncSaveBtn = new JButton("Параллельно сохранить XML+JSON (Threads)");
        JButton asyncLoadBtn = new JButton("Параллельно загрузить XML+JSON (Threads)");
        JButton encryptBtn = new JButton("AES Шифрование");
        JButton zipBtn = new JButton("ZIP/JAR Архив");

        sortPriceBtn.addActionListener(e -> { listStorage.sortByPrice(); refreshViews(); });
        sortCapBtn.addActionListener(e -> { listStorage.sortByCapacityDesc(); refreshViews(); });
        sortModelBtn.addActionListener(e -> { listStorage.sortByModel(); refreshViews(); });
        saveTxtBtn.addActionListener(e -> {
            fileHandler.writeToFile(listStorage.getAll());
            statusLabel.setText("Данные сохранены в buses.txt (Singleton FileHandler).");
        });
        loadTxtBtn.addActionListener(e -> loadInitialTxtData());

        // Запуск параллельных потоков записи XML и JSON
        asyncSaveBtn.addActionListener(e -> {
            statusLabel.setText("Запуск потоков записи в XML и JSON...");
            asyncWorker.saveXmlAndJsonAsync(listStorage.getAll(), msg -> {
                statusLabel.setText(msg);
                JOptionPane.showMessageDialog(this, msg, "Многопоточная запись завершена", JOptionPane.INFORMATION_MESSAGE);
            });
        });

        // Запуск параллельных потоков чтения XML и JSON
        asyncLoadBtn.addActionListener(e -> {
            statusLabel.setText("Запуск потоков чтения из XML и JSON...");
            asyncWorker.loadXmlAndJsonAsync((xmlBuses, jsonBuses, elapsedMs) -> {
                String[] options = {
                        "Из XML (" + xmlBuses.size() + " зап.)",
                        "Из JSON (" + jsonBuses.size() + " зап.)",
                        "Отмена"
                };
                int choice = JOptionPane.showOptionDialog(
                        this,
                        "Параллельное чтение завершено за " + elapsedMs + " мс.\nКакие данные загрузить в таблицу?",
                        "Выбор источника (Threads)",
                        JOptionPane.DEFAULT_OPTION,
                        JOptionPane.QUESTION_MESSAGE,
                        null,
Используйте код с осторожностью.
options,
options[0]
);
if (choice == 0 && !xmlBuses.isEmpty()) {
replaceAllData(xmlBuses);
statusLabel.setText("Загружены данные из XML (поток XML-Reader-Thread).");
} else if (choice == 1 && !jsonBuses.isEmpty()) {
replaceAllData(jsonBuses);
statusLabel.setText("Загружены данные из JSON (поток JSON-Reader-Thread).");
}
});
});
encryptBtn.addActionListener(e -> onEncryptDialog());
zipBtn.addActionListener(e -> {
List files = List.of("buses.txt", "buses.xml", "buses.json");
ArchiveHandler.packToZip(files, "buses_backup.zip");
ArchiveHandler.packToJar(files, "buses_backup.jar");
JOptionPane.showMessageDialog(this, "Архивы buses_backup.zip и buses_backup.jar созданы!");
});
actionsPanel.add(sortPriceBtn);
actionsPanel.add(sortCapBtn);
actionsPanel.add(sortModelBtn);
actionsPanel.add(saveTxtBtn);
actionsPanel.add(loadTxtBtn);
actionsPanel.add(asyncSaveBtn);
actionsPanel.add(asyncLoadBtn);
actionsPanel.add(encryptBtn);
actionsPanel.add(zipBtn);
statusLabel = new JLabel(" Готово к работе.");
statusLabel.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
bottomContainer.add(actionsPanel, BorderLayout.CENTER);
bottomContainer.add(statusLabel, BorderLayout.SOUTH);
add(bottomContainer, BorderLayout.SOUTH);
}
private void applyDirectorPreset() {
int idx = buildModeCombo.getSelectedIndex();
if (idx == 1) {
typeField.setText("Городской");
capacityField.setText("100");
powerField.setText("280");
} else if (idx == 2) {
typeField.setText("Туристический");
capacityField.setText("45");
powerField.setText("360");
} else if (idx == 3) {
typeField.setText("Школьный");
capacityField.setText("22");
powerField.setText("130");
}
}
private Bus buildBusFromForm() throws Exception {
int id = Integer.parseInt(idField.getText().trim());
if (id <= 0) throw new IllegalArgumentException("ID должен быть больше 0.");
String model = modelField.getText().trim();
if (model.isEmpty() || model.contains(";")) {
throw new IllegalArgumentException("Модель не должна быть пустой или содержать ';'.");
}
Date date = dateFormat.parse(dateField.getText().trim());
double price = Double.parseDouble(priceField.getText().trim().replace(",", "."));
if (price < 0) throw new IllegalArgumentException("Цена не может быть отрицательной.");
BusBuilder builder = new ConcreteBusBuilder();
BusFactoryDirector director = new BusFactoryDirector();
int mode = buildModeCombo.getSelectedIndex();
if (mode == 1) {
director.constructCityBus(builder, id, model, date, price);
} else if (mode == 2) {
director.constructTouristBus(builder, id, model, date, price);
} else if (mode == 3) {
director.constructSchoolBus(builder, id, model, date, price);
} else {
String type = typeField.getText().trim();
int capacity = Integer.parseInt(capacityField.getText().trim());
int power = Integer.parseInt(powerField.getText().trim());
if (type.isEmpty() || capacity <= 0 || power <= 0) {
throw new IllegalArgumentException("Проверьте корректность типа, вместимости и мощности.");
}
builder.setId(id);
builder.setBusType(type);
builder.setModel(model);
builder.installSeats(capacity);
builder.installEngine(power);
builder.setManufactureDate(date);
builder.setPrice(price);
}
return builder.getResult();
}
private void onAddBus() {
try {
Bus bus = buildBusFromForm();
if (mapStorage.getById(bus.getId()) != null) {
JOptionPane.showMessageDialog(this, "Автобус с ID " + bus.getId() + " уже существует!", "Ошибка", JOptionPane.ERROR_MESSAGE);
return;
}
listStorage.add(bus);
mapStorage.add(bus);
fileHandler.writeToFile(listStorage.getAll());
refreshViews();
statusLabel.setText("Добавлен автобус ID=" + bus.getId());
} catch (ParseException ex) {
JOptionPane.showMessageDialog(this, "Неверный формат даты! Используйте дд.ММ.гггг", "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
} catch (Exception ex) {
JOptionPane.showMessageDialog(this, "Ошибка ввода: " + ex.getMessage(), "Ошибка ввода", JOptionPane.ERROR_MESSAGE);
}
}
private void onUpdateBus() {
try {
Bus updated = buildBusFromForm();
if (mapStorage.getById(updated.getId()) == null) {
JOptionPane.showMessageDialog(this, "Автобус с ID " + updated.getId() + " не найден!", "Ошибка", JOptionPane.WARNING_MESSAGE);
return;
}
listStorage.update(updated.getId(), updated);
mapStorage.update(updated.getId(), updated);
fileHandler.writeToFile(listStorage.getAll());
refreshViews();
statusLabel.setText("Обновлён автобус ID=" + updated.getId());
} catch (Exception ex) {
JOptionPane.showMessageDialog(this, "Ошибка обновления: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
}
}
private void onDeleteBus() {
int selectedRow = busTable.getSelectedRow();
if (selectedRow == -1) {
JOptionPane.showMessageDialog(this, "Выберите строку в таблице для удаления.", "Внимание", JOptionPane.WARNING_MESSAGE);
return;
}
int id = (int) tableModel.getValueAt(selectedRow, 0);
int confirm = JOptionPane.showConfirmDialog(this, "Удалить автобус ID=" + id + "?", "Подтверждение", JOptionPane.YES_NO_OPTION);
if (confirm == JOptionPane.YES_OPTION) {
listStorage.delete(id);
mapStorage.delete(id);
fileHandler.writeToFile(listStorage.getAll());
refreshViews();
statusLabel.setText("Удалён автобус ID=" + id);
}
}
private void onEncryptDialog() {
String key = JOptionPane.showInputDialog(this, "Введите секретный ключ для AES шифрования buses.txt:");
if (key != null && !key.isBlank()) {
try {
fileHandler.writeToFile(listStorage.getAll());
CryptoHandler.encryptFile("buses.txt", "buses.enc", key);
JOptionPane.showMessageDialog(this, "Файл зашифрован в buses.enc!");
} catch (Exception ex) {
JOptionPane.showMessageDialog(this, "Ошибка шифрования: " + ex.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
}
}
}
private void fillFieldsFromSelectedRow() {
int row = busTable.getSelectedRow();
if (row >= 0) {
idField.setText(tableModel.getValueAt(row, 0).toString());
typeField.setText(tableModel.getValueAt(row, 1).toString());
modelField.setText(tableModel.getValueAt(row, 2).toString());
capacityField.setText(tableModel.getValueAt(row, 3).toString());
powerField.setText(tableModel.getValueAt(row, 4).toString());
dateField.setText(tableModel.getValueAt(row, 5).toString());
priceField.setText(tableModel.getValueAt(row, 6).toString());
}
}
private void clearInputFields() {
idField.setText("");
typeField.setText("");
modelField.setText("");
capacityField.setText("");
powerField.setText("");
dateField.setText("");
priceField.setText("");
busTable.clearSelection();
}
private void loadInitialTxtData() {
List loaded = fileHandler.readFromFile();
replaceAllData(loaded);
statusLabel.setText("Загружено корректных записей из buses.txt: " + loaded.size());
}
private void replaceAllData(List buses) {
listStorage.clear();
mapStorage.clear();
for (Bus b : buses) {
listStorage.add(b);
mapStorage.add(b);
}
refreshViews();
}
private void refreshViews() {
// Обновление JTable (из List)
tableModel.setRowCount(0);
for (Bus b : listStorage.getAll()) {
String dStr = (b.getManufactureDate() != null) ? dateFormat.format(b.getManufactureDate()) : "";
tableModel.addRow(new Object[]{
b.getId(), b.getBusType(), b.getModel(),
b.getPassengerCapacity(), b.getEnginePower(), dStr, b.getPrice()
});
}
// Обновление JList (из SortedMap — автоматически отсортировано по ID)
mapListModel.clear();
for (Bus b : mapStorage.getAll()) {
mapListModel.addElement("ID [" + b.getId() + "] " + b.getModel() + " (" + b.getBusType() + ")");
}
}
}
