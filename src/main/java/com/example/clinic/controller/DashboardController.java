package com.example.clinic.controller;

import com.example.clinic.service.AppointmentService;
import com.example.clinic.service.DoctorService;
import com.example.clinic.service.PatientService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class DashboardController {

    @Autowired
    private DoctorService doctorService;

    @Autowired
    private PatientService patientService;

    @Autowired
    private AppointmentService appointmentService;

    // ----------------------------
    // ✅ Admin Dashboard
    // ----------------------------
    @GetMapping("/admin/dashboard")
    public String adminDashboard(Authentication auth, Model model) {
        model.addAttribute("user", auth.getName());
        model.addAttribute("doctors", doctorService.getAllDoctors());
        model.addAttribute("patients", patientService.getAllPatients());
        model.addAttribute("appointments", appointmentService.getAllAppointments());
        return "admin-dashboard";
    }

    // ----------------------------
    // ✅ Doctor Dashboard (optional)
    // ----------------------------
    @GetMapping("/doctor/dashboard")
    public String doctorDashboard(Authentication auth, Model model) {
        String username = (auth != null) ? auth.getName() : "Doctor";
        model.addAttribute("user", username);
        return "doctor-dashboard";
    }

    // ----------------------------
    // ✅ Admin: Update appointment status
    // ----------------------------
    @PostMapping("/admin/appointments/update-status")
    public String updateAppointmentStatus(
            @RequestParam("appointmentId") Long appointmentId,
            @RequestParam("status") String status) {
        appointmentService.updateStatus(appointmentId, status);
        return "redirect:/admin/dashboard?statusUpdated=true";
    }

    // ----------------------------
    // ✅ Admin: Delete appointment
    // ----------------------------
    @PostMapping("/admin/appointments/delete")
    public String deleteAppointment(@RequestParam("appointmentId") Long appointmentId) {
        appointmentService.deleteAppointment(appointmentId);
        return "redirect:/admin/dashboard?deleted=true";
    }

    // ----------------------------
    // ✅ Admin: Delete patient
    // ----------------------------
    @PostMapping("/admin/patients/delete")
    public String deletePatient(@RequestParam("patientId") Long patientId) {
        boolean deleted = patientService.deletePatient(patientId);
        return "redirect:/admin/dashboard" + (deleted ? "?patientDeleted=true" : "?error=true");
    }
}
