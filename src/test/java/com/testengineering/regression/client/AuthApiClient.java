package com.testengineering.regression.client;

import com.testengineering.regression.config.ApiEndpoints;
import com.testengineering.regression.model.LoginRequest;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

/**
 * Kimlik doğrulama (Auth) servisi HTTP çağrılarını soyutlayan API İstemci sınıfı.
 */
public class AuthApiClient {

    private final RequestSpecification spec;

    public AuthApiClient(RequestSpecification spec) {
        this.spec = spec;
    }

    public Response login(LoginRequest requestBody) {
        return given()
                .spec(spec)
                .body(requestBody)
                .when()
                .post(ApiEndpoints.AUTH_LOGIN);
    }

    public Response getCurrentUser(String bearerToken) {
        return given()
                .spec(spec)
                .header("Authorization", "Bearer " + bearerToken)
                .when()
                .get(ApiEndpoints.AUTH_ME);
    }

    public Response getCurrentUserWithoutToken() {
        return given()
                .spec(spec)
                .when()
                .get(ApiEndpoints.AUTH_ME);
    }
}
