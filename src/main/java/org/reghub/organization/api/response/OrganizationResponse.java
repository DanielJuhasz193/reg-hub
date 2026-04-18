package org.reghub.organization.api.response;

import java.util.UUID;
import org.reghub.organization.domain.Organization;

public record OrganizationResponse(UUID id, String name) {
  public static OrganizationResponse from(Organization org) {
    return new OrganizationResponse(org.getId(), org.getName());
  }
}
