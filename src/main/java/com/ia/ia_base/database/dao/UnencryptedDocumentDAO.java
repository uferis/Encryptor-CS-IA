package com.ia.ia_base.database.dao;

import com.ia.ia_base.models.UnencryptedDocument;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class UnencryptedDocumentDAO extends BaseDAO<UnencryptedDocument>{


    @Override
    public List<UnencryptedDocument> findAll() throws SQLException {
        String sql = "SELECT unedoc.* FROM unencrypteddocuments unedoc";
        return executeQuery(sql);
    }// Since we're already returning A LIST, the result can't be null, hence no need for the check

    @Override
    public UnencryptedDocument findById(int id) throws SQLException {
        String sql = "SELECT unedoc.* FROM unencrypteddocuments unedoc WHERE unedoc.id = ?";

        List<UnencryptedDocument> results = executeQuery(sql, id);
        return results.isEmpty() ? null : results.get(0);
        // Checks if null, if not then get the first element
        // We check here because we're returning AN ELEMENT of the list, not the whole list
    }

    @Override
    public int create(UnencryptedDocument entity) throws SQLException {
        String sql = "INSERT INTO unencrypteddocuments (fileName, plaintext, createdAt, userId) VALUES (?, ?, ?, ?)";
        return executeUpdate(sql,
                entity.getFileName(),
                entity.getPlaintext(),
                entity.getCreatedAt(),
                entity.getUserId()
        );
    }

    @Override
    public int update(UnencryptedDocument entity) throws SQLException {
        return 0; //TODO: Will you allow to edit?
    }

    @Override
    public int delete(int id) throws SQLException {
        String sql = "DELETE FROM unencrypteddocuments WHERE id = ?";
        return executeUpdate(sql, id);
    }




    @Override
    protected UnencryptedDocument mapResultSetToEntity(ResultSet rs) throws SQLException {
        // Create appropriate User subclass based on role
        UnencryptedDocument unencryptedDocument = new UnencryptedDocument();

        // Set common properties
        unencryptedDocument.setDocId(rs.getInt("id"));
        unencryptedDocument.setFileName(rs.getString("fileName"));
        unencryptedDocument.setPlaintext(rs.getString("plaintext"));
        unencryptedDocument.setCreatedAt(rs.getString("createdAt"));



        return unencryptedDocument;
    }

}
