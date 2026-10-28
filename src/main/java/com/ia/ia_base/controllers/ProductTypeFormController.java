package com.ia.ia_base.controllers;

import com.ia.ia_base.database.dao.AttributeDAO;
import com.ia.ia_base.database.dao.ProductTypeAttributeDAO;
import com.ia.ia_base.database.dao.ProductTypeDAO;
import com.ia.ia_base.models.Attribute;
import com.ia.ia_base.models.ProductType;
import com.ia.ia_base.util.AlertManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ProductTypeFormController extends BaseController {
    
    @FXML
    private TextField nameField;
    
    @FXML
    private TextArea descriptionField;
    
    @FXML
    private ScrollPane attributesScrollPane;
    
    @FXML
    private VBox attributesContainer;
    
    @FXML
    private Button saveButton;
    
    @FXML
    private Button cancelButton;
    
    private ProductTypeDAO productTypeDAO;
    private AttributeDAO attributeDAO;
    private ProductTypeAttributeDAO productTypeAttributeDAO;
    private ProductType productType; // null for new, existing for edit
    private List<Attribute> allAttributes;
    private Set<Integer> selectedAttributeIds; // IDs of attributes selected for this product type
    
    public void setProductType(ProductType productType) {
        this.productType = productType;
        loadAttributes();
        
        if (productType != null) {
            nameField.setText(productType.getName());
            descriptionField.setText(productType.getDescription() != null ? productType.getDescription() : "");
            loadSelectedAttributes();
        } else {
            selectedAttributeIds = new HashSet<>();
        }
    }
    
    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        productTypeDAO = new ProductTypeDAO();
        attributeDAO = new AttributeDAO();
        productTypeAttributeDAO = new ProductTypeAttributeDAO();
        allAttributes = new ArrayList<>();
        selectedAttributeIds = new HashSet<>();
    }
    
    private void loadAttributes() {
        try {
            allAttributes.clear();
            allAttributes.addAll(attributeDAO.findAll());
            buildAttributeCheckboxes();
        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to load attributes: " + e.getMessage());
        }
    }
    
    private void loadSelectedAttributes() {
        if (productType == null || productType.getId() == 0) {
            selectedAttributeIds = new HashSet<>();
            return;
        }
        
        try {
            List<Attribute> selected = productTypeAttributeDAO.findAttributesByProductTypeId(productType.getId());
            selectedAttributeIds = new HashSet<>();
            for (Attribute attr : selected) {
                selectedAttributeIds.add(attr.getId());
            }
            buildAttributeCheckboxes();
        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to load selected attributes: " + e.getMessage());
        }
    }
    
    private void buildAttributeCheckboxes() {
        attributesContainer.getChildren().clear();
        
        if (allAttributes.isEmpty()) {
            Label noAttributesLabel = new Label("No attributes available. Please create attributes first.");
            attributesContainer.getChildren().add(noAttributesLabel);
            return;
        }
        
        for (Attribute attr : allAttributes) {
            HBox attributeRow = new HBox(10);
            attributeRow.setPadding(new javafx.geometry.Insets(5));
            
            CheckBox checkBox = new CheckBox(attr.getName());
            checkBox.setSelected(selectedAttributeIds.contains(attr.getId()));
            checkBox.setOnAction(e -> {
                if (checkBox.isSelected()) {
                    selectedAttributeIds.add(attr.getId());
                } else {
                    selectedAttributeIds.remove(attr.getId());
                }
            });
            
            Label typeLabel = new Label("(" + attr.getDataType() + ")");
            typeLabel.setStyle("-fx-text-fill: gray;");
            
            attributeRow.getChildren().addAll(checkBox, typeLabel);
            attributesContainer.getChildren().add(attributeRow);
        }
    }
    
    @FXML
    private void handleSave() {
        String name = nameField.getText().trim();
        String description = descriptionField.getText().trim();
        
        if (name.isEmpty()) {
            AlertManager.showError("Validation Error", "Name cannot be empty");
            return;
        }
        
        try {
            if (productType == null) {
                // Create new
                ProductType newProductType = new ProductType();
                newProductType.setName(name);
                newProductType.setDescription(description);
                productTypeDAO.create(newProductType);
                
                // Get the created product type ID (simplified - in production use getGeneratedKeys)
                List<ProductType> all = productTypeDAO.findAll();
                int newId = all.stream().filter(pt -> pt.getName().equals(name)).findFirst()
                    .map(ProductType::getId).orElse(0);
                
                if (newId > 0) {
                    saveProductTypeAttributes(newId);
                }
                
                AlertManager.showInfo("Success", "Product type created successfully");
            } else {
                // Update existing
                productType.setName(name);
                productType.setDescription(description);
                productTypeDAO.update(productType);
                
                // Update attributes
                saveProductTypeAttributes(productType.getId());
                
                AlertManager.showInfo("Success", "Product type updated successfully");
            }
            
            closeWindow();
        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to save product type: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void saveProductTypeAttributes(int productTypeId) throws SQLException {
        // Remove all existing attributes
        productTypeAttributeDAO.removeAllAttributesFromProductType(productTypeId);
        
        // Add selected attributes
        for (Integer attributeId : selectedAttributeIds) {
            productTypeAttributeDAO.addAttributeToProductType(productTypeId, attributeId);
        }
    }
    
    @FXML
    private void handleCancel() {
        closeWindow();
    }
}



