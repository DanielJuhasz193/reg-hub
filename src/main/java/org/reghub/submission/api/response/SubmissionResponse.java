package org.reghub.submission.api.response;

import java.time.Instant;
import org.reghub.submission.domain.Submission;
import org.reghub.submission.domain.SubmissionResult;

public record SubmissionResponse(String name, SubmissionResult result, Instant submittedAt) {
  public static SubmissionResponse from(Submission submission) {
    return new SubmissionResponse(
        submission.getName(), submission.getResult(), submission.getSubmittedAt());
  }
}
