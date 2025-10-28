package com.hospital.services;

import com.hospital.models.Patient;
import com.hospital.models.MedicalRecord;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class PatientService {
    private static PatientService instance;
    private List<Patient> patients;
    private int patientCounter;

    private PatientService() {
        this.patients = new ArrayList<>();
        this.patientCounter = 1000;
    }

    public static PatientService getInstance() {
        if (instance == null) {
            instance = new PatientService();
        }
        return instance;
    }

    public Patient addPatient(String name, int age, String gender, 
                             String contactNumber, String address, String bloodGroup) {
        String patientId = "P" + (++patientCounter);
        Patient patient = new Patient(patientId, name, age, gender, 
                                     contactNumber, address, bloodGroup);
        patients.add(patient);
        return patient;
    }

    public Optional<Patient> getPatientById(String patientId) {
        return patients.stream()
                .filter(p -> p.getPatientId().equals(patientId))
                .findFirst();
    }

    public List<Patient> getAllPatients() {
        return new ArrayList<>(patients);
    }

    public List<Patient> searchPatientsByName(String name) {
        return patients.stream()
                .filter(p -> p.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    public boolean updatePatient(String patientId, String contactNumber, String address) {
        Optional<Patient> patientOpt = getPatientById(patientId);
        if (patientOpt.isPresent()) {
            Patient patient = patientOpt.get();
            if (contactNumber != null && !contactNumber.isEmpty()) {
                patient.setContactNumber(contactNumber);
            }
            if (address != null && !address.isEmpty()) {
                patient.setAddress(address);
            }
            return true;
        }
        return false;
    }

    public boolean deletePatient(String patientId) {
        return patients.removeIf(p -> p.getPatientId().equals(patientId));
    }

    public void addMedicalRecord(String patientId, MedicalRecord record) {
        Optional<Patient> patientOpt = getPatientById(patientId);
        patientOpt.ifPresent(patient -> patient.addMedicalRecord(record));
    }

    public List<MedicalRecord> getPatientMedicalHistory(String patientId) {
        Optional<Patient> patientOpt = getPatientById(patientId);
        return patientOpt.map(Patient::getMedicalRecords).orElse(new ArrayList<>());
    }

    public int getTotalPatients() {
        return patients.size();
    }
}
