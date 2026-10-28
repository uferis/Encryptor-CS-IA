package com.ia.ia_base.models;

/**
 * Registered user class.
 * Extends abstract User class - demonstrates inheritance.
 */
public class RegisteredUser extends User {
    
    public RegisteredUser() {
        super();
    }
    
    public RegisteredUser(int id, String email, String passwordHash, Role role) {
        super(id, email, passwordHash, role);
    }
    
    @Override
    public boolean canManageUsers() {
        return false; // Registered users cannot manage users
    }
    
    @Override
    public boolean canManageCategories() {
        return false; // Registered users cannot manage categories
    }
    
    /**
     * Registered user-specific method - demonstrates inheritance benefits
     */
    public boolean isAdmin() {
        return false;
    }
}

