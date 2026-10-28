package com.ia.ia_base.database.dao;

import com.ia.ia_base.models.Attribute;
import com.ia.ia_base.models.ProductAttribute;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ProductAttributeDAO extends BaseDAO<ProductAttribute> {

    /**
     * Gets all product attributes for a specific product
     */
    public List<ProductAttribute> findByProductSku(int productSku) throws SQLException {
        String sql = "SELECT pa.*, a.name, a.data_type, a.description " +
                     "FROM product_attributes pa " +
                     "INNER JOIN attributes a ON pa.attribute_id = a.id " +
                     "WHERE pa.product_sku = ?";
        return executeQuery(sql, productSku);
    }

    /**
     * Gets all records from table
     */
    public List<ProductAttribute> findAll() throws SQLException {
        String sql = "SELECT pa.*, a.name, a.data_type, a.description " +
                     "FROM product_attributes pa " +
                     "INNER JOIN attributes a ON pa.attribute_id = a.id";
        return executeQuery(sql);
    }

    /**
     * Gets record by ID
     */
    public ProductAttribute findById(int id) throws SQLException {
        String sql = "SELECT pa.*, a.name, a.data_type, a.description " +
                     "FROM product_attributes pa " +
                     "INNER JOIN attributes a ON pa.attribute_id = a.id " +
                     "WHERE pa.id = ?";
        List<ProductAttribute> results = executeQuery(sql, id);
        return results.isEmpty() ? null : results.get(0);
    }

    /**
     * Creates new record
     */
    public int create(ProductAttribute entity) throws SQLException {
        String sql = "INSERT INTO product_attributes (product_sku, attribute_id, attribute_value) VALUES (?, ?, ?)";
        int attributeId = entity.getAttribute() != null ? entity.getAttribute().getId() : 0;
        return executeUpdate(sql, entity.getProductSku(), attributeId, entity.getAttributeValue());
    }

    /**
     * Updates existing record
     */
    public int update(ProductAttribute entity) throws SQLException {
        String sql = "UPDATE product_attributes SET attribute_value = ? WHERE id = ?";
        return executeUpdate(sql, entity.getAttributeValue(), entity.getId());
    }

    /**
     * Deletes all attributes for a product
     */
    public int deleteByProductSku(int productSku) throws SQLException {
        String sql = "DELETE FROM product_attributes WHERE product_sku = ?";
        return executeUpdate(sql, productSku);
    }

    /**
     * Deletes record by ID
     */
    public int delete(int id) throws SQLException {
        String sql = "DELETE FROM product_attributes WHERE id = ?";
        return executeUpdate(sql, id);
    }

    /**
     * Deletes specific attribute for a product
     */
    public int deleteByProductAndAttribute(int productSku, int attributeId) throws SQLException {
        String sql = "DELETE FROM product_attributes WHERE product_sku = ? AND attribute_id = ?";
        return executeUpdate(sql, productSku, attributeId);
    }

    @Override
    protected ProductAttribute mapResultSetToEntity(ResultSet rs) throws SQLException {
        ProductAttribute entity = new ProductAttribute();
        entity.setId(rs.getInt("id"));
        entity.setProductSku(rs.getInt("product_sku"));
        entity.setAttributeValue(rs.getString("attribute_value"));
        
        // Create Attribute object
        Attribute attribute = new Attribute();
        attribute.setId(rs.getInt("attribute_id"));
        attribute.setName(rs.getString("name"));
        attribute.setDataType(rs.getString("data_type"));
        attribute.setDescription(rs.getString("description"));
        entity.setAttribute(attribute);
        
        return entity;
    }
}

