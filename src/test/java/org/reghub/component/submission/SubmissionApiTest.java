package org.reghub.component.submission;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.reghub.component.BaseIntegrationTest;
import org.reghub.invitation.service.InvitationService;
import org.reghub.submission.repository.SubmissionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;

class SubmissionApiTest extends BaseIntegrationTest {

  @Autowired private InvitationService invitationService;
  @Autowired private SubmissionRepository submissionRepository;

  private static final String VALID_BODY =
      """
      {
        "firstName": "János",
        "lastName": "Kovács",
        "dateOfBirth": "1990-05-15",
        "email": "janos.kovacs@example.com"
      }
      """;

  // --- POST /v1/register ---

  @Test
  void register_withValidTokenAndBody_returns200() throws Exception {
    var ctx = getTestContext();
    var invitation = invitationService.create(ctx.orgId());

    mockMvc
        .perform(
            post("/v1/register")
                .content(VALID_BODY)
                .header("Authorization", "Bearer " + invitation.getToken()))
        .andExpect(status().isOk());
  }

  @Test
  void register_withValidToken_persistsRecord() throws Exception {
    var ctx = getTestContext();
    var invitation = invitationService.create(ctx.orgId());

    mockMvc
        .perform(
            post("/v1/register")
                .content(VALID_BODY)
                .header("Authorization", "Bearer " + invitation.getToken()))
        .andExpect(status().isOk());

    assertEquals(
        1,
        submissionRepository
            .findByOrganizationId(ctx.orgId(), Pageable.unpaged())
            .getTotalElements());
  }

  @Test
  void register_withRevokedInvitation_returns403() throws Exception {
    var ctx = getTestContext();
    var invitation = invitationService.create(ctx.orgId());
    var token = invitation.getToken();

    invitationService.deleteById(invitation.getId(), ctx.orgId());

    mockMvc
        .perform(
            post("/v1/register").content(VALID_BODY).header("Authorization", "Bearer " + token))
        .andExpect(status().isForbidden());
  }

  @Test
  void register_withBlankField_returns400() throws Exception {
    var ctx = getTestContext();
    var invitation = invitationService.create(ctx.orgId());

    mockMvc
        .perform(
            post("/v1/register")
                .content(
                    """
                    {
                      "firstName": "",
                      "lastName": "Kovács",
                      "dateOfBirth": "1990-05-15",
                      "email": "test@example.com"
                    }
                    """)
                .header("Authorization", "Bearer " + invitation.getToken()))
        .andExpect(status().isBadRequest());
  }

  @Test
  void register_withBlankLastName_returns400() throws Exception {
    var ctx = getTestContext();
    var invitation = invitationService.create(ctx.orgId());

    mockMvc
        .perform(
            post("/v1/register")
                .content(
                    """
                    {
                      "firstName": "János",
                      "lastName": "",
                      "dateOfBirth": "1990-05-15",
                      "email": "test@example.com"
                    }
                    """)
                .header("Authorization", "Bearer " + invitation.getToken()))
        .andExpect(status().isBadRequest());
  }

  @Test
  void register_withoutToken_returns403() throws Exception {
    mockMvc.perform(post("/v1/register").content(VALID_BODY)).andExpect(status().isForbidden());
  }

  @Test
  void register_withAuthenticatedToken_returns403() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.operator().userId());

    mockMvc
        .perform(
            post("/v1/register").content(VALID_BODY).header("Authorization", "Bearer " + token))
        .andExpect(status().isForbidden());
  }

  // --- GET /v1/submissions ---

  @Test
  void submissions_asAdmin_returnsPagedResult() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.admin().userId());

    mockMvc
        .perform(get("/v1/submissions").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isArray())
        .andExpect(jsonPath("$.totalElements").value(0));
  }

  @Test
  void submissions_asOperator_returnsPagedResult() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.operator().userId());

    mockMvc
        .perform(get("/v1/submissions").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isArray());
  }

  @Test
  void submissions_reflectsRegistrations() throws Exception {
    var ctx = getTestContext();
    var invitation = invitationService.create(ctx.orgId());

    mockMvc
        .perform(
            post("/v1/register")
                .content(VALID_BODY)
                .header("Authorization", "Bearer " + invitation.getToken()))
        .andExpect(status().isOk());

    mockMvc
        .perform(
            post("/v1/register")
                .content(VALID_BODY)
                .header("Authorization", "Bearer " + invitation.getToken()))
        .andExpect(status().isOk());

    var adminToken = tokenFor(ctx.admin().userId());
    mockMvc
        .perform(get("/v1/submissions").header("Authorization", "Bearer " + adminToken))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalElements").value(2))
        .andExpect(jsonPath("$.content.length()").value(2));
  }

  @Test
  void submissions_withRegistrationToken_returns403() throws Exception {
    var ctx = getTestContext();
    var invitation = invitationService.create(ctx.orgId());

    mockMvc
        .perform(get("/v1/submissions").header("Authorization", "Bearer " + invitation.getToken()))
        .andExpect(status().isForbidden());
  }

  @Test
  void submissions_unauthenticated_returns403() throws Exception {
    mockMvc.perform(get("/v1/submissions")).andExpect(status().isForbidden());
  }
}
