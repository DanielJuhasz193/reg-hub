package org.reghub.invitation.service;

import io.micrometer.tracing.annotation.NewSpan;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.reghub.auth.service.TokenService;
import org.reghub.config.JwtConfig;
import org.reghub.exception.ConflictException;
import org.reghub.exception.NotFoundException;
import org.reghub.invitation.domain.Invitation;
import org.reghub.invitation.repository.InvitationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class InvitationService {

  private final InvitationRepository repository;
  private final TokenService tokenService;
  private final JwtConfig jwtConfig;

  @NewSpan("invitation.create")
  @Transactional
  public Invitation create(UUID orgId) {
    if (repository.findByOrganizationId(orgId).isPresent()) {
      throw new ConflictException("An invitation already exists for this organization");
    }
    var invitationId = UUID.randomUUID();
    var token = tokenService.createInvitationToken(invitationId, orgId);
    var validUntil = Instant.now().plusSeconds(jwtConfig.getRegistrationTtlSeconds());
    var invitation = Invitation.create(invitationId, orgId, token, validUntil);
    return repository.save(invitation);
  }

  public Optional<Invitation> findById(UUID id, UUID orgId) {
    return repository.findByIdAndOrganizationId(id, orgId);
  }

  public Optional<Invitation> findByOrganizationId(UUID orgId) {
    return repository.findByOrganizationId(orgId);
  }

  @Transactional
  public void deleteById(UUID id, UUID orgId) {
    repository.findByIdAndOrganizationId(id, orgId).orElseThrow(NotFoundException::new);
    repository.deleteById(id);
  }
}
