package com.codemastery.platform.repository;

import com.codemastery.platform.domain.Submission;
import com.codemastery.platform.domain.SubmissionStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubmissionRepository extends JpaRepository<Submission, Long> {

    List<Submission> findTop10ByOrderBySubmittedAtDesc();

    long countByStatus(SubmissionStatus status);
}
