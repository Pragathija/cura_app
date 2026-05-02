package com.cura.service;

import com.cura.model.Doctor;
import com.cura.repository.AppointmentRepository;
import com.cura.repository.DoctorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DoctorService {
    
    @Autowired
    private DoctorRepository doctorRepository;
    
    @Autowired
    private AppointmentRepository appointmentRepository;
    
    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }
    
    public ResponseEntity<Doctor> getDoctorById(Long id) {
        Optional<Doctor> doctor = doctorRepository.findById(id);
        return doctor.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }
    
    public ResponseEntity<Doctor> getDoctorByDoctorId(String doctorId) {
        Optional<Doctor> doctor = doctorRepository.findByDoctorId(doctorId);
        return doctor.map(ResponseEntity::ok)
                     .orElse(ResponseEntity.notFound().build());
    }
    
    public List<Doctor> getDoctorsBySpecialization(String specialization) {
        return doctorRepository.findBySpecialization(specialization);
    }
    
    /**
     * Get available doctors filtered by specialization, hospital, date and time.
     * A doctor is considered available if they have an appointment slot
     * with status "Available" at the requested date and time.
     */
    public List<Doctor> getAvailableDoctors(String specialization, String hospital, LocalDate date, LocalTime time) {
        List<Doctor> doctors;
        if (specialization != null && !specialization.isBlank() && !"all".equalsIgnoreCase(specialization)) {
            doctors = doctorRepository.findBySpecialization(specialization);
        } else {
            doctors = doctorRepository.findAll();
        }

        return doctors.stream()
            .filter(doc -> doc.getAvailable() != null && doc.getAvailable())
            .filter(doc -> hospital == null || hospital.isBlank() || "all".equalsIgnoreCase(hospital)
                || (doc.getHospital() != null && doc.getHospital().equalsIgnoreCase(hospital))
                || (doc.getHospitalEntity() != null && doc.getHospitalEntity().getName() != null
                    && doc.getHospitalEntity().getName().equalsIgnoreCase(hospital)))
            .filter(doc -> {
                var slots = appointmentRepository.findByDoctorIdAndAppointmentDateAndAppointmentTimeAndStatus(
                    doc.getId(), date, time, "Available");
                return slots != null && !slots.isEmpty();
            })
            .collect(Collectors.toList());
    }
    
    public Doctor createDoctor(Doctor doctor) {
        return doctorRepository.save(doctor);
    }
    
    public ResponseEntity<Doctor> updateDoctor(Long id, Doctor doctorDetails) {
        Optional<Doctor> doctorOpt = doctorRepository.findById(id);
        if (doctorOpt.isPresent()) {
            Doctor doctor = doctorOpt.get();
            doctor.setName(doctorDetails.getName());
            doctor.setSpecialization(doctorDetails.getSpecialization());
            doctor.setEmail(doctorDetails.getEmail());
            doctor.setPhone(doctorDetails.getPhone());
            doctor.setHospital(doctorDetails.getHospital());
            doctor.setQualification(doctorDetails.getQualification());
            doctor.setExperienceYears(doctorDetails.getExperienceYears());
            doctor.setAvailable(doctorDetails.getAvailable());
            return ResponseEntity.ok(doctorRepository.save(doctor));
        }
        return ResponseEntity.notFound().build();
    }
    
public ResponseEntity<Void> deleteDoctor(Long id) {
        if (doctorRepository.existsById(id)) {
            doctorRepository.deleteById(id);
            return ResponseEntity.ok().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    /**
     * Search doctors with optional filters.
     * Returns all available doctors if no filters provided.
     */
    public List<Doctor> searchDoctors(String name, String specialization, String hospital) {
        // If name is provided, use name search
        if (name != null && !name.isBlank()) {
            return doctorRepository.searchDoctorsWithName(
                name,
                specialization,
                hospital,
                true // only available doctors by default
            );
        }
        
        // Otherwise use basic search without name
        return doctorRepository.searchDoctors(
            specialization,
            hospital,
            true // only available doctors by default
        );
    }
    
    /**
     * Search doctors without availability filter (for admin use).
     */
    public List<Doctor> searchDoctorsAll(String name, String specialization, String hospital, Boolean availableOnly) {
        if (name != null && !name.isBlank()) {
            return doctorRepository.searchDoctorsWithName(name, specialization, hospital, availableOnly);
        }
        return doctorRepository.searchDoctors(specialization, hospital, availableOnly);
    }
}
