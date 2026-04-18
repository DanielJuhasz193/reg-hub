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
import java.util.Date;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.reghub.auth.service.TokenService;
import org.reghub.config.JwtConfig;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class AuthenticatedTokenFilterTest {

  private static final String SECRET = "test-secret-for-unit-tests-long-enough-for-hmac256";
  private static final String ISSUER = "reghub";

  @Mock private HttpServletRequest request;
  @Mock private HttpServletResponse response;
  @Mock private FilterChain filterChain;

  private AuthenticatedTokenFilter filter;

  @BeforeEach
  void setUp() {
    var config = new JwtConfig();
    config.setSecret(SECRET);
    config.setSessionTtlSeconds(900L);
    config.setFirstLoginTtlSeconds(300L);
    config.setRegistrationTtlSeconds(90000L);
    filter = new AuthenticatedTokenFilter(new TokenService(config));
    SecurityContextHolder.clearContext();
  }

  @AfterEach
  void tearDown() {
    SecurityContextHolder.clearContext();
  }

  @Test
  void doFilter_withValidAuthenticatedToken_setsSecurityContextWithRole() throws Exception {
    var token = buildToken(UUID.randomUUID(), UUID.randomUUID(), "ADMIN", "AUTHENTICATED");
    when(request.getHeader("Authorization")).thenReturn("Bearer " + token);

    filter.doFilterInternal(request, response, filterChain);

    var auth = SecurityContextHolder.getContext().getAuthentication();
    assertNotNull(auth);
    assertTrue(auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    verify(filterChain).doFilter(request, response);
    verifyNoInteractions(response);
  }

  @Test
  void doFilter_withOperatorToken_setsSecurityContextWithOperatorRole() throws Exception {
    var token = buildToken(UUID.randomUUID(), UUID.randomUUID(), "OPERATOR", "AUTHENTICATED");
    when(request.getHeader("Authorization")).thenReturn("Bearer " + token);

    filter.doFilterInternal(request, response, filterChain);

    var auth = SecurityContextHolder.getContext().getAuthentication();
    assertNotNull(auth);
    assertTrue(
        auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_OPERATOR")));
    verify(filterChain).doFilter(request, response);
  }

  @Test
  void doFilter_withNoAuthorizationHeader_passesChainWithoutSettingAuth() throws Exception {
    when(request.getHeader("Authorization")).thenReturn(null);

    filter.doFilterInternal(request, response, filterChain);

    assertNull(SecurityContextHolder.getContext().getAuthentication());
    verify(filterChain).doFilter(request, response);
  }

  @Test
  void doFilter_withInvalidToken_sends403AndSkipsFilterChain() throws Exception {
    when(request.getHeader("Authorization")).thenReturn("Bearer not.a.valid.jwt");

    filter.doFilterInternal(request, response, filterChain);

    verify(response).sendError(HttpServletResponse.SC_FORBIDDEN);
    verifyNoInteractions(filterChain);
  }

  @Test
  void doFilter_withFirstLoginSessionToken_passesChainWithoutSettingAuth() throws Exception {
    var token = buildToken(UUID.randomUUID(), UUID.randomUUID(), "OPERATOR", "FIRST_LOGIN");
    when(request.getHeader("Authorization")).thenReturn("Bearer " + token);

    filter.doFilterInternal(request, response, filterChain);

    assertNull(SecurityContextHolder.getContext().getAuthentication());
    verify(filterChain).doFilter(request, response);
    verifyNoInteractions(response);
  }

  private String buildToken(UUID orgId, UUID userId, String role, String session) {
    return JWT.create()
        .withIssuer(ISSUER)
        .withClaim("orgId", orgId.toString())
        .withClaim("userId", userId.toString())
        .withClaim("role", role)
        .withClaim("session", session)
        .withIssuedAt(new Date())
        .withExpiresAt(new Date(System.currentTimeMillis() + 900_000))
        .sign(Algorithm.HMAC256(SECRET));
  }
}
