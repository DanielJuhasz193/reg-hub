package org.reghub.organization.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.reghub.exception.BadRequestException;

@Entity
@Table(name = "organizations")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Organization {
  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  private String name;

  private Organization(String name) {
    this.name = name;
  }

  public static Organization register(String name) {
    return new Organization(name);
  }

  public void updateName(String name) {
    if (name == null || name.isBlank()) throw new BadRequestException("Name must not be blank");
    this.name = name;
  }
}
