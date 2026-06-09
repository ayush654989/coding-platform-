package com.codemastery.platform.dto;

import com.codemastery.platform.domain.Difficulty;
import com.codemastery.platform.domain.Problem;
import java.util.List;
import java.util.Set;

public record ProblemDetailResponse(
        Long id,
        String slug,
        String title,
        Difficulty difficulty,
        String statement,
        String inputFormat,
        String outputFormat,
        String constraintsText,
        String starterCode,
        Set<String> tags,
        List<TestCaseResponse> sampleTestCases
) {
    public static ProblemDetailResponse from(Problem problem) {
        return new ProblemDetailResponse(
                problem.getId(),
                problem.getSlug(),
                problem.getTitle(),
                problem.getDifficulty(),
                problem.getStatement(),
                problem.getInputFormat(),
                problem.getOutputFormat(),
                problem.getConstraintsText(),
                problem.getStarterCode(),
                problem.getTags(),
                problem.getTestCases().stream()
                        .filter(testCase -> testCase.isSample())
                        .map(TestCaseResponse::from)
                        .toList()
        );
    }
}
