package org.reghub.auth.service;

import lombok.RequiredArgsConstructor;
import org.reghub.auth.api.request.LoginRequest;
import org.reghub.auth.api.response.AuthResponse;
import org.reghub.config.JwtConfig;
import org.reghub.organization.service.OrganizationService;
import org.reghub.user.service.UserDetailsAdapter;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthenticationService {

  private final AuthenticationManager authManager;
  private final TokenService tokenService;
  private final OrganizationService organizationService;
  private final JwtConfig jwtConfig;

  public AuthResponse authenticate(LoginRequest request) {
    var auth =
        authManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.username(), request.password()));

    var user = ((UserDetailsAdapter) auth.getPrincipal()).user();

    var org = organizationService.findById(user.getOrganizationId()).orElseThrow();
    var token =
        user.isPending()
            ? tokenService.createFirstLoginToken(user)
            : tokenService.createAuthenticatedToken(user);

    return new AuthResponse(
        token,
        "Bearer",
        user.isPending() ? jwtConfig.getFirstLoginTtlSeconds() : jwtConfig.getSessionTtlSeconds(),
        user.isPending(),
        AuthResponse.UserContext.from(user),
        AuthResponse.OrganizationContext.from(org));
  }
}
