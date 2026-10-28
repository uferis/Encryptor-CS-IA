package com.ia.ia_base.controllers;

import com.ia.ia_base.database.dao.RoleDAO;
import com.ia.ia_base.database.dao.UserDAO;
import com.ia.ia_base.models.Role;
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
    
    private static final Pattern EMAIL_PATTERN = Pattern.compile(
        "^[A-Za-z0-9+_.-]+@(.+)$"
    );
    
    @FXML
    private TextField emailField;
    
    @FXML
    private PasswordField passwordField;
    
    @FXML
    private PasswordField confirmPasswordField;
    
    @FXML
    private Hyperlink loginLink;
    
    private UserDAO userDAO;
    private RoleDAO roleDAO;
    
    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        userDAO = new UserDAO();
        roleDAO = new RoleDAO();
    }
    
    @FXML
    private void handleRegister() {
        String email = emailField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();
        
        // Validation
        if (email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            AlertManager.showError("Error", "Please fill in all fields");
            return;
        }
        
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            AlertManager.showError("Invalid Email", "Please enter a valid email address");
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
            User existingUser = userDAO.findByEmail(email);
            if (existingUser != null) {
                AlertManager.showError("Registration Failed", "Email already registered");
                return;
            }
            
            // Get "registered" role
            Role registeredRole = roleDAO.findByName("registered");
            if (registeredRole == null) {
                AlertManager.showError("Error", "System error: registered role not found");
                return;
            }
            
            // Create new user
            // Use RegisteredUser class (inheritance)
            com.ia.ia_base.models.RegisteredUser newUser = new com.ia.ia_base.models.RegisteredUser();
            newUser.setEmail(email);
            newUser.setPasswordHash(PasswordHasher.hashPassword(password));
            newUser.setRole(registeredRole);
            newUser.setBlocked(false);
            newUser.setMustChangePassword(false);
            
            userDAO.create(newUser);
            
            AlertManager.showInfo("Success", "Registration successful! You can now login.");
            
            // Go back to login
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
            stage.setTitle("IA Base Application - Login");
        }
    }
}

