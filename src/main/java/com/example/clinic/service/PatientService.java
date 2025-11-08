package com.example.clinic.service;

import com.example.clinic.entity.Patient;
import com.example.clinic.entity.Appointment;
import com.example.clinic.repository.PatientRepository;
import com.example.clinic.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class PatientService {

    @Autowired
    private PatientRepository patientRepository;

    @Autowired
    private AppointmentRepository appointmentRepository;

    /**
     * ✅ Get patient by name
     */
    public Optional<Patient> getPatientByName(String name) {
        return patientRepository.findByName(name);
    }

    /**
     * ✅ Get patient by email (extend if needed)
     */
    public Patient getPatientByEmail(String email) {
        return (Patient) patientRepository.findByEmail(email).orElse(null);
    }

    /**
     * ✅ Get all patients
     */
    public List<Patient> getAllPatients() {
        List<Patient> patients = patientRepository.findAll();
        return (patients != null) ? patients : Collections.emptyList();
    }

    /**
     * ✅ Save or update patient
     */
    public void savePatient(Patient patient) {
        if (patient != null) {
            patientRepository.save(patient);
        }
    }

    /**
     * ✅ Delete patient safely
     * Deletes their appointments first (to avoid FK constraint errors)
     */
    public boolean deletePatient(Long id) {
        Optional<Patient> optionalPatient = patientRepository.findById(id);
        if (optionalPatient.isEmpty()) {
            return false; // patient not found
        }

        Patient patient = optionalPatient.get();

        // Delete all appointments associated with this patient first
        List<Appointment> appointments = appointmentRepository.findByPatient(patient);
        if (appointments != null && !appointments.isEmpty()) {
            appointmentRepository.deleteAll(appointments);
        }

        // Now delete the patient
        patientRepository.delete(patient);
        return true;
    }
}
