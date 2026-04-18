package org.reghub.submission.service;

import io.micrometer.tracing.annotation.NewSpan;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.reghub.common.PagedResponse;
import org.reghub.exception.NotFoundException;
import org.reghub.invitation.service.InvitationService;
import org.reghub.submission.api.request.SubmissionRequest;
import org.reghub.submission.api.response.SubmissionResponse;
import org.reghub.submission.domain.Submission;
import org.reghub.submission.domain.SubmissionResult;
import org.reghub.submission.repository.SubmissionRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SubmissionService {

  private final InvitationService invitationService;
  private final SubmissionRepository submissionRepository;

  @NewSpan("submission.create")
  @Transactional
  public void register(SubmissionRequest request, UUID orgId, UUID invitationId) {
    var invitation =
        invitationService.findById(invitationId, orgId).orElseThrow(NotFoundException::new);

    if (invitation.isExpired()) throw new NotFoundException();

    // Send submission

    submissionRepository.save(
        Submission.create(
            orgId,
            invitationId,
            request.firstName(),
            request.lastName(),
            SubmissionResult.SUCCESS));
  }

  public PagedResponse<SubmissionResponse> getSubmissions(UUID orgId, Pageable pageable) {
    return PagedResponse.from(
        submissionRepository.findByOrganizationId(orgId, pageable), SubmissionResponse::from);
  }
}
