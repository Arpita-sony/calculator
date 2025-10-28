package com.hospital.services;

import com.hospital.models.Doctor;
import com.hospital.models.Department;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class DoctorService {
    private static DoctorService instance;
    private List<Doctor> doctors;
    private int doctorCounter;

    private DoctorService() {
        this.doctors = new ArrayList<>();
        this.doctorCounter = 2000;
    }

    public static DoctorService getInstance() {
        if (instance == null) {
            instance = new DoctorService();
        }
        return instance;
    }

    public Doctor addDoctor(String name, String specialization, String contactNumber,
                           String email, double consultationFee) {
        String doctorId = "D" + (++doctorCounter);
        Doctor doctor = new Doctor(doctorId, name, specialization, 
                                   contactNumber, email, consultationFee);
        doctors.add(doctor);
        return doctor;
    }

    public Optional<Doctor> getDoctorById(String doctorId) {
        return doctors.stream()
                .filter(d -> d.getDoctorId().equals(doctorId))
                .findFirst();
    }

    public List<Doctor> getAllDoctors() {
        return new ArrayList<>(doctors);
    }

    public List<Doctor> searchDoctorsBySpecialization(String specialization) {
        return doctors.stream()
                .filter(d -> d.getSpecialization().toLowerCase()
                        .contains(specialization.toLowerCase()))
                .collect(Collectors.toList());
    }

    public List<Doctor> searchDoctorsByName(String name) {
        return doctors.stream()
                .filter(d -> d.getName().toLowerCase().contains(name.toLowerCase()))
                .collect(Collectors.toList());
    }

    public boolean updateDoctor(String doctorId, String contactNumber, 
                               String email, Double consultationFee) {
        Optional<Doctor> doctorOpt = getDoctorById(doctorId);
        if (doctorOpt.isPresent()) {
            Doctor doctor = doctorOpt.get();
            if (contactNumber != null && !contactNumber.isEmpty()) {
                doctor.setContactNumber(contactNumber);
            }
            if (email != null && !email.isEmpty()) {
                doctor.setEmail(email);
            }
            if (consultationFee != null) {
                doctor.setConsultationFee(consultationFee);
            }
            return true;
        }
        return false;
    }

    public boolean deleteDoctor(String doctorId) {
        return doctors.removeIf(d -> d.getDoctorId().equals(doctorId));
    }

    public void assignDoctorToDepartment(String doctorId, Department department) {
        Optional<Doctor> doctorOpt = getDoctorById(doctorId);
        if (doctorOpt.isPresent()) {
            Doctor doctor = doctorOpt.get();
            department.addDoctor(doctor);
        }
    }

    public int getTotalDoctors() {
        return doctors.size();
    }
}
