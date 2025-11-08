package com.eveiled.service;

import com.eveiled.model.Course;
import com.eveiled.model.Module;
import com.eveiled.repository.CourseRepository;
import com.eveiled.repository.ModuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ModuleService {

    private final ModuleRepository moduleRepository;
    private final CourseRepository courseRepository;

    @Autowired
    public ModuleService(ModuleRepository moduleRepository, CourseRepository courseRepository) {
        this.moduleRepository = moduleRepository;
        this.courseRepository = courseRepository;
    }

    public Module createModule(Long courseId, String title, String description, Integer orderIndex) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new IllegalArgumentException("Course not found with id: " + courseId));
        
        Module module = new Module();
        module.setTitle(title);
        module.setDescription(description);
        module.setOrderIndex(orderIndex);
        module.setCourse(course);
        return moduleRepository.save(module);
    }

    public Optional<Module> getModuleById(Long id) {
        return moduleRepository.findById(id);
    }

    public List<Module> getModulesByCourse(Long courseId) {
        return moduleRepository.findByCourseIdOrderByOrderIndex(courseId);
    }

    public Module updateModule(Long id, String title, String description, Integer orderIndex) {
        Module module = moduleRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Module not found with id: " + id));
        module.setTitle(title);
        module.setDescription(description);
        module.setOrderIndex(orderIndex);
        return moduleRepository.save(module);
    }

    public void deleteModule(Long id) {
        if (!moduleRepository.existsById(id)) {
            throw new IllegalArgumentException("Module not found with id: " + id);
        }
        moduleRepository.deleteById(id);
    }
}

