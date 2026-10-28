package com.ia.ia_base.controllers;

import com.ia.ia_base.database.dao.AttributeDAO;
import com.ia.ia_base.models.Attribute;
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

public class AttributesController extends BaseController {
    
    @FXML
    private TableView<Attribute> tableView;
    
    @FXML
    private TableColumn<Attribute, Integer> idColumn;
    
    @FXML
    private TableColumn<Attribute, String> nameColumn;
    
    @FXML
    private TableColumn<Attribute, String> dataTypeColumn;
    
    @FXML
    private TableColumn<Attribute, String> descriptionColumn;
    
    @FXML
    private TableColumn<Attribute, Void> actionsColumn;
    
    @FXML
    private Button newButton;
    
    @FXML
    private Button backButton;
    
    private AttributeDAO attributeDAO;
    private ObservableList<Attribute> attributes;
    
    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        // Check admin access
        if (!SessionManager.getInstance().isAdmin()) {
            AlertManager.showError("Access Denied", "Only administrators can manage attributes");
            handleBack();
            return;
        }
        
        attributeDAO = new AttributeDAO();
        attributes = FXCollections.observableArrayList();
        
        setupTable();
        loadData();
    }
    
    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        dataTypeColumn.setCellValueFactory(new PropertyValueFactory<>("dataType"));
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        
        // Actions column with Edit and Delete hyperlinks
        actionsColumn.setCellFactory(new Callback<TableColumn<Attribute, Void>, TableCell<Attribute, Void>>() {
            @Override
            public TableCell<Attribute, Void> call(TableColumn<Attribute, Void> param) {
                return new TableCell<Attribute, Void>() {
                    private final Hyperlink editLink = new Hyperlink("Edit");
                    private final Hyperlink deleteLink = new Hyperlink("Delete");
                    
                    {
                        editLink.setOnAction(e -> {
                            Attribute attribute = getTableView().getItems().get(getIndex());
                            handleEdit(attribute);
                        });
                        
                        deleteLink.setOnAction(e -> {
                            Attribute attribute = getTableView().getItems().get(getIndex());
                            handleDelete(attribute);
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
        
        tableView.setItems(attributes);
    }
    
    private void loadData() {
        try {
            attributes.clear();
            attributes.addAll(attributeDAO.findAll());
        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to load attributes: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleNew() {
        openAttributeForm(null);
    }
    
    private void handleEdit(Attribute attribute) {
        openAttributeForm(attribute);
    }
    
    private void openAttributeForm(Attribute attribute) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/com/ia/ia_base/views/AttributeFormView.fxml")
            );
            javafx.scene.Parent root = loader.load();
            AttributeFormController controller = loader.getController();
            controller.setAttribute(attribute);
            
            javafx.stage.Stage dialogStage = new javafx.stage.Stage();
            dialogStage.setTitle(attribute == null ? "New Attribute" : "Edit Attribute");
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
            AlertManager.showError("Error", "Failed to open attribute form: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void handleDelete(Attribute attribute) {
        if (AlertManager.confirmDelete("attribute")) {
            try {
                attributeDAO.delete(attribute.getId());
                loadData();
                AlertManager.showInfo("Success", "Attribute deleted successfully");
            } catch (SQLException e) {
                AlertManager.showError("Database Error", "Failed to delete attribute: " + e.getMessage());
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



