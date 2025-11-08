package com.eveiled.service;

import com.eveiled.model.Module;
import com.eveiled.model.Quiz;
import com.eveiled.model.QuizSubmission;
import com.eveiled.model.User;
import com.eveiled.model.UserRole;
import com.eveiled.repository.ModuleRepository;
import com.eveiled.repository.QuizRepository;
import com.eveiled.repository.QuizSubmissionRepository;
import com.eveiled.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class QuizServiceTest {

    @Mock
    private QuizRepository quizRepository;

    @Mock
    private QuizSubmissionRepository quizSubmissionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ModuleRepository moduleRepository;

    @InjectMocks
    private QuizService quizService;

    private Module module;
    private Quiz quiz;
    private User student;
    private QuizSubmission quizSubmission;

    @BeforeEach
    void setUp() {
        module = new Module();
        module.setId(1L);
        module.setTitle("Introduction to Java");

        quiz = new Quiz();
        quiz.setId(1L);
        quiz.setTitle("Java Quiz");
        quiz.setTimeLimitMinutes(30);
        quiz.setModule(module);

        student = new User();
        student.setId(1L);
        student.setName("Student");
        student.setEmail("student@example.com");
        student.setRole(UserRole.STUDENT);

        quizSubmission = new QuizSubmission();
        quizSubmission.setId(1L);
        quizSubmission.setQuiz(quiz);
        quizSubmission.setStudent(student);
        quizSubmission.setScore(95.0);
    }

    @Test
    void testCreateQuiz_Success() {
        // Given
        when(moduleRepository.findById(1L)).thenReturn(Optional.of(module));
        when(quizRepository.save(any(Quiz.class))).thenReturn(quiz);

        // When
        Quiz result = quizService.createQuiz("Java Quiz", 1L, 30);

        // Then
        assertNotNull(result);
        assertEquals("Java Quiz", result.getTitle());
        verify(moduleRepository, times(1)).findById(1L);
        verify(quizRepository, times(1)).save(any(Quiz.class));
    }

    @Test
    void testCreateQuiz_ModuleNotFound() {
        // Given
        when(moduleRepository.findById(1L)).thenReturn(Optional.empty());

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            quizService.createQuiz("Java Quiz", 1L, 30);
        });
        verify(moduleRepository, times(1)).findById(1L);
        verify(quizRepository, never()).save(any(Quiz.class));
    }

    @Test
    void testGetQuizById_Success() {
        // Given
        when(quizRepository.findById(1L)).thenReturn(Optional.of(quiz));

        // When
        Optional<Quiz> result = quizService.getQuizById(1L);

        // Then
        assertTrue(result.isPresent());
        assertEquals(quiz.getId(), result.get().getId());
        verify(quizRepository, times(1)).findById(1L);
    }

    @Test
    void testGetAllQuizzes() {
        // Given
        when(quizRepository.findAll()).thenReturn(Arrays.asList(quiz));

        // When
        List<Quiz> result = quizService.getAllQuizzes();

        // Then
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(quizRepository, times(1)).findAll();
    }

    @Test
    void testSubmitQuiz_Success() {
        // Given
        when(userRepository.existsById(1L)).thenReturn(true);
        when(quizRepository.existsById(1L)).thenReturn(true);
        when(userRepository.getReferenceById(1L)).thenReturn(student);
        when(quizRepository.getReferenceById(1L)).thenReturn(quiz);
        when(quizSubmissionRepository.save(any(QuizSubmission.class))).thenReturn(quizSubmission);

        // When
        QuizSubmission result = quizService.submitQuiz(1L, 1L, 95.0);

        // Then
        assertNotNull(result);
        assertEquals(95.0, result.getScore());
        verify(userRepository, times(1)).existsById(1L);
        verify(quizRepository, times(1)).existsById(1L);
        verify(quizSubmissionRepository, times(1)).save(any(QuizSubmission.class));
    }

    @Test
    void testSubmitQuiz_StudentNotFound() {
        // Given
        when(userRepository.existsById(1L)).thenReturn(false);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            quizService.submitQuiz(1L, 1L, 95.0);
        });
        verify(userRepository, times(1)).existsById(1L);
        verify(quizSubmissionRepository, never()).save(any(QuizSubmission.class));
    }

    @Test
    void testSubmitQuiz_QuizNotFound() {
        // Given
        when(userRepository.existsById(1L)).thenReturn(true);
        when(quizRepository.existsById(1L)).thenReturn(false);

        // When & Then
        assertThrows(IllegalArgumentException.class, () -> {
            quizService.submitQuiz(1L, 1L, 95.0);
        });
        verify(quizRepository, times(1)).existsById(1L);
        verify(quizSubmissionRepository, never()).save(any(QuizSubmission.class));
    }

    @Test
    void testGetQuizSubmissionsByStudent() {
        // Given
        when(quizSubmissionRepository.findByStudentId(1L)).thenReturn(Arrays.asList(quizSubmission));

        // When
        List<QuizSubmission> result = quizService.getQuizSubmissionsByStudent(1L);

        // Then
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(quizSubmissionRepository, times(1)).findByStudentId(1L);
    }

    @Test
    void testGetQuizSubmissionsByQuiz() {
        // Given
        when(quizSubmissionRepository.findByQuizId(1L)).thenReturn(Arrays.asList(quizSubmission));

        // When
        List<QuizSubmission> result = quizService.getQuizSubmissionsByQuiz(1L);

        // Then
        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        verify(quizSubmissionRepository, times(1)).findByQuizId(1L);
    }
}

