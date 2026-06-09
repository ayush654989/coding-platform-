package com.codemastery.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record SubmissionRequest(
        @NotBlank String problemSlug,
        @NotBlank @Size(max = 80) String authorName,
        @NotBlank @Size(max = 40) String language,
        @NotBlank @Size(max = 20000) String sourceCode
) {
}
