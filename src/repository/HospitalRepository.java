package repository;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public class HospitalRepository<T> {
    private final ArrayList<T> records;

    public HospitalRepository() {
        records = new ArrayList<>();
    }

    public boolean add(T record) {
        if (record == null || records.contains(record)) {
            return false;
        }

        records.add(record);
        return true;
    }

    public boolean remove(T record) {
        return records.remove(record);
    }

    public boolean removeIf(Predicate<T> condition) {
        return records.removeIf(condition);
    }

    public T search(Predicate<T> condition) {
        if (condition == null) {
            return null;
        }

        for (T item : records) {
            if (condition.test(item)) {
                return item;
            }
        }

        return null;
    }

    public List<T> getAll() {
        return new ArrayList<>(records);
    }

    public void displayAll() {
        for (T record : records) {
            System.out.println(record);
        }
    }

    public int count() {
        return records.size();
    }

    public void clear() {
        records.clear();
    }
}
