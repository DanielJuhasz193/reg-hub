package org.reghub.component.organization;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.reghub.component.BaseIntegrationTest;
import org.reghub.organization.api.response.OrganizationCreateResponse;

class OrganizationApiTest extends BaseIntegrationTest {

  // --- POST /v1/organizations ---

  @Test
  void create_withValidRequest_returnsCreatedWithOrgAndAdminUsername() throws Exception {
    var response =
        objectMapper.readValue(
            mockMvc
                .perform(
                    post("/v1/organizations")
                        .content(
                            """
                            {
                              "name": "Test Sports Club",
                              "organizationAdmin": {
                                "name": "Club Admin",
                                "password": "adminpass"
                              }
                            }
                            """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Test Sports Club"))
                .andExpect(jsonPath("$.username").exists())
                .andReturn()
                .getResponse()
                .getContentAsString(),
            OrganizationCreateResponse.class);

    assertNotNull(response.id());
    assertNotNull(response.username());
  }

  @Test
  void create_withDuplicateName_returns409() throws Exception {
    mockMvc
        .perform(
            post("/v1/organizations")
                .content(
                    """
                    {
                      "name": "Test Corp",
                      "organizationAdmin": {
                        "name": "Another Admin",
                        "password": "adminpass1"
                      }
                    }
                    """))
        .andExpect(status().isConflict());
  }

  // --- GET /v1/organizations/{id} ---

  @Test
  void read_asAdmin_returnsOwnOrganization() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.admin().userId());

    mockMvc
        .perform(
            get("/v1/organizations/{id}", ctx.orgId()).header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.id").value(ctx.orgId().toString()))
        .andExpect(jsonPath("$.name").value("Test Corp"));
  }

  @Test
  void read_withDifferentOrgId_returns404() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.admin().userId());

    mockMvc
        .perform(
            get("/v1/organizations/{id}", "00000000-0000-0000-0000-000000000000")
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isNotFound());
  }

  @Test
  void read_unauthenticated_returns403() throws Exception {
    var ctx = getTestContext();

    mockMvc.perform(get("/v1/organizations/{id}", ctx.orgId())).andExpect(status().isForbidden());
  }

  // --- PATCH /v1/organizations/{id} ---

  @Test
  void update_asAdmin_returnsUpdatedOrganization() throws Exception {
    var ctx = getTestContext();
    var token = tokenFor(ctx.admin().userId());

    mockMvc
        .perform(
            patch("/v1/organizations/{id}", ctx.orgId())
                .content(
                    """
                    {"name": "Updated Club Name"}
                    """)
                .header("Authorization", "Bearer " + token))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.name").value("Updated Club Name"))
        .andExpect(jsonPath("$.id").value(ctx.orgId().toString()));
  }

  @Test
  void update_unauthenticated_returns403() throws Exception {
    var ctx = getTestContext();

    mockMvc
        .perform(
            patch("/v1/organizations/{id}", ctx.orgId())
                .content(
                    """
                    {"name": "Updated Name"}
                    """))
        .andExpect(status().isForbidden());
  }
}
