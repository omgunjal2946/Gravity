package com.gravityquiz.controller;

import com.gravityquiz.dto.QuizSubmissionRequest;
import com.gravityquiz.dto.ResultResponse;
import com.gravityquiz.service.AttemptService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/student/quiz")
public class AttemptController {

    private final AttemptService attemptService;

    public AttemptController(AttemptService attemptService) {
        this.attemptService = attemptService;
    }

    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("/{quizId}/start")
    public ResponseEntity<Map<String, Long>> startAttempt(@PathVariable Long quizId, Authentication authentication) {
        String studentEmail = authentication.getName();
        Long attemptId = attemptService.startAttempt(quizId, studentEmail);
        return ResponseEntity.ok(Map.of("attemptId", attemptId));
    }

    @PreAuthorize("hasRole('STUDENT')")
    @PostMapping("/{quizId}/submit")
    public ResponseEntity<ResultResponse> submitQuiz(
            @PathVariable Long quizId, 
            @RequestBody QuizSubmissionRequest request,
            Authentication authentication) {
        String studentEmail = authentication.getName();
        ResultResponse result = attemptService.submitQuiz(quizId, studentEmail, request);
        return ResponseEntity.ok(result);
    }
}
