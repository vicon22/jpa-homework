package com.eveiled.service;

import com.eveiled.exception.ResourceNotFoundException;
import com.eveiled.model.Category;
import com.eveiled.model.Course;
import com.eveiled.model.User;
import com.eveiled.repository.CategoryRepository;
import com.eveiled.repository.CourseRepository;
import com.eveiled.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CourseService {

    private static final Logger logger = LoggerFactory.getLogger(CourseService.class);
    
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

    @Autowired
    public CourseService(CourseRepository courseRepository, UserRepository userRepository,
                         CategoryRepository categoryRepository) {
        this.courseRepository = courseRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    public Course createCourse(String title, String description, Long teacherId, Long categoryId,
                               Integer durationHours, java.time.LocalDate startDate) {
        logger.debug("Creating course: {}", title);
        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found with id: " + teacherId));
        Category category = categoryId != null ? categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with id: " + categoryId)) : null;
        
        Course course = new Course();
        course.setTitle(title);
        course.setDescription(description);
        course.setTeacher(teacher);
        course.setCategory(category);
        course.setDurationHours(durationHours);
        course.setStartDate(startDate);
        Course saved = courseRepository.save(course);
        logger.info("Course created with id: {}", saved.getId());
        return saved;
    }

    public Optional<Course> getCourseById(Long id) {
        logger.debug("Getting course by id: {}", id);
        return courseRepository.findById(id);
    }

    public List<Course> getAllCourses() {
        logger.debug("Getting all courses");
        return courseRepository.findAll();
    }

    public List<Course> getCoursesByTeacher(Long teacherId) {
        logger.debug("Getting courses for teacher: {}", teacherId);
        return courseRepository.findByTeacherId(teacherId);
    }

    public Course updateCourse(Long id, String title, String description, Integer durationHours) {
        logger.debug("Updating course with id: {}", id);
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course not found with id: " + id));
        course.setTitle(title);
        course.setDescription(description);
        course.setDurationHours(durationHours);
        Course saved = courseRepository.save(course);
        logger.info("Course updated with id: {}", saved.getId());
        return saved;
    }

    public void deleteCourse(Long id) {
        logger.debug("Deleting course with id: {}", id);
        if (!courseRepository.existsById(id)) {
            throw new ResourceNotFoundException("Course not found with id: " + id);
        }
        courseRepository.deleteById(id);
        logger.info("Course deleted with id: {}", id);
    }
}

