package org.reghub.component;

import java.util.UUID;

public record TestContext(UUID orgId, TestUser operator, TestUser admin) {
  public record TestUser(String username, String password, UUID userId) {}
}
