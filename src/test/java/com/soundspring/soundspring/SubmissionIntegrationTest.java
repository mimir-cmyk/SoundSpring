package com.soundspring.soundspring;

import org.springframework.test.context.support.DependencyInjectionTestExecutionListener;
import org.springframework.test.context.TestExecutionListeners;
import java.math.BigDecimal;
import com.soundspring.soundspring.entity.Artist;
import com.soundspring.soundspring.repository.ConcertRepository;
import com.soundspring.soundspring.repository.ArtistRepository;
import com.soundspring.soundspring.config.ApiMessages;
import com.soundspring.soundspring.entity.Concert;
import com.soundspring.soundspring.exception.*;
import com.soundspring.soundspring.service.BookingService;
import java.net.*;
import java.net.http.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;
import java.util.regex.Pattern;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import tools.jackson.databind.json.JsonMapper;
import static org.junit.jupiter.api.Assertions.*;

@TestExecutionListeners(
        listeners = DependencyInjectionTestExecutionListener.class,
        mergeMode = TestExecutionListeners.MergeMode.REPLACE_DEFAULTS)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "spring.datasource.url=jdbc:h2:mem:submission;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.datasource.username=sa",
        "spring.datasource.password=", "spring.jpa.hibernate.ddl-auto=create-drop",
        "soundspring.maintainer.password=Test-only-Maintainer-123",
        "soundspring.upload.dir=target/test-uploads", "logging.file.name=target/test-logs/application.log",
        "spring.devtools.restart.enabled=false"})
class SubmissionIntegrationTest {
    @LocalServerPort int port;
    @Autowired JsonMapper json;
    @Autowired ApiMessages messages;
    @Autowired BookingService bookings;
    @Autowired ConcertRepository concertRepository;
    @Autowired GlobalExceptionHandler apiErrors;
    @Autowired WebsiteExceptionHandler webErrors;
    final HttpClient client = HttpClient.newBuilder().cookieHandler(new CookieManager(null, CookiePolicy.ACCEPT_ALL)).build();

    String uri(String path) { return "http://localhost:" + port + path; }
    String basic(String username, String password) {
        return "Basic " + Base64.getEncoder().encodeToString((username + ":" + password).getBytes(StandardCharsets.UTF_8));
    }
    HttpResponse<String> request(String method, String path, String body, String auth, String lang, String contentType) throws Exception {
        var builder = HttpRequest.newBuilder(URI.create(uri(path))).header("Accept-Language", lang);
        if (auth != null) builder.header("Authorization", auth);
        if (body != null) builder.header("Content-Type", contentType);
        builder.method(method, body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body));
        return client.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }
    HttpResponse<String> api(String method, String path, Object body, String auth) throws Exception {
        return request(method, path, body == null ? null : json.writeValueAsString(body), auth, "en", "application/json");
    }
    String admin() { return basic("maintainer", "Test-only-Maintainer-123"); }
    long id(HttpResponse<String> response) { assertEquals(201, response.statusCode(), response.body()); return json.readTree(response.body()).path("id").asLong(); }
    long artist() throws Exception {
        return id(api("POST", "/api/artists", Map.of("name", UUID.randomUUID().toString(), "biography", "Biography", "country", "Georgia"), admin()));
    }
    long concert(long artist, int capacity) throws Exception {
        return id(api("POST", "/api/concerts", Map.of("title", "HTTP fixture", "venue", "Hall", "city", "Tbilisi",
                "concertDate", LocalDateTime.now().plusDays(2).toString(), "ticketPrice", 10, "totalCapacity", capacity, "artistId", artist), admin()));
    }
    String register() throws Exception {
        String username = "user" + UUID.randomUUID().toString().substring(0, 8);
        id(api("POST", "/api/auth/register", Map.of("username", username, "email", username + "@example.org", "password", "Test-only-User-123"), null));
        return basic(username, "Test-only-User-123");
    }
    String csrf(String page) throws Exception {
        var response = request("GET", page, null, null, "en", null);
        var matcher = Pattern.compile("name=\"_csrf\"[^>]*value=\"([^\"]+)\"").matcher(response.body());
        assertTrue(matcher.find(), response.body()); return matcher.group(1);
    }
    void login() throws Exception {
        String token = csrf("/login?lang=en");
        var response = request("POST", "/login", "username=maintainer&password=Test-only-Maintainer-123&_csrf=" + token,
                null, "en", "application/x-www-form-urlencoded");
        assertEquals(302, response.statusCode());
    }

    @AfterAll static void verifyLogsDoNotContainCredentials() throws Exception {
        String logs = Files.readString(Path.of("target/test-logs/application.log"))
                + Files.readString(Path.of("target/test-logs/application.log.error"));
        for (String forbidden : List.of("Using generated security password", "Test-only-Maintainer-123",
                "Test-only-User-123", "Wrong-SECRET-SENTINEL", "DO-NOT-LOG-SECRET", "HIDDEN-CAUSE", "Authorization:")) {
            assertFalse(logs.contains(forbidden), "Sensitive log content detected");
        }
    }

    @Test void localeFallbackAndVisibleLanguagePersistence() throws Exception {
        var en = request("GET", "/?lang=en", null, null, "ka", null);
        assertEquals(200, en.statusCode()); assertTrue(en.body().contains("Discover music worth sharing."));
        assertTrue(en.body().contains("this.form.submit()"));
        assertTrue(request("GET", "/login", null, null, "ka", null).body().contains("Username"));
        for (String lang : List.of("ka", "fr")) {
            var response = request("GET", "/api/profile", null, null, lang, null);
            assertEquals(401, response.statusCode()); assertTrue(response.body().contains(messages.get("status.401", Locale.forLanguageTag("ka"))));
        }
        assertEquals(messages.get("web.language", Locale.forLanguageTag("ka")), messages.get("web.language", Locale.FRENCH));
    }

    @Test void byteValidationAndAuthorization() throws Exception {
        var invalid = api("POST", "/api/auth/register", Map.of("username", "bytes", "email", "bytes@example.org", "password", "ა".repeat(25)), null);
        assertEquals(400, invalid.statusCode()); assertTrue(invalid.body().contains("72 UTF-8 bytes"));
        assertEquals(401, api("POST", "/api/artists", Map.of(), null).statusCode());
        assertEquals(403, api("POST", "/api/artists", Map.of(), register()).statusCode());
        assertEquals(401, api("GET", "/api/profile", null, basic("maintainer", "Wrong-SECRET-SENTINEL")).statusCode());
    }

    @Test void actualRepositoryCrudSpecificBookingAndReviewErrors() throws Exception {
        long artist = artist();
        var update = Map.of("name", "Updated " + artist, "biography", "Updated biography", "country", "Georgia");
        assertEquals(200, api("PUT", "/api/artists/" + artist, update, admin()).statusCode());
        long concert = concert(artist, 1); String user = register();
        var booked = api("POST", "/api/bookings/concerts/" + concert, Map.of("quantity", 1), user);
        long booking = id(booked);
        var soldOut = api("POST", "/api/bookings/concerts/" + concert, Map.of("quantity", 1), user);
        assertEquals(409, soldOut.statusCode()); assertTrue(soldOut.body().contains("Not enough tickets"));
        assertEquals("booking.quantity", assertThrows(BusinessException.class, () -> bookings.reserveTickets(1L, concert, 21)).getKey());
        assertEquals(200, api("PUT", "/api/bookings/" + booking + "/cancel", null, user).statusCode());
        long album = id(api("POST", "/api/albums", Map.of("title", "Fixture", "releaseYear", 2020, "artistId", artist), admin()));
        long review = id(api("POST", "/api/reviews/albums/" + album, Map.of("rating", 5, "comment", "Review fixture"), user));
        var duplicate = api("POST", "/api/reviews/albums/" + album, Map.of("rating", 5, "comment", "Duplicate"), user);
        assertEquals(409, duplicate.statusCode()); assertTrue(duplicate.body().contains("already reviewed"));
        assertEquals(204, api("DELETE", "/api/reviews/" + review, null, user).statusCode());
        var deleted = api("DELETE", "/api/albums/" + album, null, admin());
        assertEquals(204, deleted.statusCode()); assertTrue(deleted.headers().firstValue("X-Status-Message").isPresent());
        long disposable = artist();
        assertEquals(204, api("DELETE", "/api/artists/" + disposable, null, admin()).statusCode());
    }

    @Test void usernameConflictAndPastConcertKeepSpecificMessages() throws Exception {
        String username = "taken" + UUID.randomUUID().toString().substring(0, 8);
        var registration = Map.of("username", username, "email", username + "@example.org", "password", "Test-only-User-123");
        id(api("POST", "/api/auth/register", registration, null));
        var taken = api("POST", "/api/auth/register", registration, null);
        assertEquals(409, taken.statusCode()); assertTrue(taken.body().contains("Username already exists"));
        var artist = new Artist("Past fixture", "Biography", "Georgia");
        artist = artistRepository.save(artist);
        var past = concertRepository.save(new Concert("Past", "Hall", "Tbilisi", LocalDateTime.now().minusDays(1),
                BigDecimal.TEN, 100, artist));
        var response = api("POST", "/api/bookings/concerts/" + past.getId(), Map.of("quantity", 1), admin());
        assertEquals(409, response.statusCode()); assertTrue(response.body().contains("Cannot book a past concert"));
    }
    @Autowired ArtistRepository artistRepository;

    @Test void invalidWebsiteUrlValuesReturnLocalized400WithoutErrorLogs() throws Exception {
        Path errorLog = Path.of("target/test-logs/application.log.error");
        long originalSize = Files.size(errorLog);
        for (String language : List.of("ka", "en")) {
            for (String path : List.of("/albums/abc", "/artists/abc", "/concerts/abc",
                    "/albums?page=abc", "/concerts?fromDate=abc", "/concerts?size=abc")) {
                String url = path + (path.contains("?") ? "&" : "?") + "lang=" + language;
                var response = request("GET", url, null, null, language, null);
                assertEquals(400, response.statusCode(), path);
                assertTrue(response.body().contains(messages.get("status.400", Locale.forLanguageTag(language))), path);
            }
        }
        assertEquals(originalSize, Files.size(errorLog), "Invalid URL values must not produce ERROR entries");
    }

    @Test void websiteMissingResourcesAndFriendlyUploadErrors() throws Exception {
        for (String path : List.of("/albums/999999", "/artists/999999", "/concerts/999999")) {
            var response = request("GET", path, null, null, "en", null);
            assertEquals(404, response.statusCode(), path); assertFalse(response.body().contains("Exception"));
        }
        long artist = artist(); long album = id(api("POST", "/api/albums", Map.of("title", "Upload", "releaseYear", 2020, "artistId", artist), admin()));
        login(); String token = csrf("/maintenance");
        String boundary = "SubmissionBoundary";
        String invalid = "--" + boundary + "\r\nContent-Disposition: form-data; name=\"file\"; filename=\"image.png\"\r\nContent-Type: image/png\r\n\r\nnot-an-image\r\n--" + boundary + "--\r\n";
        var badImage = request("POST", "/maintenance/albums/" + album + "/cover?_csrf=" + token,
                invalid, null, "en", "multipart/form-data; boundary=" + boundary);
        assertEquals(302, badImage.statusCode());
        var feedback = request("GET", "/maintenance", null, null, "en", null);
        assertTrue(feedback.body().contains("not a valid image"));
        String large = invalid.replace("not-an-image", "x".repeat(5 * 1024 * 1024 + 1));
        var tooLarge = request("POST", "/maintenance/albums/" + album + "/cover?_csrf=" + csrf("/maintenance"),
                large, null, "en", "multipart/form-data; boundary=" + boundary);
        assertEquals(413, tooLarge.statusCode()); assertTrue(tooLarge.body().contains(messages.get("upload.large", Locale.ENGLISH)), tooLarge.body());
    }

    @Test void concurrencyAndSanitizedStackTraceAreMapped() throws Exception {
        var request = new MockHttpServletRequest("GET", "/api/concerts/1"); request.addHeader("Accept-Language", "en");
        var conflict = new ObjectOptimisticLockingFailureException(Concert.class, 1L);
        assertEquals(409, apiErrors.concurrent(conflict, request).getStatusCode().value());
        request.setRequestURI("/concerts/1");
        assertEquals(409, webErrors.handle(conflict, request).getStatus().value());
        apiErrors.unexpected(new IllegalStateException("DO-NOT-LOG-SECRET", new RuntimeException("HIDDEN-CAUSE")), request);
        String error = Files.readString(Path.of("target/test-logs/application.log.error"));
        assertTrue(error.contains("SubmissionIntegrationTest.java:"));
        assertFalse(error.contains("DO-NOT-LOG-SECRET")); assertFalse(error.contains("HIDDEN-CAUSE"));
    }
}
