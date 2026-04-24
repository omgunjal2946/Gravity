package com.gravityquiz.controller;

import com.gravityquiz.dto.AnswerSubmission;
import com.gravityquiz.dto.QuestionBroadcast;
import com.gravityquiz.dto.ResultBroadcast;
import com.gravityquiz.model.Question;
import com.gravityquiz.repository.QuestionRepository;
import com.gravityquiz.service.LiveQuizStateService;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;

@Controller
public class QuizSocketController {

    private final SimpMessagingTemplate messagingTemplate;
    private final QuestionRepository questionRepository;
    private final LiveQuizStateService liveQuizStateService;

    public QuizSocketController(SimpMessagingTemplate messagingTemplate, QuestionRepository questionRepository, LiveQuizStateService liveQuizStateService) {
        this.messagingTemplate = messagingTemplate;
        this.questionRepository = questionRepository;
        this.liveQuizStateService = liveQuizStateService;
    }

    // 1. TEACHER commands server to FETCH specific question from DB and BROADCAST completely stripped of answer data
    @MessageMapping("/quiz/{quizId}/nextQuestion/{questionId}")
    public void broadcastQuestion(@DestinationVariable Long quizId, @DestinationVariable Long questionId, Authentication authentication) {
        boolean isTeacher = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TEACHER"));
        
        if (!isTeacher) return;

        Question q = questionRepository.findById(questionId).orElse(null);
        if(q == null) return;
        
        liveQuizStateService.initQuiz(quizId);
        
        QuestionBroadcast qb = new QuestionBroadcast();
        qb.setQuestionId(q.getId());
        qb.setQuestionText(q.getQuestionText());
        qb.setOptionA(q.getOptionA());
        qb.setOptionB(q.getOptionB());
        qb.setOptionC(q.getOptionC());
        qb.setOptionD(q.getOptionD());
        qb.setTimeLimit(q.getTimeLimit());
        
        // Push securely via topic
        messagingTemplate.convertAndSend("/topic/quiz/" + quizId, qb);
    }

    // 2. STUDENTS submit answers concurrently. 
    @MessageMapping("/quiz/{quizId}/answer")
    public void submitAnswer(@DestinationVariable Long quizId, @Payload AnswerSubmission submission, Authentication authentication) {
        String studentEmail = authentication.getName();
        
        Question question = questionRepository.findById(submission.getQuestionId()).orElse(null);
        if (question == null) return;
        
        // Evaluate securely on server
        boolean isCorrect = question.getCorrectAnswer().equalsIgnoreCase(submission.getSelectedAnswer());
        
        // Mutate live quiz concurrent state
        liveQuizStateService.recordAnswer(quizId, submission.getQuestionId(), studentEmail, submission.getSelectedAnswer(), isCorrect);
    }

    // 3. TEACHER commands server to compute leaderboard mapping state and distribute results
    @MessageMapping("/quiz/{quizId}/results/{questionId}")
    public void broadcastResults(@DestinationVariable Long quizId, @DestinationVariable Long questionId, Authentication authentication) {
        boolean isTeacher = authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TEACHER"));
        
        if (!isTeacher) return;
        
        Question question = questionRepository.findById(questionId).orElse(null);
        if (question == null) return;
        
        ResultBroadcast result = liveQuizStateService.generateResult(quizId, questionId, question.getCorrectAnswer());
        messagingTemplate.convertAndSend("/topic/quiz/" + quizId + "/results", result);
    }
}
