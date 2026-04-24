package com.gravityquiz.service;

import com.gravityquiz.dto.QuizDto;
import com.gravityquiz.model.Quiz;
import com.gravityquiz.model.User;
import com.gravityquiz.repository.QuizRepository;
import com.gravityquiz.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class QuizService {

    private final QuizRepository quizRepository;
    private final UserRepository userRepository;

    public QuizService(QuizRepository quizRepository, UserRepository userRepository) {
        this.quizRepository = quizRepository;
        this.userRepository = userRepository;
    }

    public QuizDto createQuiz(QuizDto dto, String teacherEmail) {
        User teacher = userRepository.findByEmail(teacherEmail)
                .orElseThrow(() -> new RuntimeException("Teacher not found"));
        
        Quiz quiz = Quiz.builder()
                .title(dto.getTitle())
                .quizType(dto.getQuizType())
                .totalDuration(dto.getTotalDuration())
                .createdBy(teacher)
                .build();
                
        quiz = quizRepository.save(quiz);
        return mapToDto(quiz);
    }

    public QuizDto getQuizById(Long id) {
        Quiz quiz = quizRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Quiz not found"));
        return mapToDto(quiz);
    }

    public List<QuizDto> getAllQuizzes() {
        return quizRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    private QuizDto mapToDto(Quiz quiz) {
        QuizDto dto = new QuizDto();
        dto.setId(quiz.getId());
        dto.setTitle(quiz.getTitle());
        dto.setQuizType(quiz.getQuizType());
        dto.setTotalDuration(quiz.getTotalDuration());
        if(quiz.getCreatedBy() != null) {
            dto.setCreatedById(quiz.getCreatedBy().getId());
        }
        return dto;
    }
}
