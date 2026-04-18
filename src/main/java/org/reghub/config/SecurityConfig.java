package org.reghub.config;

import java.util.Arrays;
import java.util.List;
import org.reghub.auth.filter.AuthenticatedTokenFilter;
import org.reghub.auth.filter.FirstLoginTokenFilter;
import org.reghub.auth.filter.RegistrationTokenFilter;
import org.reghub.auth.service.TokenService;
import org.reghub.invitation.service.InvitationService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

  private final AppConfig appConfig;

  public SecurityConfig(AppConfig appConfig) {
    this.appConfig = appConfig;
  }

  // Chain 1: First Login / Setup Password
  @Bean
  @Order(1)
  public SecurityFilterChain setupChain(HttpSecurity http, TokenService tokenService) {
    return applyCommonSettings(http)
        .securityMatcher("/v1/users/*/change-password")
        .addFilterBefore(
            new FirstLoginTokenFilter(tokenService), UsernamePasswordAuthenticationFilter.class)
        .authorizeHttpRequests(
            auth ->
                auth.requestMatchers(HttpMethod.OPTIONS, "/**")
                    .permitAll()
                    .anyRequest()
                    .authenticated())
        .build();
  }

  // Chain 2: Member Registration (Public with Invitation Token)
  @Bean
  @Order(2)
  public SecurityFilterChain registrationChain(
      HttpSecurity http, TokenService tokenService, InvitationService invitationService) {
    return applyCommonSettings(http)
        .securityMatcher("/v1/register")
        .addFilterBefore(
            new RegistrationTokenFilter(tokenService, invitationService),
            UsernamePasswordAuthenticationFilter.class)
        .authorizeHttpRequests(
            auth ->
                auth.requestMatchers(HttpMethod.OPTIONS, "/**")
                    .permitAll()
                    .anyRequest()
                    .authenticated())
        .build();
  }

  // Chain 3: Main App & Login
  @Bean
  @Order(3)
  public SecurityFilterChain mainChain(HttpSecurity http, TokenService tokenService) {
    return applyCommonSettings(http)
        .securityMatcher("/v1/**", "/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**")
        .addFilterBefore(
            new AuthenticatedTokenFilter(tokenService), UsernamePasswordAuthenticationFilter.class)
        .authorizeHttpRequests(
            auth ->
                auth.requestMatchers(HttpMethod.OPTIONS, "/**")
                    .permitAll()
                    .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**")
                    .permitAll()
                    .requestMatchers(HttpMethod.POST, "/v1/login")
                    .permitAll()
                    .requestMatchers(HttpMethod.POST, "/v1/organizations")
                    .permitAll()
                    .anyRequest()
                    .authenticated())
        .build();
  }

  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    var configuration = new CorsConfiguration();
    configuration.setAllowedOrigins(
        Arrays.stream(appConfig.cors().allowedOrigins().split(",")).map(String::trim).toList());
    configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
    configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
    configuration.setAllowCredentials(true);

    var source = new UrlBasedCorsConfigurationSource();
    source.registerCorsConfiguration("/**", configuration);
    return source;
  }

  @Bean
  public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder();
  }

  @Bean
  public AuthenticationManager authenticationManager(
      UserDetailsService userDetailsService, PasswordEncoder passwordEncoder) {
    var authProvider = new DaoAuthenticationProvider(userDetailsService);
    authProvider.setPasswordEncoder(passwordEncoder);
    return new ProviderManager(authProvider);
  }

  private HttpSecurity applyCommonSettings(HttpSecurity http) {
    return http.cors(Customizer.withDefaults())
        .csrf(AbstractHttpConfigurer::disable)
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
  }
}
