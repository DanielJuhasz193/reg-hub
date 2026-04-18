package org.reghub.user.api.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.reghub.user.domain.Role;

public record UserCreateRequest(@NotBlank String name, @NotNull Role role) {}
