package com.example.clinic.controller;

import com.example.clinic.entity.Appointment;
import com.example.clinic.entity.Patient;
import com.example.clinic.service.AppointmentService;
import com.example.clinic.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/patient")
public class PatientController {

    @Autowired
    private PatientService patientService;

    @Autowired
    private AppointmentService appointmentService;

    /**
     * ✅ Display the patient dashboard after login or appointment booking
     */
    @GetMapping("/dashboard")
    public String showDashboard(@AuthenticationPrincipal UserDetails userDetails, Model model) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        String username = userDetails.getUsername();
        Optional<Patient> patientOpt = patientService.getPatientByName(username);

        if (patientOpt.isEmpty()) {
            return "redirect:/login?error=notFound";
        }

        Patient patient = patientOpt.get();
        List<Appointment> appointments = appointmentService.getAppointmentsByPatient(patient);

        model.addAttribute("patient", patient);
        model.addAttribute("appointments", appointments);

        return "patient-dashboard";
    }
}
