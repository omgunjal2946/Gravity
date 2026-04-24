package com.gravityquiz.controller;

import com.gravityquiz.dto.QuizDto;
import com.gravityquiz.service.QuizService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @PreAuthorize("hasRole('TEACHER')")
    @PostMapping("/teacher/quiz")
    public ResponseEntity<QuizDto> createQuiz(@RequestBody QuizDto quizDto, Authentication authentication) {
        String teacherEmail = authentication.getName();
        return ResponseEntity.ok(quizService.createQuiz(quizDto, teacherEmail));
    }

    @GetMapping("/quiz/{id}")
    public ResponseEntity<QuizDto> getQuizById(@PathVariable Long id) {
        return ResponseEntity.ok(quizService.getQuizById(id));
    }

    @GetMapping("/quiz/all")
    public ResponseEntity<List<QuizDto>> getAllQuizzes() {
        return ResponseEntity.ok(quizService.getAllQuizzes());
    }
}
