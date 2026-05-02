package com.cura.controller;

import com.cura.model.Doctor;
import com.cura.service.DoctorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/doctors")
@CrossOrigin(origins = "*")
public class DoctorController {
    
    @Autowired
    private DoctorService doctorService;
    
    /**
     * Get all doctors - visible to patients
     */
    @GetMapping
    public List<Doctor> getAllDoctors() {
        return doctorService.getAllDoctors();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Doctor> getDoctorById(@PathVariable Long id) {
        return doctorService.getDoctorById(id);
    }
    
    @GetMapping("/doctor-id/{doctorId}")
    public ResponseEntity<Doctor> getDoctorByDoctorId(@PathVariable String doctorId) {
        return doctorService.getDoctorByDoctorId(doctorId);
    }
    
    @GetMapping("/specialization/{specialization}")
    public List<Doctor> getDoctorsBySpecialization(@PathVariable String specialization) {
        return doctorService.getDoctorsBySpecialization(specialization);
    }

    /**
     * Get available doctors by specialty, hospital, date and time.
     * Doctors must have an "Available" appointment slot at the requested date/time.
     */
    @GetMapping("/available")
    public List<Doctor> getAvailableDoctors(
            @RequestParam(required = false) String specialization,
            @RequestParam(required = false) String hospital,
            @RequestParam String date,
            @RequestParam String time) {
        return doctorService.getAvailableDoctors(specialization, hospital, LocalDate.parse(date), LocalTime.parse(time));
    }
    
    @PostMapping
    public Doctor createDoctor(@RequestBody Doctor doctor) {
        return doctorService.createDoctor(doctor);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Doctor> updateDoctor(@PathVariable Long id, @RequestBody Doctor doctor) {
        return doctorService.updateDoctor(id, doctor);
    }
    
@DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDoctor(@PathVariable Long id) {
        return doctorService.deleteDoctor(id);
    }
    
    /**
     * Search doctors with optional filters.
     * Returns all available doctors if no filters provided.
     * Works like a search engine - no date/time required.
     */
    @GetMapping("/search")
    public List<Doctor> searchDoctors(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String specialization,
            @RequestParam(required = false) String hospital,
            @RequestParam(required = false, defaultValue = "true") Boolean availableOnly) {
        if (availableOnly) {
            return doctorService.searchDoctors(name, specialization, hospital);
        }
        return doctorService.searchDoctorsAll(name, specialization, hospital, null);
    }
}
