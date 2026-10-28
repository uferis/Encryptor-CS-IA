package com.ia.ia_base.controllers;

import com.ia.ia_base.database.dao.CategoryDAO;
import com.ia.ia_base.database.dao.ProductAttributeDAO;
import com.ia.ia_base.database.dao.ProductDAO;
import com.ia.ia_base.database.dao.ProductTypeAttributeDAO;
import com.ia.ia_base.database.dao.ProductTypeDAO;
import com.ia.ia_base.database.dao.TaxDAO;
import com.ia.ia_base.models.Attribute;
import com.ia.ia_base.models.Category;
import com.ia.ia_base.models.ConcreteProduct;
import com.ia.ia_base.models.Product;
import com.ia.ia_base.models.ProductAttribute;
import com.ia.ia_base.models.ProductType;
import com.ia.ia_base.models.Tax;
import com.ia.ia_base.util.AlertManager;
import com.ia.ia_base.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductFormController extends BaseController {
    
    @FXML
    private TextField titleField;
    
    @FXML
    private TextArea descriptionField;
    
    @FXML
    private ComboBox<Category> categoryComboBox;
    
    @FXML
    private ComboBox<Tax> taxComboBox;
    
    @FXML
    private TextField priceField;
    
    @FXML
    private ComboBox<ProductType> productTypeComboBox;
    
    @FXML
    private ScrollPane attributesScrollPane;
    
    @FXML
    private VBox attributesContainer;
    
    @FXML
    private Button saveButton;
    
    @FXML
    private Button cancelButton;
    
    private ProductDAO productDAO;
    private CategoryDAO categoryDAO;
    private TaxDAO taxDAO;
    private ProductTypeDAO productTypeDAO;
    private ProductTypeAttributeDAO productTypeAttributeDAO;
    private ProductAttributeDAO productAttributeDAO;
    private Product product; // null for new, existing for edit
    private Map<Attribute, TextField> attributeFields; // Map to store attribute value fields
    private List<Attribute> availableAttributes;
    
    public void setProduct(Product product) {
        this.product = product;
        // Load data first, then set product
        loadCategories();
        loadTaxes();
        loadProductTypes();
        
        if (product != null) {
            titleField.setText(product.getTitle());
            descriptionField.setText(product.getDescription() != null ? product.getDescription() : "");
            priceField.setText(String.valueOf(product.getPrice()));
            
            // Select product type
            if (product.getProductType() != null && product.getProductType().getId() > 0) {
                productTypeComboBox.getItems().stream()
                    .filter(pt -> pt.getId() == product.getProductType().getId())
                    .findFirst()
                    .ifPresent(pt -> {
                        productTypeComboBox.getSelectionModel().select(pt);
                        loadAttributesForProductType(pt);
                    });
            }
            
            // Select category in ComboBox
            if (product.getCategory() != null && product.getCategory().getId() > 0) {
                categoryComboBox.getItems().stream()
                    .filter(c -> c.getId() == product.getCategory().getId())
                    .findFirst()
                    .ifPresent(c -> categoryComboBox.getSelectionModel().select(c));
            }
            
            // Select tax in ComboBox
            if (product.getTax() != null && product.getTax().getId() > 0) {
                taxComboBox.getItems().stream()
                    .filter(t -> t != null && t.getId() == product.getTax().getId())
                    .findFirst()
                    .ifPresent(t -> taxComboBox.getSelectionModel().select(t));
            } else {
                taxComboBox.getSelectionModel().select(null);
            }
            
            // Load existing product attributes
            loadProductAttributes();
        }
    }
    
    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        productDAO = new ProductDAO();
        categoryDAO = new CategoryDAO();
        taxDAO = new TaxDAO();
        productTypeDAO = new ProductTypeDAO();
        productTypeAttributeDAO = new ProductTypeAttributeDAO();
        productAttributeDAO = new ProductAttributeDAO();
        attributeFields = new HashMap<>();
        availableAttributes = new ArrayList<>();
        
        // Setup product type change listener
        productTypeComboBox.setOnAction(e -> {
            ProductType selected = productTypeComboBox.getSelectionModel().getSelectedItem();
            if (selected != null) {
                loadAttributesForProductType(selected);
            }
        });
    }
    
    private void loadProductTypes() {
        try {
            ObservableList<ProductType> productTypes = FXCollections.observableArrayList(productTypeDAO.findAll());
            productTypeComboBox.setItems(productTypes);
            productTypeComboBox.setCellFactory(param -> new javafx.scene.control.ListCell<ProductType>() {
                @Override
                protected void updateItem(ProductType item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("");
                    } else {
                        setText(item.getName());
                    }
                }
            });
            productTypeComboBox.setButtonCell(new javafx.scene.control.ListCell<ProductType>() {
                @Override
                protected void updateItem(ProductType item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("Select Product Type");
                    } else {
                        setText(item.getName());
                    }
                }
            });
        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to load product types: " + e.getMessage());
        }
    }
    
    private void loadAttributesForProductType(ProductType productType) {
        try {
            availableAttributes.clear();
            if (productType != null && productType.getId() > 0) {
                availableAttributes.addAll(productTypeAttributeDAO.findAttributesByProductTypeId(productType.getId()));
            }
            buildAttributeFields();
            
            // Reload existing product attributes if editing
            if (product != null) {
                loadProductAttributes();
            }
        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to load attributes for product type: " + e.getMessage());
        }
    }
    
    private void loadCategories() {
        try {
            ObservableList<Category> categories = FXCollections.observableArrayList(categoryDAO.findAll());
            categoryComboBox.setItems(categories);
            categoryComboBox.setCellFactory(param -> new javafx.scene.control.ListCell<Category>() {
                @Override
                protected void updateItem(Category item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("");
                    } else {
                        setText(item.getTitle());
                    }
                }
            });
            categoryComboBox.setButtonCell(new javafx.scene.control.ListCell<Category>() {
                @Override
                protected void updateItem(Category item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("");
                    } else {
                        setText(item.getTitle());
                    }
                }
            });
        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to load categories: " + e.getMessage());
        }
    }
    
    private void loadTaxes() {
        try {
            ObservableList<Tax> taxes = FXCollections.observableArrayList(taxDAO.findAll());
            // Add null option for "No tax"
            taxes.add(0, null);
            taxComboBox.setItems(taxes);
            // Set cell factory to handle null values
            taxComboBox.setCellFactory(param -> new javafx.scene.control.ListCell<Tax>() {
                @Override
                protected void updateItem(Tax item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("No tax");
                    } else {
                        setText(item.getTitle() + " (" + item.getValue() + "%)");
                    }
                }
            });
            taxComboBox.setButtonCell(new javafx.scene.control.ListCell<Tax>() {
                @Override
                protected void updateItem(Tax item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("No tax");
                    } else {
                        setText(item.getTitle() + " (" + item.getValue() + "%)");
                    }
                }
            });
        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to load taxes: " + e.getMessage());
        }
    }
    
    
    private void buildAttributeFields() {
        attributesContainer.getChildren().clear();
        attributeFields.clear();
        
        if (availableAttributes.isEmpty()) {
            Label noAttributesLabel = new Label("No attributes available. Please create attributes first.");
            attributesContainer.getChildren().add(noAttributesLabel);
            return;
        }
        
        for (Attribute attr : availableAttributes) {
            HBox attributeRow = new HBox(10);
            attributeRow.setPadding(new javafx.geometry.Insets(5));
            
            Label label = new Label(attr.getName() + ":");
            label.setPrefWidth(150);
            
            TextField valueField = new TextField();
            valueField.setPromptText("Enter " + attr.getName().toLowerCase());
            valueField.setPrefWidth(200);
            
            attributeFields.put(attr, valueField);
            
            Label typeLabel = new Label("(" + attr.getDataType() + ")");
            typeLabel.setStyle("-fx-text-fill: gray;");
            
            attributeRow.getChildren().addAll(label, valueField, typeLabel);
            attributesContainer.getChildren().add(attributeRow);
        }
    }
    
    private void loadProductAttributes() {
        if (product == null || product.getSku() == 0) {
            return;
        }
        
        try {
            List<ProductAttribute> productAttributes = productAttributeDAO.findByProductSku(product.getSku());
            for (ProductAttribute pa : productAttributes) {
                TextField field = attributeFields.get(pa.getAttribute());
                if (field != null) {
                    field.setText(pa.getAttributeValue());
                }
            }
        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to load product attributes: " + e.getMessage());
        }
    }
    
    @FXML
    private void handleSave() {
        String title = titleField.getText().trim();
        String description = descriptionField.getText().trim();
        String priceStr = priceField.getText().trim();
        
        if (title.isEmpty()) {
            AlertManager.showError("Validation Error", "Title cannot be empty");
            return;
        }
        
        if (priceStr.isEmpty()) {
            AlertManager.showError("Validation Error", "Price cannot be empty");
            return;
        }
        
        try {
            double price = Double.parseDouble(priceStr);
            if (price < 0) {
                AlertManager.showError("Validation Error", "Price must be positive");
                return;
            }
            
            Category selectedCategory = categoryComboBox.getSelectionModel().getSelectedItem();
            Tax selectedTax = taxComboBox.getSelectionModel().getSelectedItem();
            ProductType selectedProductType = productTypeComboBox.getSelectionModel().getSelectedItem();
            
            if (product == null) {
                // Create new
                if (selectedCategory == null) {
                    AlertManager.showError("Validation Error", "Please select a category");
                    return;
                }
                
                if (selectedProductType == null) {
                    AlertManager.showError("Validation Error", "Please select a product type");
                    return;
                }
                
                // Create product
                Product newProduct = new ConcreteProduct(0, title, description, selectedCategory, price);
                newProduct.setTax(selectedTax);
                newProduct.setProductType(selectedProductType);
                newProduct.setCreatedByUserId(SessionManager.getInstance().getCurrentUser().getId());
                productDAO.create(newProduct);
                
                // Get the created product's SKU (assuming it's auto-generated)
                // For now, we'll need to reload to get the SKU, or modify DAO to return it
                // This is a simplified approach - in production, you'd want to return the generated key
                int newSku = getLastInsertedSku();
                if (newSku > 0) {
                    saveProductAttributes(newSku);
                }
                
                AlertManager.showInfo("Success", "Product created successfully");
            } else {
                // Update existing - check permissions
                if (!SessionManager.getInstance().isAdmin() && 
                    product.getCreatedByUserId() != SessionManager.getInstance().getCurrentUser().getId()) {
                    AlertManager.showError("Access Denied", "You can only edit your own products");
                    return;
                }
                
                if (selectedCategory == null) {
                    AlertManager.showError("Validation Error", "Please select a category");
                    return;
                }
                
                if (selectedProductType == null) {
                    AlertManager.showError("Validation Error", "Please select a product type");
                    return;
                }
                
                product.setTitle(title);
                product.setDescription(description);
                product.setPrice(price);
                product.setCategory(selectedCategory);
                product.setTax(selectedTax);
                product.setProductType(selectedProductType);
                productDAO.update(product);
                
                // Update product attributes
                saveProductAttributes(product.getSku());
                
                AlertManager.showInfo("Success", "Product updated successfully");
            }
            
            closeWindow();
        } catch (NumberFormatException e) {
            AlertManager.showError("Validation Error", "Price must be a valid number");
        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to save product: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    
    private int getLastInsertedSku() {
        try {
            // Get the last inserted product SKU
            // This is a simplified approach - in production, use getGeneratedKeys()
            List<Product> allProducts = productDAO.findAll();
            if (allProducts.isEmpty()) {
                return 1;
            }
            return allProducts.stream()
                .mapToInt(Product::getSku)
                .max()
                .orElse(1);
        } catch (SQLException e) {
            e.printStackTrace();
            return 0;
        }
    }
    
    private void saveProductAttributes(int productSku) {
        try {
            // Delete existing attributes for this product
            productAttributeDAO.deleteByProductSku(productSku);
            
            // Save new attributes
            for (Map.Entry<Attribute, TextField> entry : attributeFields.entrySet()) {
                Attribute attr = entry.getKey();
                TextField field = entry.getValue();
                String value = field.getText().trim();
                
                // Only save if value is not empty
                if (!value.isEmpty()) {
                    ProductAttribute pa = new ProductAttribute();
                    pa.setProductSku(productSku);
                    pa.setAttribute(attr);
                    pa.setAttributeValue(value);
                    productAttributeDAO.create(pa);
                }
            }
        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to save product attributes: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleCancel() {
        closeWindow();
    }
}

