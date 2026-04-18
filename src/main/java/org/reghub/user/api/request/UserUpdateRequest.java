package org.reghub.user.api.request;

import jakarta.validation.constraints.NotBlank;

public record UserUpdateRequest(@NotBlank String name) {}
