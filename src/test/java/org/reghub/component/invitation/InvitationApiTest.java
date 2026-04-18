package org.reghub.component.invitation;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.reghub.component.BaseIntegrationTest;
import org.reghub.invitation.service.InvitationService;
import org.springframework.beans.factory.annotation.Autowired;

class InvitationApiTest extends BaseIntegrationTest {

  @Autowired private InvitationService invitationService;

  // --- POST /v1/invitations ---

  @Test
  void create_asAdmin_returnsCreatedWithInvitationAndValidUntil() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.admin().userId());

    mockMvc
        .perform(post("/v1/invitations").header("Authorization", "Bearer " + token))
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.id").exists())
        .andExpect(jsonPath("$.token").exists())
        .andExpect(jsonPath("$.validUntil").exists());
  }

  @Test
  void create_asOperator_returnsCreated() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.operator().userId());

    mockMvc
        .perform(post("/v1/invitations").header("Authorization", "Bearer " + token))
        .andExpect(status().isCreated());
  }

  @Test
  void create_whenAlreadyExists_returns409() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.admin().userId());

    mockMvc
        .perform(post("/v1/invitations").header("Authorization", "Bearer " + token))
        .andExpect(status().isCreated());

    mockMvc
        .perform(post("/v1/invitations").header("Authorization", "Bearer " + token))
        .andExpect(status().isConflict());
  }

  @Test
  void create_unauthenticated_returns403() throws Exception {
    mockMvc.perform(post("/v1/invitations")).andExpect(status().isForbidden());
  }

  // --- GET /v1/invitations ---

  @Test
  void readForOrg_withActiveInvitation_returnsInvitationWithId() throws Exception {
    var ctx = getTestContext();
    var invitation = invitationService.create(ctx.orgId());
    var token = tokenFor(ctx.admin().userId());

    mockMvc
        .perform(get("/v1/invitations").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(invitation.getId().toString()))
        .andExpect(jsonPath("$.token").exists())
        .andExpect(jsonPath("$.validUntil").exists());
  }

  @Test
  void readForOrg_withNoActiveInvitation_returns404() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.admin().userId());

    mockMvc
        .perform(get("/v1/invitations").header("Authorization", "Bearer " + token))
        .andExpect(status().isNotFound());
  }

  @Test
  void readForOrg_unauthenticated_returns403() throws Exception {
    mockMvc.perform(get("/v1/invitations")).andExpect(status().isForbidden());
  }

  // --- GET /v1/invitations/{id} ---

  @Test
  void read_existingInvitation_returnsInvitationDetails() throws Exception {
    var ctx = getTestContext();
    var invitation = invitationService.create(ctx.orgId());
    var token = tokenFor(ctx.admin().userId());

    mockMvc
        .perform(
            get("/v1/invitations/{id}", invitation.getId())
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.token").exists())
        .andExpect(jsonPath("$.validUntil").exists());
  }

  @Test
  void read_unknownId_returns404() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.admin().userId());

    mockMvc
        .perform(
            get("/v1/invitations/{id}", "00000000-0000-0000-0000-000000000000")
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isNotFound());
  }

  // --- DELETE /v1/invitations/{id} ---

  @Test
  void delete_existingInvitation_returns204() throws Exception {
    var ctx = getTestContext();
    var invitation = invitationService.create(ctx.orgId());
    var token = tokenFor(ctx.admin().userId());

    mockMvc
        .perform(
            delete("/v1/invitations/{id}", invitation.getId())
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isNoContent());
  }

  @Test
  void delete_unauthenticated_returns403() throws Exception {
    var ctx = getTestContext();
    var invitation = invitationService.create(ctx.orgId());

    mockMvc
        .perform(delete("/v1/invitations/{id}", invitation.getId()))
        .andExpect(status().isForbidden());
  }
}
