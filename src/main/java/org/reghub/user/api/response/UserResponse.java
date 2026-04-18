package org.reghub.user.api.response;

import java.util.UUID;
import org.reghub.user.domain.Role;
import org.reghub.user.domain.Status;
import org.reghub.user.domain.User;

public record UserResponse(
    UUID id, String name, String username, Role role, UUID organizationId, Status status) {

  public static UserResponse from(User user) {
    return new UserResponse(
        user.getId(),
        user.getName(),
        user.getUsername(),
        user.getRole(),
        user.getOrganizationId(),
        user.getStatus());
  }
}
