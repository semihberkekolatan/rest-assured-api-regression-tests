package com.testengineering.regression.model;

import java.util.List;

/**
 * POST /carts/add isteğinde iç içe (nested) JSON Request Body göndermek için kullanılan POJO modeli.
 */
public class CartCreateRequest {

    private int userId;
    private List<CartItemRequest> products;

    public CartCreateRequest() {
    }

    public CartCreateRequest(int userId, List<CartItemRequest> products) {
        this.userId = userId;
        this.products = products;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public List<CartItemRequest> getProducts() {
        return products;
    }

    public void setProducts(List<CartItemRequest> products) {
        this.products = products;
    }
}
