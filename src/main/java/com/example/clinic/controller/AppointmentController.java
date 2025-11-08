package com.example.clinic.controller;

import com.example.clinic.entity.Appointment;
import com.example.clinic.entity.Doctor;
import com.example.clinic.entity.Patient;
import com.example.clinic.service.AppointmentService;
import com.example.clinic.service.DoctorService;
import com.example.clinic.service.EmailService;
import com.example.clinic.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/appointments")
public class AppointmentController {

    @Autowired
    private AppointmentService appointmentService;

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private EmailService emailService;

    /**
     * ✅ Show new appointment form
     */
    @GetMapping("/new")
    public String showNewAppointmentForm(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) {
            return "redirect:/login";
        }

        String patientUsername = userDetails.getUsername();
        Optional<Patient> patientOpt = patientService.getPatientByName(patientUsername);

        if (patientOpt.isEmpty()) {
            return "redirect:/login";
        }

        Appointment appointment = new Appointment();
        appointment.setPatient(patientOpt.get());

        List<Doctor> doctors = doctorService.getAllDoctors();
        model.addAttribute("appointment", appointment);
        model.addAttribute("doctors", doctors);
        model.addAttribute("patient", patientOpt.get()); // ✅ Needed for showing patient name in form

        return "new-appointment";
    }

    /**
     * ✅ Save appointment and redirect to patient dashboard
     */
    @PostMapping
    public String saveAppointment(@RequestParam("doctorName") String doctorName,
                                  @ModelAttribute Appointment appointment,
                                  @AuthenticationPrincipal UserDetails userDetails) {

        if (userDetails == null) {
            return "redirect:/login";
        }

        String patientUsername = userDetails.getUsername();
        Optional<Patient> patientOpt = patientService.getPatientByName(patientUsername);
        Optional<Doctor> doctorOpt = doctorService.getDoctorByName(doctorName);

        if (patientOpt.isEmpty() || doctorOpt.isEmpty()) {
            return "redirect:/appointments/new?error=invalidData";
        }

        // ✅ Set doctor & patient for appointment
        appointment.setDoctor(doctorOpt.get());
        appointment.setPatient(patientOpt.get());

        // ✅ Save appointment
        appointmentService.saveAppointment(appointment);

        // ✅ Optional: Send confirmation email (safe)
        try {
            String emailBody = "Dear " + patientOpt.get().getName() + ",\n\n" +
                    "Your appointment with Dr. " + doctorOpt.get().getName() +
                    " is confirmed for " +
                    appointment.getAppointmentDate().format(DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm")) +
                    ".\n\nThank you,\nClinic Management System";

            emailService.sendEmail(
                    patientOpt.get().getEmail(),
                    "Appointment Confirmation",
                    emailBody
            );
        } catch (Exception e) {
            System.err.println("⚠️ Email failed: " + e.getMessage());
        }

        // ✅ Redirect to patient dashboard after booking
        return "redirect:/patient/dashboard?booked=true";
    }
}
