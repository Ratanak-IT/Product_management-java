// ================================================
// service/AuthService.java
// ================================================
package service;

import model.Role;
import model.User;
import java.util.HashMap;
import java.util.Map;

public class AuthService {
    private static final Map<String, User> users = new HashMap<>();
    private static User currentUser = null;

    static {
        // Demo users - in real app → load from database + hashed passwords
        users.put("admin",   new User("admin",   "admin123", Role.ADMIN));
        users.put("sale1",   new User("sale1",   "sale123",  Role.SALE));
        users.put("sale2",   new User("sale2",   "sale123",  Role.SALE));
    }

    public static boolean login(String username, String password) {
        User user = users.get(username.toLowerCase());
        if (user != null && user.getPassword().equals(password)) {
            currentUser = user;
            System.out.println("\nLogin successful! Welcome " + username + " (" + user.getRole() + ")");
            return true;
        }
        System.out.println("Invalid username or password.");
        return false;
    }

    public static void logout() {
        if (currentUser != null) {
            System.out.println("\nGoodbye " + currentUser.getUsername() + "!");
            currentUser = null;
        }
    }

    public static User getCurrentUser() { return currentUser; }
    public static boolean isLoggedIn()  { return currentUser != null; }
    public static boolean isAdmin()     { return isLoggedIn() && currentUser.getRole() == Role.ADMIN; }
    public static boolean isSale()      { return isLoggedIn() && currentUser.getRole() == Role.SALE; }
}