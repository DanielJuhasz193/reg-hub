package org.reghub.auth.filter;

import com.auth0.jwt.interfaces.DecodedJWT;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.reghub.auth.domain.Session;
import org.reghub.auth.service.TokenService;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

@Slf4j
public class FirstLoginTokenFilter extends SessionTokenFilter {

  public FirstLoginTokenFilter(TokenService tokenService) {
    super(tokenService);
  }

  @Override
  protected Session session() {
    return Session.FIRST_LOGIN;
  }

  @Override
  protected List<SimpleGrantedAuthority> authorities(DecodedJWT decoded) {
    return List.of(new SimpleGrantedAuthority("ROLE_" + Session.FIRST_LOGIN.name()));
  }
}
