
package model;

import java.io.Serializable;
import java.util.ArrayList;

public class Ward implements Serializable {

    private static final long serialVersionUID = 1L;

    private String wardId;
    private String wardName;
    private Doctor supervisingDoctor;
    private ArrayList<Patient> patients;

    public Ward(String wardId, String wardName,
            Doctor supervisingDoctor) {

        if (supervisingDoctor == null) {
            throw new IllegalArgumentException(
                    "A ward must have a supervising doctor.");
        }

        this.wardId = wardId;
        this.wardName = wardName;
        this.supervisingDoctor = supervisingDoctor;
        this.patients = new ArrayList<>();
    }

    public String getWardId() {
        return wardId;
    }

    public String getWardName() {
        return wardName;
    }

    public Doctor getSupervisingDoctor() {
        return supervisingDoctor;
    }

    public ArrayList<Patient> getPatients() {
        return new ArrayList<>(patients);
    }

    public boolean addPatient(Patient patient) {
        if (patient == null || patients.size() >= 10) {
            return false;
        }

        patients.add(patient);
        return true;
    }

    public boolean removePatient(String patientId) {
        return patients.removeIf(
                patient -> patient.getPatientId().equals(patientId));
    }

    public boolean assignSupervisingDoctor(Doctor doctor) {
        if (doctor == null) {
            return false;
        }

        this.supervisingDoctor = doctor;
        return true;
    }

    public int getPatientCount() {
        return patients.size();
    }

    public void displayWardDetails() {
        System.out.println("Ward ID: " + wardId);
        System.out.println("Ward Name: " + wardName);
        System.out.println(
                "Supervising Doctor: " + supervisingDoctor.getName());
        System.out.println("Patient Count: " + patients.size());
    }
}
