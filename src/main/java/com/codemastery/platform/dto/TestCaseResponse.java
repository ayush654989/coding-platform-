package com.codemastery.platform.dto;

import com.codemastery.platform.domain.TestCase;

public record TestCaseResponse(
        String input,
        String expectedOutput,
        boolean sample
) {
    public static TestCaseResponse from(TestCase testCase) {
        return new TestCaseResponse(testCase.getInput(), testCase.getExpectedOutput(), testCase.isSample());
    }
}
