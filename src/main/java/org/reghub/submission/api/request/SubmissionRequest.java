package org.reghub.submission.api.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SubmissionRequest(
    @NotBlank String firstName,
    @NotNull @NotBlank String lastName,
    @NotBlank String dateOfBirth,
    @Email @NotBlank String email) {}
