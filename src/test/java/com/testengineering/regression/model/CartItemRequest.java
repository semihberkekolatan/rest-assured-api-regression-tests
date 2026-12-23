package com.testengineering.regression.model;

/**
 * Sepete eklenecek tekil ürün kalemini temsil eden POJO modeli.
 */
public class CartItemRequest {

    private int id;
    private int quantity;

    public CartItemRequest() {
    }

    public CartItemRequest(int id, int quantity) {
        this.id = id;
        this.quantity = quantity;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
}
