package com.pas.apigateway;

import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Map;
import java.util.List;
import org.springframework.cloud.client.DefaultServiceInstance;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.cloud.client.discovery.simple.reactive.SimpleReactiveDiscoveryProperties;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {"eureka.client.enabled=false",
                "spring.cloud.gateway.httpclient.response-timeout=300ms"})
class ApiGatewayApplicationTests {
    private static final ExecutorService executor = Executors.newFixedThreadPool(4);
    private static final AtomicInteger upstreamCalls = new AtomicInteger();
    private static final HttpServer first = startUpstream();
    private static final HttpServer second = startUpstream();
    private static final HttpServer cadastro = startUpstream();
    private static final HttpServer registro = startUpstream();
    @LocalServerPort int port;
    @Autowired SimpleReactiveDiscoveryProperties discovery;
    private final HttpClient http = HttpClient.newHttpClient();

    private static HttpServer startUpstream() {
        try {
            HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
            server.setExecutor(executor);
            server.createContext("/", exchange -> {
                upstreamCalls.incrementAndGet();
                String path = exchange.getRequestURI().getPath();
                int status = path.contains("/ZZZ") ? 404 : path.contains("/invalid") ? 400 : 200;
                if (path.endsWith("/slow")) {
                    try { Thread.sleep(800); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                }
                String json = "{\"receivedPath\":\"" + path + "\",\"query\":\""
                        + exchange.getRequestURI().getRawQuery() + "\",\"environment\":\""
                        + server.getAddress().getPort() + "\"}";
                byte[] bytes = json.getBytes(StandardCharsets.UTF_8);
                exchange.getResponseHeaders().set("Content-Type", "application/json");
                exchange.getResponseHeaders().set("X-Upstream", "stub");
                try {
                    exchange.sendResponseHeaders(status, bytes.length);
                    exchange.getResponseBody().write(bytes);
                } finally { exchange.close(); }
            });
            server.start(); return server;
        } catch (java.io.IOException e) { throw new IllegalStateException(e); }
    }

    @DynamicPropertySource
    static void instances(DynamicPropertyRegistry registry) {
        for (String service : new String[]{"planos-voo-backend"}) {
            registry.add("spring.cloud.discovery.client.simple.instances." + service + "[0].uri",
                    () -> "http://127.0.0.1:" + first.getAddress().getPort());
            registry.add("spring.cloud.discovery.client.simple.instances." + service + "[1].uri",
                    () -> "http://127.0.0.1:" + second.getAddress().getPort());
        }
    }

    @DynamicPropertySource
    static void cadastroInstance(DynamicPropertyRegistry registry) {
        registry.add("spring.cloud.discovery.client.simple.instances.cadastro-service[0].uri",
                () -> "http://127.0.0.1:" + cadastro.getAddress().getPort());
    }

    @AfterAll
    static void stopUpstreams() { first.stop(0); second.stop(0); cadastro.stop(0); registro.stop(0); executor.shutdownNow(); }

    private HttpResponse<String> get(String path) throws Exception {
        return http.send(HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path)).GET().build(),
                HttpResponse.BodyHandlers.ofString());
    }

    @Test
    void preservesPublicPathsQueryAndResponseHeaders() throws Exception {
        var conversion = get("/api/planos-voo?source=lesson");
        assertThat(conversion.statusCode()).isEqualTo(200);
        assertThat(conversion.body()).contains("/api/planos-voo",
                "\"query\":\"source=lesson\"");
        assertThat(conversion.headers().firstValue("X-Upstream")).contains("stub");
        var exchange = get("/api/aeroportos");
        assertThat(exchange.statusCode()).isEqualTo(200);
        assertThat(exchange.body()).contains("/api/aeroportos");
    }

    @Test
    void balancesRequestsAcrossKnownInstances() throws Exception {
        var seen = new HashSet<String>();
        for (int i = 0; i < 6; i++) {
            var response = get("/api/planos-voo");
            assertThat(response.statusCode()).isEqualTo(200);
            for (HttpServer server : new HttpServer[]{first, second}) {
                String id = String.valueOf(server.getAddress().getPort());
                if (response.body().contains("\"environment\":\"" + id + "\"")) { seen.add(id); }
            }
        }
        assertThat(seen).hasSize(2);
    }

    @Test
    void routesAreExplicitAndDoNotPublishEveryDiscoveredService() throws Exception {
        int before = upstreamCalls.get();
        for (String path : new String[]{"/naming-server/", "/eureka/apps", "/unpublished",
                "/planos-voo-backend/api/aeroportos", "/api/inexistente"}) {
            assertThat(get(path).statusCode()).as(path).isEqualTo(404);
        }
        assertThat(upstreamCalls.get()).isEqualTo(before);
    }

    @Test
    void preservesBackendErrorStatuses() throws Exception {
        assertThat(get("/api/aeroportos/ZZZ").statusCode()).isEqualTo(404);
        assertThat(get("/api/planos-voo/invalid").statusCode()).isEqualTo(400);
    }

    @Test
    void noInstancesReturns503AndSubsequentDiscoveryRecovers() throws Exception {
        var original = Map.of("planos-voo-backend", List.of(
                new DefaultServiceInstance("backend-1", "planos-voo-backend",
                        "127.0.0.1", first.getAddress().getPort(), false),
                new DefaultServiceInstance("backend-2", "planos-voo-backend",
                        "127.0.0.1", second.getAddress().getPort(), false)),
                "cadastro-service", List.of(
                new DefaultServiceInstance("cadastro-1", "cadastro-service",
                        "127.0.0.1", cadastro.getAddress().getPort(), false)),
                "registro-service", List.of(
                new DefaultServiceInstance("registro-1", "registro-service",
                        "127.0.0.1", registro.getAddress().getPort(), false)));
        discovery.setInstances(Map.of());
        try { assertThat(get("/api/planos-voo").statusCode()).isEqualTo(503); }
        finally { discovery.setInstances(original); }
        assertThat(get("/api/planos-voo").statusCode()).isEqualTo(200);
    }

    @Test
    void responseTimeoutReturns504() throws Exception {
        assertThat(get("/api/planos-voo/slow").statusCode()).isEqualTo(504);
    }

    @Test
    void administrativeRoutesAreNotExposedByDefault() throws Exception {
        assertThat(get("/actuator/health").statusCode()).isEqualTo(200);
        assertThat(get("/actuator/gateway/routes").statusCode()).isEqualTo(404);
    }

    @Test
    void routesCadastroAndGestaoToDifferentServices() throws Exception {
        for (String path : List.of(
                "/api/aeroportos",
                "/api/aeroportos/POA/vagas",
                "/api/aerovias",
                "/api/aerovias/R1")) {
            var response = get(path);
            assertThat(response.statusCode()).isEqualTo(200);
            assertThat(response.body()).contains(
                    "\"environment\":\"" + cadastro.getAddress().getPort() + "\"");
        }

        var response = get("/api/planos-voo");
        assertThat(response.statusCode()).isEqualTo(200);
        assertThat(response.body()).doesNotContain(
                "\"environment\":\"" + cadastro.getAddress().getPort() + "\"");
    }

    @DynamicPropertySource
    static void registroInstance(DynamicPropertyRegistry registry) {
        registry.add("spring.cloud.discovery.client.simple.instances.registro-service[0].uri",
                () -> "http://127.0.0.1:" + registro.getAddress().getPort());
    }

    @Test
    void routesRegistroToIndependentService() throws Exception {
        for (String path : List.of(
                "/api/registros",
                "/api/registros/123")) {
            var response = get(path);
            assertThat(response.statusCode()).isEqualTo(200);
            assertThat(response.body()).contains(
                    "\"environment\":\"" + registro.getAddress().getPort() + "\"");
        }
    }
}
