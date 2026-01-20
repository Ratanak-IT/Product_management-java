// package model;
// Sale.java
// Model class for Sale
// Represents a sale entity with getters and setters
package model;

import java.sql.Timestamp;

public class Sale {
    private int saleId;
    private int productId;
    private int quantity;
    private double discount;
    private String customer;
    private String saler;
    private Timestamp saleDate;

    // Default constructor
    public Sale() {
    }

    // Constructor for creating a new sale (without ID and date)
    public Sale(int productId, int quantity, double discount, String customer, String saler) {
        this.productId = productId;
        this.quantity = quantity;
        this.discount = discount;
        this.customer = customer;
        this.saler = saler;
    }

    // Getters and Setters
    public int getSaleId() {
        return saleId;
    }

    public void setSaleId(int saleId) {
        this.saleId = saleId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    public String getCustomer() {
        return customer;
    }

    public void setCustomer(String customer) {
        this.customer = customer;
    }

    public String getSaler() {
        return saler;
    }

    public void setSaler(String saler) {
        this.saler = saler;
    }

    public Timestamp getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(Timestamp saleDate) {
        this.saleDate = saleDate;
    }
}