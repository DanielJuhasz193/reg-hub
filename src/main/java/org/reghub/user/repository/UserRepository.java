package org.reghub.user.repository;

import java.util.Optional;
import java.util.UUID;
import org.reghub.user.domain.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

  Optional<User> findByUsername(String username);

  boolean existsByUsername(String username);

  Page<User> findAllByOrganizationId(UUID organizationId, Pageable pageable);

  Optional<User> findByIdAndOrganizationId(UUID id, UUID organizationId);
}
