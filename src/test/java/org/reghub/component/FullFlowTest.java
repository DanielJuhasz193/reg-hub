package org.reghub.component;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.reghub.auth.api.response.AuthResponse;
import org.reghub.invitation.api.response.InvitationResponse;
import org.reghub.organization.api.response.OrganizationCreateResponse;
import org.reghub.user.api.response.UserCreateResponse;

class FullFlowTest extends BaseIntegrationTest {

  @Test
  void shouldTestWholeFlow() throws Exception {
    var password = "yo123456";
    var organizationCreateResponse =
        objectMapper.readValue(
            mockMvc
                .perform(
                    post("/v1/organizations")
                        .content(
                            """
                            {
                              "name": "Józsa SE",
                              "organizationAdmin": {
                                "password": "%s",
                                "name": "John Doe"
                              }
                            }
                            """
                                .formatted(password)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            OrganizationCreateResponse.class);

    var adminLoginResponse =
        objectMapper.readValue(
            mockMvc
                .perform(
                    post("/v1/login")
                        .content(
                            """
                            {
                                "username": "%s",
                                "password": "%s"
                            }
                            """
                                .formatted(organizationCreateResponse.username(), password)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AuthResponse.class);

    var userCreateResponse =
        objectMapper.readValue(
            mockMvc
                .perform(
                    post("/v1/users")
                        .content(
                            """
                            {
                                "name": "Kiss Erzsébet",
                                "role": "OPERATOR"
                            }
                            """)
                        .header("Authorization", "Bearer " + adminLoginResponse.accessToken()))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            UserCreateResponse.class);

    var userLoginResponse =
        objectMapper.readValue(
            mockMvc
                .perform(
                    post("/v1/login")
                        .content(
                            """
                            {
                                "username": "%s",
                                "password": "%s"
                            }
                            """
                                .formatted(
                                    userCreateResponse.username(), userCreateResponse.password())))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AuthResponse.class);

    var userPassword = "yo69test";

    mockMvc
        .perform(
            post("/v1/users/%s/change-password".formatted(userLoginResponse.user().id()))
                .content(
                    """
                    {
                        "password": "%s"
                    }
                    """
                        .formatted(userPassword))
                .header("Authorization", "Bearer " + userLoginResponse.accessToken()))
        .andExpect(status().isNoContent());

    userLoginResponse =
        objectMapper.readValue(
            mockMvc
                .perform(
                    post("/v1/login")
                        .content(
                            """
                            {
                                "username": "%s",
                                "password": "%s"
                            }
                            """
                                .formatted(userCreateResponse.username(), userPassword)))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            AuthResponse.class);

    var invitationResponse =
        objectMapper.readValue(
            mockMvc
                .perform(
                    post("/v1/invitations")
                        .header("Authorization", "Bearer " + userLoginResponse.accessToken()))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            InvitationResponse.class);

    assertNotNull(invitationResponse.token());
  }
}
