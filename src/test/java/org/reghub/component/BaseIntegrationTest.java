package org.reghub.component;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;

import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.UUID;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.reghub.auth.service.TokenService;
import org.reghub.user.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql(
    scripts = "/scripts/clean-database.sql",
    executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
@Sql(scripts = "/scripts/seed-data.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_METHOD)
public abstract class BaseIntegrationTest {

  static PostgreSQLContainer postgres =
      new PostgreSQLContainer(DockerImageName.parse("postgres:16-alpine")).withReuse(true);

  @DynamicPropertySource
  static void configureProperties(DynamicPropertyRegistry registry) {
    registry.add("spring.datasource.url", postgres::getJdbcUrl);
    registry.add("spring.datasource.username", postgres::getUsername);
    registry.add("spring.datasource.password", postgres::getPassword);
  }

  @Autowired protected MockMvc mockMvc;

  @Autowired protected TokenService tokenService;

  protected ObjectMapper objectMapper = new ObjectMapper();

  @Autowired protected UserService userService;

  protected String tokenFor(UUID userId) {
    return tokenService.createAuthenticatedToken(userService.findById(userId).orElseThrow());
  }

  @Autowired private WebApplicationContext context;

  private TestContext testContext = null;

  @BeforeAll
  public static void beforeAll() {
    postgres.start();
  }

  @BeforeEach
  void setup() {
    this.mockMvc =
        MockMvcBuilders.webAppContextSetup(context)
            .apply(springSecurity())
            .defaultRequest(
                get("/").contentType(MediaType.APPLICATION_JSON).accept(MediaType.APPLICATION_JSON))
            .build();
  }

  protected TestContext getTestContext() {
    if (testContext == null) {
      testContext = setupContext();
    }
    return testContext;
  }

  private TestContext setupContext() {
    return new TestContext(
        UUID.fromString("550e8400-e29b-41d4-a716-446655440000"),
        new TestContext.TestUser(
            "operator_user", "password", UUID.fromString("72ce52f1-66da-4c5c-8679-a9e8427cc6da")),
        new TestContext.TestUser(
            "admin_user", "password", UUID.fromString("3a800a99-7606-422a-bd20-e7aa029d1ad5")));
  }
}
