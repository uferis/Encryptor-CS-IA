package com.ia.ia_base.controllers;

import com.ia.ia_base.database.dao.UserDAO;
import com.ia.ia_base.models.User;
import com.ia.ia_base.util.AlertManager;
import com.ia.ia_base.util.PasswordHasher;
import javafx.fxml.FXML;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.sql.SQLException;
import java.util.regex.Pattern;

public class RegistrationController extends BaseController {
    
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+$");
    
    @FXML
    private TextField usernameField;
    
    @FXML
    private PasswordField passwordField;
    
    @FXML
    private PasswordField confirmPasswordField;
    
    @FXML
    private Hyperlink loginLink;
    
    private UserDAO userDAO;
    
    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        userDAO = new UserDAO();
    }
    
    @FXML
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        
        // Validation
        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            AlertManager.showError("Error", "Please fill in all fields");
            return;
        }
        
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            AlertManager.showError("Invalid USERNAME", "Please enter a valid USERNAME");
            return;
        }
        
        if (password.length() < 6) {
            AlertManager.showError("Weak Password", "Password must be at least 6 characters long");
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            AlertManager.showError("Password Mismatch", "Passwords do not match");
            return;
        }
        
        try {
            // Check if email already exists
            User existingUser = userDAO.findByUsername(username);
            if (existingUser != null) {
                AlertManager.showError("Registration Failed", "Email already registered");
                return;
            }

            /*
            // Get "registered" role
            Role registeredRole = roleDAO.findByName("registered");
            if (registeredRole == null) {
                AlertManager.showError("Error", "System error: registered role not found");
                return;
            }
             */
            
            // Create new user
            // Use RegisteredUser class (inheritance)
            com.ia.ia_base.models.User newUser = new com.ia.ia_base.models.User();
            newUser.setUsername(username);
            newUser.setPasswordHash(PasswordHasher.hashPassword(password));
            
            userDAO.create(newUser);
            
            AlertManager.showInfo("Success", "Registration successful! You can now login.");
            
            // Go back to log in
            handleLoginLink();
            
        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to register: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    @FXML
    private void handleLoginLink() {
        // Ensure stage is available even if setStage was not called
        if (stage == null && loginLink != null && loginLink.getScene() != null) {
            stage = (javafx.stage.Stage) loginLink.getScene().getWindow();
        }
        changeScene("views/LoginView.fxml");
        if (stage != null) {
            stage.setTitle("Login");
        }
    }
}

