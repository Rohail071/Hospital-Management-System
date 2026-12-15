
package hospital.model;

import java.io.Serializable;
import java.util.ArrayList;

public class Hospital implements Serializable {

    private static final long serialVersionUID = 1L;

    private String hospitalName;
    private ArrayList<Doctor> doctors;
    private ArrayList<Patient> patients;
    private ArrayList<Ward> wards;

    public Hospital(String hospitalName) {
        this.hospitalName = hospitalName;
        this.doctors = new ArrayList<>();
        this.patients = new ArrayList<>();
        this.wards = new ArrayList<>();
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public ArrayList<Doctor> getDoctors() {
        return new ArrayList<>(doctors);
    }

    public ArrayList<Patient> getPatients() {
        return new ArrayList<>(patients);
    }

    public ArrayList<Ward> getWards() {
        return new ArrayList<>(wards);
    }

    public boolean addDoctor(Doctor doctor) {
        if (doctor == null || findDoctor(doctor.getDoctorId()) != null) {
            return false;
        }

        doctors.add(doctor);
        return true;
    }

    public boolean addPatient(Patient patient) {
        if (patient == null || findPatient(patient.getPatientId()) != null) {
            return false;
        }

        patients.add(patient);
        return true;
    }

    public boolean addWard(Ward ward) {
        if (ward == null || findWard(ward.getWardId()) != null) {
            return false;
        }

        if (findDoctor(ward.getSupervisingDoctor().getDoctorId()) == null) {
            return false;
        }

        wards.add(ward);
        return true;
    }

    public Doctor findDoctor(String doctorId) {
        for (Doctor doctor : doctors) {
            if (doctor.getDoctorId().equals(doctorId)) {
                return doctor;
            }
        }

        return null;
    }

    public Patient findPatient(String patientId) {
        for (Patient patient : patients) {
            if (patient.getPatientId().equals(patientId)) {
                return patient;
            }
        }

        return null;
    }

    public Ward findWard(String wardId) {
        for (Ward ward : wards) {
            if (ward.getWardId().equals(wardId)) {
                return ward;
            }
        }

        return null;
    }

    public boolean removeDoctor(String doctorId) {
        for (Ward ward : wards) {
            if (ward.getSupervisingDoctor().getDoctorId().equals(doctorId)) {
                return false;
            }
        }

        return doctors.removeIf(
            doctor -> doctor.getDoctorId().equals(doctorId)
        );
    }

    public boolean removePatient(String patientId) {
        for (Ward ward : wards) {
            ward.removePatient(patientId);
        }

        return patients.removeIf(
            patient -> patient.getPatientId().equals(patientId)
        );
    }

    public boolean removeWard(String wardId) {
        return wards.removeIf(
            ward -> ward.getWardId().equals(wardId)
        );
    }

    public boolean admitPatient(String patientId, String wardId) {
        Patient patient = findPatient(patientId);
        Ward ward = findWard(wardId);

        if (patient == null || ward == null) {
            return false;
        }

        for (Ward existingWard : wards) {
            if (existingWard.getPatients().stream()
                    .anyMatch(p -> p.getPatientId().equals(patientId))) {
                return false;
            }
        }

        return ward.addPatient(patient);
    }

    public boolean dischargePatient(String patientId) {
        boolean removed = false;

        for (Ward ward : wards) {
            if (ward.removePatient(patientId)) {
                removed = true;
            }
        }

        return removed;
    }
}
