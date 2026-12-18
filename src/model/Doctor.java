
package model;

import java.io.Serializable;

public class Doctor implements Serializable, Searchable {
    private static final long serialVersionUID = 1L;
    private String doctorId;
    private String name;
    private String specialization;
    private String phoneNumber;

    public Doctor(String doctorId, String name,
            String specialization, String phoneNumber) {
        this.doctorId = doctorId;
        this.name = name;
        this.specialization = specialization;
        this.phoneNumber = phoneNumber;
    }

    public String getDoctorId() {
        return doctorId;
    }

    public String getName() {
        return name;
    }

    public String getSpecialization() {
        return specialization;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void displayDoctorDetails() {
        System.out.println("Doctor ID: " + doctorId);
        System.out.println("Name: " + name);
        System.out.println("Specialization: " + specialization);
        System.out.println("Phone: " + phoneNumber);
    }

    @Override
    public boolean matchesSearch(String keyword) {
        return doctorId.equalsIgnoreCase(keyword)
                || name.toLowerCase().contains(keyword.toLowerCase())
                || specialization.toLowerCase().contains(keyword.toLowerCase());
    }

    public String getRecordId() {
        return doctorId;
    }

    public String getRecordDetails() {
        return "Doctor ID: " + doctorId
                + ", Name: " + name
                + ", Specialization: " + specialization
                + ", Phone: " + phoneNumber;
    }
}
