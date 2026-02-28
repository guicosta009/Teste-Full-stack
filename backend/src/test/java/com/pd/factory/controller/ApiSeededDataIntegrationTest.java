package com.pd.factory.controller;

import com.pd.factory.dto.OptimalProductionResultDto;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Sanity integration test: context boots, schema and data load, REST endpoints return seeded data.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ApiSeededDataIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    @DisplayName("GET /api/ingredients returns seeded items")
    void getIngredients_returnsSeededItems() {
        var response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/ingredients",
                Object[].class
        );
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().length).isGreaterThan(0);
    }

    @Test
    @DisplayName("GET /api/products?withCompositions=true returns items with compositions")
    void getProductsWithCompositions_returnsSeededItems() {
        var response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/products?withCompositions=true",
                Object[].class
        );
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().length).isGreaterThan(0);
    }

    @Test
    @DisplayName("GET /api/production/optimize returns 200 with totalProfit >= 0 and items not null")
    void getProductionOptimize_returnsValidResult() {
        var response = restTemplate.getForEntity(
                "http://localhost:" + port + "/api/production/optimize",
                OptimalProductionResultDto.class
        );
        assertThat(response.getStatusCode().is2xxSuccessful()).isTrue();
        OptimalProductionResultDto body = response.getBody();
        assertThat(body).isNotNull();
        assertThat(body.getEstimatedTotalProfit()).isNotNull();
        assertThat(body.getEstimatedTotalProfit().signum() >= 0).isTrue();
        assertThat(body.getSuggestedProducts()).isNotNull();
        assertThat(body.getSuggestedProducts().size())
                .as("Seeded data should allow at least 3 products for Top 1/2/3 cards")
                .isGreaterThanOrEqualTo(3);
    }
}
