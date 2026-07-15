package com.shrnk.backend.link;

import com.shrnk.backend.TestcontainersConfiguration;
import com.shrnk.backend.analytics.ClickEvent;
import com.shrnk.backend.analytics.ClickEventRepository;
import com.shrnk.backend.user.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * End-to-end flow against a real MySQL (via {@link TestcontainersConfiguration}):
 * register → create a short link (authenticated) → follow the code → assert the
 * redirect and that a {@link ClickEvent} row was persisted with the request's
 * referer/user-agent. Exercises the full web + security + persistence stack.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CreateRedirectClickFlowIntegrationTest {

    @Autowired
    private TestRestTemplate rest;

    @Autowired
    private LinkRepository linkRepository;

    @Autowired
    private ClickEventRepository clickEventRepository;

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        // RANDOM_PORT runs the server on its own thread, so a test-managed transaction
        // can't roll back its writes — clean the tables explicitly for isolation
        // (click_event first: it FK-references link, which FK-references app_user).
        clickEventRepository.deleteAll();
        linkRepository.deleteAll();
        userRepository.deleteAll();

        // We want to observe the 302 itself, not chase it to the (external) target URL.
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory() {
            @Override
            protected void prepareConnection(HttpURLConnection connection, String httpMethod) throws IOException {
                super.prepareConnection(connection, httpMethod);
                connection.setInstanceFollowRedirects(false);
            }
        };
        rest.getRestTemplate().setRequestFactory(factory);
    }

    @Test
    void createLinkThenFollowingItRecordsAClick() {
        // 1. Register a user and take the returned JWT.
        ResponseEntity<Map<String, Object>> register = rest.exchange(
                "/api/auth/register", HttpMethod.POST,
                new HttpEntity<>(Map.of("email", "flow@shrnk.test", "password", "password123")),
                mapType());
        assertThat(register.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        String token = (String) register.getBody().get("token");
        assertThat(token).isNotBlank();

        // 2. Create a short link as that user.
        String originalUrl = "https://example.com/destination";
        HttpHeaders authHeaders = new HttpHeaders();
        authHeaders.setBearerAuth(token);
        authHeaders.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<Map<String, Object>> create = rest.exchange(
                "/api/links", HttpMethod.POST,
                new HttpEntity<>(Map.of("url", originalUrl), authHeaders),
                mapType());
        assertThat(create.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        String shortCode = (String) create.getBody().get("shortCode");
        assertThat(shortCode).isNotBlank();

        Link link = linkRepository.findByShortCode(shortCode).orElseThrow();
        assertThat(clickEventRepository.count()).isZero();

        // 3. Follow the short code (public), passing referer + user-agent.
        HttpHeaders clickHeaders = new HttpHeaders();
        clickHeaders.set(HttpHeaders.REFERER, "https://twitter.com");
        clickHeaders.set(HttpHeaders.USER_AGENT, "JUnit-Test-Agent/1.0");
        ResponseEntity<Void> redirect = rest.exchange(
                "/" + shortCode, HttpMethod.GET, new HttpEntity<>(clickHeaders), Void.class);

        assertThat(redirect.getStatusCode()).isEqualTo(HttpStatus.FOUND);
        assertThat(redirect.getHeaders().getLocation()).hasToString(originalUrl);

        // 4. The click was recorded against the right link, with the request metadata.
        List<ClickEvent> events = clickEventRepository.findAll();
        assertThat(events).hasSize(1);
        ClickEvent event = events.get(0);
        assertThat(event.getLink().getId()).isEqualTo(link.getId());
        assertThat(event.getReferer()).isEqualTo("https://twitter.com");
        assertThat(event.getUserAgent()).isEqualTo("JUnit-Test-Agent/1.0");
        assertThat(event.getCountry()).isNull();
        assertThat(event.getClickedAt()).isNotNull();
    }

    @Test
    void followingAnUnknownCodeReturns404AndRecordsNoClick() {
        ResponseEntity<Void> redirect = rest.exchange(
                "/does-not-exist", HttpMethod.GET, HttpEntity.EMPTY, Void.class);

        assertThat(redirect.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(clickEventRepository.count()).isZero();
    }

    private static org.springframework.core.ParameterizedTypeReference<Map<String, Object>> mapType() {
        return new org.springframework.core.ParameterizedTypeReference<>() {
        };
    }
}
