package org.reghub.component.auth;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.reghub.auth.api.response.AuthResponse;
import org.reghub.component.BaseIntegrationTest;
import org.reghub.organization.api.response.OrganizationCreateResponse;
import org.reghub.user.api.response.UserCreateResponse;

class AuthApiTest extends BaseIntegrationTest {

  // --- POST /v1/login ---

  @Test
  void login_withActiveUser_returnsAuthenticatedTokenAndMustChangePasswordFalse() throws Exception {
    var password = "securepassword";
    var orgResponse =
        objectMapper.readValue(
            mockMvc
                .perform(
                    post("/v1/organizations")
                        .content(
                            """
                            {
                              "name": "Auth Test Org",
                              "organizationAdmin": {"name": "Sporty Jane", "password": "%s"}
                            }
                            """
                                .formatted(password)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            OrganizationCreateResponse.class);

    var response =
        objectMapper.readValue(
            mockMvc
                .perform(
                    post("/v1/login")
                        .content(
                            """
                            {"username": "%s", "password": "%s"}
                            """
                                .formatted(orgResponse.username(), password)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").exists())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AuthResponse.class);

    assertNotNull(response.accessToken());
    assertFalse(response.mustChangePassword());
    assertNotNull(response.user());
    assertNotNull(response.org());
  }

  @Test
  void login_withPendingUser_returnsFirstLoginTokenAndMustChangePasswordTrue() throws Exception {
    var ctx = getTestContext();
    var adminToken = tokenFor(ctx.admin().userId());

    var created =
        objectMapper.readValue(
            mockMvc
                .perform(
                    post("/v1/users")
                        .content(
                            """
                            {"name": "Pending Operator", "role": "OPERATOR"}
                            """)
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            UserCreateResponse.class);

    var response =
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

    assertTrue(response.mustChangePassword());
    assertNotNull(response.accessToken());
  }
}
