package org.reghub.auth.filter;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import jakarta.servlet.FilterChain;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.Instant;
import java.util.Date;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reghub.auth.service.TokenService;
import org.reghub.config.JwtConfig;
import org.reghub.invitation.domain.Invitation;
import org.reghub.invitation.service.InvitationService;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class RegistrationTokenFilterTest {

  private static final String SECRET = "test-secret-for-unit-tests-long-enough-for-hmac256";
  private static final String ISSUER = "reghub";

  @Mock private HttpServletRequest request;
  @Mock private HttpServletResponse response;
  @Mock private FilterChain filterChain;
  @Mock private InvitationService invitationService;

  private RegistrationTokenFilter filter;

  @BeforeEach
  void setUp() {
    var config = new JwtConfig();
    config.setSecret(SECRET);
    config.setSessionTtlSeconds(900L);
    config.setFirstLoginTtlSeconds(300L);
    config.setRegistrationTtlSeconds(90000L);
    filter = new RegistrationTokenFilter(new TokenService(config), invitationService);
    SecurityContextHolder.clearContext();
  }

  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void doFilter_withValidTokenAndExistingInvitation_setsSecurityContextWithRegistrationRole()
      throws Exception {
    var orgId = UUID.randomUUID();
    var invitationId = UUID.randomUUID();
    var invitation =
        Invitation.create(invitationId, orgId, "token", Instant.now().plusSeconds(3600));

    when(request.getHeader("Authorization"))
        .thenReturn("Bearer " + buildToken(orgId, invitationId));
    when(invitationService.findById(invitationId, orgId)).thenReturn(Optional.of(invitation));

    filter.doFilterInternal(request, response, filterChain);

    var auth = SecurityContextHolder.getContext().getAuthentication();
    assertNotNull(auth);
    assertTrue(
        auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_REGISTRATION")));
    verify(filterChain).doFilter(request, response);
    verifyNoInteractions(response);
  }

  @Test
  void doFilter_withNoAuthorizationHeader_passesChainWithoutSettingAuth() throws Exception {
    when(request.getHeader("Authorization")).thenReturn(null);

    filter.doFilterInternal(request, response, filterChain);

    assertNull(SecurityContextHolder.getContext().getAuthentication());
    verify(filterChain).doFilter(request, response);
  }

  @Test
  void doFilter_withRevokedInvitation_sends403AndSkipsFilterChain() throws Exception {
    var orgId = UUID.randomUUID();
    var invitationId = UUID.randomUUID();

    when(request.getHeader("Authorization"))
        .thenReturn("Bearer " + buildToken(orgId, invitationId));
    when(invitationService.findById(invitationId, orgId)).thenReturn(Optional.empty());

    filter.doFilterInternal(request, response, filterChain);

    verify(response).sendError(HttpServletResponse.SC_FORBIDDEN);
    verifyNoInteractions(filterChain);
  }

  @Test
  void doFilter_withExpiredToken_sends403AndSkipsFilterChain() throws Exception {
    when(request.getHeader("Authorization")).thenReturn("Bearer " + buildExpiredToken());

    filter.doFilterInternal(request, response, filterChain);

    verify(response).sendError(HttpServletResponse.SC_FORBIDDEN);
    verifyNoInteractions(filterChain);
  }

  @Test
  void doFilter_withInvalidToken_sends403AndSkipsFilterChain() throws Exception {
    when(request.getHeader("Authorization")).thenReturn("Bearer not.a.valid.jwt");

    filter.doFilterInternal(request, response, filterChain);

    verify(response).sendError(HttpServletResponse.SC_FORBIDDEN);
    verifyNoInteractions(filterChain);
  }

  private String buildToken(UUID orgId, UUID invitationId) {
    return JWT.create()
        .withIssuer(ISSUER)
        .withClaim("orgId", orgId.toString())
        .withClaim("session", "REGISTRATION")
        .withJWTId(invitationId.toString())
        .withIssuedAt(new Date())
        .withExpiresAt(new Date(System.currentTimeMillis() + 90_000_000))
        .sign(Algorithm.HMAC256(SECRET));
  }

  private String buildExpiredToken() {
    return JWT.create()
        .withIssuer(ISSUER)
        .withClaim("orgId", UUID.randomUUID().toString())
        .withClaim("session", "REGISTRATION")
        .withJWTId(UUID.randomUUID().toString())
        .withIssuedAt(new Date(System.currentTimeMillis() - 120_000))
        .withExpiresAt(new Date(System.currentTimeMillis() - 60_000))
        .sign(Algorithm.HMAC256(SECRET));
  }
}
