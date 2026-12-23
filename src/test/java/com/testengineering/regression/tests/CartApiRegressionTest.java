package com.testengineering.regression.tests;

import com.testengineering.regression.base.BaseApiTest;
import com.testengineering.regression.client.CartApiClient;
import com.testengineering.regression.model.CartCreateRequest;
import com.testengineering.regression.model.CartItemRequest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Alışveriş Sepeti (Carts API) otomatik regresyon testleri.
 * İç içe (nested) JSON Request Body ile POST çağrımı ve fiyat/indirim iş kurallarını doğrular.
 *
 * @author Semih Berke Kolatan (24097002) - Bilişim Sistemleri ve Teknolojileri
 */
@Tag("regression")
@DisplayName("Alışveriş Sepeti Servisi (Carts API) Otomatik Regresyon Testleri")
class CartApiRegressionTest extends BaseApiTest {

    private static CartApiClient cartApiClient;

    @BeforeAll
    static void initClient() {
        cartApiClient = new CartApiClient(requestSpec);
    }

    @Test
    @Tag("smoke")
    @DisplayName("GET /carts/1 -> Sepet detayları, ürün listesi ve indirim tutarlılığı doğrulanmalı")
    void shouldGetCartByIdAndValidateBusinessRules() {
        Response response = cartApiClient.getCartById(1);

        response.then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .time(lessThan(maxResponseTimeMs))
                .body("id", equalTo(1))
                .body("userId", greaterThan(0))
                .body("products", not(empty()))
                .body("totalProducts", greaterThan(0))
                .body("totalQuantity", greaterThan(0));

        double total = response.jsonPath().getDouble("total");
        double discountedTotal = response.jsonPath().getDouble("discountedTotal");

        assertTrue(total > 0, "Sepet toplam tutarı sıfırdan büyük olmalıdır");
        assertTrue(discountedTotal <= total, "İndirimli toplam tutar, indirimsiz toplamdan büyük olamaz");
    }

    @Test
    @Tag("smoke")
    @DisplayName("POST /carts/add -> İç içe JSON Request Body ile sepet oluşturulmalı ve miktarlar hesaplanmalı")
    void shouldCreateCartWithNestedJsonRequestBody() {
        CartCreateRequest cartRequest = new CartCreateRequest(
                1,
                List.of(
                        new CartItemRequest(1, 2),
                        new CartItemRequest(50, 1)
                )
        );

        Response response = cartApiClient.createCart(cartRequest);

        response.then()
                // 1. Status Code kontrolü
                .statusCode(201)
                .contentType(ContentType.JSON)
                // 2. X süre altında cevap dönüldüğünün kontrolü
                .time(lessThan(maxResponseTimeMs))
                // 3. Response Body içerisinde beklenen değer kontrolleri
                .body("id", greaterThan(0))
                .body("userId", equalTo(1))
                .body("totalProducts", equalTo(2))
                .body("totalQuantity", equalTo(3))
                .body("products.size()", equalTo(2))
                .body("products[0].id", equalTo(1))
                .body("products[0].quantity", equalTo(2))
                .body("products[1].id", equalTo(50))
                .body("products[1].quantity", equalTo(1));

        double calculatedTotal = response.jsonPath().getDouble("total");
        assertTrue(calculatedTotal > 0, "Oluşturulan sepetin toplam tutarı otomatik hesaplanmalıdır");
    }
}
