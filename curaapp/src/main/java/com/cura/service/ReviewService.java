package com.cura.service;

import com.cura.model.Review;
import com.cura.repository.ReviewRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ReviewService {
    
    @Autowired
    private ReviewRepository reviewRepository;
    
    public List<Review> getAllReviews() {
        return reviewRepository.findAll();
    }
    
    public List<Review> getReviewsByDoctor(Long doctorId) {
        return reviewRepository.findByDoctorId(doctorId);
    }
    
    public List<Review> getReviewsByHospital(Long hospitalId) {
        return reviewRepository.findByDoctorHospitalEntityId(hospitalId);
    }
    
    public List<Review> getReviewsByPatient(Long patientId) {
        return reviewRepository.findByPatientId(patientId);
    }
    
    public Review createReview(Review review) {
        return reviewRepository.save(review);
    }
    
    public void deleteReview(Long id) {
        reviewRepository.deleteById(id);
    }
}
