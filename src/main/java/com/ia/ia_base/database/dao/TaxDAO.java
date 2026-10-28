package com.ia.ia_base.database.dao;

import com.ia.ia_base.models.Tax;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class TaxDAO extends BaseDAO<Tax> {

    /**
     * Gets all records from table
     */
    public List<Tax> findAll() throws SQLException {
        String sql = "SELECT * FROM taxes";
        return executeQuery(sql);
    }

    /**
     * Gets record by ID
     */
    public Tax findById(int id) throws SQLException {
        String sql = "SELECT * FROM taxes WHERE id = ?";
        List<Tax> results = executeQuery(sql, id);
        return results.isEmpty() ? null : results.get(0);
    }

    /**
     * Creates new record
     */
    public int create(Tax entity) throws SQLException {
        String sql = "INSERT INTO taxes (title, value) VALUES (?, ?)";
        return executeUpdate(sql, entity.getTitle(), entity.getValue());
    }

    /**
     * Updates existing record
     */
    public int update(Tax entity) throws SQLException {
        String sql = "UPDATE taxes SET title = ?, value = ? WHERE id = ?";
        return executeUpdate(sql, entity.getTitle(), entity.getValue(), entity.getId());
    }

    /**
     * Deletes record by ID
     */
    public int delete(int id) throws SQLException {
        String sql = "DELETE FROM taxes WHERE id = ?";
        return executeUpdate(sql, id);
    }

    @Override
    protected Tax mapResultSetToEntity(ResultSet rs) throws SQLException {
        Tax tax = new Tax(
            rs.getInt("id"),
            rs.getString("title"),
            rs.getDouble("value")
        );
        return tax;
    }
}

