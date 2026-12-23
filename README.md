# Rest Assured ile Otomatik Servis (API) Regresyon Testi Projesi

[![API Automated Regression Tests](https://github.com/semihberkekolatan/rest-assured-api-regression-tests/actions/workflows/regression-tests.yml/badge.svg)](https://github.com/semihberkekolatan/rest-assured-api-regression-tests/actions/workflows/regression-tests.yml)

**Java 17**, **Apache Maven**, **JUnit 5** ve **Rest Assured** kütüphanesi kullanılarak geliştirilmiş, temiz kod ve sürdürülebilir test otomasyonu pratiklerine uygun **Otomatik API Regresyon Testi** projesi.

## Öğrenci ve Proje Bilgileri

| Bilgi | Detay |
| :--- | :--- |
| **Ad Soyad** | Semih Berke Kolatan |
| **Öğrenci Numarası** | 24097002 |
| **Bölüm** | Bilişim Sistemleri ve Teknolojileri |
| **Ders / Proje** | Yazılım Test Mühendisliği Proje Ödevi |
| **GitHub Repository** | [https://github.com/semihberkekolatan/rest-assured-api-regression-tests](https://github.com/semihberkekolatan/rest-assured-api-regression-tests) |
| **Sunum Dosyası** | [`sunum/Yapay_Zeka_Destekli_Yazilim_Test_Muhendisligi.pptx`](sunum/Yapay_Zeka_Destekli_Yazilim_Test_Muhendisligi.pptx) |

---

## 1. Proje Kapsamı ve Teknik Özellikler

| Doğrulama / Özellik | Uygulama Detayı | İlgili Sınıf / Dosya |
| :--- | :--- | :--- |
| **Teknoloji Yığını** | Java 17 + Maven Wrapper (`mvnw`) + JUnit 5.11 + Rest Assured 5.5.7 | `pom.xml` |
| **GET Çağrımları** | Tekil ürün (`GET /products/1`), sayfalama (`?limit=5`), parametrik arama (`@ParameterizedTest`), sepet detayı (`GET /carts/1`), JWT korumalı profil (`GET /auth/me`) | `ProductApiRegressionTest`, `CartApiRegressionTest`, `AuthApiRegressionTest` |
| **POST + Request Body** | POJO JSON Request Body ile ürün oluşturma (`POST /products/add`), iç içe JSON listesi ile sepet oluşturma (`POST /carts/add`), kullanıcı girişi (`POST /auth/login`) ve doğrudan `given-when-then` raw JSON POST örneği | `ProductRequest`, `CartCreateRequest`, `LoginRequest` |
| **Status Code Kontrolleri** | `200 OK`, `201 Created`, `400 Bad Request`, `401 Unauthorized`, `404 Not Found` | Tüm `*RegressionTest` sınıfları |
| **Response Body Kontrolleri** | Hamcrest Matchers (`equalTo`, `greaterThan`, `everyItem`), POJO Deserialization, fiyat/indirim iş kuralları ve **JSON Schema kontrat doğrulaması** | `product-schema.json` ve tüm test sınıfları |
| **Yanıt Süresi Kontrolü (SLA)** | Merkezi `max.response.time.ms` eşiği ile tüm servis çağrımlarında `.time(lessThan(maxResponseTimeMs))` kontrolü | `config.properties`, `BaseApiTest` |
| **Mimari & CI/CD** | Service Object Pattern (`*ApiClient`), merkezi konfigürasyon, negatif & güvenlik testleri, `@Tag("smoke")` / `@Tag("regression")`, GitHub Actions CI/CD | `.github/workflows/regression-tests.yml` |

---

## 2. Proje Mimarisi

Test kodlarının bakımını kolaylaştırmak ve kod tekrarını önlemek amacıyla **Service Object (API Client) Pattern** uygulanmıştır:

```text
rest-assured-api-regression-tests/
├── .github/workflows/
│   └── regression-tests.yml                 # Her push/PR'da çalışan otomatik CI regresyon hattı
├── sunum/
│   └── Yapay_Zeka_Destekli_Yazilim_Test_Muhendisligi.pptx  # Proje sunumu
├── src/test/
│   ├── java/com/testengineering/regression/
│   │   ├── base/
│   │   │   └── BaseApiTest.java             # Ortak RequestSpecification, SLA süresi ve otomatik hata loglama
│   │   ├── config/
│   │   │   ├── ApiEndpoints.java            # Merkezi endpoint sabitleri
│   │   │   └── ConfigManager.java           # config.properties ve CLI (-D) parametre yöneticisi
│   │   ├── model/                           # JSON Request/Response POJO modelleri (Jackson)
│   │   │   ├── ProductRequest.java
│   │   │   ├── CartCreateRequest.java
│   │   │   ├── CartItemRequest.java
│   │   │   ├── LoginRequest.java
│   │   │   └── LoginResponse.java
│   │   ├── client/                          # HTTP çağrılarını soyutlayan API istemcileri
│   │   │   ├── ProductApiClient.java
│   │   │   ├── CartApiClient.java
│   │   │   └── AuthApiClient.java
│   │   └── tests/                           # JUnit 5 Otomatik Regresyon Test Senaryoları (15 Test)
│   │       ├── ProductApiRegressionTest.java
│   │       ├── CartApiRegressionTest.java
│   │       └── AuthApiRegressionTest.java
│   └── resources/
│       ├── config.properties                # Base URL, SLA yanıt süresi (ms) ve test parametreleri
│       └── schemas/
│           └── product-schema.json          # JSON Schema kontrat doğrulama şeması
├── mvnw / mvnw.cmd                          # Maven Wrapper
└── pom.xml                                  # Maven bağımlılık ve JUnit 5 Surefire yapılandırması
```

---

## 3. Kapsanan Regresyon Test Senaryoları (15 Test Koşumu)

### A. Ürün Servisi (`ProductApiRegressionTest`)
1. **`GET /products/1`**: Status code (`200`), yanıt süresi (`< 3500 ms`), alan değerleri (`id`, `title`, `category`, `stock`) ve **JSON Schema** kontrat kontrolü.
2. **`POST /products/add` (POJO Request Body)**: `ProductRequest` nesnesinin JSON olarak gönderilmesi, `201 Created`, yanıt süresi ve dönen ürün alanlarının doğrulanması.
3. **`GET /products?limit=5&skip=0`**: Sayfalama (pagination) parametrelerinin ve dönen listedeki tüm elemanların (`everyItem`) kontrolü.
4. **`GET /products/search?q={keyword}` (`@ParameterizedTest`)**: `"phone"`, `"laptop"` ve `"watch"` anahtar kelimeleri için veri güdümlü arama regresyon testi (3 ayrı koşum).
5. **`PUT /products/1` (JSON Request Body)**: Mevcut ürün bilgisinin güncellenmesi (`200 OK`).
6. **`DELETE /products/1`**: Silme çağrımında `isDeleted=true` ve `deletedOn` zaman damgasının doğrulanması.
7. **`GET /products/999999` (Negatif Test)**: Var olmayan kaynak için `404 Not Found` ve hata mesajı kontrolü.
8. **Doğrudan Fluent DSL `POST /products/add`**: Tek metotta yalın `given().when().then()` yapısı ile raw JSON body POST örneği.

### B. Alışveriş Sepeti Servisi (`CartApiRegressionTest`)
9. **`GET /carts/1`**: Sepet detayları ve `discountedTotal <= total` fiyat/indirim iş kuralı doğrulaması.
10. **`POST /carts/add` (İç İçe JSON Request Body)**: Kullanıcı ID ve ürün listesi (`List<CartItemRequest>`) içeren JSON body ile sepet oluşturma (`201 Created`), toplam ürün ve miktar hesaplamalarının doğrulanması.

### C. Kimlik Doğrulama Servisi (`AuthApiRegressionTest`)
11. **`POST /auth/login` -> `GET /auth/me` (Zincirleme Uçtan Uca Akış)**: Geçerli JSON Request Body ile giriş yapıp alınan `accessToken` (JWT) ile korumalı kullanıcı profili servisinin çağrılması.
12. **`POST /auth/login` (Negatif Test)**: Hatalı şifre içeren JSON Request Body gönderildiğinde `400 Bad Request` dönülmesi.
13. **`GET /auth/me` (Güvenlik Regresyon Testi)**: Authorization header olmadan erişimde `401 Unauthorized` dönülmesi.

---

## 4. Kurulum ve Çalıştırma

Projeyi klonladıktan sonra **Maven Wrapper (`mvnw`)** sayesinde ek bir Maven kurulumuna ihtiyaç duymadan (**JDK 17+** yeterlidir) çalıştırabilirsiniz:

```bash
git clone https://github.com/semihberkekolatan/rest-assured-api-regression-tests.git
cd rest-assured-api-regression-tests
```

### Tüm Regresyon Testlerini Çalıştırma
Windows (PowerShell veya CMD):
```powershell
.\mvnw test
```
macOS / Linux:
```bash
./mvnw test
```

### Yalnızca Kritik Smoke Testlerini Çalıştırma
```powershell
.\mvnw test -Dgroups=smoke
```

### Özel Yanıt Süresi (SLA) Eşiği Belirleyerek Çalıştırma
```powershell
.\mvnw test -Dmax.response.time.ms=2000
```

Test koşumu tamamlandığında detaylı raporlar `target/surefire-reports/` klasörü altında oluşturulur.
