package org.reghub.auth.filter;

import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import lombok.extern.slf4j.Slf4j;
import org.reghub.auth.domain.Session;
import org.reghub.auth.service.TokenService;
import org.reghub.invitation.service.InvitationService;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@Slf4j
public class RegistrationTokenFilter extends SessionTokenFilter {

  private final InvitationService invitationService;

  public RegistrationTokenFilter(TokenService tokenService, InvitationService invitationService) {
    super(tokenService);
    this.invitationService = invitationService;
  }

  @Override
  protected Session session() {
    return Session.REGISTRATION;
  }

  @Override
  protected List<SimpleGrantedAuthority> authorities(DecodedJWT decoded) {
    return List.of(new SimpleGrantedAuthority("ROLE_" + Session.REGISTRATION.name()));
  }

  @Override
  protected boolean validate(Optional<DecodedJWT> decoded, HttpServletResponse response)
      throws IOException {
    if (!super.validate(decoded, response)) return false;
    var jwt = decoded.get();
    var invitationId = jwt.getId();
    var orgId = jwt.getClaim(TokenService.ClaimField.ORG_ID.getValue()).asString();
    if (invitationId == null
        || orgId == null
        || invitationService
            .findById(UUID.fromString(invitationId), UUID.fromString(orgId))
            .isEmpty()) {
      response.sendError(HttpServletResponse.SC_FORBIDDEN);
      return false;
    }
    return true;
  }
}
