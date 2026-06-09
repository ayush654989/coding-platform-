package com.codemastery.platform.controller;

import com.codemastery.platform.dto.StatsResponse;
import com.codemastery.platform.dto.SubmissionRequest;
import com.codemastery.platform.dto.SubmissionResponse;
import com.codemastery.platform.service.SubmissionService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping("/api/submissions")
    public SubmissionResponse submit(@Valid @RequestBody SubmissionRequest request) {
        return submissionService.submit(request);
    }

    @GetMapping("/api/submissions/recent")
    public List<SubmissionResponse> recentSubmissions() {
        return submissionService.recentSubmissions();
    }

    @GetMapping("/api/stats/overview")
    public StatsResponse overview() {
        return submissionService.overview();
    }
}
