package org.reghub.organization.api.request;

import jakarta.validation.constraints.Size;

public record OrganizationUpdateRequest(@Size(max = 255) String name) {}
