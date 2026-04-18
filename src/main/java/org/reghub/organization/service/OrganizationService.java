package org.reghub.organization.service;

import io.micrometer.tracing.annotation.NewSpan;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.reghub.exception.ConflictException;
import org.reghub.exception.NotFoundException;
import org.reghub.organization.api.request.OrganizationCreateRequest;
import org.reghub.organization.api.request.OrganizationUpdateRequest;
import org.reghub.organization.api.response.OrganizationCreateResponse;
import org.reghub.organization.domain.Organization;
import org.reghub.organization.repository.OrganizationRepository;
import org.reghub.user.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrganizationService {

  private final OrganizationRepository repository;
  private final UserService userService;

  @NewSpan("organization.create")
  @Transactional
  public OrganizationCreateResponse create(OrganizationCreateRequest request) {
    if (repository.existsByName(request.name())) {
      throw new ConflictException("Organization name already taken");
    }
    var org = Organization.register(request.name());
    org = repository.save(org);
    var user =
        userService.createAdmin(
            request.organizationAdmin().name(),
            request.organizationAdmin().password(),
            org.getId());
    return OrganizationCreateResponse.from(org, user.getUsername());
  }

  public Optional<Organization> findById(UUID id) {
    return repository.findById(id);
  }

  @Transactional
  public Organization update(UUID id, OrganizationUpdateRequest request, UUID callerOrgId) {
    if (!id.equals(callerOrgId)) {
      throw new NotFoundException();
    }
    var org = repository.findById(id).orElseThrow(NotFoundException::new);

    if (request.name() != null) {
      if (repository.existsByName(request.name())) {
        throw new ConflictException("Organization name already taken");
      }
      org.updateName(request.name());
    }

    return org;
  }
}
