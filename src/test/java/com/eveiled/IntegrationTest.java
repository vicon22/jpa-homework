package com.eveiled;

import com.eveiled.model.AnswerOption;
import com.eveiled.model.Assignment;
import com.eveiled.model.Category;
import com.eveiled.model.Course;
import com.eveiled.model.CourseReview;
import com.eveiled.model.Enrollment;
import com.eveiled.model.EnrollmentStatus;
import com.eveiled.model.Lesson;
import com.eveiled.model.Question;
import com.eveiled.model.QuestionType;
import com.eveiled.model.Quiz;
import com.eveiled.model.QuizSubmission;
import com.eveiled.model.Submission;
import com.eveiled.model.Tag;
import com.eveiled.model.User;
import com.eveiled.model.UserRole;
import com.eveiled.repository.*;
import com.eveiled.service.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;
import jakarta.persistence.EntityManager;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.properties")
@Transactional
public class IntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CourseRepository courseRepository;

    @Autowired
    private ModuleRepository moduleRepository;

    @Autowired
    private LessonRepository lessonRepository;

    @Autowired
    private AssignmentRepository assignmentRepository;

    @Autowired
    private EnrollmentRepository enrollmentRepository;

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private QuizRepository quizRepository;

    @Autowired
    private QuestionRepository questionRepository;

    @Autowired
    private AnswerOptionRepository answerOptionRepository;

    @Autowired
    private QuizSubmissionRepository quizSubmissionRepository;

    @Autowired
    private CourseReviewRepository courseReviewRepository;

    @Autowired
    private TagRepository tagRepository;

    @Autowired
    private UserService userService;

    @Autowired
    private CourseService courseService;

    @Autowired
    private EnrollmentService enrollmentService;

    @Autowired
    private SubmissionService submissionService;

    @Autowired
    private QuizService quizService;

    @Autowired
    private CourseReviewService courseReviewService;

    @Autowired
    private EntityManager entityManager;

    private User teacher;
    private User student;
    private Category category;
    private Course course;
    private com.eveiled.model.Module module;
    private Lesson lesson;
    private Assignment assignment;

    @BeforeEach
    void setUp() {
        // Очистка данных перед каждым тестом
        quizSubmissionRepository.deleteAll();
        answerOptionRepository.deleteAll();
        questionRepository.deleteAll();
        quizRepository.deleteAll();
        submissionRepository.deleteAll();
        assignmentRepository.deleteAll();
        lessonRepository.deleteAll();
        moduleRepository.deleteAll();
        enrollmentRepository.deleteAll();
        courseReviewRepository.deleteAll();
        courseRepository.deleteAll();
        categoryRepository.deleteAll();
        tagRepository.deleteAll();
        userRepository.deleteAll();

        // Создание тестовых данных
        teacher = userService.createUser("John Teacher", "teacher@example.com", UserRole.TEACHER, "123456789");
        student = userService.createUser("Jane Student", "student@example.com", UserRole.STUDENT, "987654321");

        category = new Category();
        category.setName("Programming");
        category.setDescription("Programming courses");
        category = categoryRepository.save(category);

        course = courseService.createCourse(
                "Java Fundamentals",
                "Learn Java programming",
                teacher.getId(),
                category.getId(),
                40,
                LocalDate.now()
        );

        module = new com.eveiled.model.Module();
        module.setTitle("Introduction to Java");
        module.setDescription("Basics of Java programming");
        module.setOrderIndex(1);
        module.setCourse(course);
        module = moduleRepository.save(module);

        lesson = new Lesson();
        lesson.setTitle("Variables and Data Types");
        lesson.setContent("Introduction to variables");
        lesson.setVideoUrl("http://example.com/video1");
        lesson.setOrderIndex(1);
        lesson.setModule(module);
        lesson = lessonRepository.save(lesson);

        assignment = new Assignment();
        assignment.setTitle("First Assignment");
        assignment.setDescription("Complete this assignment");
        assignment.setDueDate(LocalDateTime.now().plusDays(7));
        assignment.setMaxScore(100);
        assignment.setLesson(lesson);
        assignment = assignmentRepository.save(assignment);
    }

    @Test
    void testCreateUser() {
        User newUser = userService.createUser("Test User", "test@example.com", UserRole.STUDENT, "555555555");
        assertNotNull(newUser.getId());
        assertEquals("Test User", newUser.getName());
        assertEquals("test@example.com", newUser.getEmail());
        assertEquals(UserRole.STUDENT, newUser.getRole());
    }

    @Test
    void testCreateCourse() {
        Course newCourse = courseService.createCourse(
                "Python Basics",
                "Learn Python",
                teacher.getId(),
                category.getId(),
                30,
                LocalDate.now()
        );
        assertNotNull(newCourse.getId());
        assertEquals("Python Basics", newCourse.getTitle());
        assertEquals(teacher.getId(), newCourse.getTeacher().getId());
    }

    @Test
    void testEnrollment() {
        Enrollment enrollment = enrollmentService.enrollStudent(student.getId(), course.getId());
        assertNotNull(enrollment.getId());
        assertEquals(student.getId(), enrollment.getStudent().getId());
        assertEquals(course.getId(), enrollment.getCourse().getId());
        assertEquals(EnrollmentStatus.ACTIVE, enrollment.getStatus());
    }

    @Test
    void testSubmission() {
        enrollmentService.enrollStudent(student.getId(), course.getId());
        Submission submission = submissionService.submitAssignment(
                student.getId(),
                assignment.getId(),
                "My solution",
                "/path/to/file"
        );
        assertNotNull(submission.getId());
        assertEquals(student.getId(), submission.getStudent().getId());
        assertEquals(assignment.getId(), submission.getAssignment().getId());
        assertEquals("My solution", submission.getContent());
    }

    @Test
    void testQuizCreationAndSubmission() {
        Quiz quiz = new Quiz();
        quiz.setTitle("Java Quiz");
        quiz.setTimeLimitMinutes(30);
        quiz.setModule(module);
        quiz = quizRepository.save(quiz);

        Question question = new Question();
        question.setQuiz(quiz);
        question.setText("What is Java?");
        question.setType(QuestionType.SINGLE_CHOICE);
        question.setOrderIndex(1);
        question = questionRepository.save(question);

        AnswerOption option1 = new AnswerOption();
        option1.setQuestion(question);
        option1.setText("A programming language");
        option1.setIsCorrect(true);
        option1.setOrderIndex(1);
        answerOptionRepository.save(option1);

        AnswerOption option2 = new AnswerOption();
        option2.setQuestion(question);
        option2.setText("A coffee");
        option2.setIsCorrect(false);
        option2.setOrderIndex(2);
        answerOptionRepository.save(option2);

        QuizSubmission quizSubmission = quizService.submitQuiz(student.getId(), quiz.getId(), 100.0);
        assertNotNull(quizSubmission.getId());
        assertEquals(100.0, quizSubmission.getScore());
    }

    @Test
    void testCourseReview() {
        enrollmentService.enrollStudent(student.getId(), course.getId());
        CourseReview review = courseReviewService.createReview(student.getId(), course.getId(), 5, "Great course!");
        assertNotNull(review.getId());
        assertEquals(5, review.getRating());
        assertEquals("Great course!", review.getComment());

        Double averageRating = courseReviewService.getAverageRatingByCourse(course.getId());
        assertEquals(5.0, averageRating);
    }

    @Test
    void testCascadeDelete() {
        // Создаем enrollment
        enrollmentService.enrollStudent(student.getId(), course.getId());
        entityManager.flush(); // Синхронизируем с БД
        entityManager.clear(); // Очищаем контекст для получения свежих данных из БД
        assertTrue(enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), course.getId()));

        // Перезагружаем курс из БД для получения актуального состояния
        Course courseToDelete = courseRepository.findById(course.getId()).orElseThrow();
        
        // Удаляем курс - enrollment должны быть удалены каскадно
        courseRepository.delete(courseToDelete);
        entityManager.flush(); // Синхронизируем удаление с БД
        entityManager.clear(); // Очищаем контекст
        
        // Проверяем, что enrollment удалены
        assertFalse(enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), course.getId()));
    }

    @Test
    void testLazyLoading() {
        // Загружаем курс без загрузки связанных сущностей
        Course loadedCourse = courseRepository.findById(course.getId()).orElseThrow();
        assertNotNull(loadedCourse);

        // Пытаемся получить модули вне транзакции (должно вызвать LazyInitializationException
        // если бы не было @Transactional на методе теста)
        // В рамках транзакции это должно работать
        List<com.eveiled.model.Module> modules = moduleRepository.findByCourseId(loadedCourse.getId());
        assertFalse(modules.isEmpty());
    }

    @Test
    void testManyToManyTags() {
        Tag tag1 = new Tag();
        tag1.setName("Java");
        tag1 = tagRepository.save(tag1);

        Tag tag2 = new Tag();
        tag2.setName("Beginner");
        tag2 = tagRepository.save(tag2);

        course.getTags().add(tag1);
        course.getTags().add(tag2);
        courseRepository.save(course);

        Course loadedCourse = courseRepository.findById(course.getId()).orElseThrow();
        assertEquals(2, loadedCourse.getTags().size());
    }

    @Test
    void testUpdateUser() {
        User updated = userService.updateUser(
                student.getId(),
                "Jane Updated",
                "student@example.com",
                "111111111"
        );
        assertEquals("Jane Updated", updated.getName());
        assertEquals("111111111", updated.getPhoneNumber());
    }

    @Test
    void testGetCoursesByTeacher() {
        List<Course> courses = courseService.getCoursesByTeacher(teacher.getId());
        assertFalse(courses.isEmpty());
        assertEquals(course.getId(), courses.get(0).getId());
    }

    @Test
    void testGetEnrollmentsByStudent() {
        enrollmentService.enrollStudent(student.getId(), course.getId());
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByStudent(student.getId());
        assertEquals(1, enrollments.size());
        assertEquals(course.getId(), enrollments.get(0).getCourse().getId());
    }

    @Test
    void testGradeSubmission() {
        enrollmentService.enrollStudent(student.getId(), course.getId());
        Submission submission = submissionService.submitAssignment(
                student.getId(),
                assignment.getId(),
                "Solution",
                null
        );

        Submission graded = submissionService.gradeSubmission(submission.getId(), 85, "Good work!");
        assertEquals(85, graded.getScore());
        assertEquals("Good work!", graded.getFeedback());
    }

    @Test
    void testDuplicateEnrollment() {
        // Первая запись должна быть успешной
        enrollmentService.enrollStudent(student.getId(), course.getId());
        
        // Попытка записаться повторно должна вызвать исключение
        assertThrows(IllegalArgumentException.class, () -> {
            enrollmentService.enrollStudent(student.getId(), course.getId());
        });
    }

    @Test
    void testDuplicateSubmission() {
        enrollmentService.enrollStudent(student.getId(), course.getId());
        
        // Первая отправка должна быть успешной
        submissionService.submitAssignment(
                student.getId(),
                assignment.getId(),
                "First solution",
                null
        );
        
        // Попытка отправить повторно должна вызвать исключение
        assertThrows(IllegalArgumentException.class, () -> {
            submissionService.submitAssignment(
                    student.getId(),
                    assignment.getId(),
                    "Second solution",
                    null
            );
        });
    }

    @Test
    void testGetUserByEmail() {
        Optional<User> found = userService.getUserByEmail("teacher@example.com");
        assertTrue(found.isPresent());
        assertEquals("John Teacher", found.get().getName());
        assertEquals(UserRole.TEACHER, found.get().getRole());
    }

    @Test
    void testGetUsersByRole() {
        List<User> teachers = userService.getUsersByRole(UserRole.TEACHER);
        assertFalse(teachers.isEmpty());
        assertTrue(teachers.stream().anyMatch(u -> u.getEmail().equals("teacher@example.com")));
        
        List<User> students = userService.getUsersByRole(UserRole.STUDENT);
        assertFalse(students.isEmpty());
        assertTrue(students.stream().anyMatch(u -> u.getEmail().equals("student@example.com")));
    }

    @Test
    void testDeleteUser() {
        Long userId = student.getId();
        assertTrue(userRepository.existsById(userId));
        
        userService.deleteUser(userId);
        
        assertFalse(userRepository.existsById(userId));
    }

    @Test
    void testDeleteCourse() {
        // Сначала нужно удалить все связанные данные
        assignmentRepository.deleteAll();
        lessonRepository.deleteAll();
        moduleRepository.deleteAll();
        enrollmentRepository.deleteAll();
        courseReviewRepository.deleteAll();
        entityManager.flush();
        entityManager.clear();
        
        Long courseId = course.getId();
        assertTrue(courseRepository.existsById(courseId));
        
        courseService.deleteCourse(courseId);
        entityManager.flush();
        entityManager.clear();
        
        assertFalse(courseRepository.existsById(courseId));
    }

    @Test
    void testUpdateCourse() {
        Course updated = courseService.updateCourse(
                course.getId(),
                "Updated Course Title",
                "Updated description",
                50
        );
        assertEquals("Updated Course Title", updated.getTitle());
        assertEquals("Updated description", updated.getDescription());
        assertEquals(50, updated.getDurationHours());
    }

    @Test
    void testGetSubmissionsByAssignment() {
        enrollmentService.enrollStudent(student.getId(), course.getId());
        
        Submission submission = submissionService.submitAssignment(
                student.getId(),
                assignment.getId(),
                "My solution",
                null
        );
        
        List<Submission> submissions = submissionService.getSubmissionsByAssignment(assignment.getId());
        assertEquals(1, submissions.size());
        assertEquals(submission.getId(), submissions.get(0).getId());
    }

    @Test
    void testGetQuizSubmissionsByStudent() {
        Quiz quiz = new Quiz();
        quiz.setTitle("Test Quiz");
        quiz.setTimeLimitMinutes(30);
        quiz.setModule(module);
        quiz = quizRepository.save(quiz);
        
        QuizSubmission submission = quizService.submitQuiz(student.getId(), quiz.getId(), 95.0);
        
        List<QuizSubmission> submissions = quizService.getQuizSubmissionsByStudent(student.getId());
        assertFalse(submissions.isEmpty());
        assertEquals(submission.getId(), submissions.get(0).getId());
    }
}

