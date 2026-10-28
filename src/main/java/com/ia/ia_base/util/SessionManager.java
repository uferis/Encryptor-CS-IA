package com.ia.ia_base.util;

import com.ia.ia_base.models.User;
import com.ia.ia_base.models.AdminUser;

/**
 * Manages current user session.
 * Singleton pattern to track logged-in user.
 */
public class SessionManager {
    private static SessionManager instance;
    private User currentUser;
    
    private SessionManager() {
        // Private constructor - Singleton pattern
    }
    
    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }
    
    public User getCurrentUser() {
        return currentUser;
    }
    
    public void setCurrentUser(User user) {
        this.currentUser = user;
    }
    
    public void logout() {
        this.currentUser = null;
    }
    
    public boolean isLoggedIn() {
        return currentUser != null;
    }
    
    /**
     * Checks if current user is admin using inheritance (instanceof)
     */
    public boolean isAdmin() {
        return currentUser != null && currentUser instanceof AdminUser;
    }
}

