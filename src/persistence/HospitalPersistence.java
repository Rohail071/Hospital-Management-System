
package persistence;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;
import java.util.List;

import model.Doctor;
import model.Hospital;
import model.Patient;
import model.Recordable;

public class HospitalPersistence implements Recordable {

    private static final String HOSPITAL_FILE = "hospital.dat";
    private static final String DOCTORS_FILE = "doctors.dat";
    private static final String PATIENTS_FILE = "patients.dat";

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

    public boolean saveDoctors(List<Doctor> doctors) {
        return saveList(DOCTORS_FILE, doctors);
    }

    public List<Doctor> loadDoctors() {
        List<Doctor> list = loadList(DOCTORS_FILE);

        if (list == null) {
            return new ArrayList<>();
        }

        return list;
    }

    public boolean savePatients(List<Patient> patients) {
        return saveList(PATIENTS_FILE, patients);
    }

    public List<Patient> loadPatients() {
        List<Patient> list = loadList(PATIENTS_FILE);

        if (list == null) {
            return new ArrayList<>();
        }

        return list;
    }

    private static boolean saveList(String fileName, List<?> data) {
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

            if (obj instanceof List<?>) {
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
