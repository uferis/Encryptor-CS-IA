package com.ia.ia_base.models;

public class Tax {
    private int id;
    private String title;
    private double value;
    
    public Tax() {
    }
    
    public Tax(int id, String title, double value) {
        this.id = id;
        this.title = title;
        this.value = value;
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public double getValue() {
        return value;
    }
    
    public void setValue(double value) {
        this.value = value;
    }
}
