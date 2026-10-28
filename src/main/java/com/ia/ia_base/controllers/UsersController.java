package com.ia.ia_base.controllers;

import com.ia.ia_base.database.dao.UserDAO;
import com.ia.ia_base.models.User;
import com.ia.ia_base.util.AlertManager;
import com.ia.ia_base.util.PasswordHasher;
import com.ia.ia_base.util.SessionManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Callback;

import java.sql.SQLException;
import java.util.Optional;

public class UsersController extends BaseController {
    
    @FXML
    private TableView<User> tableView;
    
    @FXML
    private TableColumn<User, Integer> idColumn;
    
    @FXML
    private TableColumn<User, String> emailColumn;
    
    @FXML
    private TableColumn<User, String> roleColumn;
    
    @FXML
    private TableColumn<User, Boolean> blockedColumn;
    
    @FXML
    private TableColumn<User, Void> actionsColumn;
    
    @FXML
    private Button backButton;
    
    private UserDAO userDAO;
    private ObservableList<User> users;
    
    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        if (!SessionManager.getInstance().isAdmin()) {
            AlertManager.showError("Access Denied", "Only administrators can manage users");
            handleBack();
            return;
        }
        
        userDAO = new UserDAO();
        users = FXCollections.observableArrayList();
        
        setupTable();
        loadData();
    }
    
    private void setupTable() {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        emailColumn.setCellValueFactory(new PropertyValueFactory<>("email"));
        roleColumn.setCellValueFactory(cellData -> {
            User u = cellData.getValue();
            return new javafx.beans.property.SimpleStringProperty(
                u.getRole() != null ? u.getRole().getName() : "No role"
            );
        });
        blockedColumn.setCellValueFactory(new PropertyValueFactory<>("blocked"));
        
        actionsColumn.setCellFactory(new Callback<TableColumn<User, Void>, TableCell<User, Void>>() {
            @Override
            public TableCell<User, Void> call(TableColumn<User, Void> param) {
                return new TableCell<User, Void>() {
                    private final Button blockBtn = new Button("Block");
                    private final Button unblockBtn = new Button("Unblock");
                    private final Button resetBtn = new Button("Reset Password");
                    private final Button deleteBtn = new Button("Delete");
                    
                    {
                        blockBtn.setOnAction(e -> {
                            User user = getTableView().getItems().get(getIndex());
                            handleBlock(user);
                        });
                        
                        unblockBtn.setOnAction(e -> {
                            User user = getTableView().getItems().get(getIndex());
                            handleUnblock(user);
                        });
                        
                        resetBtn.setOnAction(e -> {
                            User user = getTableView().getItems().get(getIndex());
                            handleResetPassword(user);
                        });
                        
                        deleteBtn.setOnAction(e -> {
                            User user = getTableView().getItems().get(getIndex());
                            handleDelete(user);
                        });
                    }
                    
                    @Override
                    protected void updateItem(Void item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty) {
                            setGraphic(null);
                        } else {
                            User user = getTableView().getItems().get(getIndex());
                            boolean isBlocked = user.isBlocked();
                            
                            blockBtn.setVisible(!isBlocked);
                            unblockBtn.setVisible(isBlocked);
                            
                            setGraphic(new javafx.scene.layout.HBox(5, 
                                isBlocked ? unblockBtn : blockBtn,
                                resetBtn,
                                deleteBtn
                            ));
                        }
                    }
                };
            }
        });
        
        tableView.setItems(users);
    }
    
    private void loadData() {
        try {
            users.clear();
            users.addAll(userDAO.findAll());
        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to load users: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void handleBlock(User user) {
        if (AlertManager.showConfirmation("Block User", "Block User", 
                "Are you sure you want to block user: " + user.getEmail() + "?")) {
            try {
                userDAO.blockUser(user.getId());
                loadData();
                AlertManager.showInfo("Success", "User blocked successfully");
            } catch (SQLException e) {
                AlertManager.showError("Database Error", "Failed to block user: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    private void handleUnblock(User user) {
        if (AlertManager.showConfirmation("Unblock User", "Unblock User", 
                "Are you sure you want to unblock user: " + user.getEmail() + "?")) {
            try {
                userDAO.unblockUser(user.getId());
                loadData();
                AlertManager.showInfo("Success", "User unblocked successfully");
            } catch (SQLException e) {
                AlertManager.showError("Database Error", "Failed to unblock user: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    private void handleResetPassword(User user) {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Reset Password");
        dialog.setHeaderText("Reset Password for: " + user.getEmail());
        dialog.setContentText("Enter new password:");
        
        Optional<String> result = dialog.showAndWait();
        if (result.isPresent() && !result.isEmpty()) {
            String newPassword = result.get();
            if (newPassword.length() < 6) {
                AlertManager.showError("Invalid Password", "Password must be at least 6 characters");
                return;
            }
            
            try {
                String hashedPassword = PasswordHasher.hashPassword(newPassword);
                userDAO.resetPassword(user.getId(), hashedPassword);
                AlertManager.showInfo("Success", "Password reset successfully");
            } catch (SQLException e) {
                AlertManager.showError("Database Error", "Failed to reset password: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
    
    private void handleDelete(User user) {
        if (user.getId() == SessionManager.getInstance().getCurrentUser().getId()) {
            AlertManager.showError("Error", "You cannot delete your own account");
            return;
        }
        
        if (AlertManager.confirmDelete("user")) {
            try {
                userDAO.delete(user.getId());
                loadData();
                AlertManager.showInfo("Success", "User deleted successfully");
            } catch (SQLException e) {
                AlertManager.showError("Database Error", "Failed to delete user: " + e.getMessage());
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

