package com.codemastery.platform.dto;

import com.codemastery.platform.domain.Submission;
import com.codemastery.platform.domain.SubmissionStatus;
import java.time.Instant;

public record SubmissionResponse(
        Long id,
        String problemSlug,
        String problemTitle,
        String authorName,
        String language,
        SubmissionStatus status,
        int passedTests,
        int totalTests,
        int runtimeMs,
        int memoryKb,
        String errorMessage,
        Instant submittedAt
) {
    public static SubmissionResponse from(Submission submission) {
        return new SubmissionResponse(
                submission.getId(),
                submission.getProblem().getSlug(),
                submission.getProblem().getTitle(),
                submission.getAuthorName(),
                submission.getLanguage(),
                submission.getStatus(),
                submission.getPassedTests(),
                submission.getTotalTests(),
                submission.getRuntimeMs(),
                submission.getMemoryKb(),
                submission.getErrorMessage(),
                submission.getSubmittedAt()
        );
    }
}
