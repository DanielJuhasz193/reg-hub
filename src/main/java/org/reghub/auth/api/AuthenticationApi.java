package org.reghub.auth.api;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.reghub.auth.api.request.LoginRequest;
import org.reghub.auth.api.response.AuthResponse;
import org.reghub.auth.service.AuthenticationService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Auth", description = "Authentication and token management")
public class AuthenticationApi {

  private final AuthenticationService authenticationService;

  @PostMapping("/v1/login")
  @Operation(summary = "Authenticate and receive a JWT token")
  @ApiResponse(responseCode = "200", description = "Login successful")
  @ApiResponse(responseCode = "401", description = "Invalid credentials")
  public AuthResponse login(@Valid @RequestBody LoginRequest req) {
    return authenticationService.authenticate(req);
  }
}
