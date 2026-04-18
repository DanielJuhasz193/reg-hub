package org.reghub.user.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.reghub.auth.domain.UserPrincipal;
import org.reghub.common.PagedResponse;
import org.reghub.exception.ForbiddenException;
import org.reghub.exception.NotFoundException;
import org.reghub.user.api.request.ChangePasswordRequest;
import org.reghub.user.api.request.UserChangeRoleRequest;
import org.reghub.user.api.request.UserCreateRequest;
import org.reghub.user.api.request.UserUpdateRequest;
import org.reghub.user.api.response.UserCreateResponse;
import org.reghub.user.api.response.UserResponse;
import org.reghub.user.service.UserService;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Users", description = "User management within an organization")
@SecurityRequirement(name = "authenticated")
public class UserApi {
  private final UserService userService;

  @PostMapping(path = "/v1/users")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Create a new user (operator or admin)")
  @ApiResponse(responseCode = "201", description = "User created")
  @ApiResponse(responseCode = "403", description = "Admin role required")
  public ResponseEntity<UserCreateResponse> create(
      @RequestBody @Valid UserCreateRequest request,
      @AuthenticationPrincipal UserPrincipal principal) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(userService.create(request, principal.organizationId()));
  }

  @GetMapping(path = "/v1/users")
  @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
  @Operation(summary = "List all users in the organization (paginated)")
  public PagedResponse<UserResponse> readAll(
      @AuthenticationPrincipal UserPrincipal principal, Pageable pageable) {
    return PagedResponse.from(
        userService.findAll(principal.organizationId(), pageable), UserResponse::from);
  }

  @GetMapping(path = "/v1/users/{id}")
  @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
  @Operation(summary = "Get a user by ID")
  public UserResponse read(
      @PathVariable UUID id, @AuthenticationPrincipal UserPrincipal principal) {
    return UserResponse.from(
        userService
            .findByIdInOrg(id, principal.organizationId())
            .orElseThrow(NotFoundException::new));
  }

  @PatchMapping(path = "/v1/users/{id}")
  @PreAuthorize("hasAnyRole('ADMIN','OPERATOR')")
  @Operation(summary = "Update user")
  public UserResponse update(
      @PathVariable UUID id,
      @RequestBody @Valid UserUpdateRequest request,
      @AuthenticationPrincipal UserPrincipal principal) {
    return UserResponse.from(userService.update(id, request, principal.organizationId()));
  }

  @PatchMapping(path = "/v1/users/{id}/role")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Change user role (Admin only)")
  public UserResponse updateRole(
      @PathVariable UUID id,
      @RequestBody @Valid UserChangeRoleRequest request,
      @AuthenticationPrincipal UserPrincipal principal) {
    return UserResponse.from(
        userService.updateRole(id, request.role(), principal.organizationId()));
  }

  @DeleteMapping(path = "/v1/users/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Soft-delete a user")
  @ApiResponse(responseCode = "204", description = "User deleted")
  public ResponseEntity<Void> delete(
      @PathVariable UUID id, @AuthenticationPrincipal UserPrincipal principal) {
    userService.delete(id, principal.organizationId());
    return ResponseEntity.noContent().build();
  }

  @PostMapping(path = "/v1/users/{id}/reset-password")
  @PreAuthorize("hasRole('ADMIN')")
  @Operation(summary = "Reset a user's password and revert to PENDING status")
  public UserCreateResponse resetPassword(
      @PathVariable UUID id, @AuthenticationPrincipal UserPrincipal principal) {
    return userService.resetPassword(id, principal.organizationId());
  }

  @PostMapping(path = "/v1/users/{id}/change-password")
  @PreAuthorize("hasRole('FIRST_LOGIN')")
  @Operation(summary = "Set permanent password on first login")
  @ApiResponse(responseCode = "204", description = "Password changed, user activated")
  public ResponseEntity<Void> changePassword(
      @PathVariable UUID id,
      @RequestBody @Valid ChangePasswordRequest request,
      @AuthenticationPrincipal UserPrincipal user) {
    log.info("Changing user password");
    var userId = user.userId().orElseThrow(NotFoundException::new);
    if (!id.equals(userId)) {
      throw new ForbiddenException();
    }
    userService.changePassword(userId, request.password(), user.organizationId());
    return ResponseEntity.noContent().build();
  }
}
