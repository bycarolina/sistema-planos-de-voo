package com.pas.namingserver;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "eureka.server.use-read-only-response-cache=false")
class NamingServerApplicationTests {
    @LocalServerPort int port;
    private final HttpClient http = HttpClient.newHttpClient();

    private HttpResponse<String> request(String method, String path, String body) throws Exception {
        return http.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                .header("Content-Type", "application/json").header("Accept", "application/json")
                .method(method, body == null ? HttpRequest.BodyPublishers.noBody()
                        : HttpRequest.BodyPublishers.ofString(body)).build(), HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void registrySupportsRegistrationLookupHeartbeatAndCancellation() throws Exception {
        String instance = """
                {"instance":{"instanceId":"test-planos-voo:19000","hostName":"localhost",
                "app":"PLANOS-VOO-BACKEND","ipAddr":"127.0.0.1","status":"UP",
                "port":{"$":19000,"@enabled":"true"},"vipAddress":"planos-voo-backend",
                "dataCenterInfo":{"@class":"com.netflix.appinfo.InstanceInfo$DefaultDataCenterInfo","name":"MyOwn"}}}
                """;
        assertThat(request("POST", "/eureka/apps/PLANOS-VOO-BACKEND", instance).statusCode()).isEqualTo(204);
        try {
            var found = request("GET", "/eureka/apps/PLANOS-VOO-BACKEND", null);
            assertThat(found.statusCode()).isEqualTo(200);
            assertThat(found.body()).contains("test-planos-voo:19000");
            assertThat(request("PUT", "/eureka/apps/PLANOS-VOO-BACKEND/test-planos-voo:19000", null)
                    .statusCode()).isEqualTo(200);
        } finally {
            assertThat(request("DELETE", "/eureka/apps/PLANOS-VOO-BACKEND/test-planos-voo:19000", null)
                    .statusCode()).isEqualTo(200);
        }
        assertThat(request("GET", "/eureka/apps/PLANOS-VOO-BACKEND", null).statusCode()).isEqualTo(404);
    }

    @Test
    void healthIsExposedButMetricsAreRestricted() throws Exception {
        assertThat(request("GET", "/actuator/health", null).statusCode()).isEqualTo(200);
        assertThat(request("GET", "/actuator/metrics", null).statusCode()).isEqualTo(404);
    }
}
