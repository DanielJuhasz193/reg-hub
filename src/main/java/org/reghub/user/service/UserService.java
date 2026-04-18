package org.reghub.user.service;

import io.micrometer.tracing.annotation.NewSpan;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.reghub.exception.NotFoundException;
import org.reghub.user.api.request.UserCreateRequest;
import org.reghub.user.api.request.UserUpdateRequest;
import org.reghub.user.api.response.UserCreateResponse;
import org.reghub.user.domain.Role;
import org.reghub.user.domain.User;
import org.reghub.user.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

  private final UserRepository repository;
  private final PasswordEncoder passwordEncoder;
  private final UsernameGenerator usernameGenerator;

  @NewSpan("user.create")
  @Transactional
  public UserCreateResponse create(UserCreateRequest request, UUID orgId) {
    var username = usernameGenerator.generate(request.name());
    var password = PasswordGenerator.generate();
    var user =
        User.register(
            request.name(), orgId, passwordEncoder.encode(password), username, request.role());
    return UserCreateResponse.from(repository.save(user), username, password);
  }

  @Transactional
  public User createAdmin(String name, String password, UUID orgId) {
    var username = usernameGenerator.generate(name);
    var user = User.registerAdmin(name, orgId, passwordEncoder.encode(password), username);
    return repository.save(user);
  }

  public Optional<User> findById(UUID id) {
    return repository.findById(id);
  }

  public Optional<User> findByIdInOrg(UUID id, UUID orgId) {
    return repository.findByIdAndOrganizationId(id, orgId);
  }

  public Page<User> findAll(UUID orgId, Pageable pageable) {
    return repository.findAllByOrganizationId(orgId, pageable);
  }

  @Transactional
  public User update(UUID id, UserUpdateRequest request, UUID orgId) {
    var user = repository.findByIdAndOrganizationId(id, orgId).orElseThrow(NotFoundException::new);
    user.updateName(request.name());
    return user;
  }

  @Transactional
  public User updateRole(UUID id, Role role, UUID orgId) {
    var user = repository.findByIdAndOrganizationId(id, orgId).orElseThrow(NotFoundException::new);
    user.updateRole(role);
    return user;
  }

  @Transactional
  public void delete(UUID id, UUID orgId) {
    var user = repository.findByIdAndOrganizationId(id, orgId).orElseThrow(NotFoundException::new);
    user.softDelete();
  }

  @NewSpan("user.finalize-registration")
  @Transactional
  public void changePassword(UUID id, String password, UUID orgId) {
    var user = repository.findByIdAndOrganizationId(id, orgId).orElseThrow(NotFoundException::new);
    user.finalizeRegistration(passwordEncoder.encode(password));
  }

  @NewSpan("user.reset-password")
  @Transactional
  public UserCreateResponse resetPassword(UUID id, UUID orgId) {
    var user = repository.findByIdAndOrganizationId(id, orgId).orElseThrow(NotFoundException::new);
    var tempPassword = PasswordGenerator.generate();
    user.resetPassword(passwordEncoder.encode(tempPassword));
    return UserCreateResponse.from(user, user.getUsername(), tempPassword);
  }
}
