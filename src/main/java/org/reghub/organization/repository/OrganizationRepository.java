package org.reghub.organization.repository;

import java.util.UUID;
import org.reghub.organization.domain.Organization;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, UUID> {
  boolean existsByName(String name);
}
