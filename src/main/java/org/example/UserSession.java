package org.example;

public class UserSession {

    private static int userId = -1;
    private static String userName = null;
    private static String role = null;

    public static void login(int id, String name, String userRole) {
        userId = id;
        userName = name;
        role = userRole;
    }

    public static boolean isLoggedIn() {
        return userId != -1;
    }

    public static int getUserId() {
        return userId;
    }

    public static String getUserName() {
        return userName;
    }

    public static String getRole() {
        return role;
    }

    public static void clearSession() {
        userId = -1;
        userName = null;
        role = null;
    }
}
