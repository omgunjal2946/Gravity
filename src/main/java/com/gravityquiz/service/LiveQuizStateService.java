package com.gravityquiz.service;

import com.gravityquiz.dto.ResultBroadcast;
import org.springframework.stereotype.Service;
import java.util.concurrent.ConcurrentHashMap;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class LiveQuizStateService {
    
    // quizId -> (studentEmail -> score)
    private final Map<Long, Map<String, Integer>> quizScores = new ConcurrentHashMap<>();
    
    // quizId -> (questionId -> (selectedAnswer -> count))
    private final Map<Long, Map<Long, Map<String, Integer>>> quizDistributions = new ConcurrentHashMap<>();

    public void initQuiz(Long quizId) {
        quizScores.putIfAbsent(quizId, new ConcurrentHashMap<>());
        quizDistributions.putIfAbsent(quizId, new ConcurrentHashMap<>());
    }

    public synchronized void recordAnswer(Long quizId, Long questionId, String studentEmail, String answer, boolean isCorrect) {
        // Safely record running score dynamically
        Map<String, Integer> scores = quizScores.computeIfAbsent(quizId, k -> new ConcurrentHashMap<>());
        if (isCorrect) {
            scores.put(studentEmail, scores.getOrDefault(studentEmail, 0) + 1);
        } else {
            scores.putIfAbsent(studentEmail, 0); // Include user safely into leaderboard with 0 score
        }

        // Safely increment pie-chart representation of distribution metrics!
        Map<Long, Map<String, Integer>> distributions = quizDistributions.computeIfAbsent(quizId, k -> new ConcurrentHashMap<>());
        Map<String, Integer> qDist = distributions.computeIfAbsent(questionId, k -> new ConcurrentHashMap<>());
        qDist.put(answer, qDist.getOrDefault(answer, 0) + 1);
    }

    public ResultBroadcast generateResult(Long quizId, Long questionId, String correctAnswer) {
        ResultBroadcast result = new ResultBroadcast();
        result.setQuestionId(questionId);
        result.setCorrectAnswer(correctAnswer);
        
        // Populate Answer frequency Map
        Map<Long, Map<String, Integer>> distributions = quizDistributions.getOrDefault(quizId, Collections.emptyMap());
        result.setAnswerDistribution(distributions.getOrDefault(questionId, Collections.emptyMap()));

        // Populate Leaderboard list mapping
        Map<String, Integer> scores = quizScores.getOrDefault(quizId, Collections.emptyMap());
        List<ResultBroadcast.LeaderboardEntry> leaderboard = scores.entrySet().stream()
            .map(e -> new ResultBroadcast.LeaderboardEntry(e.getKey(), e.getValue()))
            .sorted((e1, e2) -> Integer.compare(e2.getScore(), e1.getScore())) // Rank descending
            .collect(Collectors.toList());
            
        result.setLeaderboard(leaderboard);
        return result;
    }
}
