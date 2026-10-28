package com.ia.ia_base.models;

/**
 * Concrete implementation of Product abstract class.
 * Product type is determined by attributes selected by the user, not by separate classes.
 * This demonstrates abstraction - Product is abstract, but we have one concrete implementation.
 */
public class ConcreteProduct extends Product {
    
    public ConcreteProduct() {
        super();
    }
    
    public ConcreteProduct(int sku, String title, String description, Category category, double price) {
        super(sku, title, description, category, price);
    }
    
    @Override
    public String getProductTypeName() {
        // Product type name is determined by productType object
        ProductType type = getProductType();
        if (type != null && type.getName() != null) {
            return type.getName();
        }
        return "Product";
    }
    
    @Override
    public boolean isValid() {
        // Product validation - must have title, category, and price > 0
        return getTitle() != null && !getTitle().trim().isEmpty() &&
               getCategory() != null &&
               getPrice() > 0;
    }
}

