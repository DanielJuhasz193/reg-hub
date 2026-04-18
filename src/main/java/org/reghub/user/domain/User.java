package org.reghub.user.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.reghub.exception.BadRequestException;
import org.reghub.exception.ConflictException;

@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class User {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  private UUID organizationId;
  private String name;

  private String username;
  private String password;

  @Enumerated(EnumType.STRING)
  private Role role;

  @Enumerated(EnumType.STRING)
  private Status status;

  private User(UUID organizationId, String name, String username, String password, Role role) {
    this.organizationId = organizationId;
    this.name = name;
    this.username = username;
    this.password = password;
    this.role = role;
    this.status = Status.PENDING;
  }

  public static User register(
      String name, UUID organizationId, String hashedPassword, String username, Role role) {
    return new User(organizationId, name, username, hashedPassword, role);
  }

  public static User registerAdmin(
      String name, UUID organizationId, String hashedPassword, String username) {
    var user = new User(organizationId, name, username, hashedPassword, Role.ADMIN);
    user.status = Status.ACTIVE;
    return user;
  }

  public boolean isPending() {
    return this.status == Status.PENDING;
  }

  public boolean isEnabled() {
    return this.status != Status.DELETED;
  }

  public void updateName(String name) {
    if (this.status == Status.DELETED) throw new ConflictException("Cannot update a deleted user");
    if (name == null || name.isBlank()) throw new BadRequestException("Name must not be blank");
    this.name = name;
  }

  public void updateRole(Role role) {
    if (this.status == Status.DELETED) throw new ConflictException("Cannot update a deleted user");
    if (role == null) throw new BadRequestException("Role must not be null");
    this.role = role;
  }

  public void finalizeRegistration(String password) {
    if (this.status != Status.PENDING)
      throw new ConflictException("Only pending users can finalize registration");
    this.password = password;
    this.status = Status.ACTIVE;
  }

  public void resetPassword(String hashedPassword) {
    if (this.status == Status.DELETED)
      throw new ConflictException("Cannot reset password of a deleted user");
    this.password = hashedPassword;
    this.status = Status.PENDING;
  }

  public void softDelete() {
    this.status = Status.DELETED;
  }
}
