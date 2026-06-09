package com.codemastery.platform.dto;

import com.codemastery.platform.domain.Difficulty;
import com.codemastery.platform.domain.Problem;
import java.util.Set;

public record ProblemSummaryResponse(
        Long id,
        String slug,
        String title,
        Difficulty difficulty,
        Set<String> tags,
        int totalTestCases
) {
    public static ProblemSummaryResponse from(Problem problem) {
        return new ProblemSummaryResponse(
                problem.getId(),
                problem.getSlug(),
                problem.getTitle(),
                problem.getDifficulty(),
                problem.getTags(),
                problem.getTestCases().size()
        );
    }
}
