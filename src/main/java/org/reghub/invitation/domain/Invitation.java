package org.reghub.invitation.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "invitations")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Invitation {
  private UUID organizationId;

  @Id private UUID id;

  private String token;
  private Instant validUntil;

  private Invitation(UUID id, UUID organizationId, String token, Instant validUntil) {
    this.id = id;
    this.organizationId = organizationId;
    this.token = token;
    this.validUntil = validUntil;
  }

  public static Invitation create(UUID id, UUID organizationId, String token, Instant validUntil) {
    return new Invitation(id, organizationId, token, validUntil);
  }

  public boolean isExpired() {
    return Instant.now().isAfter(this.validUntil);
  }
}
