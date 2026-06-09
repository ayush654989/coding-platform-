package com.codemastery.platform.repository;

import com.codemastery.platform.domain.Difficulty;
import com.codemastery.platform.domain.Problem;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProblemRepository extends JpaRepository<Problem, Long> {

    Optional<Problem> findBySlug(String slug);

    List<Problem> findByDifficulty(Difficulty difficulty);
}
