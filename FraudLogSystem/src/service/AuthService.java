package service;

import model.User;
import util.DataStore;
import util.HashUtil;

public class AuthService {
    private User currentUser;

    public User login(String username, String password) {
        currentUser = DataStore.authenticate(username, password);
        return currentUser;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public boolean isAdmin() {
        return isLoggedIn() && currentUser.getRole().equals("ADMIN");
    }

    public boolean registerUser(String username, String password, String role) {
        // Check duplicate
        for (User u : DataStore.loadUsers()) {
            if (u.getUsername().equalsIgnoreCase(username)) return false;
        }
        DataStore.saveUser(new User(username, HashUtil.hash(password), role));
        return true;
    }
}
