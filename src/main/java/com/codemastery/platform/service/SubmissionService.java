package com.codemastery.platform.service;

import com.codemastery.platform.domain.Problem;
import com.codemastery.platform.domain.Submission;
import com.codemastery.platform.domain.SubmissionStatus;
import com.codemastery.platform.dto.StatsResponse;
import com.codemastery.platform.dto.SubmissionRequest;
import com.codemastery.platform.dto.SubmissionResponse;
import com.codemastery.platform.repository.ProblemRepository;
import com.codemastery.platform.repository.SubmissionRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SubmissionService {

    private final ProblemService problemService;
    private final ProblemRepository problemRepository;
    private final SubmissionRepository submissionRepository;
    private final JudgeService judgeService;

    public SubmissionService(ProblemService problemService, ProblemRepository problemRepository,
            SubmissionRepository submissionRepository, JudgeService judgeService) {
        this.problemService = problemService;
        this.problemRepository = problemRepository;
        this.submissionRepository = submissionRepository;
        this.judgeService = judgeService;
    }

    @Transactional
    public SubmissionResponse submit(SubmissionRequest request) {
        Problem problem = problemService.findBySlug(request.problemSlug());
        JudgeResult result = judgeService.judge(problem, request.language(), request.sourceCode());
        Submission submission = new Submission(
                problem,
                request.authorName(),
                request.language(),
                request.sourceCode(),
                result.status(),
                result.passedTests(),
                result.totalTests(),
                result.runtimeMs(),
                result.memoryKb(),
                result.errorMessage()
        );
        return SubmissionResponse.from(submissionRepository.save(submission));
    }

    public List<SubmissionResponse> recentSubmissions() {
        return submissionRepository.findTop10ByOrderBySubmittedAtDesc().stream()
                .map(SubmissionResponse::from)
                .toList();
    }

    public StatsResponse overview() {
        long totalSubmissions = submissionRepository.count();
        long accepted = submissionRepository.countByStatus(SubmissionStatus.ACCEPTED);
        double acceptanceRate = totalSubmissions == 0 ? 0 : (accepted * 100.0) / totalSubmissions;
        return new StatsResponse(problemRepository.count(), totalSubmissions, accepted, acceptanceRate);
    }
}
