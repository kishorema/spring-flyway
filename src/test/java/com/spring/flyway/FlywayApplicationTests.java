package com.spring.flyway;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

@Testcontainers
@AutoConfigureRestTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FlywayApplicationTests {

    @Container
    @ServiceConnection
    private static final PostgreSQLContainer POSTGRES = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    private RestTestClient restTestClient;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void postgresMigrationsApplyAndSeedData() {
        Integer appliedMigrations = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM flyway_schema_history WHERE success = true", Integer.class);

        assertThat(appliedMigrations).isEqualTo(9);
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM users", Integer.class)).isEqualTo(3);
        assertThat(jdbcTemplate.queryForObject("SELECT COUNT(*) FROM products", Integer.class)).isEqualTo(4);
    }

    @Test
    void prometheusEndpointExposesDatabaseMetrics() {
        restTestClient.get().uri("/actuator/prometheus")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .value(body -> assertThat(body)
                        .contains(
                                "hikaricp_connections_active",
                                "hikaricp_connections_idle",
                                "hikaricp_connections_max",
                                "hikaricp_connections_acquire_seconds_count",
                                "hikaricp_connections_usage_seconds_count",
                                "hikaricp_connections_creation_seconds_count",
                                "hikaricp_connections_timeout_total",
                                "hibernate_sessions_open",
                                "hibernate_transactions_total",
                                "hibernate_statements_total"));
    }

    @Test
    void productApiPersistsProductWithDatabaseGeneratedId() {
        Map<String, Object> product = Map.of(
                "name", "Test product",
                "description", "Created by the PostgreSQL integration test",
                "price", new BigDecimal("12.34"),
                "stock", 5);

        restTestClient.post().uri("/api/products")
                .body(product)
                .exchange()
                .expectStatus().isOk()
                .expectBody(new ParameterizedTypeReference<Map<String, Object>>() {})
                .value(created -> {
                    assertThat(created.get("id")).isInstanceOf(Number.class);
                    Number productId = (Number) created.get("id");

                    restTestClient.get().uri("/api/products/{id}", productId.longValue())
                            .exchange()
                            .expectStatus().isOk()
                            .expectBody(new ParameterizedTypeReference<Map<String, Object>>() {})
                            .value(fetched -> assertThat(fetched).containsEntry("name", "Test product"));
                });
    }
}
