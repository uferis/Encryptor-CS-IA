package com.ia.ia_base.database.dao;

import com.ia.ia_base.database.DatabaseConnection;
import com.ia.ia_base.models.Attribute;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO for managing relationships between ProductType and Attribute.
 * This is a junction table DAO - not a standard CRUD DAO.
 */
public class ProductTypeAttributeDAO {
    
    private DatabaseConnection dbConnection;
    
    public ProductTypeAttributeDAO() {
        this.dbConnection = DatabaseConnection.getInstance();
    }
    
    /**
     * Gets all attributes for a specific product type
     */
    public List<Attribute> findAttributesByProductTypeId(int productTypeId) throws SQLException {
        String sql = "SELECT a.* FROM attributes a " +
                    "INNER JOIN product_type_attributes pta ON a.id = pta.attribute_id " +
                    "WHERE pta.product_type_id = ? " +
                    "ORDER BY a.name";
        List<Attribute> attributes = new ArrayList<>();
        
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, productTypeId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Attribute attr = new Attribute();
                    attr.setId(rs.getInt("id"));
                    attr.setName(rs.getString("name"));
                    attr.setDataType(rs.getString("data_type"));
                    attr.setDescription(rs.getString("description"));
                    attributes.add(attr);
                }
            }
        }
        return attributes;
    }
    
    /**
     * Adds an attribute to a product type
     */
    public int addAttributeToProductType(int productTypeId, int attributeId) throws SQLException {
        String sql = "INSERT INTO product_type_attributes (product_type_id, attribute_id) VALUES (?, ?)";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, productTypeId);
            stmt.setInt(2, attributeId);
            return stmt.executeUpdate();
        }
    }
    
    /**
     * Removes an attribute from a product type
     */
    public int removeAttributeFromProductType(int productTypeId, int attributeId) throws SQLException {
        String sql = "DELETE FROM product_type_attributes WHERE product_type_id = ? AND attribute_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, productTypeId);
            stmt.setInt(2, attributeId);
            return stmt.executeUpdate();
        }
    }
    
    /**
     * Removes all attributes from a product type
     */
    public int removeAllAttributesFromProductType(int productTypeId) throws SQLException {
        String sql = "DELETE FROM product_type_attributes WHERE product_type_id = ?";
        try (Connection conn = dbConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, productTypeId);
            return stmt.executeUpdate();
        }
    }
}

