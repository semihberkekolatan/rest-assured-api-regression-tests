package com.testengineering.regression.model;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * POST /products/add ve PUT /products/{id} isteklerinde JSON Request Body olarak gönderilen POJO modeli.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ProductRequest {

    private String title;
    private String description;
    private Double price;
    private String category;
    private String brand;
    private Integer stock;

    public ProductRequest() {
    }

    public ProductRequest(String title, String description, Double price, String category, String brand, Integer stock) {
        this.title = title;
        this.description = description;
        this.price = price;
        this.category = category;
        this.brand = brand;
        this.stock = stock;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }
}
