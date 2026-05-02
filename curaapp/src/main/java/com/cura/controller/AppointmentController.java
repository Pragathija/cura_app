package com.cura.controller;

import com.cura.model.Appointment;
import com.cura.service.AppointmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/appointments")
@CrossOrigin(origins = "*")
public class AppointmentController {
    
    @Autowired
    private AppointmentService appointmentService;
    
    @GetMapping
    public List<Appointment> getAllAppointments() {
        return appointmentService.getAllAppointments();
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Appointment> getAppointmentById(@PathVariable Long id) {
        return appointmentService.getAppointmentById(id);
    }
    
    @GetMapping("/doctor/{doctorId}")
    public List<Appointment> getAppointmentsByDoctor(@PathVariable Long doctorId) {
        return appointmentService.getAppointmentsByDoctor(doctorId);
    }
    
    @GetMapping("/doctor/{doctorId}/today")
    public List<Appointment> getTodayAppointmentsByDoctor(@PathVariable Long doctorId) {
        return appointmentService.getTodayAppointmentsByDoctor(doctorId);
    }
    
    @GetMapping("/doctor/{doctorId}/upcoming")
    public List<Appointment> getUpcomingAppointmentsByDoctor(@PathVariable Long doctorId) {
        return appointmentService.getUpcomingAppointmentsByDoctor(doctorId);
    }
    
    @GetMapping("/doctor/{doctorId}/status/{status}")
    public List<Appointment> getAppointmentsByDoctorAndStatus(@PathVariable Long doctorId, @PathVariable String status) {
        return appointmentService.getAppointmentsByDoctorAndStatus(doctorId, status);
    }

    @GetMapping("/doctor/{doctorId}/available-slots")
    public List<Appointment> getAvailableSlots(
            @PathVariable Long doctorId,
            @RequestParam String date) {
        return appointmentService.getAvailableSlots(doctorId, LocalDate.parse(date));
    }
    
    @GetMapping("/patient/{patientId}")
    public List<Appointment> getAppointmentsByPatient(@PathVariable Long patientId) {
        return appointmentService.getAppointmentsByPatient(patientId);
    }
    
    @GetMapping("/date/{date}")
    public List<Appointment> getAppointmentsByDate(@PathVariable String date) {
        return appointmentService.getAppointmentsByDate(LocalDate.parse(date));
    }

    @GetMapping("/patient/{patientId}/history")
    public List<Appointment> getPatientAppointmentHistory(
            @PathVariable Long patientId,
            @RequestParam String from,
            @RequestParam String to) {
        return appointmentService.getPatientAppointmentHistory(patientId, LocalDate.parse(from), LocalDate.parse(to));
    }

    @GetMapping("/doctor/{doctorId}/history")
    public List<Appointment> getDoctorAppointmentHistory(
            @PathVariable Long doctorId,
            @RequestParam String from,
            @RequestParam String to) {
        return appointmentService.getDoctorAppointmentHistory(doctorId, LocalDate.parse(from), LocalDate.parse(to));
    }

    @PostMapping
    public Appointment createAppointment(@RequestBody Appointment appointment) {
        return appointmentService.createAppointment(appointment);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Appointment> updateAppointment(@PathVariable Long id, @RequestBody Appointment appointment) {
        return appointmentService.updateAppointment(id, appointment);
    }
    
    @PatchMapping("/{id}/status")
    public ResponseEntity<Appointment> updateAppointmentStatus(
            @PathVariable Long id, 
            @RequestBody Map<String, String> statusUpdate) {
        return appointmentService.updateAppointmentStatus(id, statusUpdate.get("status"));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAppointment(@PathVariable Long id) {
        return appointmentService.deleteAppointment(id);
    }
}