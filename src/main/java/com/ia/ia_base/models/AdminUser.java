package com.ia.ia_base.models;

/**
 * Administrator user class.
 * Extends abstract User class - demonstrates inheritance.
 */
public class AdminUser extends User {
    
    public AdminUser() {
        super();
    }
    
    public AdminUser(int id, String email, String passwordHash, Role role) {
        super(id, email, passwordHash, role);
    }
    
    @Override
    public boolean canManageUsers() {
        return true; // Admin can manage users
    }
    
    @Override
    public boolean canManageCategories() {
        return true; // Admin can manage categories
    }
    
    /**
     * Admin-specific method - demonstrates inheritance benefits
     */
    public boolean isAdmin() {
        return true;
    }
}

