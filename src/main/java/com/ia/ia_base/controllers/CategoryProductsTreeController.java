package com.ia.ia_base.controllers;

import com.ia.ia_base.database.dao.CategoryDAO;
import com.ia.ia_base.database.dao.ProductDAO;
import com.ia.ia_base.models.Category;
import com.ia.ia_base.models.Product;
import com.ia.ia_base.util.AlertManager;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TreeItem;
import javafx.scene.control.TreeTableColumn;
import javafx.scene.control.TreeTableView;

import java.sql.SQLException;
import java.util.List;

public class CategoryProductsTreeController extends BaseController {

    @FXML
    private TreeTableView<Object> treeTableView;

    @FXML
    private TreeTableColumn<Object, String> nameColumn;

    @FXML
    private TreeTableColumn<Object, Integer> skuColumn;

    @FXML
    private TreeTableColumn<Object, Double> priceColumn;

    @FXML
    private TreeTableColumn<Object, String> descriptionColumn;

    @FXML
    private Button refreshButton;

    @FXML
    private Button backButton;

    private CategoryDAO categoryDAO;
    private ProductDAO productDAO;

    @Override
    public void initialize(java.net.URL location, java.util.ResourceBundle resources) {
        categoryDAO = new CategoryDAO();
        productDAO = new ProductDAO();

        setupColumns();
        loadData();
    }

    /**
     * Set columns
     */
    private void setupColumns() {
        // Vardas: kategorijai – pavadinimas, produktui – pavadinimas
        nameColumn.setCellValueFactory(param -> {
            Object rowValue = param.getValue().getValue();
            return new SimpleStringProperty(getName(rowValue));
        });

        // SKU only for products
        skuColumn.setCellValueFactory(param -> {
            Object rowValue = param.getValue().getValue();
            Integer sku = getSku(rowValue);
            // if no product return null – cell will be empty
            return sku == null ? null : new SimpleIntegerProperty(sku).asObject();
        });

        // Price only for products
        priceColumn.setCellValueFactory(param -> {
            Object rowValue = param.getValue().getValue();
            Double price = getPrice(rowValue);
            return price == null ? null : new SimpleDoubleProperty(price).asObject();
        });

        // Descriptio only for products
        descriptionColumn.setCellValueFactory(param -> {
            Object rowValue = param.getValue().getValue();
            return new SimpleStringProperty(getDescription(rowValue));
        });
    }

    /**
     * Load data from DB and create tree
     */
    private void loadData() {
        try {
            // Get all products and categories from  DB
            List<Category> categories = categoryDAO.findAll();
            List<Product> products = productDAO.findAll();

            // Create root
            TreeItem<Object> root = new TreeItem<>("Categories");
            root.setExpanded(true);

            // Iterate over categories
            for (Category category : categories) {
                TreeItem<Object> categoryItem = new TreeItem<>(category);
                categoryItem.setExpanded(false);

                // If we have releated products wit category. We will add
                for (Product product : products) {
                    if (belongsToCategory(product, category)) {
                        TreeItem<Object> productItem = new TreeItem<>(product);
                        categoryItem.getChildren().add(productItem);
                    }
                }

                root.getChildren().add(categoryItem);
            }

            treeTableView.setRoot(root);
            treeTableView.setShowRoot(true);

        } catch (SQLException e) {
            AlertManager.showError("Database Error", "Failed to load data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    // ==== Helpers ====

    private boolean belongsToCategory(Product product, Category category) {
        return product.getCategory() != null
                && product.getCategory().getId() == category.getId();
    }

    private String getName(Object value) {
        if (value instanceof Category) {
            return ((Category) value).getTitle();
        }
        if (value instanceof Product) {
            return ((Product) value).getTitle();
        }
        return "";
    }

    private Integer getSku(Object value) {
        if (value instanceof Product) {
            return ((Product) value).getSku();
        }
        return null;
    }

    private Double getPrice(Object value) {
        if (value instanceof Product) {
            return ((Product) value).getPrice();
        }
        return null;
    }

    private String getDescription(Object value) {
        if (value instanceof Product) {
            String desc = ((Product) value).getDescription();
            return desc != null ? desc : "";
        }
        return "";
    }

    // ==== Handlers ====

    @FXML
    private void handleRefresh() {
        loadData();
    }

    @FXML
    private void handleBack() {
        changeScene("views/MainView.fxml");
        if (stage != null) {
            stage.setTitle("IA Base Application");
        }
    }
}
