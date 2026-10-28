package com.ia.ia_base.controllers;

import com.ia.ia_base.database.dao.AttributeDAO;
import com.ia.ia_base.database.dao.ProductAttributeDAO;
import com.ia.ia_base.database.dao.ProductDAO;
import com.ia.ia_base.database.dao.ProductTypeDAO;
import com.ia.ia_base.models.Attribute;
import com.ia.ia_base.models.Product;
import com.ia.ia_base.models.ProductAttribute;
import com.ia.ia_base.models.ProductType;
import com.ia.ia_base.util.AlertManager;
import com.ia.ia_base.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ProductsController extends BaseController {
    
    @FXML
    private TableView<Product> tableView;
    
    @FXML
    private TableColumn<Product, Integer> skuColumn;
    
    @FXML
    private TableColumn<Product, String> titleColumn;
    
    @FXML
    private TableColumn<Product, String> descriptionColumn;
    
    @FXML
    private TableColumn<Product, Integer> categoryColumn;
    
    @FXML
    private TableColumn<Product, Double> priceColumn;
    
    @FXML
    private TableColumn<Product, Integer> taxColumn;
    
    @FXML
    private TableColumn<Product, String> productTypeColumn;
    
    @FXML
    private TableColumn<Product, Void> actionsColumn;
    
    @FXML
    private Button newButton;
    
    @FXML
    private Button backButton;
    
    @FXML
    private TextField titleFilterField;
    
    @FXML
    private ComboBox<ProductType> productTypeFilterComboBox;
    
    @FXML
    private ComboBox<Attribute> attributeFilterComboBox;
    
    @FXML
    private TextField attributeValueFilterField;
    
    @FXML
    private Button clearFiltersButton;
    
    private ProductDAO productDAO;
    private ProductTypeDAO productTypeDAO;
    private AttributeDAO attributeDAO;
    private ProductAttributeDAO productAttributeDAO;
    private ObservableList<Product> allProducts;
    private FilteredList<Product> filteredProducts;
    private Map<Integer, List<ProductAttribute>> productAttributesMap; // Map product SKU -> list of attributes
    
    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        try {
            productDAO = new ProductDAO();
            productTypeDAO = new ProductTypeDAO();
            attributeDAO = new AttributeDAO();
            productAttributeDAO = new ProductAttributeDAO();
            allProducts = FXCollections.observableArrayList();
            productAttributesMap = new HashMap<>();
            
            // Create filtered list first
            filteredProducts = new FilteredList<>(allProducts, p -> true);
            
            setupTable();
            setupFilters();
            loadData();
        } catch (Exception e) {
            System.err.println("Error initializing ProductsController: " + e.getMessage());
            e.printStackTrace();
            // Don't show error dialog - might prevent window from opening
            // Just log the error and continue
        }
    }
    
    private void setupFilters() {
        if (productTypeFilterComboBox == null || attributeFilterComboBox == null || 
            titleFilterField == null || attributeValueFilterField == null || clearFiltersButton == null) {
            return; // FXML elements not loaded yet
        }
        
        // Setup product type filter
        try {
            ObservableList<ProductType> productTypes = FXCollections.observableArrayList(productTypeDAO.findAll());
            productTypes.add(0, null); // Add "All" option
            productTypeFilterComboBox.setItems(productTypes);
            productTypeFilterComboBox.setCellFactory(param -> new javafx.scene.control.ListCell<ProductType>() {
                @Override
                protected void updateItem(ProductType item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("All Types");
                    } else {
                        setText(item.getName());
                    }
                }
            });
            productTypeFilterComboBox.setButtonCell(new javafx.scene.control.ListCell<ProductType>() {
                @Override
                protected void updateItem(ProductType item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("All Types");
                    } else {
                        setText(item.getName());
                    }
                }
            });
        } catch (SQLException e) {
            System.err.println("Warning: Failed to load product types for filter: " + e.getMessage());
            // Don't show error dialog here - might be that table doesn't exist yet
        } catch (Exception e) {
            System.err.println("Error setting up product type filter: " + e.getMessage());
            e.printStackTrace();
        }
        
        // Setup attribute filter
        try {
            ObservableList<Attribute> attributes = FXCollections.observableArrayList(attributeDAO.findAll());
            attributes.add(0, null); // Add "All" option
            attributeFilterComboBox.setItems(attributes);
            attributeFilterComboBox.setCellFactory(param -> new javafx.scene.control.ListCell<Attribute>() {
                @Override
                protected void updateItem(Attribute item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("All Attributes");
                    } else {
                        setText(item.getName());
                    }
                }
            });
            attributeFilterComboBox.setButtonCell(new javafx.scene.control.ListCell<Attribute>() {
                @Override
                protected void updateItem(Attribute item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText("All Attributes");
                    } else {
                        setText(item.getName());
                    }
                }
            });
        } catch (SQLException e) {
            System.err.println("Warning: Failed to load attributes for filter: " + e.getMessage());
            // Don't show error dialog here - might be that table doesn't exist yet
        } catch (Exception e) {
            System.err.println("Error setting up attribute filter: " + e.getMessage());
            e.printStackTrace();
        }
        
        // Setup filter listeners (only if elements exist)
        if (titleFilterField != null) {
            titleFilterField.textProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        }
        if (productTypeFilterComboBox != null) {
            productTypeFilterComboBox.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        }
        if (attributeFilterComboBox != null) {
            attributeFilterComboBox.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        }
        if (attributeValueFilterField != null) {
            attributeValueFilterField.textProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        }
        
        // Clear filters button
        if (clearFiltersButton != null) {
            clearFiltersButton.setOnAction(e -> clearFilters());
        }
    }
    
    private void setupTable() {
        skuColumn.setCellValueFactory(new PropertyValueFactory<>("sku"));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        categoryColumn.setCellValueFactory(cellData -> {
            Product p = cellData.getValue();
            int categoryId = p.getCategory() != null ? p.getCategory().getId() : 0;
            return new javafx.beans.property.ReadOnlyObjectWrapper<>(categoryId);
        });
        priceColumn.setCellValueFactory(new PropertyValueFactory<>("price"));
        taxColumn.setCellValueFactory(cellData -> {
            Product p = cellData.getValue();
            int taxId = p.getTax() != null ? p.getTax().getId() : 0;
            return new javafx.beans.property.ReadOnlyObjectWrapper<>(taxId);
        });
        productTypeColumn.setCellValueFactory(cellData -> {
            Product p = cellData.getValue();
            String typeName = p.getProductType() != null ? p.getProductType().getName() : "N/A";
            return new javafx.beans.property.ReadOnlyObjectWrapper<>(typeName);
        });
        
        actionsColumn.setCellFactory(new Callback<TableColumn<Product, Void>, TableCell<Product, Void>>() {
            @Override
            public TableCell<Product, Void> call(TableColumn<Product, Void> param) {
                return new TableCell<Product, Void>() {
                    private final Button editBtn = new Button("Edit");
                    private final Button deleteBtn = new Button("Delete");
                    
                    {
                        editBtn.setOnAction(e -> {
                            Product product = getTableView().getItems().get(getIndex());
                            handleEdit(product);
                        });
                        
                        deleteBtn.setOnAction(e -> {
                            Product product = getTableView().getItems().get(getIndex());
                            handleDelete(product);
                        });
                    }
                    
                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            Product product = getTableView().getItems().get(getIndex());
                            boolean canEdit = canEditProduct(product);
                            boolean canDelete = canDeleteProduct(product);
                            
                            editBtn.setDisable(!canEdit);
                            deleteBtn.setDisable(!canDelete);
                            
                            setGraphic(new javafx.scene.layout.HBox(5, editBtn, deleteBtn));
                        }
                    }
                };
            }
        });
        
        // Set filtered list to table (already created in initialize)
        tableView.setItems(filteredProducts);
    }
    
    private boolean canEditProduct(Product product) {
        var session = SessionManager.getInstance();
        if (session.isAdmin()) {
            return true; // Admin can edit all
        }
        // Registered user can only edit their own products
        return product.getCreatedByUserId() == session.getCurrentUser().getId();
    }
    
    private boolean canDeleteProduct(Product product) {
        var session = SessionManager.getInstance();
        if (session.isAdmin()) {
            return true; // Admin can delete all
        }
        // Registered user can only delete their own products
        return product.getCreatedByUserId() == session.getCurrentUser().getId();
    }
    
    private void loadData() {
        try {
            if (allProducts == null) {
                allProducts = FXCollections.observableArrayList();
            }
            if (productAttributesMap == null) {
                productAttributesMap = new HashMap<>();
            }
            
            allProducts.clear();
            productAttributesMap.clear();
            
            var allProductsFromDB = productDAO.findAll();
            
            // Load attributes for all products
            for (Product product : allProductsFromDB) {
                try {
                    List<ProductAttribute> attributes = productAttributeDAO.findByProductSku(product.getSku());
                    productAttributesMap.put(product.getSku(), attributes);
                    product.setAttributes(attributes);
                } catch (SQLException e) {
                    // If attributes can't be loaded, just use empty list
                    productAttributesMap.put(product.getSku(), new java.util.ArrayList<>());
                    product.setAttributes(new java.util.ArrayList<>());
                }
            }
            
            allProducts.addAll(allProductsFromDB);
            
            // Apply filters if filtered list exists
            if (filteredProducts != null) {
                applyFilters();
            }
            
        } catch (SQLException e) {
            System.err.println("Error loading products: " + e.getMessage());
            e.printStackTrace();
            // Don't show error dialog - might be that tables don't exist yet
            // Just show empty table
        } catch (Exception e) {
            System.err.println("Unexpected error loading products: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void applyFilters() {
        if (filteredProducts == null || titleFilterField == null) {
            return; // Not initialized yet
        }
        
        String titleFilter = titleFilterField.getText() != null ? titleFilterField.getText().toLowerCase().trim() : "";
        ProductType typeFilter = productTypeFilterComboBox != null ? productTypeFilterComboBox.getSelectionModel().getSelectedItem() : null;
        Attribute attributeFilter = attributeFilterComboBox != null ? attributeFilterComboBox.getSelectionModel().getSelectedItem() : null;
        String attributeValueFilter = attributeValueFilterField != null && attributeValueFilterField.getText() != null ? 
                                     attributeValueFilterField.getText().toLowerCase().trim() : "";
        
        filteredProducts.setPredicate(product -> {
            // Filter by title
            if (!titleFilter.isEmpty()) {
                String title = product.getTitle() != null ? product.getTitle().toLowerCase() : "";
                if (!title.contains(titleFilter)) {
                    return false;
                }
            }
            
            // Filter by product type
            if (typeFilter != null) {
                if (product.getProductType() == null || 
                    product.getProductType().getId() != typeFilter.getId()) {
                    return false;
                }
            }
            
            // Filter by attribute
            if (attributeFilter != null) {
                List<ProductAttribute> productAttrs = productAttributesMap.get(product.getSku());
                if (productAttrs == null || productAttrs.isEmpty()) {
                    return false; // Product has no attributes
                }
                
                // Check if product has the selected attribute
                boolean hasAttribute = productAttrs.stream()
                    .anyMatch(pa -> pa.getAttribute() != null && 
                                   pa.getAttribute().getId() == attributeFilter.getId());
                
                if (!hasAttribute) {
                    return false;
                }
                
                // Filter by attribute value if specified
                if (!attributeValueFilter.isEmpty()) {
                    boolean hasMatchingValue = productAttrs.stream()
                        .anyMatch(pa -> pa.getAttribute() != null && 
                                      pa.getAttribute().getId() == attributeFilter.getId() &&
                                      pa.getAttributeValue() != null &&
                                      pa.getAttributeValue().toLowerCase().contains(attributeValueFilter));
                    
                    if (!hasMatchingValue) {
                        return false;
                    }
                }
            }
            
            return true;
        });
    }
    
    @FXML
    private void clearFilters() {
        if (titleFilterField != null) {
            titleFilterField.clear();
        }
        if (productTypeFilterComboBox != null) {
            productTypeFilterComboBox.getSelectionModel().select(null);
        }
        if (attributeFilterComboBox != null) {
            attributeFilterComboBox.getSelectionModel().select(null);
        }
        if (attributeValueFilterField != null) {
            attributeValueFilterField.clear();
        }
        applyFilters();
    }
    
    @FXML
    private void handleNew() {
        openProductForm(null);
    }
    
    private void handleEdit(Product product) {
        if (!canEditProduct(product)) {
            AlertManager.showError("Access Denied", "You can only edit your own products");
            return;
        }
        openProductForm(product);
    }
    
    private void openProductForm(Product product) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/com/ia/ia_base/views/ProductFormView.fxml")
            );
            javafx.scene.Parent root = loader.load();
            ProductFormController controller = loader.getController();
            controller.setProduct(product);
            
            javafx.stage.Stage dialogStage = new javafx.stage.Stage();
            dialogStage.setTitle(product == null ? "New Product" : "Edit Product");
            dialogStage.setScene(new javafx.scene.Scene(root));
            dialogStage.initModality(javafx.stage.Modality.WINDOW_MODAL);
            if (stage != null) {
                dialogStage.initOwner(stage);
            }
            dialogStage.setResizable(false);
            controller.setStage(dialogStage);
            dialogStage.showAndWait();
            
            // Reload data after form closes
            loadData();
        } catch (Exception e) {
            AlertManager.showError("Error", "Failed to open product form: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void handleDelete(Product product) {
        if (!canDeleteProduct(product)) {
            AlertManager.showError("Access Denied", "You can only delete your own products");
            return;
        }
        
        if (AlertManager.confirmDelete("product")) {
            try {
                productDAO.delete(product.getSku());
                loadData();
                AlertManager.showInfo("Success", "Product deleted successfully");
            } catch (SQLException e) {
                AlertManager.showError("Database Error", "Failed to delete product: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    @FXML
    private void handleBack() {
        changeScene("views/MainView.fxml");
        if (stage != null) {
            stage.setTitle("IA Base Application");
        }
    }
}

