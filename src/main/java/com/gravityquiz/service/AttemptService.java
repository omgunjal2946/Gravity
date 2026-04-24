package com.gravityquiz.service;

import com.gravityquiz.dto.QuizSubmissionRequest;
import com.gravityquiz.dto.ResultResponse;
import com.gravityquiz.model.*;
import com.gravityquiz.repository.*;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
public class AttemptService {

    private final AttemptRepository attemptRepository;
    private final QuizRepository quizRepository;
    private final UserRepository userRepository;
    private final QuestionRepository questionRepository;
    private final ResultRepository resultRepository;

    public AttemptService(AttemptRepository attemptRepository, QuizRepository quizRepository, UserRepository userRepository, QuestionRepository questionRepository, ResultRepository resultRepository) {
        this.attemptRepository = attemptRepository;
        this.quizRepository = quizRepository;
        this.userRepository = userRepository;
        this.questionRepository = questionRepository;
        this.resultRepository = resultRepository;
    }

    public Long startAttempt(Long quizId, String studentEmail) {
        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Quiz quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));

        Attempt attempt = Attempt.builder()
                .user(student)
                .quiz(quiz)
                .startTime(LocalDateTime.now())
                .status("IN_PROGRESS")
                .build();

        attempt = attemptRepository.save(attempt);
        return attempt.getId();
    }

    public ResultResponse submitQuiz(Long quizId, String studentEmail, QuizSubmissionRequest request) {
        User student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new RuntimeException("Student not found"));

        Attempt attempt = attemptRepository.findTopByUserIdAndQuizIdOrderByStartTimeDesc(student.getId(), quizId)
                .orElseThrow(() -> new RuntimeException("Attempt not found"));

        if (!"IN_PROGRESS".equals(attempt.getStatus())) {
            throw new RuntimeException("Attempt already completed");
        }

        List<Question> questions = questionRepository.findByQuizId(quizId);
        
        int score = 0;
        int totalQuestions = questions.size();
        Map<Long, String> userAnswers = request.getAnswers();

        for (Question q : questions) {
            String userAnswer = userAnswers != null ? userAnswers.get(q.getId()) : null;
            if (userAnswer != null && userAnswer.equalsIgnoreCase(q.getCorrectAnswer())) {
                score++;
            }
        }

        double accuracy = totalQuestions > 0 ? ((double) score / totalQuestions) * 100 : 0.0;
        
        attempt.setEndTime(LocalDateTime.now());
        attempt.setStatus("COMPLETED");

        long timeTakenSeconds = Duration.between(attempt.getStartTime(), attempt.getEndTime()).getSeconds();

        Result result = Result.builder()
                .attempt(attempt)
                .score(score)
                .accuracy(accuracy)
                .timeTaken((int) timeTakenSeconds)
                .build();

        attempt.setResult(result);
        attemptRepository.save(attempt);
        // Cascades will save the result, or we can save explicitly:
        resultRepository.save(result);

        ResultResponse response = new ResultResponse();
        response.setAttemptId(attempt.getId());
        response.setQuizId(quizId);
        response.setScore(score);
        response.setAccuracy(accuracy);
        response.setTimeTaken((int) timeTakenSeconds);
        response.setStartTime(attempt.getStartTime());
        response.setEndTime(attempt.getEndTime());

        return response;
    }
}
