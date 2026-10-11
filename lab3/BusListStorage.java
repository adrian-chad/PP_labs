package org.busfactory;

import java.util.*;

public class BusListStorage extends AbstractStorage<Bus> {
    private final List<Bus> busList = new ArrayList<>();

    @Override
    public void add(Bus item) {
        busList.add(item);
    }

    @Override
    public boolean update(int id, Bus updatedItem) {
        for (int i = 0; i < busList.size(); i++) {
            if (busList.get(i).getId() == id) {
                busList.set(i, updatedItem);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean delete(int id) {
        Iterator<Bus> iterator = busList.iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getId() == id) {
                iterator.remove();
                return true;
            }
        }
        return false;
    }

    @Override
    public Bus getById(int id) {
        for (Bus b : busList) {
            if (b.getId() == id) return b;
        }
        return null;
    }

    @Override
    public List<Bus> getAll() {
        return new ArrayList<>(busList);
    }

    // Пункт 10: Использование итераторов для вывода
    @Override
    public void printAllUsingIterator() {
        if (busList.isEmpty()) {
            System.out.println("Список (List) пуст.");
            return;
        }
        Iterator<Bus> iterator = busList.iterator();
        while (iterator.hasNext()) {
            System.out.println(iterator.next());
        }
    }

    @Override
    public void clear() {
        busList.clear();
    }

    // Пункт 11: Сортировка с использованием Collections, Comparator и лямбда-выражений
    public void sortByPrice() {
        Collections.sort(busList, Comparator.comparingDouble(Bus::getPrice));
    }

    public void sortByCapacityDesc() {
        busList.sort((b1, b2) -> Integer.compare(b2.getPassengerCapacity(), b1.getPassengerCapacity()));
    }

    public void sortByModel() {
        busList.sort(Comparator.comparing(Bus::getModel, String.CASE_INSENSITIVE_ORDER));
    }
}
