package com.eveiled.service;

import com.eveiled.model.Module;
import com.eveiled.model.Quiz;
import com.eveiled.model.QuizSubmission;
import com.eveiled.repository.ModuleRepository;
import com.eveiled.repository.QuizRepository;
import com.eveiled.repository.QuizSubmissionRepository;
import com.eveiled.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuizSubmissionRepository quizSubmissionRepository;
    private final UserRepository userRepository;
    private final ModuleRepository moduleRepository;

    @Autowired
    public QuizService(QuizRepository quizRepository, QuizSubmissionRepository quizSubmissionRepository,
                       UserRepository userRepository, ModuleRepository moduleRepository) {
        this.quizRepository = quizRepository;
        this.quizSubmissionRepository = quizSubmissionRepository;
        this.userRepository = userRepository;
        this.moduleRepository = moduleRepository;
    }

    public Quiz createQuiz(String title, Long moduleId, Integer timeLimitMinutes) {
        Module module = moduleRepository.findById(moduleId)
                .orElseThrow(() -> new IllegalArgumentException("Module not found with id: " + moduleId));
        Quiz quiz = new Quiz();
        quiz.setTitle(title);
        quiz.setTimeLimitMinutes(timeLimitMinutes);
        quiz.setModule(module);
        return quizRepository.save(quiz);
    }

    public Optional<Quiz> getQuizById(Long id) {
        return quizRepository.findById(id);
    }

    public List<Quiz> getAllQuizzes() {
        return quizRepository.findAll();
    }

    public QuizSubmission submitQuiz(Long studentId, Long quizId, Double score) {
        if (!userRepository.existsById(studentId)) {
            throw new IllegalArgumentException("Student not found with id: " + studentId);
        }
        if (!quizRepository.existsById(quizId)) {
            throw new IllegalArgumentException("Quiz not found with id: " + quizId);
        }

        QuizSubmission submission = new QuizSubmission();
        submission.setStudent(userRepository.getReferenceById(studentId));
        submission.setQuiz(quizRepository.getReferenceById(quizId));
        submission.setScore(score);
        submission.setTakenAt(LocalDateTime.now());
        return quizSubmissionRepository.save(submission);
    }

    public List<QuizSubmission> getQuizSubmissionsByStudent(Long studentId) {
        return quizSubmissionRepository.findByStudentId(studentId);
    }

    public List<QuizSubmission> getQuizSubmissionsByQuiz(Long quizId) {
        return quizSubmissionRepository.findByQuizId(quizId);
    }
}

