package com.ia.ia_base.models;

/**
 * ProductAttribute - represents the relationship between Product and Attribute
 * with the attribute value stored for that specific product.
 */
public class ProductAttribute {
    private int id;
    private int productSku;
    private Attribute attribute;
    private String attributeValue;
    
    public ProductAttribute() {
        // Empty constructor - required for DAO
    }
    
    public ProductAttribute(int id, int productSku, Attribute attribute, String attributeValue) {
        this.id = id;
        this.productSku = productSku;
        this.attribute = attribute;
        this.attributeValue = attributeValue;
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public int getProductSku() {
        return productSku;
    }
    
    public void setProductSku(int productSku) {
        this.productSku = productSku;
    }
    
    public Attribute getAttribute() {
        return attribute;
    }
    
    public void setAttribute(Attribute attribute) {
        this.attribute = attribute;
    }
    
    public String getAttributeValue() {
        return attributeValue;
    }
    
    public void setAttributeValue(String attributeValue) {
        this.attributeValue = attributeValue;
    }
    
    @Override
    public String toString() {
        return attribute != null ? attribute.getName() + ": " + attributeValue : attributeValue;
    }
}

