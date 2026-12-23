package com.testengineering.regression.config;

/**
 * Servis endpoint adreslerini tek bir merkezde toplayan sabitler sınıfı.
 * Bakım kolaylığı sağlar ve kod tekrarını (magic string) önler.
 */
public final class ApiEndpoints {

    private ApiEndpoints() {
    }

    // Ürün (Products) Servisi Endpoint'leri
    public static final String PRODUCTS = "/products";
    public static final String PRODUCT_BY_ID = "/products/{id}";
    public static final String PRODUCT_SEARCH = "/products/search";
    public static final String PRODUCT_ADD = "/products/add";

    // Sepet (Carts) Servisi Endpoint'leri
    public static final String CART_BY_ID = "/carts/{id}";
    public static final String CART_ADD = "/carts/add";

    // Kimlik Doğrulama (Auth) Servisi Endpoint'leri
    public static final String AUTH_LOGIN = "/auth/login";
    public static final String AUTH_ME = "/auth/me";
}
