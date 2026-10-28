package com.ia.ia_base.controllers;

import com.ia.ia_base.database.dao.TaxDAO;
import com.ia.ia_base.models.Tax;
import com.ia.ia_base.util.AlertManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class TaxFormController extends BaseController {
    
    @FXML
    private TextField titleField;
    
    @FXML
    private TextField valueField;
    
    @FXML
    private Button saveButton;
    
    @FXML
    private Button cancelButton;
    
    private TaxDAO taxDAO;
    private Tax tax; // null for new, existing for edit
    
    public void setTax(Tax tax) {
        this.tax = tax;
        if (tax != null) {
            titleField.setText(tax.getTitle());
            valueField.setText(String.valueOf(tax.getValue()));
        }
    }
    
    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        taxDAO = new TaxDAO();
    }
    
    @FXML
    private void handleSave() {
        String title = titleField.getText().trim();
        String valueStr = valueField.getText().trim();
        
        if (title.isEmpty()) {
            AlertManager.showError("Validation Error", "Title cannot be empty");
            return;
        }
        
        if (valueStr.isEmpty()) {
            AlertManager.showError("Validation Error", "Value cannot be empty");
            return;
        }
        
        try {
            double value = Double.parseDouble(valueStr);
            if (value < 0 || value > 100) {
                AlertManager.showError("Validation Error", "Value must be between 0 and 100");
                return;
            }
            
            if (tax == null) {
                // Create new
                Tax newTax = new Tax(0, title, value);
                taxDAO.create(newTax);
                AlertManager.showInfo("Success", "Tax created successfully");
            } else {
                // Update existing
                tax.setTitle(title);
                tax.setValue(value);
                taxDAO.update(tax);
                AlertManager.showInfo("Success", "Tax updated successfully");
            }
            
            closeWindow();
        } catch (NumberFormatException e) {
            AlertManager.showError("Validation Error", "Value must be a valid number");
        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to save tax: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleCancel() {
        closeWindow();
    }
}

