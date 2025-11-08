package com.example.clinic.service;

import com.example.clinic.entity.Appointment;
import com.example.clinic.entity.Doctor;
import com.example.clinic.entity.Patient;
import com.example.clinic.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    /**
     * ✅ Get all appointments (sorted by most recent first)
     */
    public List<Appointment> getAllAppointments() {
        List<Appointment> appointments = appointmentRepository.findAll();
        if (appointments == null || appointments.isEmpty()) {
            return Collections.emptyList();
        }
        appointments.sort(Comparator.comparing(Appointment::getAppointmentDate, Comparator.nullsLast(Comparator.naturalOrder())).reversed());
        return appointments;
    }

    /**
     * ✅ Save or update appointment
     */
    public Appointment saveAppointment(Appointment appointment) {
        if (appointment == null) return null;
        return appointmentRepository.save(appointment);
    }

    /**
     * ✅ Delete appointment safely by ID
     */
    public boolean deleteAppointment(Long id) {
        if (id == null || !appointmentRepository.existsById(id)) {
            return false;
        }
        appointmentRepository.deleteById(id);
        return true;
    }

    /**
     * ✅ Update appointment status
     */
    public boolean updateStatus(Long id, String status) {
        if (id == null || status == null || status.isBlank()) return false;

        Optional<Appointment> optionalAppointment = appointmentRepository.findById(id);
        if (optionalAppointment.isEmpty()) return false;

        Appointment appointment = optionalAppointment.get();
        appointment.setStatus(status);
        appointmentRepository.save(appointment);
        return true;
    }

    /**
     * ✅ Get appointments for a specific patient (sorted)
     */
    public List<Appointment> getAppointmentsByPatient(Patient patient) {
        if (patient == null) return Collections.emptyList();

        List<Appointment> appointments = appointmentRepository.findByPatient(patient);
        if (appointments == null || appointments.isEmpty()) return Collections.emptyList();

        appointments.sort(Comparator.comparing(Appointment::getAppointmentDate, Comparator.nullsLast(Comparator.naturalOrder())).reversed());
        return appointments;
    }

    /**
     * ✅ Get appointments for a specific doctor (sorted)
     */
    public List<Appointment> getAppointmentsByDoctor(Doctor doctor) {
        if (doctor == null) return Collections.emptyList();

        List<Appointment> appointments = appointmentRepository.findByDoctor(doctor);
        if (appointments == null || appointments.isEmpty()) return Collections.emptyList();

        appointments.sort(Comparator.comparing(Appointment::getAppointmentDate, Comparator.nullsLast(Comparator.naturalOrder())).reversed());
        return appointments;
    }
}
