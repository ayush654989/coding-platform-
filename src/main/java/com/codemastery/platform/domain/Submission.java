package com.codemastery.platform.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "submissions")
public class Submission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "problem_id")
    private Problem problem;

    @Column(nullable = false)
    private String authorName;

    @Column(nullable = false)
    private String language;

    @Column(nullable = false, length = 20000)
    private String sourceCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SubmissionStatus status;

    @Column(nullable = false)
    private int passedTests;

    @Column(nullable = false)
    private int totalTests;

    @Column(nullable = false)
    private int runtimeMs;

    @Column(nullable = false)
    private int memoryKb;

    @Column(length = 2000)
    private String errorMessage;

    @Column(nullable = false)
    private Instant submittedAt;

    public Submission() {
    }

    public Submission(Problem problem, String authorName, String language, String sourceCode,
            SubmissionStatus status, int passedTests, int totalTests, int runtimeMs, int memoryKb,
            String errorMessage) {
        this.problem = problem;
        this.authorName = authorName;
        this.language = language;
        this.sourceCode = sourceCode;
        this.status = status;
        this.passedTests = passedTests;
        this.totalTests = totalTests;
        this.runtimeMs = runtimeMs;
        this.memoryKb = memoryKb;
        this.errorMessage = errorMessage;
        this.submittedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Problem getProblem() {
        return problem;
    }

    public String getAuthorName() {
        return authorName;
    }

    public String getLanguage() {
        return language;
    }

    public String getSourceCode() {
        return sourceCode;
    }

    public SubmissionStatus getStatus() {
        return status;
    }

    public int getPassedTests() {
        return passedTests;
    }

    public int getTotalTests() {
        return totalTests;
    }

    public int getRuntimeMs() {
        return runtimeMs;
    }

    public int getMemoryKb() {
        return memoryKb;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }
}
