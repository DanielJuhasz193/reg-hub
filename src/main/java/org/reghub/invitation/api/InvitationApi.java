package org.reghub.invitation.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.reghub.auth.domain.UserPrincipal;
import org.reghub.exception.NotFoundException;
import org.reghub.invitation.api.response.InvitationResponse;
import org.reghub.invitation.service.InvitationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('OPERATOR','ADMIN')")
@Tag(name = "Invitations", description = "Registration invitation management")
@SecurityRequirement(name = "authenticated")
public class InvitationApi {
  private final InvitationService invitationService;

  @PostMapping(path = "/v1/invitations")
  @Operation(summary = "Create a new registration invitation")
  @ApiResponse(responseCode = "403", description = "Insufficient permissions")
  public ResponseEntity<InvitationResponse> create(@AuthenticationPrincipal UserPrincipal user) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(InvitationResponse.from(invitationService.create(user.organizationId())));
  }

  @GetMapping(path = "/v1/invitations")
  @Operation(summary = "Get the active invitation for the organization")
  @ApiResponse(responseCode = "404", description = "No active invitation found")
  public ResponseEntity<InvitationResponse> readForOrg(
      @AuthenticationPrincipal UserPrincipal user) {
    return invitationService
        .findByOrganizationId(user.organizationId())
        .map(invitation -> ResponseEntity.ok(InvitationResponse.from(invitation)))
        .orElse(ResponseEntity.notFound().build());
  }

  @GetMapping(path = "/v1/invitations/{id}")
  @Operation(summary = "Get invitation by ID")
  @ApiResponse(responseCode = "404", description = "Invitation not found")
  public InvitationResponse read(
      @PathVariable UUID id, @AuthenticationPrincipal UserPrincipal user) {
    return InvitationResponse.from(
        invitationService.findById(id, user.organizationId()).orElseThrow(NotFoundException::new));
  }

  @DeleteMapping(path = "/v1/invitations/{id}")
  @Operation(summary = "Revoke (delete) an invitation")
  @ApiResponse(responseCode = "204", description = "Invitation revoked")
  @ApiResponse(responseCode = "404", description = "Invitation not found")
  public ResponseEntity<Void> delete(
      @PathVariable UUID id, @AuthenticationPrincipal UserPrincipal user) {
    invitationService.deleteById(id, user.organizationId());
    return ResponseEntity.noContent().build();
  }
}
