package com.gravityquiz.repository;

import com.gravityquiz.model.Attempt;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AttemptRepository extends JpaRepository<Attempt, Long> {
    List<Attempt> findByUserId(Long userId);
    List<Attempt> findByQuizId(Long quizId);
    Optional<Attempt> findTopByUserIdAndQuizIdOrderByStartTimeDesc(Long userId, Long quizId);
}
