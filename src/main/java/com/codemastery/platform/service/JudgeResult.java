package com.codemastery.platform.service;

import com.codemastery.platform.domain.SubmissionStatus;

public record JudgeResult(
        SubmissionStatus status,
        int passedTests,
        int totalTests,
        int runtimeMs,
        int memoryKb,
        String errorMessage
) {
}
