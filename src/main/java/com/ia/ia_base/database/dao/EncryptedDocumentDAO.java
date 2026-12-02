package com.ia.ia_base.database.dao;

import com.ia.ia_base.models.EncryptedDocument;
import com.ia.ia_base.models.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class EncryptedDocumentDAO extends BaseDAO<EncryptedDocument>{


    @Override
    public List<EncryptedDocument> findAll() throws SQLException {
        String sql = "SELECT edoc.* FROM encrypteddocuments edoc";
        return executeQuery(sql);
    }

    @Override
    public EncryptedDocument findById(int id) throws SQLException {
        String sql = "SELECT edoc.* FROM encrypteddocuments edoc WHERE edoc.id = ?";

        List<EncryptedDocument> results = executeQuery(sql, id);
        return results.isEmpty() ? null : results.get(0);
        // Checks if null, if not then get the first element
    }

    @Override
    public int create(EncryptedDocument entity) throws SQLException {
        String sql = "INSERT INTO encrypteddocuments (fileName, ciphertext, authenticationTag," +
                "initializationVector, createdAt, keyId)VALUES (?, ?, ?, ?, ?, ?)";
        return executeUpdate(sql,
                entity.getFileName(),
                entity.getCiphertext(),
                entity.getAuthenticationTag(),
                entity.getInitializationVector(),
                entity.getCreatedAt(),
                entity.getKeyId()
        );
    }

    @Override
    public int update(EncryptedDocument entity) throws SQLException {
        return 0; //TODO: Will you allow to edit?
    }

    @Override
    public int delete(int id) throws SQLException {
        String sql = "DELETE FROM encrypteddocuments WHERE id = ?";
        return executeUpdate(sql, id);
    }




    @Override
    protected EncryptedDocument mapResultSetToEntity(ResultSet rs) throws SQLException {
        // Create appropriate User subclass based on role
        EncryptedDocument encryptedDocument = new EncryptedDocument();

        // Set common properties
        encryptedDocument.setDocId(rs.getInt("id"));
        encryptedDocument.setFileName(rs.getString("fileName"));
        encryptedDocument.setCiphertext(rs.getString("ciphertext"));
        encryptedDocument.setAuthenticationTag(rs.getInt("authenticationTag"));
        encryptedDocument.setInitializationVector(rs.getInt("initializationVector"));
        encryptedDocument.setCreatedAt(rs.getString("createdAt"));
        encryptedDocument.setKeyId(rs.getInt("keyId"));


        return encryptedDocument;
    }

}
