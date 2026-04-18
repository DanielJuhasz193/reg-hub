package org.reghub.submission.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "submissions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Submission {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  private UUID organizationId;
  private UUID invitationId;
  private String name;

  @Enumerated(EnumType.STRING)
  @Column(name = "registration_result")
  private SubmissionResult result;

  @Column(name = "submitted_at")
  private Instant submittedAt;

  private Submission(
      UUID organizationId,
      UUID invitationId,
      Instant submittedAt,
      String name,
      SubmissionResult result) {
    this.organizationId = organizationId;
    this.invitationId = invitationId;
    this.submittedAt = submittedAt;
    this.name = name;
    this.result = result;
  }

  public static Submission create(
      UUID organizationId,
      UUID invitationId,
      String firstName,
      String lastName,
      SubmissionResult result) {
    return new Submission(
        organizationId, invitationId, Instant.now(), lastName.charAt(0) + ". " + firstName, result);
  }
}
