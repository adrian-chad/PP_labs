package org.busfactory;

import java.util.*;

public class BusMapStorage extends AbstractStorage<Bus> {
    // SortedMap (TreeMap) автоматически сортирует элементы по ключу (ID)
    private final SortedMap<Integer, Bus> busMap = new TreeMap<>();

    @Override
    public void add(Bus item) {
        busMap.put(item.getId(), item);
    }

    @Override
    public boolean update(int id, Bus updatedItem) {
        if (busMap.containsKey(id)) {
            busMap.remove(id);
            busMap.put(updatedItem.getId(), updatedItem);
            return true;
        }
        return false;
    }

    @Override
    public boolean delete(int id) {
        return busMap.remove(id) != null;
    }

    @Override
    public Bus getById(int id) {
        return busMap.get(id);
    }

    @Override
    public List<Bus> getAll() {
        return new ArrayList<>(busMap.values());
    }

    // Пункт 10: Использование итераторов для вывода Map
    @Override
    public void printAllUsingIterator() {
        if (busMap.isEmpty()) {
            System.out.println("Карта (SortedMap) пуста.");
            return;
        }
        Iterator<Map.Entry<Integer, Bus>> iterator = busMap.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<Integer, Bus> entry = iterator.next();
            System.out.println("Ключ [" + entry.getKey() + "] -> " + entry.getValue());
        }
    }

    @Override
    public void clear() {
        busMap.clear();
    }
}