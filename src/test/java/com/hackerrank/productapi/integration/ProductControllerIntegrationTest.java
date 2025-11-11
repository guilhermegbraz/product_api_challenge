package com.hackerrank.productapi.integration;

import com.hackerrank.productapi.adapter.in.web.dto.ApiError;
import com.hackerrank.productapi.adapter.in.web.dto.PageResponse;
import com.hackerrank.productapi.adapter.in.web.dto.ProductResponseDto;
import com.hackerrank.productapi.application.port.in.model.ProductComparisonResponse;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.test.context.TestPropertySource;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

import static com.hackerrank.productapi.testdata.ProductTestData.createProductCmdProduct_001_ok;
import static com.hackerrank.productapi.testdata.ProductTestData.createProductCmdProduct_003_ok;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Full integration test for ProductController.
 * It starts the full Spring context, sends real HTTP requests,
 * and interacts with the CSV persistence layer.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource("classpath:application-test.properties")
class ProductControllerIntegrationTest {

    @Autowired
    private TestRestTemplate restTemplate;



    private final String baseUrl= "/products";

    @BeforeEach
    public void setup() {
        restTemplate.getRestTemplate().setRequestFactory(new HttpComponentsClientHttpRequestFactory());
    }

    @AfterEach
    void cleanup() throws IOException {
        restTemplate.delete(baseUrl + "/erase");
    }

    @Test
    @Order(1)
    @DisplayName("Should create a product successfully")
    void shouldCreateProductSuccessfully() {
        Map<String, Object> body = Map.of(
                "name", "Test Product",
                "description", "Some desc",
                "price", "99.99",
                "rating", "4.5"
        );

        ResponseEntity<HashMap> response = restTemplate.postForEntity(baseUrl, body, HashMap.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(Objects.requireNonNull(response.getBody())).containsKeys("id");
    }

    @Test
    @Order(2)
    @DisplayName("Should patch product price successfully")
    void shouldPatchProductSuccessfully() {
        // create first
        Map<String, Object> createBody = Map.of(
                "name", "Patchable Product",
                "description", "Original",
                "price", "50.00",
                "rating", "4.0"
        );
        ResponseEntity<HashMap> created = restTemplate.postForEntity(baseUrl, createBody, HashMap.class);
        assertThat(created).isNotNull();
        assertThat(Objects.requireNonNull(created.getBody())).containsKeys("id");

        // patch
        Map<String, Object> patchBody = Map.of("price", "79.90");
        HttpEntity<Map<String, Object>> patchEntity = new HttpEntity<>(patchBody, jsonHeaders());

        ResponseEntity<ProductResponseDto> response = restTemplate.exchange(
                baseUrl + "/" + created.getBody().get("id"),
                HttpMethod.PATCH,
                patchEntity,
                ProductResponseDto.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().price()).isEqualTo("79.90");
    }

    @Test
    @Order(3)
    @DisplayName("Should delete product and return 404 when fetching it again")
    void shouldDeleteProductSuccessfully() {

        Map<String, Object> createBody = Map.of(
                "name", "Deletable Product",
                "description", "Desc",
                "price", "49.99",
                "rating", "3.5"
        );
        ResponseEntity<HashMap> createProductResponse = restTemplate.postForEntity(baseUrl, createBody, HashMap.class);
        assertThat(createProductResponse.getBody()).isNotNull();
        String createdProductId = createProductResponse.getBody().get("id").toString();

        restTemplate.delete(baseUrl + "/" + createdProductId);


        ResponseEntity<ApiError> response = restTemplate.getForEntity(baseUrl + "/" + createdProductId, ApiError.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    }

    @Test
    @Order(4)
    @DisplayName("Should list all created products")
    void shouldListProducts() {
        // create few products
        for (int i = 0; i < 5; i++) {
            Map<String, Object> body = Map.of(
                    "name", "Product " + i,
                    "description", "Desc " + i,
                    "price", String.valueOf(10 + i),
                    "rating", "4.0"
            );
            restTemplate.postForEntity(baseUrl, body, Map.class);
        }

        ResponseEntity<PageResponse> response = restTemplate.getForEntity(baseUrl + "?page=1&size=3", PageResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().content()).hasSize(3);
        assertThat(response.getBody().totalCount()).isEqualTo(5);
    }


    @Test
    @Order(5)
    @DisplayName("Should list all created products")
    void shouldEraseAllProducts() {
        // create few products
        for (int i = 0; i < 5; i++) {
            Map<String, Object> body = Map.of(
                    "name", "Product " + i,
                    "description", "Desc " + i,
                    "price", String.valueOf(10 + i),
                    "rating", "4.0"
            );
            restTemplate.postForEntity(baseUrl, body, Map.class);
        }

        ResponseEntity<PageResponse> response = restTemplate.getForEntity(baseUrl, PageResponse.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().content()).hasSize(5);
        assertThat(response.getBody().totalCount()).isEqualTo(5);

        restTemplate.delete(baseUrl + "/erase");

        ResponseEntity<PageResponse> response2 = restTemplate.getForEntity(baseUrl, PageResponse.class);
        assertThat(response2.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response2.getBody().content()).hasSize(0);
        assertThat(response2.getBody().totalCount()).isEqualTo(0);
    }

    @Test
    @DisplayName("Should compare products successfully")
    void shouldCompareroductsSuccessfully() {
        ResponseEntity<HashMap> product1 = restTemplate.postForEntity(baseUrl, createProductCmdProduct_001_ok().build(), HashMap.class);
        ResponseEntity<HashMap> product2 = restTemplate.postForEntity(baseUrl, createProductCmdProduct_003_ok().build(), HashMap.class);

        ResponseEntity<ProductComparisonResponse> response = restTemplate.getForEntity(
                baseUrl + "/compare?ids=" + product1.getBody().get("id") + "&ids=" + product2.getBody().get("id"),
                ProductComparisonResponse.class
        );

        assertThat(response).isNotNull();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().comparedProducts()).hasSize(2);
        assertThat(response.getBody().attributesComparison()).isNotNull();
        assertThat(response.getBody().specificationsComparison()).isNotNull();
    }

    // TODO: create test cenarios to check API error responses (invalid product creation, invalid product patch...)

    private HttpHeaders jsonHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        return headers;
    }
}
