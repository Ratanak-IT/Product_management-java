// package model;
// Product.java
// Model class for Product
// Represents a product entity with getters and setters
package model;

import java.sql.Timestamp;

public class Product {
    private Integer productId;
    private String productCode;
    private String productName;
    private String category;
    private Double price;
    private Double costPrice;
    private Integer quantity;
    private Boolean status;
    private String description;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    // Default constructor
    public Product() {
    }

    // Constructor for creating a new product (without ID and timestamps)
    public Product(String productCode, String productName, String category, Double price, Double costPrice, Integer quantity, Boolean status, String description) {
        this.productCode = productCode;
        this.productName = productName;
        this.category = category;
        this.price = price;
        this.costPrice = costPrice;
        this.quantity = quantity;
        this.status = status;
        this.description = description;
    }

    // Getters and Setters
    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public String getProductCode() {
        return productCode;
    }

    public void setProductCode(String productCode) {
        this.productCode = productCode;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(Double costPrice) {
        this.costPrice = costPrice;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Boolean isStatus() {
        return status;
    }

    public void setStatus(Boolean status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }
}