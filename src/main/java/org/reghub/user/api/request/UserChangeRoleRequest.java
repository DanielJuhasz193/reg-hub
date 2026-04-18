package org.reghub.user.api.request;

import jakarta.validation.constraints.NotNull;
import org.reghub.user.domain.Role;

public record UserChangeRoleRequest(@NotNull Role role) {}
