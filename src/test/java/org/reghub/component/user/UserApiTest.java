package org.reghub.component.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.reghub.auth.api.response.AuthResponse;
import org.reghub.component.BaseIntegrationTest;
import org.reghub.user.api.response.UserCreateResponse;
import org.reghub.user.domain.Status;

class UserApiTest extends BaseIntegrationTest {

  // --- POST /v1/users ---

  @Test
  void create_asAdmin_returnsCreatedUserInPendingStatus() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.admin().userId());

    var response =
        objectMapper.readValue(
            mockMvc
                .perform(
                    post("/v1/users")
                        .content(
                            """
                            {"name": "New Operator", "role": "OPERATOR"}
                            """)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            UserCreateResponse.class);

    var user = userService.findById(response.id());
    assertTrue(user.isPresent());
    assertTrue(user.get().isPending());
  }

  @Test
  void create_asOperator_returns403() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.operator().userId());

    mockMvc
        .perform(
            post("/v1/users")
                .content(
                    """
                    {"name": "Someone", "role": "OPERATOR"}
                    """)
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isForbidden());
  }

  @Test
  void create_unauthenticated_returns403() throws Exception {
    mockMvc
        .perform(
            post("/v1/users")
                .content(
                    """
                    {"name": "Someone", "role": "OPERATOR"}
                    """))
        .andExpect(status().isForbidden());
  }

  // --- GET /v1/users ---

  @Test
  void readAll_asAdmin_returnsPagedUserList() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.admin().userId());

    mockMvc
        .perform(get("/v1/users").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isArray())
        .andExpect(jsonPath("$.totalElements").value(2));
  }

  @Test
  void readAll_asOperator_returnsPagedUserList() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.operator().userId());

    mockMvc
        .perform(get("/v1/users").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content").isArray());
  }

  @Test
  void readAll_unauthenticated_returns403() throws Exception {
    mockMvc.perform(get("/v1/users")).andExpect(status().isForbidden());
  }

  @Test
  void readAll_asAdmin_returnsUsernameAndRole() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.admin().userId());

    mockMvc
        .perform(get("/v1/users").header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.content[0].username").exists())
        .andExpect(jsonPath("$.content[0].role").exists());
  }

  // --- GET /v1/users/{id} ---

  @Test
  void readById_asAdmin_returnsUser() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.admin().userId());

    mockMvc
        .perform(
            get("/v1/users/{id}", ctx.operator().userId())
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(ctx.operator().userId().toString()))
        .andExpect(jsonPath("$.name").value("an_operator"))
        .andExpect(jsonPath("$.username").value("operator_user"))
        .andExpect(jsonPath("$.role").value("OPERATOR"))
        .andExpect(jsonPath("$.status").value("ACTIVE"));
  }

  @Test
  void readById_unknownId_returns404() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.admin().userId());

    mockMvc
        .perform(
            get("/v1/users/{id}", "00000000-0000-0000-0000-000000000000")
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isNotFound());
  }

  // --- PATCH /v1/users/{id} ---

  @Test
  void update_asAdmin_updatesName() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.admin().userId());

    mockMvc
        .perform(
            patch("/v1/users/{id}", ctx.operator().userId())
                .content(
                    """
                    {"name": "Updated Name"}
                    """)
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Updated Name"))
        .andExpect(jsonPath("$.id").value(ctx.operator().userId().toString()));
  }

  @Test
  void update_unauthenticated_returns403() throws Exception {
    var ctx = getTestContext();

    mockMvc
        .perform(
            patch("/v1/users/{id}", ctx.operator().userId())
                .content(
                    """
                    {"name": "Updated Name"}
                    """))
        .andExpect(status().isForbidden());
  }

  // --- DELETE /v1/users/{id} ---

  @Test
  void delete_asAdmin_softDeletesUser() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.admin().userId());

    mockMvc
        .perform(
            delete("/v1/users/{id}", ctx.operator().userId())
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isNoContent());

    var user = userService.findById(ctx.operator().userId());
    assertTrue(user.isPresent());
    assertEquals(Status.DELETED, user.get().getStatus());
    assertFalse(user.get().isEnabled());
  }

  @Test
  void delete_asOperator_returns403() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.operator().userId());

    mockMvc
        .perform(
            delete("/v1/users/{id}", ctx.admin().userId())
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isForbidden());
  }

  @Test
  void delete_unauthenticated_returns403() throws Exception {
    var ctx = getTestContext();

    mockMvc
        .perform(delete("/v1/users/{id}", ctx.operator().userId()))
        .andExpect(status().isForbidden());
  }

  // --- POST /v1/users/{id}/change-password ---

  @Test
  void changePassword_withFirstLoginToken_activatesUser() throws Exception {
    var ctx = getTestContext();
    var adminToken = tokenFor(ctx.admin().userId());

    var created =
        objectMapper.readValue(
            mockMvc
                .perform(
                    post("/v1/users")
                        .content(
                            """
                            {"name": "Pending User", "role": "OPERATOR"}
                            """)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            UserCreateResponse.class);

    var loginResponse =
        objectMapper.readValue(
            mockMvc
                .perform(
                    post("/v1/login")
                        .content(
                            """
                            {"username": "%s", "password": "%s"}
                            """
                                .formatted(created.username(), created.password())))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AuthResponse.class);

    assertTrue(loginResponse.mustChangePassword());

    mockMvc
        .perform(
            post("/v1/users/{id}/change-password", created.id())
                .content(
                    """
                    {"password": "newpassword123"}
                    """)
                .header("Authorization", "Bearer " + loginResponse.accessToken()))
        .andExpect(status().isNoContent());

    var user = userService.findById(created.id());
    assertTrue(user.isPresent());
    assertEquals(Status.ACTIVE, user.get().getStatus());
  }

  @Test
  void changePassword_withAuthenticatedToken_returns403() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.operator().userId());

    mockMvc
        .perform(
            post("/v1/users/{id}/change-password", ctx.operator().userId())
                .content(
                    """
                    {"password": "newpassword"}
                    """)
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isForbidden());
  }

  // --- POST /v1/users/{id}/reset-password ---

  @Test
  void resetPassword_asAdmin_onActiveUser_returnsPendingStatus() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.admin().userId());

    var response =
        objectMapper.readValue(
            mockMvc
                .perform(
                    post("/v1/users/{id}/reset-password", ctx.operator().userId())
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").exists())
                .andExpect(jsonPath("$.password").exists())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            UserCreateResponse.class);

    var user = userService.findById(response.id());
    assertTrue(user.isPresent());
    assertTrue(user.get().isPending());
  }

  @Test
  void resetPassword_asAdmin_onPendingUser_returnsNewCredentials() throws Exception {
    var ctx = getTestContext();
    var adminToken = tokenFor(ctx.admin().userId());

    var created =
        objectMapper.readValue(
            mockMvc
                .perform(
                    post("/v1/users")
                        .content(
                            """
                        {"name": "Reset Target", "role": "OPERATOR"}
                        """)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            UserCreateResponse.class);

    var resetResponse =
        objectMapper.readValue(
            mockMvc
                .perform(
                    post("/v1/users/{id}/reset-password", created.id())
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(created.username()))
                .andReturn()
                .getResponse()
                .getContentAsString(),
            UserCreateResponse.class);

    var user = userService.findById(resetResponse.id());
    assertTrue(user.isPresent());
    assertTrue(user.get().isPending());
  }

  @Test
  void resetPassword_asOperator_returns403() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.operator().userId());

    mockMvc
        .perform(
            post("/v1/users/{id}/reset-password", ctx.admin().userId())
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isForbidden());
  }

  @Test
  void resetPassword_unknownId_returns404() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.admin().userId());

    mockMvc
        .perform(
            post("/v1/users/{id}/reset-password", "00000000-0000-0000-0000-000000000000")
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isNotFound());
  }

  @Test
  void resetPassword_deletedUser_returns409() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.admin().userId());

    mockMvc
        .perform(
            delete("/v1/users/{id}", ctx.operator().userId())
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isNoContent());

    mockMvc
        .perform(
            post("/v1/users/{id}/reset-password", ctx.operator().userId())
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isConflict());
  }
}
