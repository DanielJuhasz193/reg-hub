package org.reghub.auth.filter;

import com.auth0.jwt.interfaces.DecodedJWT;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.reghub.auth.domain.Session;
import org.reghub.auth.service.TokenService;
import org.reghub.user.domain.Role;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@Slf4j
public class AuthenticatedTokenFilter extends SessionTokenFilter {

  public AuthenticatedTokenFilter(TokenService tokenService) {
    super(tokenService);
  }

  @Override
  protected Session session() {
    return Session.AUTHENTICATED;
  }

  @Override
  protected List<SimpleGrantedAuthority> authorities(DecodedJWT decoded) {
    return List.of(
        new SimpleGrantedAuthority(
            "ROLE_"
                + decoded
                    .getClaims()
                    .get(TokenService.ClaimField.ROLE.getValue())
                    .as(Role.class)
                    .name()));
  }
}
