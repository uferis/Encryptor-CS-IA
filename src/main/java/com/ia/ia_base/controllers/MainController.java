package com.ia.ia_base.controllers;

import com.ia.ia_base.util.AlertManager;
import com.ia.ia_base.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;

/**
 * Main window controller with menu system.
 */
public class MainController extends BaseController {

    @FXML
    private Button toSavedDocuments;

    @FXML
    private BorderPane mainPane;
    
    @FXML
    private MenuBar menuBar;
    
    @FXML
    private Menu fileMenu;
    
    @FXML
    private MenuItem logoutMenuItem;
    
    @FXML
    private MenuItem exitMenuItem;
    
    @FXML
    private Menu dataMenu;
    
    @FXML
    private MenuItem productsMenuItem;
    
    @FXML
    private MenuItem categoryProductsTreeMenuItem;
    
    @FXML
    private SeparatorMenuItem adminSeparator;
    
    @FXML
    private MenuItem productTypesMenuItem;
    
    @FXML
    private MenuItem attributesMenuItem;
    
    @FXML
    private MenuItem categoriesMenuItem;
    
    @FXML
    private MenuItem taxesMenuItem;
    
    @FXML
    private MenuItem usersMenuItem;
    
    @FXML
    private Menu helpMenu;
    
    @FXML
    private MenuItem aboutMenuItem;
    
    @FXML
    private Label welcomeLabel;





    @FXML
    private Button toEncryption;

    @FXML Button toDecryption;

    @FXML
    private Button logOutBtn;


    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        setupMenuActions();
        //updateUIForUser();
    }
    
    /**
     * Updates UI based on current user role
     */
    private void updateUIForUser() {
        var session = SessionManager.getInstance();
        var user = session.getCurrentUser();
        
        if (user != null) {
            welcomeLabel.setText("Welcome, " + user.getEmail() + "!");
            
            // Show/hide admin menu items
            boolean isAdmin = session.isAdmin();
            productTypesMenuItem.setVisible(isAdmin);
            attributesMenuItem.setVisible(isAdmin);
            categoriesMenuItem.setVisible(isAdmin);
            taxesMenuItem.setVisible(isAdmin);
            usersMenuItem.setVisible(isAdmin);
            adminSeparator.setVisible(isAdmin);
        }
    }
    
    /**
     * Sets up menu actions
     */
    private void setupMenuActions() {
        // Logout
        //logoutMenuItem.setOnAction(e -> handleLogout());
        
        // Close application with confirmation
        //exitMenuItem.setOnAction(e -> confirmExit());
        
        // Data menu items
        //productsMenuItem.setOnAction(e -> openProductsWindow());
        //categoryProductsTreeMenuItem.setOnAction(e -> openCategoryProductsTreeWindow());
        //productTypesMenuItem.setOnAction(e -> openProductTypesWindow());
        //attributesMenuItem.setOnAction(e -> openAttributesWindow());
        //categoriesMenuItem.setOnAction(e -> openCategoriesWindow());
        //taxesMenuItem.setOnAction(e -> openTaxesWindow());
        //usersMenuItem.setOnAction(e -> openUsersWindow());


        // TODO IA
        toEncryption.setOnAction(e -> openEncryptionWindow());
        toDecryption.setOnAction(e -> openDecryptionWindow());
        logOutBtn.setOnAction(e -> handleLogout());
        
        // About menu
        //aboutMenuItem.setOnAction(e -> {
        //    openModalWindow("views/AboutView.fxml", "About");
        //});
    }
    
    private void handleLogout() {
        if (AlertManager.showConfirmation("Logout", null, "Are you sure you want to logout?")) {
            SessionManager.getInstance().logout();
            changeScene("views/LoginView.fxml");
            if (stage != null) {
                stage.setTitle("Login");
                stage.setResizable(false);
                //stage.setWidth(400);
                //stage.setHeight(300);
                stage.sizeToScene();
            }
        }

    }

    private void openEncryptionWindow(){
        changeScene("views/IAEncryptionScreen.fxml");
        if(stage != null){
            stage.setTitle("Encryption");
            //stage.sizeToScene();
        }
    }

    private void openDecryptionWindow(){
        changeScene("views/IADecryptionScreen.fxml");
        if(stage != null){
            stage.setTitle("Decryption");
        }
    }















    
    private void openProductsWindow() {
        changeScene("views/ProductsView.fxml");
        if (stage != null) {
            stage.setTitle("Products Management");
        }
    }
    
    private void openCategoryProductsTreeWindow() {
        changeScene("views/CategoryProductsTreeView.fxml");
        if (stage != null) {
            stage.setTitle("Categories & Products Tree");
        }
    }
    
    private void openCategoriesWindow() {
        changeScene("views/CategoriesView.fxml");
        if (stage != null) {
            stage.setTitle("Categories Management");
        }
    }
    
    private void openTaxesWindow() {
        changeScene("views/TaxesView.fxml");
        if (stage != null) {
            stage.setTitle("Taxes Management");
        }
    }
    
    private void openUsersWindow() {
        changeScene("views/UsersView.fxml");
        if (stage != null) {
            stage.setTitle("Users Management");
        }
    }
    
    private void openProductTypesWindow() {
        changeScene("views/ProductTypesView.fxml");
        if (stage != null) {
            stage.setTitle("Product Types Management");
        }
    }
    
    private void openAttributesWindow() {
        changeScene("views/AttributesView.fxml");
        if (stage != null) {
            stage.setTitle("Attributes Management");
        }
    }
    
    /**
     * Confirms if user really wants to exit the application
     */
    private void confirmExit() {
        if (AlertManager.confirmExit()) {
            if (stage != null) {
                stage.close();
            }
        }
    }
}

