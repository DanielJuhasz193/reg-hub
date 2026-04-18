package org.reghub.organization.api.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record OrganizationCreateRequest(
    @NotBlank @Size(max = 255) String name, @NotNull @Valid OrganizationAdmin organizationAdmin) {
  public record OrganizationAdmin(
      @NotBlank @Size(min = 8) String password, @NotBlank String name) {}
}
