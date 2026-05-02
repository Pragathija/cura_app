package com.cura.controller;

import com.cura.model.Review;
import com.cura.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/reviews")
@CrossOrigin(origins = "*")
public class ReviewController {
    
    @Autowired
    private ReviewService reviewService;
    
    @GetMapping
    public List<Review> getAllReviews() {
        return reviewService.getAllReviews();
    }
    
    @GetMapping("/doctor/{doctorId}")
    public List<Review> getReviewsByDoctor(@PathVariable Long doctorId) {
        return reviewService.getReviewsByDoctor(doctorId);
    }
    
    @GetMapping("/hospital/{hospitalId}")
    public List<Review> getReviewsByHospital(@PathVariable Long hospitalId) {
        return reviewService.getReviewsByHospital(hospitalId);
    }
    
    @GetMapping("/patient/{patientId}")
    public List<Review> getReviewsByPatient(@PathVariable Long patientId) {
        return reviewService.getReviewsByPatient(patientId);
    }
    
    @PostMapping
    public Review createReview(@RequestBody Review review) {
        return reviewService.createReview(review);
    }
}
