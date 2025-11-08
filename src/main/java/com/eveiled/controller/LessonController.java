package com.eveiled.controller;

import com.eveiled.model.Lesson;
import com.eveiled.service.LessonService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/modules/{moduleId}/lessons")
public class LessonController {

    private static final Logger logger = LoggerFactory.getLogger(LessonController.class);
    
    private final LessonService lessonService;

    @Autowired
    public LessonController(LessonService lessonService) {
        this.lessonService = lessonService;
    }

    @PostMapping
    public ResponseEntity<Lesson> createLesson(
            @PathVariable Long moduleId,
            @RequestBody Map<String, Object> request) {
        logger.info("Creating lesson for module: {}", moduleId);
        Lesson lesson = lessonService.createLesson(
                moduleId,
                (String) request.get("title"),
                (String) request.get("content"),
                (String) request.get("videoUrl"),
                request.get("orderIndex") != null ? ((Number) request.get("orderIndex")).intValue() : null
        );
        return new ResponseEntity<>(lesson, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Lesson>> getLessonsByModule(@PathVariable Long moduleId) {
        logger.info("Getting lessons for module: {}", moduleId);
        List<Lesson> lessons = lessonService.getLessonsByModule(moduleId);
        return new ResponseEntity<>(lessons, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Lesson> getLessonById(@PathVariable Long id) {
        logger.info("Getting lesson with id: {}", id);
        return lessonService.getLessonById(id)
                .map(lesson -> new ResponseEntity<>(lesson, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Lesson> updateLesson(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        logger.info("Updating lesson with id: {}", id);
        Lesson lesson = lessonService.updateLesson(
                id,
                (String) request.get("title"),
                (String) request.get("content"),
                (String) request.get("videoUrl"),
                request.get("orderIndex") != null ? ((Number) request.get("orderIndex")).intValue() : null
        );
        return new ResponseEntity<>(lesson, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLesson(@PathVariable Long id) {
        logger.info("Deleting lesson with id: {}", id);
        lessonService.deleteLesson(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

