package com.gravityquiz.repository;

import com.gravityquiz.model.Result;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ResultRepository extends JpaRepository<Result, Long> {
    List<Result> findByAttemptQuizId(Long quizId);
}
