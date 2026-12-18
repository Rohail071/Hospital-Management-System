package model;

import java.io.Serializable;

public abstract class Patient implements Serializable, Searchable {

    private static final long serialVersionUID = 1L;

    private String patientId;
    private String name;
    private int age;
    private String gender;
    private String phoneNumber;

    public Patient(String patientId, String name, int age,
                   String gender, String phoneNumber) {
        this.patientId = patientId;
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.phoneNumber = phoneNumber;
    }

    public String getPatientId() {
        return patientId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public String getGender() {
        return gender;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public abstract void displayPatientDetails();

    public abstract int calculateTreatmentPriority();

    @Override
    public boolean matchesSearch(String keyword) {
        return patientId.equalsIgnoreCase(keyword)
                || name.toLowerCase().contains(keyword.toLowerCase());
    }

    public String getRecordId() {
        return patientId;
    }

    public String getRecordDetails() {
        return "Patient ID: " + patientId
                + ", Name: " + name
                + ", Age: " + age
                + ", Gender: " + gender
                + ", Phone: " + phoneNumber;
    }
}
