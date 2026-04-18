package org.reghub.auth.domain;

import java.util.Optional;
import java.util.UUID;

public record UserPrincipal(
    UUID organizationId, Optional<UUID> userId, Optional<UUID> invitationId) {}
