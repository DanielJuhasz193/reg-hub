package org.reghub.auth.service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.interfaces.DecodedJWT;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.reghub.auth.domain.Session;
import org.reghub.auth.domain.UserPrincipal;
import org.reghub.config.JwtConfig;
import org.reghub.user.domain.Role;
import org.reghub.user.domain.User;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TokenService {

  private final JwtConfig jwtConfig;

  public UserPrincipal toPrincipal(DecodedJWT decoded) {
    return new UserPrincipal(
        decoded.getClaim(ClaimField.ORG_ID.getValue()).as(UUID.class),
        Optional.ofNullable(decoded.getClaim(ClaimField.USER_ID.getValue()).as(UUID.class)),
        Optional.ofNullable(decoded.getId()).map(UUID::fromString));
  }

  public Optional<DecodedJWT> decode(String token) {
    var algorithm = Algorithm.HMAC256(jwtConfig.getSecret());
    var verifier = JWT.require(algorithm).withIssuer(jwtConfig.getIssuer()).build();
    try {
      return Optional.of(verifier.verify(token));
    } catch (Exception _) {
      return Optional.empty();
    }
  }

  public String createAuthenticatedToken(User user) {
    return createToken(
        user.getOrganizationId().toString(),
        Session.AUTHENTICATED.name(),
        jwtConfig.getSessionTtlSeconds() * 1000,
        user.getId().toString(),
        user.getRole());
  }

  public String createFirstLoginToken(User user) {
    return createToken(
        user.getOrganizationId().toString(),
        Session.FIRST_LOGIN.name(),
        jwtConfig.getFirstLoginTtlSeconds() * 1000,
        user.getId().toString(),
        user.getRole());
  }

  public String createInvitationToken(UUID invitationId, UUID orgId) {
    return createToken(
        orgId.toString(),
        Session.REGISTRATION.name(),
        jwtConfig.getRegistrationTtlSeconds() * 1000,
        null,
        null,
        invitationId.toString());
  }

  private String createToken(String orgId, String session, Long ttl, String userId, Role role) {
    return createToken(orgId, session, ttl, userId, role, null);
  }

  private String createToken(
      String orgId, String session, Long ttl, String userId, Role role, String jti) {
    var algorithm = Algorithm.HMAC256(jwtConfig.getSecret());

    var builder =
        JWT.create()
            .withIssuer(jwtConfig.getIssuer())
            .withClaim(ClaimField.ORG_ID.getValue(), orgId)
            .withClaim(ClaimField.USER_ID.getValue(), userId)
            .withClaim(ClaimField.ROLE.getValue(), role == null ? null : role.name())
            .withClaim(ClaimField.SESSION.getValue(), session)
            .withIssuedAt(new Date())
            .withExpiresAt(new Date(System.currentTimeMillis() + ttl));

    if (jti != null) {
      builder = builder.withJWTId(jti);
    }

    return builder.sign(algorithm);
  }

  @AllArgsConstructor
  @Getter
  public enum ClaimField {
    ORG_ID("orgId"),
    USER_ID("userId"),
    ROLE("role"),
    SESSION("session");

    private final String value;
  }
}
