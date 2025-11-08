package com.eveiled.controller;

import com.eveiled.dto.CreateReviewRequest;
import com.eveiled.model.CourseReview;
import com.eveiled.service.CourseReviewService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/courses/{courseId}/reviews")
public class CourseReviewController {

    private static final Logger logger = LoggerFactory.getLogger(CourseReviewController.class);
    
    private final CourseReviewService courseReviewService;

    @Autowired
    public CourseReviewController(CourseReviewService courseReviewService) {
        this.courseReviewService = courseReviewService;
    }

    @PostMapping
    public ResponseEntity<CourseReview> createReview(
            @PathVariable Long courseId,
            @RequestBody CreateReviewRequest request) {
        logger.info("Creating review for course {} by student {}", courseId, request.getStudentId());
        CourseReview review = courseReviewService.createReview(
                request.getStudentId(),
                courseId,
                request.getRating(),
                request.getComment()
        );
        return new ResponseEntity<>(review, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<CourseReview>> getReviewsByCourse(@PathVariable Long courseId) {
        logger.info("Getting reviews for course: {}", courseId);
        List<CourseReview> reviews = courseReviewService.getReviewsByCourse(courseId);
        return new ResponseEntity<>(reviews, HttpStatus.OK);
    }

    @GetMapping("/average-rating")
    public ResponseEntity<Map<String, Double>> getAverageRating(@PathVariable Long courseId) {
        logger.info("Getting average rating for course: {}", courseId);
        Double averageRating = courseReviewService.getAverageRatingByCourse(courseId);
        Map<String, Double> response = new HashMap<>();
        response.put("averageRating", averageRating);
        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CourseReview> getReviewById(@PathVariable Long id) {
        logger.info("Getting review with id: {}", id);
        return courseReviewService.getReviewById(id)
                .map(review -> new ResponseEntity<>(review, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
}

