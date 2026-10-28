package com.ia.ia_base.models;

import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class for products.
 * Demonstrates abstraction pattern for IB IA.
 * Product type is determined by attributes, not by separate classes.
 */
public abstract class Product {
    private int sku;
    private String title;
    private String description;
    private Category category;
    private double price;
    private Tax tax;
    private int createdByUserId; // ID of user who created this product
    private ProductType productType; // Product type (e.g., Printer, Computer, Tablet)
    private List<ProductAttribute> attributes; // Product attributes with values

    public Product() {
        this.attributes = new ArrayList<>();
    }

    public Product(int sku, String title, String description, Category category, double price) {
        this();
        this.sku = sku;
        this.title = title;
        this.description = description;
        this.category = category;
        this.price = price;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public Tax getTax() {
        return tax;
    }

    public void setTax(Tax tax) {
        this.tax = tax;
    }

    public int getSku() {
        return sku;
    }

    public void setSku(int sku) {
        this.sku = sku;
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

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }
    
    public int getCreatedByUserId() {
        return createdByUserId;
    }
    
    public void setCreatedByUserId(int createdByUserId) {
        this.createdByUserId = createdByUserId;
    }
    
    public ProductType getProductType() {
        return productType;
    }
    
    public void setProductType(ProductType productType) {
        this.productType = productType;
    }
    
    public List<ProductAttribute> getAttributes() {
        return attributes;
    }
    
    public void setAttributes(List<ProductAttribute> attributes) {
        this.attributes = attributes != null ? attributes : new ArrayList<>();
    }
    
    /**
     * Abstract method - each product type can have different display format
     */
    public abstract String getProductTypeName();
    
    /**
     * Abstract method - each product type can have different validation rules
     */
    public abstract boolean isValid();

    @Override
    public String toString() {
        return "Product{" +
                "sku=" + sku +
                ", title='" + title + '\'' +
                ", description='" + description + '\'' +
                ", category=" + category +
                ", productType=" + (productType != null ? productType.getName() : "null") +
                '}';
    }
}
