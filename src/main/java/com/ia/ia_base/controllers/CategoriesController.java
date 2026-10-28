package com.ia.ia_base.controllers;

import com.ia.ia_base.database.dao.CategoryDAO;
import com.ia.ia_base.models.Category;
import com.ia.ia_base.util.AlertManager;
import com.ia.ia_base.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

import java.sql.SQLException;

public class CategoriesController extends BaseController {
    
    @FXML
    private TableView<Category> tableView;
    
    @FXML
    private TableColumn<Category, Integer> idColumn;
    
    @FXML
    private TableColumn<Category, String> titleColumn;
    
    @FXML
    private TableColumn<Category, Void> actionsColumn;
    
    @FXML
    private Button newButton;
    
    @FXML
    private Button backButton;
    
    private CategoryDAO categoryDAO;
    private ObservableList<Category> categories;
    
    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        // Check admin access
        if (!SessionManager.getInstance().isAdmin()) {
            AlertManager.showError("Access Denied", "Only administrators can manage categories");
            handleBack();
            return;
        }
        
        categoryDAO = new CategoryDAO();
        categories = FXCollections.observableArrayList();
        
        setupTable();
        loadData();
    }
    
    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        
        // Actions column with Edit and Delete buttons
        actionsColumn.setCellFactory(new Callback<TableColumn<Category, Void>, TableCell<Category, Void>>() {
            @Override
            public TableCell<Category, Void> call(TableColumn<Category, Void> param) {
                return new TableCell<Category, Void>() {
                    private final Button editBtn = new Button("Edit");
                    private final Button deleteBtn = new Button("Delete");
                    
                    {
                        editBtn.setOnAction(e -> {
                            Category category = getTableView().getItems().get(getIndex());
                            handleEdit(category);
                        });
                        
                        deleteBtn.setOnAction(e -> {
                            Category category = getTableView().getItems().get(getIndex());
                            handleDelete(category);
                        });
                    }
                    
                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            setGraphic(new javafx.scene.layout.HBox(5, editBtn, deleteBtn));
                        }
                    }
                };
            }
        });
        
        tableView.setItems(categories);
    }
    
    private void loadData() {
        try {
            categories.clear();
            categories.addAll(categoryDAO.findAll());
        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to load categories: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleNew() {
        openCategoryForm(null);
    }
    
    private void handleEdit(Category category) {
        openCategoryForm(category);
    }
    
    private void openCategoryForm(Category category) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/com/ia/ia_base/views/CategoryFormView.fxml")
            );
            javafx.scene.Parent root = loader.load();
            CategoryFormController controller = loader.getController();
            controller.setCategory(category);
            
            javafx.stage.Stage dialogStage = new javafx.stage.Stage();
            dialogStage.setTitle(category == null ? "New Category" : "Edit Category");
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
            AlertManager.showError("Error", "Failed to open category form: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void handleDelete(Category category) {
        if (AlertManager.confirmDelete("category")) {
            try {
                categoryDAO.delete(category.getId());
                loadData();
                AlertManager.showInfo("Success", "Category deleted successfully");
            } catch (SQLException e) {
                AlertManager.showError("Database Error", "Failed to delete category: " + e.getMessage());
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

