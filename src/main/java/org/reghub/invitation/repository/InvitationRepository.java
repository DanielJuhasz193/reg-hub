package org.reghub.invitation.repository;

import java.util.Optional;
import java.util.UUID;
import org.reghub.invitation.domain.Invitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface InvitationRepository extends JpaRepository<Invitation, UUID> {
  Optional<Invitation> findByIdAndOrganizationId(UUID id, UUID organizationId);

  Optional<Invitation> findByOrganizationId(UUID organizationId);
}
