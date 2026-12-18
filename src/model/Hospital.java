
package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.function.Predicate;

import repository.HospitalRepository;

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

    private <T> T searchRecords(ArrayList<T> records, Predicate<T> condition) {
        HospitalRepository<T> repository = new HospitalRepository<>();
        for (T record : records) {
            repository.add(record);
        }
        return repository.search(condition);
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
        if (ward == null || ward.getSupervisingDoctor() == null) {
            return false;
        }
        if (findWard(ward.getWardId()) != null) {
            return false;
        }
        if (findDoctor(ward.getSupervisingDoctor().getDoctorId()) == null) {
            return false;
        }
        wards.add(ward);
        return true;
    }

    public Doctor findDoctor(String doctorId) {
        if (doctorId == null) {
            return null;
        }
        return searchRecords(
                doctors,
                doctor -> doctor.getDoctorId().equals(doctorId));
    }

    public Patient findPatient(String patientId) {
        if (patientId == null) {
            return null;
        }
        return searchRecords(
                patients,
                patient -> patient.getPatientId().equals(patientId));
    }

    public Ward findWard(String wardId) {
        if (wardId == null) {
            return null;
        }
        return searchRecords(
                wards,
                ward -> ward.getWardId().equals(wardId));
    }

    public boolean assignDoctorToWard(String wardId, String doctorId) {
        Ward ward = findWard(wardId);
        Doctor doctor = findDoctor(doctorId);
        if (ward == null || doctor == null) {
            return false;
        }
        return ward.assignSupervisingDoctor(doctor);
    }

    public boolean removeDoctor(String doctorId) {
        if (doctorId == null) {
            return false;
        }
        for (Ward ward : wards) {
            if (ward.getSupervisingDoctor() != null
                    && ward.getSupervisingDoctor().getDoctorId()
                            .equals(doctorId)) {
                return false;
            }
        }
        return doctors.removeIf(
                doctor -> doctor.getDoctorId().equals(doctorId));
    }

    public boolean removePatient(String patientId) {
        if (patientId == null) {
            return false;
        }
        for (Ward ward : wards) {
            ward.removePatient(patientId);
        }
        return patients.removeIf(
                patient -> patient.getPatientId().equals(patientId));
    }

    public boolean removeWard(String wardId) {
        if (wardId == null) {
            return false;
        }
        return wards.removeIf(
                ward -> ward.getWardId().equals(wardId));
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
        if (patientId == null) {
            return false;
        }
        boolean removed = false;
        for (Ward ward : wards) {
            if (ward.removePatient(patientId)) {
                removed = true;
            }
        }
        return removed;
    }
}
