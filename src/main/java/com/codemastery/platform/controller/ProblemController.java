package com.codemastery.platform.controller;

import com.codemastery.platform.domain.Difficulty;
import com.codemastery.platform.dto.ProblemDetailResponse;
import com.codemastery.platform.dto.ProblemSummaryResponse;
import com.codemastery.platform.service.ProblemService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/problems")
public class ProblemController {

    private final ProblemService problemService;

    public ProblemController(ProblemService problemService) {
        this.problemService = problemService;
    }

    @GetMapping
    public List<ProblemSummaryResponse> listProblems(@RequestParam(required = false) Difficulty difficulty) {
        return problemService.listProblems(difficulty);
    }

    @GetMapping("/{slug}")
    public ProblemDetailResponse getProblem(@PathVariable String slug) {
        return problemService.getProblem(slug);
    }
}
