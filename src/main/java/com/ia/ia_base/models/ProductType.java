package com.ia.ia_base.models;

import java.util.ArrayList;
import java.util.List;

/**
 * ProductType model - represents product types (e.g., "Printer", "Computer", "Tablet").
 * Each product type has associated attributes that are required/available for that type.
 */
public class ProductType {
    private int id;
    private String name;
    private String description;
    private List<Attribute> attributes; // Attributes associated with this product type
    
    public ProductType() {
        this.attributes = new ArrayList<>();
    }
    
    public ProductType(int id, String name, String description) {
        this();
        this.id = id;
        this.name = name;
        this.description = description;
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public List<Attribute> getAttributes() {
        return attributes;
    }
    
    public void setAttributes(List<Attribute> attributes) {
        this.attributes = attributes != null ? attributes : new ArrayList<>();
    }
    
    @Override
    public String toString() {
        return name;
    }
}



