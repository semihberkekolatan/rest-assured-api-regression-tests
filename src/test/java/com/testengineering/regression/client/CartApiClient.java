package com.testengineering.regression.client;

import com.testengineering.regression.config.ApiEndpoints;
import com.testengineering.regression.model.CartCreateRequest;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

/**
 * Sepet (Cart) servisi HTTP çağrılarını soyutlayan API İstemci sınıfı.
 */
public class CartApiClient {

    private final RequestSpecification spec;

    public CartApiClient(RequestSpecification spec) {
        this.spec = spec;
    }

    public Response getCartById(int cartId) {
        return given()
                .spec(spec)
                .pathParam("id", cartId)
                .when()
                .get(ApiEndpoints.CART_BY_ID);
    }

    public Response createCart(CartCreateRequest requestBody) {
        return given()
                .spec(spec)
                .body(requestBody)
                .when()
                .post(ApiEndpoints.CART_ADD);
    }
}
