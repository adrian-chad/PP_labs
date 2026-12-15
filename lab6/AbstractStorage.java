package org.busfactory;

import java.util.List;

public abstract class AbstractStorage<T extends AbstractTransport> {
    public abstract void add(T item);
    public abstract boolean update(int id, T updatedItem);
    public abstract boolean delete(int id);
    public abstract T getById(int id);
    public abstract List<T> getAll();
    public abstract void printAllUsingIterator();
    public abstract void clear();
}
