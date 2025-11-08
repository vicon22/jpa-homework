package com.eveiled.service;

import com.eveiled.model.CourseReview;
import com.eveiled.repository.CourseRepository;
import com.eveiled.repository.CourseReviewRepository;
import com.eveiled.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CourseReviewService {

    private final CourseReviewRepository courseReviewRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;

    @Autowired
    public CourseReviewService(CourseReviewRepository courseReviewRepository, UserRepository userRepository,
                               CourseRepository courseRepository) {
        this.courseReviewRepository = courseReviewRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
    }

    public CourseReview createReview(Long studentId, Long courseId, Integer rating, String comment) {
        if (rating < 1 || rating > 5) {
            throw new IllegalArgumentException("Rating must be between 1 and 5");
        }
        if (!userRepository.existsById(studentId)) {
            throw new IllegalArgumentException("Student not found with id: " + studentId);
        }
        if (!courseRepository.existsById(courseId)) {
            throw new IllegalArgumentException("Course not found with id: " + courseId);
        }
        if (courseReviewRepository.findByStudentIdAndCourseId(studentId, courseId).isPresent()) {
            throw new IllegalArgumentException("Student has already reviewed this course");
        }

        CourseReview review = new CourseReview();
        review.setStudent(userRepository.getReferenceById(studentId));
        review.setCourse(courseRepository.getReferenceById(courseId));
        review.setRating(rating);
        review.setComment(comment);
        review.setCreatedAt(LocalDateTime.now());
        return courseReviewRepository.save(review);
    }

    public Optional<CourseReview> getReviewById(Long id) {
        return courseReviewRepository.findById(id);
    }

    public List<CourseReview> getReviewsByCourse(Long courseId) {
        return courseReviewRepository.findByCourseId(courseId);
    }

    public List<CourseReview> getReviewsByStudent(Long studentId) {
        return courseReviewRepository.findByStudentId(studentId);
    }

    public Double getAverageRatingByCourse(Long courseId) {
        Double average = courseReviewRepository.findAverageRatingByCourseId(courseId);
        return average != null ? average : 0.0;
    }
}

