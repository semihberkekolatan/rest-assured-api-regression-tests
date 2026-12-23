package com.testengineering.regression.base;

import com.testengineering.regression.config.ConfigManager;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.builder.ResponseSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import io.restassured.specification.ResponseSpecification;
import org.junit.jupiter.api.BeforeAll;

import java.util.Locale;

import static org.hamcrest.Matchers.lessThan;

/**
 * Tüm API regresyon testi sınıflarının miras aldığı temel (Base) test sınıfı.
 * Ortak Base URI, JSON Content-Type, hata durumunda otomatik Request/Response loglama
 * ve SLA yanıt süresi (x ms altında cevap dönülmesi) kurallarını merkezi olarak yapılandırır.
 *
 * @author Semih Berke Kolatan (24097002) - Bilişim Sistemleri ve Teknolojileri
 */
public abstract class BaseApiTest {

    protected static RequestSpecification requestSpec;
    protected static ResponseSpecification slaResponseSpec;
    protected static long maxResponseTimeMs;

    @BeforeAll
    static void setUpRestAssured() {
        // Türkçe işletim sistemlerinde Rest Assured HTTPBuilder'ın "FAILURE" -> "faılure" (ı/i)
        // dönüşüm hatasını önlemek için JVM varsayılan dilini İngilizce olarak sabitliyoruz (hem IDE hem Maven için).
        Locale.setDefault(Locale.ENGLISH);

        String baseUrl = ConfigManager.getBaseUrl();
        maxResponseTimeMs = ConfigManager.getMaxResponseTimeMs();

        RestAssured.baseURI = baseUrl;
        // Doğrulama (assertion) başarısız olduğunda istek ve cevabı konsola otomatik yazdırır
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

        requestSpec = new RequestSpecBuilder()
                .setBaseUri(baseUrl)
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();

        slaResponseSpec = new ResponseSpecBuilder()
                .expectResponseTime(lessThan(maxResponseTimeMs))
                .build();
    }
}
