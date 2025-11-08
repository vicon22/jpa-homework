package com.eveiled.controller;

import com.eveiled.model.Module;
import com.eveiled.service.ModuleService;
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
@RequestMapping("/api/courses/{courseId}/modules")
public class ModuleController {

    private static final Logger logger = LoggerFactory.getLogger(ModuleController.class);
    
    private final ModuleService moduleService;

    @Autowired
    public ModuleController(ModuleService moduleService) {
        this.moduleService = moduleService;
    }

    @PostMapping
    public ResponseEntity<Module> createModule(
            @PathVariable Long courseId,
            @RequestBody Map<String, Object> request) {
        logger.info("Creating module for course: {}", courseId);
        Module module = moduleService.createModule(
                courseId,
                (String) request.get("title"),
                (String) request.get("description"),
                request.get("orderIndex") != null ? ((Number) request.get("orderIndex")).intValue() : null
        );
        return new ResponseEntity<>(module, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Module>> getModulesByCourse(@PathVariable Long courseId) {
        logger.info("Getting modules for course: {}", courseId);
        List<Module> modules = moduleService.getModulesByCourse(courseId);
        return new ResponseEntity<>(modules, HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Module> getModuleById(@PathVariable Long id) {
        logger.info("Getting module with id: {}", id);
        return moduleService.getModuleById(id)
                .map(module -> new ResponseEntity<>(module, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Module> updateModule(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        logger.info("Updating module with id: {}", id);
        Module module = moduleService.updateModule(
                id,
                (String) request.get("title"),
                (String) request.get("description"),
                request.get("orderIndex") != null ? ((Number) request.get("orderIndex")).intValue() : null
        );
        return new ResponseEntity<>(module, HttpStatus.OK);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteModule(@PathVariable Long id) {
        logger.info("Deleting module with id: {}", id);
        moduleService.deleteModule(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

