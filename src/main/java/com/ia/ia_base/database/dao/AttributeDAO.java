package com.ia.ia_base.database.dao;

import com.ia.ia_base.models.Attribute;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class AttributeDAO extends BaseDAO<Attribute> {

    /**
     * Gets all records from table
     */
    public List<Attribute> findAll() throws SQLException {
        String sql = "SELECT * FROM attributes ORDER BY name";
        return executeQuery(sql);
    }

    /**
     * Gets record by ID
     */
    public Attribute findById(int id) throws SQLException {
        String sql = "SELECT * FROM attributes WHERE id = ?";
        List<Attribute> results = executeQuery(sql, id);
        return results.isEmpty() ? null : results.get(0);
    }

    /**
     * Creates new record
     */
    public int create(Attribute entity) throws SQLException {
        String sql = "INSERT INTO attributes (name, data_type, description) VALUES (?, ?, ?)";
        return executeUpdate(sql, entity.getName(), entity.getDataType(), entity.getDescription());
    }

    /**
     * Updates existing record
     */
    public int update(Attribute entity) throws SQLException {
        String sql = "UPDATE attributes SET name = ?, data_type = ?, description = ? WHERE id = ?";
        return executeUpdate(sql, entity.getName(), entity.getDataType(), entity.getDescription(), entity.getId());
    }

    /**
     * Deletes record by ID
     */
    public int delete(int id) throws SQLException {
        // First delete all product_attribute relationships
        String deleteRelationsSql = "DELETE FROM product_attributes WHERE attribute_id = ?";
        executeUpdate(deleteRelationsSql, id);
        
        // Then delete the attribute
        String sql = "DELETE FROM attributes WHERE id = ?";
        return executeUpdate(sql, id);
    }

    @Override
    protected Attribute mapResultSetToEntity(ResultSet rs) throws SQLException {
        Attribute entity = new Attribute(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("data_type"),
            rs.getString("description")
        );
        return entity;
    }
}

