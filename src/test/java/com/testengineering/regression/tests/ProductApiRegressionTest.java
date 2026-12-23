package com.testengineering.regression.tests;

import com.testengineering.regression.base.BaseApiTest;
import com.testengineering.regression.client.ProductApiClient;
import com.testengineering.regression.model.ProductRequest;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static io.restassured.RestAssured.given;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.containsStringIgnoringCase;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.emptyOrNullString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.lessThan;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Ürün (Product) mikroservisi için otomatik API regresyon testi senaryoları.
 *
 * Kapsanan Kontroller:
 * 1. HTTP Status Code doğrulaması (200, 201, 404)
 * 2. Response Body içerisinde beklenen değer ve JSON Schema kontrat kontrolleri
 * 3. Servisin belirlenen SLA süresi (maxResponseTimeMs) altında cevap döndüğünün kontrolü
 * 4. GET, POST (JSON Request Body ile), PUT ve DELETE örnekleri
 *
 * @author Semih Berke Kolatan (24097002) - Bilişim Sistemleri ve Teknolojileri
 */
@Tag("regression")
@DisplayName("Ürün Servisi (Products API) Otomatik Regresyon Testleri")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductApiRegressionTest extends BaseApiTest {

    private static ProductApiClient productApiClient;

    @BeforeAll
    static void initClient() {
        productApiClient = new ProductApiClient(requestSpec);
    }

    @Test
    @Order(1)
    @Tag("smoke")
    @DisplayName("GET /products/1 -> Ürün detayı, JSON Schema kontratı ve yanıt süresi doğrulanmalı")
    void shouldGetSingleProductByIdAndValidateContract() {
        productApiClient.getProductById(1)
                .then()
                // 1. Status Code kontrolü
                .statusCode(200)
                .contentType(ContentType.JSON)
                // 2. X süre altında cevap dönüldüğünün kontrolü (SLA)
                .time(lessThan(maxResponseTimeMs))
                // 3. Response Body içerisinde beklenen değer kontrolleri
                .body("id", equalTo(1))
                .body("title", equalTo("Essence Mascara Lash Princess"))
                .body("category", equalTo("beauty"))
                .body("stock", greaterThan(0))
                .body("tags", not(empty()))
                .body("dimensions.width", notNullValue())
                // 4. JSON Schema kontrat regresyon kontrolü
                .body(matchesJsonSchemaInClasspath("schemas/product-schema.json"));
    }

    @Test
    @Order(2)
    @Tag("smoke")
    @DisplayName("POST /products/add -> JSON Request Body ile yeni ürün oluşturulmalı (201 Created)")
    void shouldCreateNewProductWithJsonRequestBody() {
        ProductRequest newProductRequest = new ProductRequest(
                "Kablosuz Mekanik Klavye",
                "RGB aydınlatmalı düşük gecikmeli mekanik oyuncu klavyesi",
                2499.90,
                "electronics",
                "TechPro",
                45
        );

        Response response = productApiClient.createProduct(newProductRequest);

        response.then()
                // 1. Status Code kontrolü
                .statusCode(201)
                .contentType(ContentType.JSON)
                // 2. X süre altında cevap dönüldüğünün kontrolü
                .time(lessThan(maxResponseTimeMs))
                // 3. Response Body içerisinde beklenen değer kontrolleri
                .body("id", notNullValue())
                .body("id", greaterThan(0))
                .body("title", equalTo("Kablosuz Mekanik Klavye"))
                .body("description", equalTo("RGB aydınlatmalı düşük gecikmeli mekanik oyuncu klavyesi"))
                .body("category", equalTo("electronics"))
                .body("brand", equalTo("TechPro"))
                .body("stock", equalTo(45));

        double actualPrice = response.jsonPath().getDouble("price");
        assertEquals(2499.90, actualPrice, 0.01, "Dönen ürün fiyatı gönderilen değerle eşleşmelidir");
    }

    @Test
    @Order(3)
    @DisplayName("GET /products?limit=5&skip=0 -> Sayfalama (pagination) parametreleri doğru çalışmalı")
    void shouldListProductsWithPaginationParameters() {
        productApiClient.getProductsWithPagination(5, 0)
                .then()
                .statusCode(200)
                .time(lessThan(maxResponseTimeMs))
                .body("limit", equalTo(5))
                .body("skip", equalTo(0))
                .body("total", greaterThan(100))
                .body("products.size()", equalTo(5))
                .body("products.id", everyItem(notNullValue()))
                .body("products.title", everyItem(not(emptyOrNullString())));
    }

    @ParameterizedTest(name = "Arama kelimesi ''{0}'' için sonuçlar SLA süresinin altında dönmeli")
    @ValueSource(strings = {"phone", "laptop", "watch"})
    @Order(4)
    @DisplayName("GET /products/search?q={keyword} -> Veri güdümlü (Parameterized) ürün arama testi")
    void shouldSearchProductsByKeyword(String keyword) {
        productApiClient.searchProducts(keyword)
                .then()
                .statusCode(200)
                .time(lessThan(maxResponseTimeMs))
                .body("products", not(empty()))
                .body("total", greaterThan(0));
    }

    @Test
    @Order(5)
    @DisplayName("PUT /products/1 -> JSON Request Body ile mevcut ürün bilgisi güncellenebilmeli")
    void shouldUpdateExistingProductWithJsonRequestBody() {
        ProductRequest updateRequest = new ProductRequest();
        updateRequest.setTitle("Essence Mascara Pro Edition");
        updateRequest.setStock(120);

        productApiClient.updateProduct(1, updateRequest)
                .then()
                .statusCode(200)
                .time(lessThan(maxResponseTimeMs))
                .body("id", equalTo(1))
                .body("title", equalTo("Essence Mascara Pro Edition"))
                .body("stock", equalTo(120));
    }

    @Test
    @Order(6)
    @DisplayName("DELETE /products/1 -> Ürün silme isteği isDeleted=true ve zaman damgası döndürmeli")
    void shouldDeleteProductById() {
        productApiClient.deleteProduct(1)
                .then()
                .statusCode(200)
                .time(lessThan(maxResponseTimeMs))
                .body("id", equalTo(1))
                .body("isDeleted", equalTo(true))
                .body("deletedOn", not(emptyOrNullString()));
    }

    @Test
    @Order(7)
    @DisplayName("GET /products/999999 -> Var olmayan ürün sorgulandığında 404 Not Found dönmeli (Negatif Test)")
    void shouldReturn404WhenProductDoesNotExist() {
        productApiClient.getProductById(999999)
                .then()
                .statusCode(404)
                .time(lessThan(maxResponseTimeMs))
                .body("message", containsStringIgnoringCase("not found"));
    }

    @Test
    @Order(8)
    @DisplayName("Doğrudan Rest Assured Given-When-Then DSL kullanımı ile POST örneği")
    void shouldDemonstrateDirectFluentGivenWhenThenPostCall() {
        String rawJsonBody = """
                {
                  "title": "4K Ultra HD Monitör",
                  "price": 8999,
                  "category": "electronics"
                }
                """;

        given()
                .spec(requestSpec)
                .body(rawJsonBody)
        .when()
                .post("/products/add")
        .then()
                .statusCode(201)
                .time(lessThan(maxResponseTimeMs))
                .body("id", greaterThan(0))
                .body("title", equalTo("4K Ultra HD Monitör"))
                .body("price", equalTo(8999))
                .body("category", equalTo("electronics"));
    }
}
