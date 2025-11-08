package com.example.clinic.controller;

import com.example.clinic.entity.Doctor;
import com.example.clinic.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/doctors")
public class DoctorController {

    @Autowired
    private DoctorService doctorService;

    // ✅ List all doctors
    @GetMapping
    public String listDoctors(Model model, @ModelAttribute("message") String message) {
        List<Doctor> doctors = doctorService.getAllDoctors();
        model.addAttribute("doctors", doctors);
        model.addAttribute("message", message); // show success message after add/update/delete
        return "doctors"; // points to doctors.html
    }

    // ✅ Show Add Doctor form
    @GetMapping("/new")
    public String showNewDoctorForm(Model model) {
        model.addAttribute("doctor", new Doctor());
        return "doctor-form"; // points to doctor-form.html
    }

    // ✅ Handle Add Doctor form submission
    @PostMapping("/save")
    public String saveDoctor(@ModelAttribute("doctor") Doctor doctor, RedirectAttributes redirectAttributes) {
        doctorService.saveDoctor(doctor);
        redirectAttributes.addFlashAttribute("message", "✅ Doctor added successfully!");
        return "redirect:/doctors";
    }

    // ✅ Show Edit Doctor form
    @GetMapping("/edit/{id}")
    public String showEditDoctorForm(@PathVariable Long id, Model model) {
        Optional<Doctor> doctorOpt = doctorService.getDoctorById(id);
        if (doctorOpt.isEmpty()) {
            return "redirect:/doctors";
        }
        model.addAttribute("doctor", doctorOpt.get());
        return "doctor-form";
    }

    // ✅ Handle Update
    @PostMapping("/update/{id}")
    public String updateDoctor(@PathVariable Long id,
                               @ModelAttribute Doctor doctor,
                               RedirectAttributes redirectAttributes) {
        doctorService.updateDoctor(id, doctor);
        redirectAttributes.addFlashAttribute("message", "✅ Doctor updated successfully!");
        return "redirect:/doctors";
    }

    // ✅ Delete
    @GetMapping("/delete/{id}")
    public String deleteDoctor(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        doctorService.deleteDoctor(id);
        redirectAttributes.addFlashAttribute("message", "🗑️ Doctor deleted successfully!");
        return "redirect:/doctors";
    }
}
