package kr.devslab.example.devslabkit;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import kr.devslab.kit.access.PermissionChecker;
import kr.devslab.kit.audit.AuditEventPublisher;
import kr.devslab.kit.identity.PasswordHasher;
import kr.devslab.kit.menu.MenuProvider;
import kr.devslab.kit.tenant.TenantResolver;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.context.annotation.Import;

/**
 * Proves the starter wires the whole platform into a plain consumer app: the
 * context boots against real Postgres + Redis (Testcontainers) and the key
 * platform beans are present and usable.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class DevslabKitDemoApplicationTests {

    @LocalServerPort
    private int port;

    @Autowired
    private TenantResolver tenantResolver;

    @Autowired
    private PermissionChecker permissionChecker;

    @Autowired
    private MenuProvider menuProvider;

    @Autowired
    private AuditEventPublisher auditEventPublisher;

    @Autowired
    private PasswordHasher passwordHasher;

    @Test
    void platformBeansAreAutoConfigured() {
        assertThat(tenantResolver).isNotNull();
        assertThat(permissionChecker).isNotNull();
        assertThat(menuProvider).isNotNull();
        assertThat(auditEventPublisher).isNotNull();
        assertThat(passwordHasher).isNotNull();
    }

    @Test
    void singleTenantResolvesTheDefaultTenant() {
        assertThat(tenantResolver.resolve().tenantId().value()).isEqualTo("default");
    }

    @Test
    void bcryptPasswordHasherRoundTrips() {
        String hash = passwordHasher.hash("hunter2");
        assertThat(passwordHasher.matches("hunter2", hash)).isTrue();
        assertThat(passwordHasher.matches("nope", hash)).isFalse();
    }

    @Test
    void bootstrapAdminCanLogIn() throws Exception {
        HttpResponse<String> response = send(HttpRequest.newBuilder(uri("/admin/api/v1/auth/login"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(
                        "{\"tenantId\":\"default\",\"loginId\":\"admin\",\"rawPassword\":\"admin\"}")));

        assertThat(response.statusCode()).isEqualTo(200);
    }

    /** Since devslab-kit 0.6.0 a missing token is 401; 403 only means "not permitted". */
    @Test
    void adminApiWithoutATokenIsUnauthorized() throws Exception {
        assertThat(send(HttpRequest.newBuilder(uri("/admin/api/v1/users"))).statusCode()).isEqualTo(401);
    }

    private URI uri(String path) {
        return URI.create("http://localhost:" + port + path);
    }

    private static HttpResponse<String> send(HttpRequest.Builder request) throws Exception {
        try (HttpClient client = HttpClient.newHttpClient()) {
            return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
        }
    }
}
