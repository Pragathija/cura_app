package com.cura.repository;

import com.cura.model.Doctor;
import com.cura.model.Hospital;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface DoctorRepository extends JpaRepository<Doctor, Long> {
    Optional<Doctor> findByDoctorId(String doctorId);
    Optional<Doctor> findByEmail(String email);
    List<Doctor> findBySpecialization(String specialization);
    List<Doctor> findByHospital(String hospital);
    List<Doctor> findByAvailable(Boolean available);
    List<Doctor> findByHospitalEntity(Hospital hospital);
    List<Doctor> findByHospitalEntity_Id(Long hospitalId);
    
    // Custom search queries
    @Query("SELECT d FROM Doctor d WHERE LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Doctor> searchByName(@Param("name") String name);
    
    @Query("SELECT d FROM Doctor d WHERE " +
           "(:specialization IS NULL OR d.specialization = :specialization) AND " +
           "(:hospital IS NULL OR d.hospital = :hospital OR d.hospitalEntity.name = :hospital) AND " +
           "(:available IS NULL OR d.available = :available)")
    List<Doctor> searchDoctors(
        @Param("specialization") String specialization,
        @Param("hospital") String hospital,
        @Param("available") Boolean available
    );
    
    @Query("SELECT d FROM Doctor d WHERE " +
           "(:name IS NULL OR LOWER(d.name) LIKE LOWER(CONCAT('%', :name, '%'))) AND " +
           "(:specialization IS NULL OR d.specialization = :specialization) AND " +
           "(:hospital IS NULL OR d.hospital = :hospital OR d.hospitalEntity.name = :hospital) AND " +
           "(:available IS NULL OR d.available = :available)")
    List<Doctor> searchDoctorsWithName(
        @Param("name") String name,
        @Param("specialization") String specialization,
        @Param("hospital") String hospital,
        @Param("available") Boolean available
    );
}
