package com.ia.ia_base.controllers;

import com.ia.ia_base.database.dao.CategoryDAO;
import com.ia.ia_base.models.Category;
import com.ia.ia_base.util.AlertManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class CategoryFormController extends BaseController {
    
    @FXML
    private TextField titleField;
    
    @FXML
    private Button saveButton;
    
    @FXML
    private Button cancelButton;
    
    private CategoryDAO categoryDAO;
    private Category category; // null for new, existing for edit
    
    public void setCategory(Category category) {
        this.category = category;
        if (category != null) {
            titleField.setText(category.getTitle());
        }
    }
    
    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        categoryDAO = new CategoryDAO();
    }
    
    @FXML
    private void handleSave() {
        String title = titleField.getText().trim();
        
        if (title.isEmpty()) {
            AlertManager.showError("Validation Error", "Title cannot be empty");
            return;
        }
        
        try {
            if (category == null) {
                // Create new
                Category newCategory = new Category(0, title);
                categoryDAO.create(newCategory);
                AlertManager.showInfo("Success", "Category created successfully");
            } else {
                // Update existing
                category.setTitle(title);
                categoryDAO.update(category);
                AlertManager.showInfo("Success", "Category updated successfully");
            }
            
            closeWindow();
        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to save category: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleCancel() {
        closeWindow();
    }
}

