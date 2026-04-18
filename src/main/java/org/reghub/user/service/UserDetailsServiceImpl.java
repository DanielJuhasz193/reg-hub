package org.reghub.user.service;

import jakarta.annotation.Nonnull;
import lombok.RequiredArgsConstructor;
import org.reghub.user.repository.UserRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

  private final UserRepository repository;

  @Override
  @Nonnull
  public UserDetails loadUserByUsername(@Nonnull String username) throws UsernameNotFoundException {
    var user =
        repository
            .findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException(username));
    return new UserDetailsAdapter(user);
  }
}
