package com.laesago.backend.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import com.laesago.backend.TestcontainersConfiguration;
import java.net.CookieManager;
import java.net.CookiePolicy;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("local")
@Sql(
    executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS,
    statements =
        """
        insert into "PropertyOffers" (offer_id, title, brand, model, price, image_utr, status, created_at) values
        (1, 'First', 'Volvo', 'XC60', 25000, '/first.jpg', 'active', now()),
        (2, 'Second', 'Volvo', 'XC90', 40000, '/second.jpg', 'active', now()),
        (3, 'Third', 'Ford', 'Focus', 18000, '/third.jpg', 'active', now()),
        (4, 'Withdrawn', 'Volvo', 'XC60', 25000, '/fourth.jpg', 'inactive', now());
        """)
class OfferApiTests {
  @LocalServerPort int port;
  private final HttpClient client = HttpClient.newHttpClient();
  private final ObjectMapper json = new ObjectMapper();

  private HttpResponse<String> get(String path) throws Exception {
    return get(path, "http://localhost:5173");
  }

  private HttpResponse<String> get(String path, String origin) throws Exception {
    var request =
        HttpRequest.newBuilder(URI.create("http://localhost:" + port + path))
            .header("Accept", "application/json")
            .header("Origin", origin)
            .GET()
            .build();
    return client.send(request, HttpResponse.BodyHandlers.ofString());
  }

  private HttpResponse<String> preflight(String origin) throws Exception {
    var request =
        HttpRequest.newBuilder(URI.create("http://localhost:" + port + "/api/offers"))
            .header("Origin", origin)
            .header("Access-Control-Request-Method", "GET")
            .method("OPTIONS", HttpRequest.BodyPublishers.noBody())
            .build();
    return client.send(request, HttpResponse.BodyHandlers.ofString());
  }

  private List<Long> ids(String query) throws Exception {
    var response = get("/api/offers" + query);
    assertThat(response.statusCode()).isEqualTo(200);
    return json.readTree(response.body()).valueStream().map(row -> row.get("id").asLong()).toList();
  }

  @Test
  void guestCanFilterActiveOffersAndPageThroughStableResults() throws Exception {
    assertThat(ids("")).containsExactly(1L, 2L, 3L);
    assertThat(ids("?brand=volvo")).containsExactly(1L, 2L);
    assertThat(ids("?model=xc60")).containsExactly(1L);
    assertThat(ids("?minPrice=25000")).containsExactly(1L, 2L);
    assertThat(ids("?maxPrice=25000")).containsExactly(1L, 3L);
    assertThat(ids("?brand=Volvo&model=XC60&minPrice=25000&maxPrice=25000")).containsExactly(1L);
    assertThat(ids("?brand=Ford&model=XC60")).isEmpty();
    assertThat(ids("?page=1&size=1")).containsExactly(2L);
  }

  @Test
  void guestCanReadOnlyPublicFieldsOfAnActiveOffer() throws Exception {
    var response = get("/api/offers/1");
    assertThat(response.statusCode()).isEqualTo(200);
    var offer = json.readTree(response.body());
    assertThat(offer.propertyNames())
        .containsExactlyInAnyOrder(
            "id", "title", "category", "brand", "model", "description", "price", "imageUrl");
    assertThat(offer.get("imageUrl").asString()).isEqualTo("/first.jpg");
    assertThat(get("/api/offers/4").statusCode()).isEqualTo(404);
    assertThat(get("/api/offers/999").statusCode()).isEqualTo(404);
  }

  @Test
  void invalidFiltersReturnBadRequestAndOtherRoutesStayProtected() throws Exception {
    for (String query : List.of("minPrice=3&maxPrice=2", "minPrice=-1", "page=-1", "size=101")) {
      assertThat(get("/api/offers?" + query).statusCode()).as(query).isEqualTo(400);
    }
    assertThat(get("/actuator/health").statusCode()).isEqualTo(200);
    assertThat(get("/actuator/env").statusCode()).isEqualTo(401);
  }

  @Test
  void localFrontendCanMakeCorsPreflightRequests() throws Exception {
    var allowed = preflight("http://localhost:5173");
    assertThat(allowed.statusCode()).isEqualTo(200);
    assertThat(allowed.headers().firstValue("Access-Control-Allow-Origin"))
        .contains("http://localhost:5173");

    var disallowed = preflight("https://example.com");
    assertThat(disallowed.headers().firstValue("Access-Control-Allow-Origin")).isEmpty();
  }

  @Test
  void pageMetadataIsVisibleToTheLocalFrontend() throws Exception {
    var first = get("/api/offers?brand=Volvo&size=1");
    var last = get("/api/offers?brand=Volvo&size=1&page=1");
    assertThat(first.headers().firstValue("X-Has-Next-Page")).contains("true");
    assertThat(last.headers().firstValue("X-Has-Next-Page")).contains("false");
    assertThat(first.headers().firstValue("Access-Control-Expose-Headers"))
        .contains("X-Has-Next-Page");
  }

  @Test
  void disabledCallbackDeliveryReturnsServiceUnavailable() throws Exception {
    var callbackClient =
        HttpClient.newBuilder()
            .cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL))
            .build();
    var endpoint = "http://localhost:" + port + "/api/contact-requests";
    var csrfResponse =
        callbackClient.send(
            HttpRequest.newBuilder(URI.create(endpoint + "/csrf")).GET().build(),
            HttpResponse.BodyHandlers.ofString());
    var csrf = json.readTree(csrfResponse.body());
    var request =
        HttpRequest.newBuilder(URI.create(endpoint))
            .header(csrf.get("headerName").asString(), csrf.get("token").asString())
            .header("Content-Type", "application/json")
            .POST(
                HttpRequest.BodyPublishers.ofString(
                    """
                    {"name":"Demo Guest","phone":"+375291234567"}
                    """))
            .build();
    assertThat(callbackClient.send(request, HttpResponse.BodyHandlers.discarding()).statusCode())
        .isEqualTo(503);
  }
}
