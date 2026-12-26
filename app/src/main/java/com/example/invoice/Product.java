package com.example.invoice;

import java.io.Serializable;

/**
 * Product / Inventory item model for Invoix.
 */
public class Product implements Serializable {
    private String id;
    private String name;
    private double price;
    private int stock;
    private String category;
    private long createdAt;

    public Product() {
        // Required for Firestore deserialization
    }

    public Product(String name, double price, int stock, String category) {
        this.name = name;
        this.price = price;
        this.stock = Math.max(0, stock);
        this.category = category != null ? category : "";
        this.createdAt = System.currentTimeMillis();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getStock() { return Math.max(0, stock); }
    public void setStock(int stock) { this.stock = Math.max(0, stock); }

    public String getCategory() { return category != null ? category : ""; }
    public void setCategory(String category) { this.category = category != null ? category : ""; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public boolean isInStock() { return stock > 0; }
}
