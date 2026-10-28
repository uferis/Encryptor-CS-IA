package com.ia.ia_base;

import com.ia.ia_base.config.AppConfig;
import com.ia.ia_base.controllers.LoginController;
import com.ia.ia_base.database.DatabaseConnection;
import com.ia.ia_base.database.dao.RoleDAO;
import com.ia.ia_base.database.dao.UserDAO;
import com.ia.ia_base.models.Role;
import com.ia.ia_base.models.AdminUser;
import com.ia.ia_base.util.PasswordHasher;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Main application class.
 * This class starts the JavaFX application.
 */
public class MainApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        // Try to connect to database only if it's enabled
        if (AppConfig.isUseDatabase()) {
            try {
                DatabaseConnection.getInstance().getConnection();
                // Initialize database (create roles and admin user)
                initializeDatabase();
                System.out.println();
            } catch (SQLException e) {
                System.err.println("WARNING: Failed to connect to database!");
                System.err.println("Check settings in DatabaseConnection class.");
                System.err.println("Or disable DB usage with AppConfig.setUseDatabase(false)");
            }
        } else {
            System.out.println("Database not used. Application will run without DB.");
        }
        
        // Load login window (initial screen)
        FXMLLoader fxmlLoader = new FXMLLoader(MainApplication.class.getResource("views/LoginView.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 400, 300);
        
        // Set Stage object in controller
        LoginController controller = fxmlLoader.getController();
        if (controller != null) {
            controller.setStage(stage);
        }
        
        stage.setTitle("Login");
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
    }
    
    /**
     * Initializes database: creates roles and admin user.
     * Simple initialization without service layer - suitable for IB IA.
     */
    private void initializeDatabase() {
        try {
            createRolesIfNotExist();
            createAdminUserIfNotExist();
            System.out.println("✓ Database initialization completed");
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
            System.err.println("Make sure you have run database_setup.sql script first!");
            e.printStackTrace();
        }
    }
    
    private void createRolesIfNotExist() throws SQLException {
        RoleDAO roleDAO = new RoleDAO();
        
        // Check if roles exist
        var roles = roleDAO.findAll();
        boolean hasAdmin = roles.stream().anyMatch(r -> "administrator".equalsIgnoreCase(r.getName()));
        boolean hasRegistered = roles.stream().anyMatch(r -> "registered".equalsIgnoreCase(r.getName()));
        
        if (!hasAdmin) {
            Role adminRole = new Role(0, "administrator");
            roleDAO.create(adminRole);
            System.out.println("✓ Created administrator role");
        }
        
        if (!hasRegistered) {
            Role registeredRole = new Role(0, "registered");
            roleDAO.create(registeredRole);
            System.out.println("✓ Created registered role");
        }
    }
    
    private void createAdminUserIfNotExist() throws SQLException {
        UserDAO userDAO = new UserDAO();
        RoleDAO roleDAO = new RoleDAO();
        
        // Check if admin user exists
        var existingAdmin = userDAO.findByEmail(AppConfig.ADMIN_EMAIL);
        if (existingAdmin != null) {
            return; // Admin already exists
        }
        
        // Get administrator role
        Role adminRole = roleDAO.findByName("administrator");
        if (adminRole == null) {
            throw new SQLException("Administrator role not found");
        }
        
        // Create admin user using AdminUser class (inheritance)
        AdminUser admin = new AdminUser();
        admin.setEmail(AppConfig.ADMIN_EMAIL);
        admin.setPasswordHash(PasswordHasher.hashPassword(AppConfig.ADMIN_DEFAULT_PASSWORD));
        admin.setRole(adminRole);
        admin.setBlocked(false);
        admin.setMustChangePassword(true); // Must change on first login
        
        userDAO.create(admin);
        System.out.println("✓ Created administrator user: " + AppConfig.ADMIN_EMAIL);
    }
    
    @Override
    public void stop() {
        // Close database connection before closing application
        DatabaseConnection.getInstance().closeConnection();
    }
    
    public static void main(String[] args) {
        launch();
    }
}

