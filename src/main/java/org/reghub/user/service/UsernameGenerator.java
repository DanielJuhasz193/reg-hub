package org.reghub.user.service;

import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.reghub.user.repository.UserRepository;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UsernameGenerator {

  private final UserRepository repository;

  public String generate(String name) {
    var base = StringUtils.stripAccents(name).replace(' ', '_').toLowerCase();
    var username = base;
    int i = 1;
    while (repository.existsByUsername(username)) {
      username = base + i++;
    }
    return username;
  }
}
