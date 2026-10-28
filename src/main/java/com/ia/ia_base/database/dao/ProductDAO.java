package com.ia.ia_base.database.dao;

import com.ia.ia_base.models.ConcreteProduct;
import com.ia.ia_base.models.Product;
import com.ia.ia_base.models.Category;
import com.ia.ia_base.models.ProductType;
import com.ia.ia_base.models.Tax;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ProductDAO extends BaseDAO<Product> {

    /**
     * Gets all records from table
     */
    public List<Product> findAll() throws SQLException {
        String sql = "SELECT p.*, pt.id as pt_id, pt.name as pt_name, pt.description as pt_description " +
                    "FROM products p " +
                    "LEFT JOIN product_types pt ON p.product_type_id = pt.id";
        return executeQuery(sql);
    }

    /**
     * Gets record by ID
     */
    public Product findById(int id) throws SQLException {
        String sql = "SELECT p.*, pt.id as pt_id, pt.name as pt_name, pt.description as pt_description " +
                    "FROM products p " +
                    "LEFT JOIN product_types pt ON p.product_type_id = pt.id " +
                    "WHERE p.sku = ?";
        List<Product> results = executeQuery(sql, id);
        return results.isEmpty() ? null : results.get(0);
    }

    /**
     * Creates new record
     */
    public int create(Product entity) throws SQLException {
        String sql = "INSERT INTO products (title, description, category_id, price, tax_id, created_by_user_id, product_type_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        // Get category_id - use null if category is null or id is 0
        Integer categoryId = null;
        if (entity.getCategory() != null && entity.getCategory().getId() > 0) {
            categoryId = entity.getCategory().getId();
        }
        
        // Get tax_id - use null if tax is null or id is 0
        Integer taxId = null;
        if (entity.getTax() != null && entity.getTax().getId() > 0) {
            taxId = entity.getTax().getId();
        }
        
        // Get user_id - required for tracking who created the product
        Integer userId = entity.getCreatedByUserId() > 0 ? entity.getCreatedByUserId() : null;
        
        // Get product_type_id
        Integer productTypeId = null;
        if (entity.getProductType() != null && entity.getProductType().getId() > 0) {
            productTypeId = entity.getProductType().getId();
        }
        
        return executeUpdate(sql, 
            entity.getTitle(), 
            entity.getDescription(), 
            categoryId,
            entity.getPrice(),
            taxId,
            userId,
            productTypeId
        );
    }

    /**
     * Updates existing record
     */
    public int update(Product entity) throws SQLException {
        String sql = "UPDATE products SET title = ?, description = ?, category_id = ?, price = ?, tax_id = ?, product_type_id = ? WHERE sku = ?";
        
        // Get category_id - use null if category is null or id is 0
        Integer categoryId = null;
        if (entity.getCategory() != null && entity.getCategory().getId() > 0) {
            categoryId = entity.getCategory().getId();
        }
        
        // Get tax_id - use null if tax is null or id is 0
        Integer taxId = null;
        if (entity.getTax() != null && entity.getTax().getId() > 0) {
            taxId = entity.getTax().getId();
        }
        
        // Get product_type_id
        Integer productTypeId = null;
        if (entity.getProductType() != null && entity.getProductType().getId() > 0) {
            productTypeId = entity.getProductType().getId();
        }
        
        return executeUpdate(sql, 
            entity.getTitle(), 
            entity.getDescription(),
            categoryId,
            entity.getPrice(),
            taxId,
            productTypeId,
            entity.getSku()
        );
    }

    /**
     * Deletes record by ID
     */
    public int delete(int id) throws SQLException {
        String sql = "DELETE FROM products WHERE sku = ?";
        return executeUpdate(sql, id);
    }

    @Override
    protected Product mapResultSetToEntity(ResultSet rs) throws SQLException {
        // Create Category object from database (using category_id)
        int categoryId = rs.getInt("category_id");
        Category category = new Category(categoryId, ""); // Title will be empty, can be loaded separately if needed
        
        // Create Tax object if tax_id exists
        Tax tax = null;
        if (rs.getObject("tax_id") != null && !rs.wasNull()) {
            int taxId = rs.getInt("tax_id");
            tax = new Tax();
            tax.setId(taxId);
        }
        
        // Create ProductType object if product_type_id exists
        ProductType productType = null;
        if (rs.getObject("product_type_id") != null && !rs.wasNull()) {
            productType = new ProductType();
            productType.setId(rs.getInt("pt_id"));
            productType.setName(rs.getString("pt_name"));
            productType.setDescription(rs.getString("pt_description"));
        }
        
        int sku = rs.getInt("sku");
        String title = rs.getString("title");
        String description = rs.getString("description");
        double price = rs.getDouble("price");
        
        // Create ConcreteProduct (concrete implementation of abstract Product)
        Product product = new ConcreteProduct(sku, title, description, category, price);
        product.setProductType(productType);
        
        if (tax != null) {
            product.setTax(tax);
        }
        
        // Set created_by_user_id if exists
        if (rs.getObject("created_by_user_id") != null && !rs.wasNull()) {
            product.setCreatedByUserId(rs.getInt("created_by_user_id"));
        }
        
        return product;
    }
}

