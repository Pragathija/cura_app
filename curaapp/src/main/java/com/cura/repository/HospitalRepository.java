package com.cura.repository;

import com.cura.model.Hospital;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface HospitalRepository extends JpaRepository<Hospital, Long> {
    Optional<Hospital> findByEmail(String email);
    Optional<Hospital> findByHospitalId(String hospitalId);
    boolean existsByEmail(String email);
    boolean existsByHospitalId(String hospitalId);
}