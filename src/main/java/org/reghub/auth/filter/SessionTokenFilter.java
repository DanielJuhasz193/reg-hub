package org.reghub.auth.filter;

import com.auth0.jwt.interfaces.DecodedJWT;
import jakarta.annotation.Nonnull;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import org.reghub.auth.domain.Session;
import org.reghub.auth.service.TokenService;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

public abstract class SessionTokenFilter extends OncePerRequestFilter {

  protected final TokenService tokenService;

  protected SessionTokenFilter(TokenService tokenService) {
    this.tokenService = tokenService;
  }

  @Override
  protected final void doFilterInternal(
      HttpServletRequest request,
      @Nonnull HttpServletResponse response,
      @Nonnull FilterChain filterChain)
      throws ServletException, IOException {
    var authHeader = request.getHeader("Authorization");

    if (authHeader != null && authHeader.startsWith("Bearer ")) {
      var decoded = tokenService.decode(authHeader.substring(7));

      if (!validate(decoded, response)) return;

      decoded.ifPresent(
          jwt -> {
            if (session()
                .name()
                .equals(
                    jwt.getClaims().get(TokenService.ClaimField.SESSION.getValue()).asString())) {
              SecurityContextHolder.getContext()
                  .setAuthentication(
                      new UsernamePasswordAuthenticationToken(
                          tokenService.toPrincipal(jwt), null, authorities(jwt)));
            }
          });
    }

    filterChain.doFilter(request, response);
  }

  protected boolean validate(Optional<DecodedJWT> decoded, HttpServletResponse response)
      throws IOException {
    if (decoded.isEmpty()) {
      response.sendError(HttpServletResponse.SC_FORBIDDEN);
      return false;
    }
    return true;
  }

  protected abstract Session session();

  protected abstract List<SimpleGrantedAuthority> authorities(DecodedJWT decoded);
}
