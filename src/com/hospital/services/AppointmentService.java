package com.hospital.services;

import com.hospital.models.Appointment;
import com.hospital.models.Patient;
import com.hospital.models.Doctor;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class AppointmentService {
    private static AppointmentService instance;
    private List<Appointment> appointments;
    private int appointmentCounter;

    private AppointmentService() {
        this.appointments = new ArrayList<>();
        this.appointmentCounter = 3000;
    }

    public static AppointmentService getInstance() {
        if (instance == null) {
            instance = new AppointmentService();
        }
        return instance;
    }

    public Appointment scheduleAppointment(Patient patient, Doctor doctor,
                                          LocalDate date, LocalTime time, String reason) {
        String appointmentId = "A" + (++appointmentCounter);
        Appointment appointment = new Appointment(appointmentId, patient, doctor,
                                                  date, time, reason);
        appointments.add(appointment);
        return appointment;
    }

    public Optional<Appointment> getAppointmentById(String appointmentId) {
        return appointments.stream()
                .filter(a -> a.getAppointmentId().equals(appointmentId))
                .findFirst();
    }

    public List<Appointment> getAllAppointments() {
        return new ArrayList<>(appointments);
    }

    public List<Appointment> getAppointmentsByPatient(String patientId) {
        return appointments.stream()
                .filter(a -> a.getPatient().getPatientId().equals(patientId))
                .collect(Collectors.toList());
    }

    public List<Appointment> getAppointmentsByDoctor(String doctorId) {
        return appointments.stream()
                .filter(a -> a.getDoctor().getDoctorId().equals(doctorId))
                .collect(Collectors.toList());
    }

    public List<Appointment> getAppointmentsByDate(LocalDate date) {
        return appointments.stream()
                .filter(a -> a.getAppointmentDate().equals(date))
                .collect(Collectors.toList());
    }

    public List<Appointment> getUpcomingAppointments() {
        LocalDate today = LocalDate.now();
        return appointments.stream()
                .filter(a -> !a.getAppointmentDate().isBefore(today))
                .filter(a -> a.getStatus().equals("SCHEDULED"))
                .collect(Collectors.toList());
    }

    public boolean cancelAppointment(String appointmentId) {
        Optional<Appointment> appointmentOpt = getAppointmentById(appointmentId);
        if (appointmentOpt.isPresent()) {
            Appointment appointment = appointmentOpt.get();
            appointment.setStatus("CANCELLED");
            return true;
        }
        return false;
    }

    public boolean completeAppointment(String appointmentId, String notes) {
        Optional<Appointment> appointmentOpt = getAppointmentById(appointmentId);
        if (appointmentOpt.isPresent()) {
            Appointment appointment = appointmentOpt.get();
            appointment.setStatus("COMPLETED");
            appointment.setNotes(notes);
            return true;
        }
        return false;
    }

    public boolean rescheduleAppointment(String appointmentId, LocalDate newDate, 
                                        LocalTime newTime) {
        Optional<Appointment> appointmentOpt = getAppointmentById(appointmentId);
        if (appointmentOpt.isPresent()) {
            Appointment appointment = appointmentOpt.get();
            appointment.setAppointmentDate(newDate);
            appointment.setAppointmentTime(newTime);
            return true;
        }
        return false;
    }

    public int getTotalAppointments() {
        return appointments.size();
    }

    public int getScheduledAppointmentsCount() {
        return (int) appointments.stream()
                .filter(a -> a.getStatus().equals("SCHEDULED"))
                .count();
    }
}
