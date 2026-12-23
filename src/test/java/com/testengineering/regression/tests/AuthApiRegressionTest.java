package com.testengineering.regression.tests;

import com.testengineering.regression.base.BaseApiTest;
import com.testengineering.regression.client.AuthApiClient;
import com.testengineering.regression.config.ConfigManager;
import com.testengineering.regression.model.LoginRequest;
import com.testengineering.regression.model.LoginResponse;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Kimlik Doğrulama (Authentication) servisi otomatik regresyon testleri.
 * Uçtan uca (POST Login -> JWT Token üretimi -> GET /auth/me korumalı endpoint) akışını
 * ve hatalı giriş / yetkisiz erişim negatif senaryolarını doğrular.
 *
 * @author Semih Berke Kolatan (24097002) - Bilişim Sistemleri ve Teknolojileri
 */
@Tag("regression")
@DisplayName("Kimlik Doğrulama Servisi (Auth API) Otomatik Regresyon Testleri")
class AuthApiRegressionTest extends BaseApiTest {

    private static AuthApiClient authApiClient;

    @BeforeAll
    static void initClient() {
        authApiClient = new AuthApiClient(requestSpec);
    }

    @Test
    @Tag("smoke")
    @DisplayName("POST /auth/login & GET /auth/me -> Başarılı giriş sonrası JWT Token ile kullanıcı profili alınabilmeli")
    void shouldLoginWithJsonBodyAndFetchProtectedUserProfile() {
        String validUsername = ConfigManager.get("auth.valid.username");
        String validPassword = ConfigManager.get("auth.valid.password");

        LoginRequest loginRequest = new LoginRequest(validUsername, validPassword, 30);

        // Adım 1: POST /auth/login ile JWT Token al
        Response loginRawResponse = authApiClient.login(loginRequest);

        LoginResponse loginResponse = loginRawResponse
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .time(lessThan(maxResponseTimeMs))
                .extract()
                .as(LoginResponse.class);

        assertAll("Login cevabı alan doğrulamaları",
                () -> assertEquals(validUsername, loginResponse.getUsername()),
                () -> assertNotNull(loginResponse.getAccessToken(), "accessToken null olmamalıdır"),
                () -> assertFalse(loginResponse.getAccessToken().isBlank(), "accessToken boş olmamalıdır"),
                () -> assertNotNull(loginResponse.getEmail(), "Kullanıcı e-posta adresi dönmelidir")
        );

        // Adım 2: Alınan Bearer Token ile GET /auth/me korumalı servisini çağır
        authApiClient.getCurrentUser(loginResponse.getAccessToken())
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .time(lessThan(maxResponseTimeMs))
                .body("id", equalTo(loginResponse.getId()))
                .body("username", equalTo(validUsername))
                .body("email", equalTo(loginResponse.getEmail()));
    }

    @Test
    @DisplayName("POST /auth/login -> Hatalı şifre içeren JSON Request Body ile 400 Bad Request dönmeli (Negatif Test)")
    void shouldReturn400WhenPasswordIsInvalid() {
        LoginRequest invalidLogin = new LoginRequest(
                ConfigManager.get("auth.valid.username"),
                "yanlis_sifre_12345",
                30
        );

        authApiClient.login(invalidLogin)
                .then()
                .statusCode(400)
                .time(lessThan(maxResponseTimeMs))
                .body("message", not(emptyOrNullString()));
    }

    @Test
    @DisplayName("GET /auth/me -> Authorization token olmadan çağrıldığında 401 Unauthorized dönmeli (Güvenlik Testi)")
    void shouldReturn401WhenAccessingProtectedEndpointWithoutToken() {
        authApiClient.getCurrentUserWithoutToken()
                .then()
                .statusCode(401)
                .time(lessThan(maxResponseTimeMs))
                .body("message", not(emptyOrNullString()));
    }
}
