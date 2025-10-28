package com.hospital.services;

import com.hospital.models.Department;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class HospitalService {
    private static HospitalService instance;
    private List<Department> departments;
    private int departmentCounter;
    private String hospitalName;

    private HospitalService() {
        this.departments = new ArrayList<>();
        this.departmentCounter = 4000;
        this.hospitalName = "City General Hospital";
        initializeDefaultDepartments();
    }

    public static HospitalService getInstance() {
        if (instance == null) {
            instance = new HospitalService();
        }
        return instance;
    }

    private void initializeDefaultDepartments() {
        addDepartment("Cardiology", "Heart and cardiovascular system care");
        addDepartment("Neurology", "Brain and nervous system treatment");
        addDepartment("Orthopedics", "Bone and joint care");
        addDepartment("Pediatrics", "Children's healthcare");
        addDepartment("General Medicine", "General health consultation");
        addDepartment("Emergency", "Emergency medical services");
    }

    public Department addDepartment(String name, String description) {
        String departmentId = "DEPT" + (++departmentCounter);
        Department department = new Department(departmentId, name, description);
        departments.add(department);
        return department;
    }

    public Optional<Department> getDepartmentById(String departmentId) {
        return departments.stream()
                .filter(d -> d.getDepartmentId().equals(departmentId))
                .findFirst();
    }

    public Optional<Department> getDepartmentByName(String name) {
        return departments.stream()
                .filter(d -> d.getName().equalsIgnoreCase(name))
                .findFirst();
    }

    public List<Department> getAllDepartments() {
        return new ArrayList<>(departments);
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public void displayHospitalStats() {
        PatientService patientService = PatientService.getInstance();
        DoctorService doctorService = DoctorService.getInstance();
        AppointmentService appointmentService = AppointmentService.getInstance();

        System.out.println("\n========================================");
        System.out.println("       " + hospitalName + " - Statistics");
        System.out.println("========================================");
        System.out.println("Total Departments: " + departments.size());
        System.out.println("Total Doctors: " + doctorService.getTotalDoctors());
        System.out.println("Total Patients: " + patientService.getTotalPatients());
        System.out.println("Total Appointments: " + appointmentService.getTotalAppointments());
        System.out.println("Scheduled Appointments: " + appointmentService.getScheduledAppointmentsCount());
        System.out.println("========================================\n");
    }
}
