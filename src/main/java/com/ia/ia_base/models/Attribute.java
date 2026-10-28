package com.ia.ia_base.models;

/**
 * Attribute model - represents product attributes that can be assigned to products.
 * Attributes are created by administrators and can be selected when creating/editing products.
 */
public class Attribute {
    private int id;
    private String name;
    private String dataType; // e.g., "STRING", "NUMBER", "BOOLEAN"
    private String description;
    
    public Attribute() {
        // Empty constructor - required for DAO
    }
    
    public Attribute(int id, String name, String dataType, String description) {
        this.id = id;
        this.name = name;
        this.dataType = dataType;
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
    
    public String getDataType() {
        return dataType;
    }
    
    public void setDataType(String dataType) {
        this.dataType = dataType;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    @Override
    public String toString() {
        return name + " (" + dataType + ")";
    }
}

