package com.ia.ia_base.controllers;

import com.ia.ia_base.database.dao.ProductTypeDAO;
import com.ia.ia_base.models.ProductType;
import com.ia.ia_base.util.AlertManager;
import com.ia.ia_base.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

import java.sql.SQLException;

public class ProductTypesController extends BaseController {
    
    @FXML
    private TableView<ProductType> tableView;
    
    @FXML
    private TableColumn<ProductType, Integer> idColumn;
    
    @FXML
    private TableColumn<ProductType, String> nameColumn;
    
    @FXML
    private TableColumn<ProductType, String> descriptionColumn;
    
    @FXML
    private TableColumn<ProductType, Void> actionsColumn;
    
    @FXML
    private Button newButton;
    
    @FXML
    private Button backButton;
    
    private ProductTypeDAO productTypeDAO;
    private ObservableList<ProductType> productTypes;
    
    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        // Check admin access
        if (!SessionManager.getInstance().isAdmin()) {
            AlertManager.showError("Access Denied", "Only administrators can manage product types");
            handleBack();
            return;
        }
        
        productTypeDAO = new ProductTypeDAO();
        productTypes = FXCollections.observableArrayList();
        
        setupTable();
        loadData();
    }
    
    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        
        // Actions column with Edit and Delete hyperlinks
        actionsColumn.setCellFactory(new Callback<TableColumn<ProductType, Void>, TableCell<ProductType, Void>>() {
            @Override
            public TableCell<ProductType, Void> call(TableColumn<ProductType, Void> param) {
                return new TableCell<ProductType, Void>() {
                    private final Hyperlink editLink = new Hyperlink("Edit");
                    private final Hyperlink deleteLink = new Hyperlink("Delete");
                    
                    {
                        editLink.setOnAction(e -> {
                            ProductType productType = getTableView().getItems().get(getIndex());
                            handleEdit(productType);
                        });
                        
                        deleteLink.setOnAction(e -> {
                            ProductType productType = getTableView().getItems().get(getIndex());
                            handleDelete(productType);
                        });
                    }
                    
                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(new javafx.scene.layout.HBox(10, editLink, deleteLink));
                        }
                    }
                };
            }
        });
        
        tableView.setItems(productTypes);
    }
    
    private void loadData() {
        try {
            productTypes.clear();
            productTypes.addAll(productTypeDAO.findAll());
        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to load product types: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleNew() {
        openProductTypeForm(null);
    }
    
    private void handleEdit(ProductType productType) {
        openProductTypeForm(productType);
    }
    
    private void openProductTypeForm(ProductType productType) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/com/ia/ia_base/views/ProductTypeFormView.fxml")
            );
            javafx.scene.Parent root = loader.load();
            ProductTypeFormController controller = loader.getController();
            controller.setProductType(productType);
            
            javafx.stage.Stage dialogStage = new javafx.stage.Stage();
            dialogStage.setTitle(productType == null ? "New Product Type" : "Edit Product Type");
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
            AlertManager.showError("Error", "Failed to open product type form: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void handleDelete(ProductType productType) {
        if (AlertManager.confirmDelete("product type")) {
            try {
                productTypeDAO.delete(productType.getId());
                loadData();
                AlertManager.showInfo("Success", "Product type deleted successfully");
            } catch (SQLException e) {
                AlertManager.showError("Database Error", "Failed to delete product type: " + e.getMessage());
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



