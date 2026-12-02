package com.ia.ia_base.database.dao;

import com.ia.ia_base.config.AppConfig;
import com.ia.ia_base.database.DatabaseConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;



/**
 * Base DAO (Data Access Object) class.
 * Provides basic methods for working with database.
 * 
 * SECURITY: All SQL queries use PreparedStatement to prevent SQL injection attacks.
 * Never use string concatenation for SQL queries with user input!
 * 
 * Example of SAFE query:
 *   String sql = "SELECT * FROM users WHERE id = ?";
 *   executeQuery(sql, userId);  // userId is safely parameterized
 * 
 * Example of UNSAFE query (DO NOT USE):
 *   String sql = "SELECT * FROM users WHERE id = " + userId;  // VULNERABLE!
 *   executeQuery(sql);
 */
public abstract class BaseDAO<T> {
    protected DatabaseConnection dbConnection;
    
    public BaseDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Checks if database is used
     */
    protected void checkDatabaseEnabled() throws SQLException {
        if (!AppConfig.isUseDatabase()) {
            throw new SQLException("Database not used. Enable it with AppConfig.setUseDatabase(true)");
        }
    }
    
    /**
     * Executes SELECT query and returns results.
     * 
     * SECURITY: Uses PreparedStatement to prevent SQL injection.
     * All parameters are safely escaped and quoted.
     * 
     * @param sql SQL query with ? placeholders for parameters
     * @param params Parameters to bind to ? placeholders
     * @return List of entities
     * @throws SQLException if query fails
     */
    protected List<T> executeQuery(String sql, Object... params) throws SQLException {
        checkDatabaseEnabled();
        
        List<T> results = new ArrayList<>(); //List holds the results from the table
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            setParameters(stmt, params);
            
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    results.add(mapResultSetToEntity(rs));
                }
            }
        }
        return results;
    }
    
    /**
     * Executes INSERT, UPDATE, DELETE queries.
     * 
     * SECURITY: Uses PreparedStatement to prevent SQL injection.
     * All parameters are safely escaped and quoted.
     * 
     * @param sql SQL query with ? placeholders for parameters
     * @param params Parameters to bind to ? placeholders
     * @return Number of affected rows
     * @throws SQLException if query fails
     */
    protected int executeUpdate(String sql, Object... params) throws SQLException {
        checkDatabaseEnabled();
        
        Connection conn = dbConnection.getConnection();
        try {
            // Ensure autocommit is enabled
            conn.setAutoCommit(true);
            
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                setParameters(stmt, params);
                int result = stmt.executeUpdate();
                // Changes are automatically committed due to autocommit=true
                return result;
            }
        } catch (SQLException e) {
            // Re-throw to let caller handle
            throw e;
        }
    }
    
    /**
     * Sets parameters for PreparedStatement object.
     * This method safely sets parameters to prevent SQL injection.
     * All user input should go through this method.
     */
    private void setParameters(PreparedStatement stmt, Object... params) throws SQLException {
        if (params == null) {
            return;
        }
        
        for (int i = 0; i < params.length; i++) {
            // PreparedStatement.setObject() automatically escapes and quotes values
            // This prevents SQL injection attacks
            stmt.setObject(i + 1, params[i]);
        }
    }
    
    /**
     * Converts ResultSet to Entity object
     * Must be implemented in each child class
     */
    protected abstract T mapResultSetToEntity(ResultSet rs) throws SQLException;
    
    // ============================================
    // Abstract CRUD methods - must be implemented
    // ============================================
    
    /**
     * Gets all records from table
     * Must be implemented in each child class
     * @return List of all entities
     * @throws SQLException if query fails
     */
    public abstract List<T> findAll() throws SQLException;
    
    /**
     * Gets record by ID
     * Must be implemented in each child class
     * @param id Entity ID
     * @return Entity object or null if not found
     * @throws SQLException if query fails
     */
    public abstract T findById(int id) throws SQLException;
    
    /**
     * Creates new record
     * Must be implemented in each child class
     * @param entity Entity object to create
     * @return Number of affected rows (usually 1)
     * @throws SQLException if query fails
     */
    public abstract int create(T entity) throws SQLException;
    
    /**
     * Updates existing record
     * Must be implemented in each child class
     * @param entity Entity object to update (must have valid ID)
     * @return Number of affected rows (usually 1)
     * @throws SQLException if query fails
     */
    public abstract int update(T entity) throws SQLException;
    
    /**
     * Deletes record by ID
     * Must be implemented in each child class
     * @param id Entity ID to delete
     * @return Number of affected rows (usually 1)
     * @throws SQLException if query fails
     */
    public abstract int delete(int id) throws SQLException;
}

