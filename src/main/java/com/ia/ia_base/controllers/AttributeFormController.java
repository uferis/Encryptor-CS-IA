package com.ia.ia_base.controllers;

import com.ia.ia_base.database.dao.AttributeDAO;
import com.ia.ia_base.models.Attribute;
import com.ia.ia_base.util.AlertManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class AttributeFormController extends BaseController {
    
    @FXML
    private TextField nameField;
    
    @FXML
    private ComboBox<String> dataTypeComboBox;
    
    @FXML
    private TextArea descriptionField;
    
    @FXML
    private Button saveButton;
    
    @FXML
    private Button cancelButton;
    
    private AttributeDAO attributeDAO;
    private Attribute attribute; // null for new, existing for edit
    
    public void setAttribute(Attribute attribute) {
        this.attribute = attribute;
        
        if (attribute != null) {
            nameField.setText(attribute.getName());
            descriptionField.setText(attribute.getDescription() != null ? attribute.getDescription() : "");
            
            // Select data type in ComboBox
            if (attribute.getDataType() != null) {
                dataTypeComboBox.getSelectionModel().select(attribute.getDataType());
            }
        }
    }
    
    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        attributeDAO = new AttributeDAO();
        
        // Setup data type options
        ObservableList<String> dataTypes = FXCollections.observableArrayList(
            "STRING", "NUMBER", "BOOLEAN", "DATE"
        );
        dataTypeComboBox.setItems(dataTypes);
        dataTypeComboBox.getSelectionModel().selectFirst(); // Default to STRING
    }
    
    @FXML
    private void handleSave() {
        String name = nameField.getText().trim();
        String dataType = dataTypeComboBox.getSelectionModel().getSelectedItem();
        String description = descriptionField.getText().trim();
        
        if (name.isEmpty()) {
            AlertManager.showError("Validation Error", "Name cannot be empty");
            return;
        }
        
        if (dataType == null) {
            AlertManager.showError("Validation Error", "Please select a data type");
            return;
        }
        
        try {
            if (attribute == null) {
                // Create new
                Attribute newAttribute = new Attribute();
                newAttribute.setName(name);
                newAttribute.setDataType(dataType);
                newAttribute.setDescription(description);
                attributeDAO.create(newAttribute);
                AlertManager.showInfo("Success", "Attribute created successfully");
            } else {
                // Update existing
                attribute.setName(name);
                attribute.setDataType(dataType);
                attribute.setDescription(description);
                attributeDAO.update(attribute);
                AlertManager.showInfo("Success", "Attribute updated successfully");
            }
            
            closeWindow();
        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to save attribute: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleCancel() {
        closeWindow();
    }
}



