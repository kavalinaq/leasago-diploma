package com.laesago.backend.workflow;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import com.laesago.backend.TestcontainersConfiguration;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.MailSendException;
import org.springframework.mail.MailSender;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.jdbc.Sql;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = {
      "laesago.contact.from=platform@example.test",
      "laesago.contact.to=manager@example.test"
    })
@ActiveProfiles("local")
@Import(TestcontainersConfiguration.class)
@Sql(
    scripts = "/fixtures/accounts-and-offers.sql",
    executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
class WorkflowTests {
  @LocalServerPort int port;
  @Autowired JdbcTemplate db;
  @MockitoBean MailSender mailSender;
  private final ObjectMapper json = new ObjectMapper();
  private static final String OFFER =
      """
      {"title":"First offer","price":15000,"category":"Car","brand":"Volvo","model":"XC60"}
      """;

  @DynamicPropertySource
  static void accountPasswords(DynamicPropertyRegistry registry) {
    var hash = new BCryptPasswordEncoder().encode("test-password");
    for (var account : new String[] {"demo-buyer", "demo-seller", "demo-manager", "demo-risk"}) {
      registry.add("laesago.auth.password-hashes[" + account + "]", () -> hash);
    }
  }

  class Browser {
    private final CookieManager cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
    private final HttpClient client = HttpClient.newBuilder().cookieHandler(cookies).build();
    private final String username;

    Browser(String username) throws Exception {
      this.username = username;
      request("GET", "/api/offers", null);
    }

    HttpResponse<String> request(String method, String path, String body) throws Exception {
      return request(method, path, body, "application/json");
    }

    HttpResponse<String> request(String method, String path, String body, String contentType)
        throws Exception {
      var builder =
          HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
              .header("Accept", "application/json");
      if (username != null)
        builder.header(
            "Authorization",
            "Basic "
                + Base64.getEncoder()
                    .encodeToString(
                        (username + ":test-password").getBytes(StandardCharsets.UTF_8)));
      cookies.getCookieStore().getCookies().stream()
          .filter(c -> c.getName().equals("XSRF-TOKEN"))
          .findFirst()
          .ifPresent(c -> builder.header("X-XSRF-TOKEN", c.getValue()));
      if (body != null) builder.header("Content-Type", contentType);
      return client.send(
          builder
              .method(
                  method,
                  body == null
                      ? HttpRequest.BodyPublishers.noBody()
                      : HttpRequest.BodyPublishers.ofString(body))
              .build(),
          HttpResponse.BodyHandlers.ofString());
    }
  }

  @Test
  void browserSessionProtectsAndSeparatesSavedOffers() throws Exception {
    var buyer = new Browser(null);
    String session = "/api/session";
    String favorites = "/api/me/favorites";
    String volvo = favorites + "/-1";
    String form = "application/x-www-form-urlencoded";
    assertThat(buyer.request("GET", session, null).statusCode()).isEqualTo(401);
    assertThat(buyer.request("GET", favorites, null).statusCode()).isEqualTo(401);

    var missingCsrf =
        HttpRequest.newBuilder(URI.create("http://localhost:" + port + session))
            .header("Content-Type", form)
            .POST(HttpRequest.BodyPublishers.ofString("username=demo-buyer&password=test-password"))
            .build();
    assertThat(buyer.client.send(missingCsrf, HttpResponse.BodyHandlers.discarding()).statusCode())
        .isEqualTo(403);
    var wrongPassword =
        buyer.request("POST", session, "username=demo-buyer&password=incorrect", form);
    var unknownAccount =
        buyer.request("POST", session, "username=unknown&password=incorrect", form);
    assertThat(wrongPassword.statusCode()).isEqualTo(401);
    assertThat(unknownAccount.statusCode()).isEqualTo(wrongPassword.statusCode());
    assertThat(unknownAccount.body()).isEqualTo(wrongPassword.body());
    assertThat(
            buyer
                .request("POST", session, "username=demo-buyer&password=test-password", form)
                .statusCode())
        .isEqualTo(204);
    var identity = buyer.request("GET", session, null);
    assertThat(identity.statusCode()).isEqualTo(200);
    assertThat(json.readTree(identity.body()).get("role").asString()).isEqualTo("Client");

    buyer.request("GET", "/api/csrf", null);
    assertThat(buyer.request("PUT", volvo, null).statusCode()).isEqualTo(204);
    try {
      assertThat(buyer.request("GET", favorites, null).body()).contains("Demo Volvo");
      var seller = new Browser(null);
      assertThat(
              seller
                  .request("POST", session, "username=demo-seller&password=test-password", form)
                  .statusCode())
          .isEqualTo(204);
      assertThat(seller.request("GET", favorites, null).body()).doesNotContain("Demo Volvo");
    } finally {
      assertThat(buyer.request("DELETE", volvo, null).statusCode()).isEqualTo(204);
    }
    assertThat(buyer.request("POST", session + "/logout", null).statusCode()).isEqualTo(204);
    assertThat(buyer.request("GET", session, null).statusCode()).isEqualTo(401);
    assertThat(buyer.request("GET", favorites, null).statusCode()).isEqualTo(401);
  }

  @Test
  void publicCallbackValidatesInputAndSendsToTheConfiguredManager() throws Exception {
    String path = "/api/contact-requests";
    String validRequest =
        """
        {"name":"Гость","phone":"+375291234567","to":"other@example.test"}
        """;
    var client =
        HttpClient.newBuilder()
            .cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL))
            .build();
    var endpoint = URI.create("http://localhost:" + port + path);
    var tokenResponse =
        client.send(
            HttpRequest.newBuilder(URI.create(endpoint + "/csrf")).GET().build(),
            HttpResponse.BodyHandlers.ofString());
    assertThat(tokenResponse.statusCode()).isEqualTo(200);
    assertThat(tokenResponse.headers().firstValue("Cache-Control")).contains("no-store");
    var csrf = json.readTree(tokenResponse.body());
    String headerName = csrf.get("headerName").asString();
    String token = csrf.get("token").asString();
    var withoutHeader =
        HttpRequest.newBuilder(endpoint)
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(validRequest))
            .build();
    assertThat(client.send(withoutHeader, HttpResponse.BodyHandlers.discarding()).statusCode())
        .isEqualTo(403);

    var withCsrf = HttpRequest.newBuilder(endpoint).header(headerName, token);
    assertThat(callbackRequest(client, withCsrf, "text/plain", "name=Guest")).isEqualTo(415);
    assertThat(
            callbackRequest(
                client,
                withCsrf,
                "application/json",
                """
                {"name":"Guest","phone":"invalid"}
                """))
        .isEqualTo(400);

    assertThat(callbackRequest(client, withCsrf, "application/json", validRequest)).isEqualTo(204);
    var expected = new SimpleMailMessage();
    expected.setFrom("platform@example.test");
    expected.setTo("manager@example.test");
    expected.setSubject("LaesaGo — запрос обратного звонка");
    expected.setText("Имя: Гость%nТелефон: +375291234567".formatted());
    verify(mailSender).send(expected);

    doThrow(new MailSendException("SMTP unavailable"))
        .when(mailSender)
        .send(any(SimpleMailMessage.class));
    assertThat(callbackRequest(client, withCsrf, "application/json", validRequest)).isEqualTo(503);
  }

  private int callbackRequest(
      HttpClient client, HttpRequest.Builder request, String contentType, String body)
      throws Exception {
    var post =
        request
            .copy()
            .header("Content-Type", contentType)
            .POST(HttpRequest.BodyPublishers.ofString(body))
            .build();
    return client.send(post, HttpResponse.BodyHandlers.discarding()).statusCode();
  }

  @Test
  void demoOffersIncludeImagesAndSpecifications() throws Exception {
    var guest = new Browser(null);
    var response = guest.request("GET", "/api/offers?brand=Toyota&model=Corolla", null);
    assertThat(response.statusCode()).isEqualTo(200);
    var offers = json.readTree(response.body());
    assertThat(offers.size()).isEqualTo(1);
    assertThat(offers.get(0).get("description").asString()).contains("2022", "гибрид", "автомат");
    assertThat(offers.get(0).get("imageUrl").asString())
        .isEqualTo("/demo/cars/toyota-corolla.webp");
  }

  @Test
  void sellerControlsTheirOffers() throws Exception {
    var seller = new Browser("demo-seller");
    var buyer = new Browser("demo-buyer");
    var guest = new Browser(null);
    assertThat(guest.request("POST", "/api/me/offers", OFFER).statusCode()).isEqualTo(401);
    var created = seller.request("POST", "/api/me/offers", OFFER);
    assertThat(created.statusCode()).as(created.body()).isEqualTo(201);
    long id = json.readTree(created.body()).get("id").asLong();
    var path = "/api/me/offers/" + id;
    assertThat(buyer.request("PUT", path, OFFER).statusCode()).isEqualTo(404);
    assertThat(buyer.request("DELETE", path, null).statusCode()).isEqualTo(404);
    assertThat(seller.request("PUT", path, OFFER.replace("First", "Updated")).body())
        .contains("Updated offer");
    assertThat(guest.request("GET", "/api/offers/" + id, null).statusCode()).isEqualTo(200);
    assertThat(seller.request("DELETE", path, null).statusCode()).isEqualTo(204);
    assertThat(guest.request("GET", "/api/offers/" + id, null).statusCode()).isEqualTo(404);
    assertThat(seller.request("GET", "/api/me/offers", null).body()).contains("inactive");
  }

  @Test
  void blockingAnAccountPreventsWrites() throws Exception {
    var buyer = new Browser("demo-buyer");
    db.update("update \"Users\" set is_blocked=true where msi_id='demo-buyer'");
    try {
      assertThat(buyer.request("POST", "/api/me/offers", OFFER).statusCode()).isEqualTo(403);
    } finally {
      db.update("update \"Users\" set is_blocked=false where msi_id='demo-buyer'");
    }
  }

  @Test
  void favoritesArePrivateAndIdempotent() throws Exception {
    var buyer = new Browser("demo-buyer");
    var seller = new Browser("demo-seller");
    String path = "/api/me/favorites";
    assertThat(buyer.request("PUT", path + "/-1", null).statusCode()).isEqualTo(204);
    assertThat(buyer.request("PUT", path + "/-1", null).statusCode()).isEqualTo(204);
    assertThat(
            db.queryForObject(
                "select count(*) from \"Favorites\" where user_id=-2 and offer_id=-1", Long.class))
        .isEqualTo(1);
    assertThat(seller.request("DELETE", path + "/-1", null).statusCode()).isEqualTo(204);
    assertThat(seller.request("GET", path, null).body()).isEqualTo("[]");
    assertThat(buyer.request("GET", path, null).body()).contains("Demo Volvo");
    assertThat(buyer.request("DELETE", path + "/-1", null).statusCode()).isEqualTo(204);
    assertThat(buyer.request("GET", path, null).body()).isEqualTo("[]");
  }

  @Test
  void customerSubmissionAndStaffReviewAreScopedAndAudited() throws Exception {
    var buyer = new Browser("demo-buyer");
    var seller = new Browser("demo-seller");
    var manager = new Browser("demo-manager");
    var risk = new Browser("demo-risk");
    var path = "/api/me/applications";
    String input =
        """
        {"offerId":-1,"leaseTerm":36,"initialPayment":5000,"monthlyIncome":3000,"monthlyExpenses":800}
        """;
    assertThat(buyer.request("POST", path, input.replace("5000", "99999")).statusCode())
        .isEqualTo(400);
    var response = buyer.request("POST", path, input);
    assertThat(response.statusCode()).as(response.body()).isEqualTo(201);
    var row = json.readTree(response.body());
    long id = row.get("id").asLong();
    assertThat(row.get("applicationNumber").asString()).isEqualTo("LG-" + id);
    assertThat(buyer.request("GET", path + "/" + id, null).statusCode()).isEqualTo(200);
    assertThat(seller.request("GET", path + "/" + id, null).statusCode()).isEqualTo(404);
    assertThat(seller.request("GET", path, null).body()).isEqualTo("[]");
    String queue = "/api/staff/applications";
    var statusPath = queue + "/" + id + "/status";
    assertThat(manager.request("GET", queue, null).body()).contains("LG-" + id);
    assertThat(risk.request("GET", queue, null).body()).doesNotContain("LG-" + id);
    assertThat(change(buyer, statusPath, "UnderReview")).isEqualTo(403);
    assertThat(change(risk, statusPath, "UnderReview")).isEqualTo(404);
    assertThat(change(manager, statusPath, "Scoring")).isEqualTo(409);
    assertThat(change(manager, statusPath, "UnderReview")).isEqualTo(200);
    assertThat(change(manager, statusPath, "DocumentsRequired")).isEqualTo(200);
    assertThat(change(manager, statusPath, "UnderReview")).isEqualTo(200);
    assertThat(change(manager, statusPath, "Scoring")).isEqualTo(200);
    assertThat(risk.request("GET", queue, null).body()).contains("LG-" + id);
    assertThat(change(risk, statusPath, "UnderReview")).isEqualTo(200);
    assertThat(change(manager, statusPath, "Approved")).isEqualTo(409);
    assertThat(change(manager, statusPath, "Rejected")).isEqualTo(409);
    assertThat(
            db.queryForList(
                "select author_id from \"ApplicationComments\" where application_id=? order by comment_id",
                Long.class,
                id))
        .containsExactly(-3L, -3L, -3L, -3L, -4L);
    assertThat(buyer.request("GET", path + "/" + id, null).body()).contains("UnderReview");
  }

  private int change(Browser browser, String path, String status) throws Exception {
    return browser
        .request(
            "PATCH",
            path,
            json.writeValueAsString(Map.of("status", status, "reason", "Workflow test")))
        .statusCode();
  }

  @Test
  void demoServesAuthenticatedSwaggerAndWorkflowDefinitions() throws Exception {
    var browser = new Browser("demo-buyer");
    var ui = browser.request("GET", "/swagger-ui/index.html", null);
    assertThat(ui.statusCode()).isEqualTo(200);
    assertThat(ui.body()).contains("swagger-ui");
    var spec = browser.request("GET", "/v3/api-docs", null);
    assertThat(spec.statusCode()).as(spec.body()).isEqualTo(200);
    var paths = json.readTree(spec.body()).get("paths");
    assertThat(paths.propertyNames())
        .contains(
            "/api/offers",
            "/api/me/offers",
            "/api/me/favorites/{offerId}",
            "/api/me/applications",
            "/api/staff/applications/{id}/status");
    assertThat(new Browser(null).request("GET", "/v3/api-docs", null).statusCode()).isEqualTo(401);
  }
}
