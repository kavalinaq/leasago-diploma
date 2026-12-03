package com.laesago.backend.workflow;

import static org.assertj.core.api.Assertions.assertThat;

import com.laesago.backend.TestcontainersConfiguration;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
    properties = "laesago.demo.password=test-password")
@ActiveProfiles("demo")
@Import(TestcontainersConfiguration.class)
class WorkflowTests {
  @LocalServerPort int port;
  @Autowired JdbcTemplate db;
  private final ObjectMapper json = new ObjectMapper();
  private static final String OFFER =
      """
      {"title":"First offer","price":15000,"category":"Car","brand":"Volvo","model":"XC60"}
      """;

  class Browser {
    private final CookieManager cookies = new CookieManager(null, CookiePolicy.ACCEPT_ALL);
    private final HttpClient client = HttpClient.newBuilder().cookieHandler(cookies).build();
    private final String username;

    Browser(String username) throws Exception {
      this.username = username;
      request("GET", "/api/offers", null);
    }

    HttpResponse<String> request(String method, String path, String body) throws Exception {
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
      if (body != null) builder.header("Content-Type", "application/json");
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
}
