package org.reghub.submission.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.reghub.auth.domain.UserPrincipal;
import org.reghub.common.PagedResponse;
import org.reghub.submission.api.request.SubmissionRequest;
import org.reghub.submission.api.response.SubmissionResponse;
import org.reghub.submission.service.SubmissionService;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Submissions", description = "Athlete registration and submission management")
public class SubmissionApi {

  public static final String REGISTER_PATH = "/v1/register";
  public static final String SUBMISSIONS_PATH = "/v1/submissions";

  private final SubmissionService submissionService;

  @PostMapping(path = REGISTER_PATH)
  @PreAuthorize("hasRole('REGISTRATION')")
  @Operation(summary = "Submit athlete registration using an invitation token")
  @ApiResponse(responseCode = "403", description = "Invalid or expired invitation token")
  @ApiResponse(responseCode = "400", description = "Validation error")
  public void register(
      @RequestBody @Valid SubmissionRequest request,
      @AuthenticationPrincipal UserPrincipal principal) {
    var invitationId =
        principal
            .invitationId()
            .orElseThrow(() -> new IllegalStateException("No invitation ID in token"));
    submissionService.register(request, principal.organizationId(), invitationId);
  }

  @GetMapping(path = SUBMISSIONS_PATH)
  @PreAuthorize("hasAnyRole('ADMIN', 'OPERATOR')")
  @SecurityRequirement(name = "authenticated")
  @Operation(summary = "List all registration submissions for the organization")
  public PagedResponse<SubmissionResponse> submissions(
      @AuthenticationPrincipal UserPrincipal principal, Pageable pageable) {
    return submissionService.getSubmissions(principal.organizationId(), pageable);
  }
}
