package org.reghub.organization.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.reghub.auth.domain.UserPrincipal;
import org.reghub.exception.NotFoundException;
import org.reghub.organization.api.request.OrganizationCreateRequest;
import org.reghub.organization.api.request.OrganizationUpdateRequest;
import org.reghub.organization.api.response.OrganizationCreateResponse;
import org.reghub.organization.api.response.OrganizationResponse;
import org.reghub.organization.service.OrganizationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "Organizations", description = "Organization registration and management")
public class OrganizationApi {

  private final OrganizationService organizationService;

  @PostMapping(path = "/v1/organizations")
  @Operation(summary = "Register a new organization with an admin user")
  @ApiResponse(responseCode = "201", description = "Organization created")
  @ApiResponse(responseCode = "409", description = "Organization name already taken")
  public ResponseEntity<OrganizationCreateResponse> create(
      @RequestBody @Valid OrganizationCreateRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(organizationService.create(request));
  }

  @GetMapping(path = "/v1/organizations/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @SecurityRequirement(name = "authenticated")
  @Operation(summary = "Get organization details")
  @ApiResponse(responseCode = "404", description = "Organization not found or not owned by caller")
  public OrganizationResponse read(
      @PathVariable UUID id, @AuthenticationPrincipal UserPrincipal user) {
    if (!id.equals(user.organizationId())) {
      throw new NotFoundException();
    }
    return OrganizationResponse.from(
        organizationService.findById(id).orElseThrow(NotFoundException::new));
  }

  @PatchMapping(path = "/v1/organizations/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @SecurityRequirement(name = "authenticated")
  @Operation(summary = "Update organization name")
  @ApiResponse(responseCode = "409", description = "Organization name already taken")
  public OrganizationResponse update(
      @PathVariable UUID id,
      @RequestBody @Valid OrganizationUpdateRequest request,
      @AuthenticationPrincipal UserPrincipal user) {
    return OrganizationResponse.from(
        organizationService.update(id, request, user.organizationId()));
  }
}
