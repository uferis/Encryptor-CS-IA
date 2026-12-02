package com.ia.ia_base.controllers;

import com.ia.ia_base.database.dao.UserDAO;
import com.ia.ia_base.models.User;
import com.ia.ia_base.util.AlertManager;
import com.ia.ia_base.util.PasswordHasher;
import com.ia.ia_base.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;

public class LoginController extends BaseController {
    
    @FXML
    private TextField usernameField;
    
    @FXML
    private PasswordField passwordField;
    
    @FXML
    private Hyperlink registerLink;
    
    private UserDAO userDAO;
    
    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        userDAO = new UserDAO();
    }
    
    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        
        if (username.isEmpty() || password.isEmpty()) {
            AlertManager.showError("Error", "Please enter email and password");
            return;
        }
        
        try {
            User user = userDAO.findByUsername(username);
            
            if (user == null) {
                AlertManager.showError("Login Failed", "Invalid email or password");
                return;
            }

            
            if (!PasswordHasher.verifyPassword(password, user.getPasswordHash())) {
                AlertManager.showError("Login Failed", "Invalid email or password");
                return;
            }
            
            // Login successful
            SessionManager.getInstance().setCurrentUser(user);

            
            // Open main window
            changeScene("views/MainView.fxml");
            if (stage != null) {
                stage.setTitle("Menu");
                stage.setResizable(true);
                stage.setWidth(1000);
                stage.setHeight(700);
            }
            
        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to connect to database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleRegisterLink() {
        // Ensure stage is available even if setStage was not called
        if (stage == null && registerLink != null && registerLink.getScene() != null) {
            stage = (javafx.stage.Stage) registerLink.getScene().getWindow();
        }
        changeScene("views/RegistrationView.fxml");
        if (stage != null) {          stage.setTitle("Registration");
        }
    }
}

