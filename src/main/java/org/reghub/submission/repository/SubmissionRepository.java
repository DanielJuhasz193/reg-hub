package org.reghub.submission.repository;

import java.util.UUID;
import org.reghub.submission.domain.Submission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubmissionRepository extends JpaRepository<Submission, UUID> {

  Page<Submission> findByOrganizationId(UUID organizationId, Pageable pageable);
}
