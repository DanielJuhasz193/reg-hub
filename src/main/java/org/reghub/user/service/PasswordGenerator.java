package org.reghub.user.service;

import java.security.SecureRandom;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

class PasswordGenerator {

  private static final String READABLE_CHARS =
      "abcdefghijkmnopqrstuvwxyzABCDEFGHJKLMNPQRSTUVWXYZ23456789";
  private static final SecureRandom RANDOM = new SecureRandom();

  static String generate() {
    return IntStream.range(0, 12)
        .map(i -> READABLE_CHARS.charAt(RANDOM.nextInt(READABLE_CHARS.length())))
        .mapToObj(c -> String.valueOf((char) c))
        .collect(Collectors.joining());
  }
}
