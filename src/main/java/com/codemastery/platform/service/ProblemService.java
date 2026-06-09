package com.codemastery.platform.service;

import com.codemastery.platform.domain.Difficulty;
import com.codemastery.platform.domain.Problem;
import com.codemastery.platform.dto.ProblemDetailResponse;
import com.codemastery.platform.dto.ProblemSummaryResponse;
import com.codemastery.platform.exception.ResourceNotFoundException;
import com.codemastery.platform.repository.ProblemRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProblemService {

    private final ProblemRepository problemRepository;

    public ProblemService(ProblemRepository problemRepository) {
        this.problemRepository = problemRepository;
    }

    @Transactional(readOnly = true)
    public List<ProblemSummaryResponse> listProblems(Difficulty difficulty) {
        List<Problem> problems = difficulty == null
                ? problemRepository.findAll()
                : problemRepository.findByDifficulty(difficulty);
        return problems.stream().map(ProblemSummaryResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProblemDetailResponse getProblem(String slug) {
        return ProblemDetailResponse.from(findBySlug(slug));
    }

    @Transactional(readOnly = true)
    public Problem findBySlug(String slug) {
        return problemRepository.findBySlug(slug)
                .orElseThrow(() -> new ResourceNotFoundException("Problem not found: " + slug));
    }
}
