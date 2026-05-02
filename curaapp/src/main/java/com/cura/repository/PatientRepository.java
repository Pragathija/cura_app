package com.cura.repository;

import com.cura.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface PatientRepository extends JpaRepository<Patient, Long> {
    List<Patient> findByCondition(String condition);
    List<Patient> findByPrimaryDoctorId(Long doctorId);
    
    @org.springframework.data.jpa.repository.Query("SELECT DISTINCT p FROM Patient p WHERE (p.primaryDoctor IS NOT NULL AND p.primaryDoctor.id = :doctorId) OR p.id IN (SELECT a.patient.id FROM Appointment a WHERE a.doctor.id = :doctorId)")
    List<Patient> findPatientsByDoctor(@org.springframework.data.repository.query.Param("doctorId") Long doctorId);
    
    List<Patient> findByFullNameContainingIgnoreCase(String name);
    Optional<Patient> findByEmail(String email);
    Optional<Patient> findByPatientId(String patientId);
    boolean existsByEmail(String email);
    boolean existsByPatientId(String patientId);
}