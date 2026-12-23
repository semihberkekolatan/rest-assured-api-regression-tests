package com.testengineering.regression.client;

import com.testengineering.regression.config.ApiEndpoints;
import com.testengineering.regression.model.ProductRequest;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

/**
 * Ürün (Product) servisi HTTP çağrılarını soyutlayan API İstemci sınıfı (Service Object Pattern).
 * Test sınıflarının HTTP detaylarından arındırılıp yalnızca doğrulamalara (assertions) odaklanmasını sağlar.
 */
public class ProductApiClient {

    private final RequestSpecification spec;

    public ProductApiClient(RequestSpecification spec) {
        this.spec = spec;
    }

    public Response getProductById(int productId) {
        return given()
                .spec(spec)
                .pathParam("id", productId)
                .when()
                .get(ApiEndpoints.PRODUCT_BY_ID);
    }

    public Response getProductsWithPagination(int limit, int skip) {
        return given()
                .spec(spec)
                .queryParam("limit", limit)
                .queryParam("skip", skip)
                .when()
                .get(ApiEndpoints.PRODUCTS);
    }

    public Response searchProducts(String keyword) {
        return given()
                .spec(spec)
                .queryParam("q", keyword)
                .when()
                .get(ApiEndpoints.PRODUCT_SEARCH);
    }

    public Response createProduct(ProductRequest requestBody) {
        return given()
                .spec(spec)
                .body(requestBody)
                .when()
                .post(ApiEndpoints.PRODUCT_ADD);
    }

    public Response updateProduct(int productId, ProductRequest requestBody) {
        return given()
                .spec(spec)
                .pathParam("id", productId)
                .body(requestBody)
                .when()
                .put(ApiEndpoints.PRODUCT_BY_ID);
    }

    public Response deleteProduct(int productId) {
        return given()
                .spec(spec)
                .pathParam("id", productId)
                .when()
                .delete(ApiEndpoints.PRODUCT_BY_ID);
    }
}
