package com.ia.ia_base.database.dao;

import com.ia.ia_base.models.Category;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class CategoryDAO extends BaseDAO<Category> {

    /**
     * Gets all records from table
     */
    public List<Category> findAll() throws SQLException {
        String sql = "SELECT * FROM categories";
        return executeQuery(sql);
    }

    /**
     * Gets record by ID
     */
    public Category findById(int id) throws SQLException {
        String sql = "SELECT * FROM categories WHERE id = ?";
        List<Category> results = executeQuery(sql, id);
        return results.isEmpty() ? null : results.get(0);
    }

    /**
     * Creates new record
     */
    public int create(Category entity) throws SQLException {
        String sql = "INSERT INTO categories (title) VALUES (?)";
        return executeUpdate(sql, entity.getTitle());
    }

    /**
     * Updates existing record
     */
    public int update(Category entity) throws SQLException {
        String sql = "UPDATE categories SET title = ? WHERE id = ?";
        return executeUpdate(sql, entity.getTitle(), entity.getId());
    }

    /**
     * Deletes record by ID
     */
    public int delete(int id) throws SQLException {
        String sql = "DELETE FROM categories WHERE id = ?";
        return executeUpdate(sql, id);
    }

    @Override
    protected Category mapResultSetToEntity(ResultSet rs) throws SQLException {
        Category entity = new Category(rs.getInt("id"), rs.getString("title"));
        return entity;
    }
}

