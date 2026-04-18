package org.reghub.auth.api.response;

import java.util.UUID;
import org.reghub.organization.domain.Organization;
import org.reghub.user.domain.Role;
import org.reghub.user.domain.User;

public record AuthResponse(
    String accessToken,
    String tokenType,
    Long expiresIn,
    boolean mustChangePassword,
    UserContext user,
    OrganizationContext org) {
  public record UserContext(UUID id, String username, String name, Role role) {
    public static UserContext from(User user) {
      return new UserContext(user.getId(), user.getUsername(), user.getName(), user.getRole());
    }
  }

  public record OrganizationContext(UUID id, String name) {
    public static OrganizationContext from(Organization organization) {
      return new OrganizationContext(organization.getId(), organization.getName());
    }
  }
}
