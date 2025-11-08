package com.eveiled.config;

import com.eveiled.model.*;
import com.eveiled.repository.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Configuration
public class DataInitializer {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

//    @Bean
    @Profile("dev")
    public CommandLineRunner initData(
            UserRepository userRepository,
            CategoryRepository categoryRepository,
            CourseRepository courseRepository,
            ModuleRepository moduleRepository,
            LessonRepository lessonRepository,
            AssignmentRepository assignmentRepository,
            EnrollmentRepository enrollmentRepository,
            TagRepository tagRepository) {
        return args -> {
            logger.info("Initializing demo data...");

            // Create Users
            User teacher = new User();
            teacher.setName("Иван Преподаватель");
            teacher.setEmail("teacher@example.com");
            teacher.setRole(UserRole.TEACHER);
            teacher.setPhoneNumber("+7-999-123-45-67");
            teacher = userRepository.save(teacher);
            logger.info("Created teacher: {}", teacher.getEmail());

            User student1 = new User();
            student1.setName("Анна Студентова");
            student1.setEmail("student1@example.com");
            student1.setRole(UserRole.STUDENT);
            student1.setPhoneNumber("+7-999-234-56-78");
            student1 = userRepository.save(student1);
            logger.info("Created student: {}", student1.getEmail());

            User student2 = new User();
            student2.setName("Петр Учеников");
            student2.setEmail("student2@example.com");
            student2.setRole(UserRole.STUDENT);
            student2.setPhoneNumber("+7-999-345-67-89");
            student2 = userRepository.save(student2);
            logger.info("Created student: {}", student2.getEmail());

            // Create Category
            Category category = new Category();
            category.setName("Программирование");
            category.setDescription("Курсы по программированию и разработке ПО");
            category = categoryRepository.save(category);
            logger.info("Created category: {}", category.getName());

            // Create Tags
            Tag javaTag = new Tag();
            javaTag.setName("Java");
            javaTag = tagRepository.save(javaTag);

            Tag beginnerTag = new Tag();
            beginnerTag.setName("Для начинающих");
            beginnerTag = tagRepository.save(beginnerTag);

            // Create Course
            Course course = new Course();
            course.setTitle("Основы Java и Spring Boot");
            course.setDescription("Изучите основы программирования на Java и фреймворк Spring Boot для создания веб-приложений");
            course.setTeacher(teacher);
            course.setCategory(category);
            course.setDurationHours(40);
            course.setStartDate(LocalDate.now());
            course.getTags().add(javaTag);
            course.getTags().add(beginnerTag);
            course = courseRepository.save(course);
            logger.info("Created course: {}", course.getTitle());

            // Create Modules
            com.eveiled.model.Module module1 = new com.eveiled.model.Module();
            module1.setTitle("Введение в Java");
            module1.setDescription("Основы языка программирования Java");
            module1.setOrderIndex(1);
            module1.setCourse(course);
            module1 = moduleRepository.save(module1);
            logger.info("Created module: {}", module1.getTitle());

            com.eveiled.model.Module module2 = new com.eveiled.model.Module();
            module2.setTitle("Spring Boot основы");
            module2.setDescription("Знакомство с фреймворком Spring Boot");
            module2.setOrderIndex(2);
            module2.setCourse(course);
            module2 = moduleRepository.save(module2);
            logger.info("Created module: {}", module2.getTitle());

            // Create Lessons
            Lesson lesson1 = new Lesson();
            lesson1.setTitle("Переменные и типы данных");
            lesson1.setContent("Изучение основных типов данных в Java: int, String, boolean и др.");
            lesson1.setVideoUrl("https://example.com/video1");
            lesson1.setOrderIndex(1);
            lesson1.setModule(module1);
            lesson1 = lessonRepository.save(lesson1);
            logger.info("Created lesson: {}", lesson1.getTitle());

            Lesson lesson2 = new Lesson();
            lesson2.setTitle("Управляющие конструкции");
            lesson2.setContent("Условные операторы и циклы в Java");
            lesson2.setVideoUrl("https://example.com/video2");
            lesson2.setOrderIndex(2);
            lesson2.setModule(module1);
            lesson2 = lessonRepository.save(lesson2);
            logger.info("Created lesson: {}", lesson2.getTitle());

            Lesson lesson3 = new Lesson();
            lesson3.setTitle("Введение в Spring Boot");
            lesson3.setContent("Создание первого Spring Boot приложения");
            lesson3.setVideoUrl("https://example.com/video3");
            lesson3.setOrderIndex(1);
            lesson3.setModule(module2);
            lesson3 = lessonRepository.save(lesson3);
            logger.info("Created lesson: {}", lesson3.getTitle());

            // Create Assignments
            Assignment assignment1 = new Assignment();
            assignment1.setTitle("Практическое задание: Калькулятор");
            assignment1.setDescription("Создайте простой калькулятор на Java с базовыми операциями");
            assignment1.setDueDate(LocalDateTime.now().plusDays(7));
            assignment1.setMaxScore(100);
            assignment1.setLesson(lesson1);
            assignment1 = assignmentRepository.save(assignment1);
            logger.info("Created assignment: {}", assignment1.getTitle());

            // Create Enrollments
            Enrollment enrollment1 = new Enrollment();
            enrollment1.setStudent(student1);
            enrollment1.setCourse(course);
            enrollment1.setEnrollDate(LocalDateTime.now());
            enrollment1.setStatus(EnrollmentStatus.ACTIVE);
            enrollment1 = enrollmentRepository.save(enrollment1);
            logger.info("Enrolled student {} to course {}", student1.getName(), course.getTitle());

            Enrollment enrollment2 = new Enrollment();
            enrollment2.setStudent(student2);
            enrollment2.setCourse(course);
            enrollment2.setEnrollDate(LocalDateTime.now());
            enrollment2.setStatus(EnrollmentStatus.ACTIVE);
            enrollment2 = enrollmentRepository.save(enrollment2);
            logger.info("Enrolled student {} to course {}", student2.getName(), course.getTitle());

            logger.info("Demo data initialization completed!");
        };
    }
}

