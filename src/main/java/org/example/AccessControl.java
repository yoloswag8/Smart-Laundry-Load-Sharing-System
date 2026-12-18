package org.example;

public class AccessControl {

    public static boolean requireLogin() {

        if (!UserSession.isLoggedIn()) {
            System.out.println("Please login first!");
            return false;
        }

        return true;
    }

    public static boolean requireAdmin() {

        if (!UserSession.isLoggedIn()) {
            System.out.println("Please login first!");
            return false;
        }

        if (!"ADMIN".equalsIgnoreCase(UserSession.getRole())) {
            System.out.println("Access denied! Admin only.");
            return false;
        }

        return true;
    }
}