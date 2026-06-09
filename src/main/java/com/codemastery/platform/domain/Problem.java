package com.codemastery.platform.domain;

import jakarta.persistence.CascadeType;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "problems")
public class Problem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String slug;

    @Column(nullable = false)
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Difficulty difficulty;

    @Column(nullable = false, length = 5000)
    private String statement;

    @Column(nullable = false, length = 2000)
    private String inputFormat;

    @Column(nullable = false, length = 2000)
    private String outputFormat;

    @Column(nullable = false, length = 2000)
    private String constraintsText;

    @Column(nullable = false, length = 4000)
    private String starterCode;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "problem_tags", joinColumns = @JoinColumn(name = "problem_id"))
    @Column(name = "tag", nullable = false)
    private Set<String> tags = new LinkedHashSet<>();

    @OneToMany(mappedBy = "problem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<TestCase> testCases = new ArrayList<>();

    public Problem() {
    }

    public Problem(String slug, String title, Difficulty difficulty, String statement, String inputFormat,
            String outputFormat, String constraintsText, String starterCode, Set<String> tags) {
        this.slug = slug;
        this.title = title;
        this.difficulty = difficulty;
        this.statement = statement;
        this.inputFormat = inputFormat;
        this.outputFormat = outputFormat;
        this.constraintsText = constraintsText;
        this.starterCode = starterCode;
        this.tags = tags;
    }

    public void addTestCase(String input, String expectedOutput, boolean sample) {
        TestCase testCase = new TestCase(this, input, expectedOutput, sample);
        this.testCases.add(testCase);
    }

    public Long getId() {
        return id;
    }

    public String getSlug() {
        return slug;
    }

    public String getTitle() {
        return title;
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    public String getStatement() {
        return statement;
    }

    public String getInputFormat() {
        return inputFormat;
    }

    public String getOutputFormat() {
        return outputFormat;
    }

    public String getConstraintsText() {
        return constraintsText;
    }

    public String getStarterCode() {
        return starterCode;
    }

    public Set<String> getTags() {
        return tags;
    }

    public List<TestCase> getTestCases() {
        return testCases;
    }
}
