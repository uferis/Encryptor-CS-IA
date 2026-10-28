package com.ia.ia_base.database.dao;

import com.ia.ia_base.models.Attribute;
import com.ia.ia_base.models.ProductType;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ProductTypeDAO extends BaseDAO<ProductType> {

    /**
     * Gets all records from table
     */
    @Override
    public List<ProductType> findAll() throws SQLException {
        String sql = "SELECT * FROM product_types ORDER BY name";
        return executeQuery(sql);
    }

    /**
     * Gets record by ID
     */
    @Override
    public ProductType findById(int id) throws SQLException {
        String sql = "SELECT * FROM product_types WHERE id = ?";
        List<ProductType> results = executeQuery(sql, id);
        return results.isEmpty() ? null : results.get(0);
    }

    /**
     * Creates new record
     */
    @Override
    public int create(ProductType entity) throws SQLException {
        String sql = "INSERT INTO product_types (name, description) VALUES (?, ?)";
        return executeUpdate(sql, entity.getName(), entity.getDescription());
    }

    /**
     * Updates existing record
     */
    @Override
    public int update(ProductType entity) throws SQLException {
        String sql = "UPDATE product_types SET name = ?, description = ? WHERE id = ?";
        return executeUpdate(sql, entity.getName(), entity.getDescription(), entity.getId());
    }

    /**
     * Deletes record by ID
     */
    @Override
    public int delete(int id) throws SQLException {
        // First delete all product_type_attribute relationships
        String deleteRelationsSql = "DELETE FROM product_type_attributes WHERE product_type_id = ?";
        executeUpdate(deleteRelationsSql, id);
        
        // Then delete the product type
        String sql = "DELETE FROM product_types WHERE id = ?";
        return executeUpdate(sql, id);
    }

    @Override
    protected ProductType mapResultSetToEntity(ResultSet rs) throws SQLException {
        ProductType entity = new ProductType(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("description")
        );
        return entity;
    }
}



