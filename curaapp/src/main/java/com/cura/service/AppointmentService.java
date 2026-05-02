package com.cura.service;

import com.cura.model.Appointment;
import com.cura.repository.AppointmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {
    
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    @Autowired
    private NotificationService notificationService;
    
    @Autowired
    private com.cura.repository.DoctorRepository doctorRepository;
    
    @Autowired
    private com.cura.repository.PatientRepository patientRepository;
    
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }
    
    public ResponseEntity<Appointment> getAppointmentById(@NonNull Long id) {
        Optional<Appointment> appointment = appointmentRepository.findById(id);
        return appointment.map(ResponseEntity::ok)
                         .orElse(ResponseEntity.notFound().build());
    }
    
    public List<Appointment> getAppointmentsByDoctor(@NonNull Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId);
    }
    
    public List<Appointment> getTodayAppointmentsByDoctor(@NonNull Long doctorId) {
        return appointmentRepository.findByDoctorIdAndAppointmentDate(doctorId, LocalDate.now());
    }
    
    public List<Appointment> getUpcomingAppointmentsByDoctor(@NonNull Long doctorId) {
        return appointmentRepository.findByDoctorIdAndAppointmentDateGreaterThanEqual(doctorId, LocalDate.now());
    }
    
    public List<Appointment> getAppointmentsByDoctorAndStatus(@NonNull Long doctorId, String status) {
        return appointmentRepository.findByDoctorIdAndStatus(doctorId, status);
    }
    
    public List<Appointment> getAppointmentsByPatient(@NonNull Long patientId) {
        return appointmentRepository.findByPatientId(patientId);
    }
    
    public List<Appointment> getAppointmentsByDate(@NonNull LocalDate date) {
        return appointmentRepository.findByAppointmentDate(date);
    }

    public List<Appointment> getAvailableSlots(@NonNull Long doctorId, @NonNull LocalDate date) {
        return appointmentRepository.findByDoctorIdAndAppointmentDateAndStatus(doctorId, date, "Available");
    }

    public List<Appointment> getPatientAppointmentHistory(@NonNull Long patientId, @NonNull LocalDate from, @NonNull LocalDate to) {
        return appointmentRepository.findByPatientIdAndAppointmentDateBetween(patientId, from, to);
    }

    public List<Appointment> getDoctorAppointmentHistory(@NonNull Long doctorId, @NonNull LocalDate from, @NonNull LocalDate to) {
        return appointmentRepository.findByDoctorIdAndAppointmentDateBetween(doctorId, from, to);
    }

    public Appointment createAppointment(Appointment appointment) {
        // If a doctor posted an "Available" slot for this exact date/time, update it instead of duplicating
        if (appointment.getDoctor() != null && appointment.getAppointmentDate() != null
                && appointment.getAppointmentTime() != null) {
            List<Appointment> existing = appointmentRepository.findByDoctorIdAndAppointmentDateAndAppointmentTime(
                    appointment.getDoctor().getId(), appointment.getAppointmentDate(), appointment.getAppointmentTime());
            for (Appointment slot : existing) {
                if ("Available".equals(slot.getStatus())) {
                    slot.setStatus(appointment.getStatus() != null ? appointment.getStatus() : "Pending");
                    slot.setPatient(appointment.getPatient());
                    slot.setPurpose(appointment.getPurpose());
                    slot.setConsultationType(appointment.getConsultationType());
                    slot.setNotes(appointment.getNotes());
                    Appointment saved = appointmentRepository.save(slot);
                    if (saved.getPatient() != null) {
                        String docName = doctorRepository.findById(saved.getDoctor().getId()).map(com.cura.model.Doctor::getName).orElse("Doctor");
                        String patName = patientRepository.findById(saved.getPatient().getId()).map(com.cura.model.Patient::getFullName).orElse("A patient");
                        String dateStr = saved.getAppointmentDate() != null ? saved.getAppointmentDate().toString() : "N/A";
                        String reason = saved.getPurpose() != null ? saved.getPurpose() : "Consultation";
                        notificationService.createNotification(saved.getDoctor().getId(), "DOCTOR", "New Appointment Booked", patName + " booked for " + dateStr + ". Reason: " + reason, "APPOINTMENT");
                        notificationService.createNotification(saved.getPatient().getId(), "PATIENT", "Appointment Confirmed", "Your appointment with Dr. " + docName + " has been booked.", "APPOINTMENT");
                    }
                    return saved;
                }
            }
        }
        Appointment saved = appointmentRepository.save(appointment);
        if (saved.getPatient() != null && saved.getDoctor() != null && !"Available".equals(saved.getStatus())) {
            String docName = doctorRepository.findById(saved.getDoctor().getId()).map(com.cura.model.Doctor::getName).orElse("Doctor");
            String patName = patientRepository.findById(saved.getPatient().getId()).map(com.cura.model.Patient::getFullName).orElse("A patient");
            String dateStr = saved.getAppointmentDate() != null ? saved.getAppointmentDate().toString() : "N/A";
            String reason = saved.getPurpose() != null ? saved.getPurpose() : "Consultation";
            notificationService.createNotification(saved.getDoctor().getId(), "DOCTOR", "New Appointment Booked", patName + " booked for " + dateStr + ". Reason: " + reason, "APPOINTMENT");
            notificationService.createNotification(saved.getPatient().getId(), "PATIENT", "Appointment Booked", "Your appointment with Dr. " + docName + " has been booked.", "APPOINTMENT");
        }
        return saved;
    }
    
    public ResponseEntity<Appointment> updateAppointment(@NonNull Long id, Appointment appointmentDetails) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);
        if (appointmentOpt.isPresent()) {
            Appointment appointment = appointmentOpt.get();
            appointment.setAppointmentDate(appointmentDetails.getAppointmentDate());
            appointment.setAppointmentTime(appointmentDetails.getAppointmentTime());
            appointment.setPurpose(appointmentDetails.getPurpose());
            appointment.setStatus(appointmentDetails.getStatus());
            appointment.setConsultationType(appointmentDetails.getConsultationType());
            return ResponseEntity.ok(appointmentRepository.save(appointment));
        }
        return ResponseEntity.notFound().build();
    }
    
    public ResponseEntity<Appointment> updateAppointmentStatus(@NonNull Long id, String status) {
        Optional<Appointment> appointmentOpt = appointmentRepository.findById(id);
        if (appointmentOpt.isPresent()) {
            Appointment appointment = appointmentOpt.get();
            appointment.setStatus(status);
            Appointment saved = appointmentRepository.save(appointment);
            if (saved.getPatient() != null && saved.getDoctor() != null) {
                String docName = doctorRepository.findById(saved.getDoctor().getId()).map(com.cura.model.Doctor::getName).orElse("Doctor");
                notificationService.createNotification(saved.getPatient().getId(), "PATIENT", "Appointment Status Updated", "Your appointment with Dr. " + docName + " is now " + status + ".", "APPOINTMENT");
            }
            return ResponseEntity.ok(saved);
        }
        return ResponseEntity.notFound().build();
    }
    
    public ResponseEntity<Void> deleteAppointment(@NonNull Long id) {
        if (appointmentRepository.existsById(id)) {
            appointmentRepository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
}