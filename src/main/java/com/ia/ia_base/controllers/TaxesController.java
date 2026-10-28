package com.ia.ia_base.controllers;

import com.ia.ia_base.database.dao.TaxDAO;
import com.ia.ia_base.models.Tax;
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

public class TaxesController extends BaseController {
    
    @FXML
    private TableView<Tax> tableView;
    
    @FXML
    private TableColumn<Tax, Integer> idColumn;
    
    @FXML
    private TableColumn<Tax, String> titleColumn;
    
    @FXML
    private TableColumn<Tax, Double> valueColumn;
    
    @FXML
    private TableColumn<Tax, Void> actionsColumn;
    
    @FXML
    private Button newButton;
    
    @FXML
    private Button backButton;
    
    private TaxDAO taxDAO;
    private ObservableList<Tax> taxes;
    
    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        if (!SessionManager.getInstance().isAdmin()) {
            AlertManager.showError("Access Denied", "Only administrators can manage taxes");
            handleBack();
            return;
        }
        
        taxDAO = new TaxDAO();
        taxes = FXCollections.observableArrayList();
        
        setupTable();
        loadData();
    }
    
    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleColumn.setCellValueFactory(new PropertyValueFactory<>("title"));
        valueColumn.setCellValueFactory(new PropertyValueFactory<>("value"));
        
        actionsColumn.setCellFactory(new Callback<TableColumn<Tax, Void>, TableCell<Tax, Void>>() {
            @Override
            public TableCell<Tax, Void> call(TableColumn<Tax, Void> param) {
                return new TableCell<Tax, Void>() {
                    private final Button editBtn = new Button("Edit");
                    private final Button deleteBtn = new Button("Delete");
                    
                    {
                        editBtn.setOnAction(e -> {
                            Tax tax = getTableView().getItems().get(getIndex());
                            handleEdit(tax);
                        });
                        
                        deleteBtn.setOnAction(e -> {
                            Tax tax = getTableView().getItems().get(getIndex());
                            handleDelete(tax);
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
        
        tableView.setItems(taxes);
    }
    
    private void loadData() {
        try {
            taxes.clear();
            taxes.addAll(taxDAO.findAll());
        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to load taxes: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleNew() {
        openTaxForm(null);
    }
    
    private void handleEdit(Tax tax) {
        openTaxForm(tax);
    }
    
    private void openTaxForm(Tax tax) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/com/ia/ia_base/views/TaxFormView.fxml")
            );
            javafx.scene.Parent root = loader.load();
            TaxFormController controller = loader.getController();
            controller.setTax(tax);
            
            javafx.stage.Stage dialogStage = new javafx.stage.Stage();
            dialogStage.setTitle(tax == null ? "New Tax" : "Edit Tax");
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
            AlertManager.showError("Error", "Failed to open tax form: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void handleDelete(Tax tax) {
        if (AlertManager.confirmDelete("tax")) {
            try {
                taxDAO.delete(tax.getId());
                loadData();
                AlertManager.showInfo("Success", "Tax deleted successfully");
            } catch (SQLException e) {
                AlertManager.showError("Database Error", "Failed to delete tax: " + e.getMessage());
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

