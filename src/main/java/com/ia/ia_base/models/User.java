package com.ia.ia_base.models;

/**
 * Abstract base class for all user types.
 * Demonstrates inheritance pattern for IB IA.
 */
public abstract class User {
    private int id;
    private String email;
    private String passwordHash;
    private Role role;
    private boolean isBlocked;
    private boolean mustChangePassword;
    
    public User() {
    }
    
    public User(int id, String email, String passwordHash, Role role) {
        this.id = id;
        this.email = email;
        this.passwordHash = passwordHash;
        this.role = role;
        this.isBlocked = false;
        this.mustChangePassword = false;
    }
    
    public int getId() {
        return id;
    }
    
    public void setId(int id) {
        this.id = id;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPasswordHash() {
        return passwordHash;
    }
    
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
    
    public Role getRole() {
        return role;
    }
    
    public void setRole(Role role) {
        this.role = role;
    }
    
    public boolean isBlocked() {
        return isBlocked;
    }
    
    public void setBlocked(boolean blocked) {
        isBlocked = blocked;
    }
    
    public boolean isMustChangePassword() {
        return mustChangePassword;
    }
    
    public void setMustChangePassword(boolean mustChangePassword) {
        this.mustChangePassword = mustChangePassword;
    }
    
    /**
     * Abstract method - each user type can have different permissions
     */
    public abstract boolean canManageUsers();
    
    /**
     * Abstract method - each user type can have different permissions
     */
    public abstract boolean canManageCategories();
    
    @Override
    public String toString() {
        return email + " (" + (role != null ? role.getName() : "no role") + ")";
    }
}

