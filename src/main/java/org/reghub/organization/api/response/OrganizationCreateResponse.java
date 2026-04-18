package org.reghub.organization.api.response;

import java.util.UUID;
import org.reghub.organization.domain.Organization;

public record OrganizationCreateResponse(UUID id, String name, String username) {
  public static OrganizationCreateResponse from(Organization org, String username) {
    return new OrganizationCreateResponse(org.getId(), org.getName(), username);
  }
}
