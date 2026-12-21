
package persistence;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;

import model.Hospital;
import model.Recordable;

public class HospitalPersistence implements Recordable {

    private static final String HOSPITAL_FILE = "hospital.dat";

    @Override
    public boolean saveHospital(Hospital hospital) {
        if (hospital == null) {
            return false;
        }

        return saveList(HOSPITAL_FILE, List.of(hospital));
    }

    @Override
    public Hospital loadHospital() {
        List<Hospital> list = loadList(HOSPITAL_FILE);

        if (list == null || list.isEmpty()) {
            return null;
        }

        return list.get(0);
    }

    private static <T> boolean saveList(String fileName, List<T> data) {
        if (data == null) {
            return false;
        }

        try (FileOutputStream fileOut = new FileOutputStream(fileName);
                ObjectOutputStream objectOut = new ObjectOutputStream(fileOut)) {

            objectOut.writeObject(data);
            return true;

        } catch (IOException e) {
            System.out.println("Error saving " + fileName + ": " + e.getMessage());
            return false;
        }
    }

    @SuppressWarnings("unchecked")
    private static <T> List<T> loadList(String fileName) {
        try (FileInputStream fileIn = new FileInputStream(fileName);
                ObjectInputStream objectIn = new ObjectInputStream(fileIn)) {

            Object obj = objectIn.readObject();

            if (obj instanceof List) {
                return (List<T>) obj;
            }

            System.out.println("Invalid data in " + fileName);
            return null;

        } catch (java.io.FileNotFoundException e) {
            System.out.println("No saved file yet: " + fileName);
            return null;

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading " + fileName + ": " + e.getMessage());
            return null;
        }
    }
}
