package com.ia.ia_base.database.dao;

import com.ia.ia_base.models.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class UserDAO extends BaseDAO<User> {
    
    public List<User> findAll() throws SQLException {
        String sql = "SELECT users.* FROM users ";
        return executeQuery(sql);
    }
    
    public User findById(int id) throws SQLException {
        String sql = "SELECT users.* FROM users " +
                    "WHERE user.id = ?";
        List<User> results = executeQuery(sql, id);
        return results.isEmpty() ? null : results.get(0);
        // results.get(0) gives the 1st element data
        // We need 1 user (in this case), but we always put results in a list
        // So the result will be the 1st of that list FOR ONE USER
    }
    
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT users.* FROM users " +
                    "WHERE users.username = ?";
        List<User> results = executeQuery(sql, username);
        return results.isEmpty() ? null : results.get(0);
    }


    // Sends to database
    public int create(User entity) throws SQLException {
        String sql = "INSERT INTO users (username, passwordHash) " +
                    "VALUES (?, ?)";
        return executeUpdate(sql, 
            entity.getUsername(),
            entity.getPasswordHash()
        );
    }
    
    public int update(User entity) throws SQLException {
        String sql = "UPDATE users SET username = ?, passwordHash = ?, role_id = ? WHERE id = ?";
        return executeUpdate(sql,
            entity.getUsername(),
            entity.getPasswordHash(),
            entity.getId()
        );
    }
    
    public int delete(int id) throws SQLException {
        String sql = "DELETE FROM users WHERE id = ?";
        return executeUpdate(sql, id);
    }


    public int resetPassword(int id, String newPasswordHash) throws SQLException {
        String sql = "UPDATE users SET passwordHash = ? WHERE id = ?";
        return executeUpdate(sql, newPasswordHash, id);
    }
    
    @Override
    protected User mapResultSetToEntity(ResultSet rs) throws SQLException {
        // Create appropriate User subclass based on role
        User user = new User();

        // Set common properties
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("passwordHash"));
        
        return user;
    }
}

