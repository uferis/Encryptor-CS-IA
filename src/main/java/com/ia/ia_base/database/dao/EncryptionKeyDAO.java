package com.ia.ia_base.database.dao;

import com.ia.ia_base.models.EncryptionKey;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class EncryptionKeyDAO extends BaseDAO<EncryptionKey>{

    @Override
    public List<EncryptionKey> findAll() throws SQLException {
        String sql = "SELECT encryptionkeys.* FROM encryptionkeys";
        return executeQuery(sql);
    }

    @Override
    public EncryptionKey findById(int id) throws SQLException {
        String sql = "SELECT encryptionkeys.* FROM encryptionkeys WHERE id = ?";
        List<EncryptionKey> results = executeQuery(sql, id);
        return results.isEmpty() ? null : results.get(0);
    }

    @Override
    public int create(EncryptionKey entity) throws SQLException {
        String sql = "INSERT INTO encryptionkeys (keyName, encryptionKey, createdAt, userId)" +
                "VALUES (?, ?, ?, ?)";
        return executeUpdate(sql,
                entity.getKeyName(),
                entity.getEncryptionKey(),
                entity.getCreatedAt(),
                entity.getUserId()
        );
    }

    @Override
    public int update(EncryptionKey entity) throws SQLException {
        return 0;
    }

    @Override
    public int delete(int id) throws SQLException {
        String sql = "DELETE FROM encryptionkeys WHERE id = ?";
        return executeUpdate(sql, id);
    }

    // Mapping results to an instance
    @Override
    protected EncryptionKey mapResultSetToEntity(ResultSet rs) throws SQLException {
        EncryptionKey key = new EncryptionKey();

        key.setKeyName(rs.getString("keyName"));
        key.setEncryptionKey(rs.getString("encryptionKey"));
        key.setCreatedAt(rs.getString("createdAt"));
        key.setUserId(rs.getInt("userId"));

        return key;
    }
}
