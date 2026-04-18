package org.reghub.user.api.response;

import java.util.UUID;
import org.reghub.user.domain.User;

public record UserCreateResponse(
    UUID id, String name, UUID organizationId, String username, String password) {

  public static UserCreateResponse from(User user, String username, String password) {
    return new UserCreateResponse(
        user.getId(), user.getName(), user.getOrganizationId(), username, password);
  }
}
