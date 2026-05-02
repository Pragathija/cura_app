package com.cura.repository;

import com.cura.model.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {
    List<Review> findByDoctorId(Long doctorId);
    List<Review> findByPatientId(Long patientId);
    List<Review> findByDoctorHospitalEntityId(Long hospitalId);
}
