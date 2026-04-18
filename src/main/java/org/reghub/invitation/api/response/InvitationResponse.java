package org.reghub.invitation.api.response;

import java.util.UUID;
import org.reghub.invitation.domain.Invitation;

public record InvitationResponse(UUID id, String token, String validUntil) {

  public static InvitationResponse from(Invitation invitation) {
    return new InvitationResponse(
        invitation.getId(), invitation.getToken(), invitation.getValidUntil().toString());
  }
}
