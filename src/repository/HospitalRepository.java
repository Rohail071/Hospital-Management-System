
package repository;

import java.util.ArrayList;
import java.util.List;

public class HospitalRepository<T> {

    private ArrayList<T> records;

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

    public T search(T record) {
        for (T item : records) {
            if (item.equals(record)) {
                return item;
            }
        }

        return null;
    }

    public List<T> getAll() {
        return new ArrayList<>(records);
    }

    public int count() {
        return records.size();
    }

    public void clear() {
        records.clear();
    }
}
