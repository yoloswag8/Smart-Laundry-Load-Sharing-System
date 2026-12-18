package org.example;

public class Logout {

    public static void logout() {

        if (UserSession.isLoggedIn()) {

            System.out.println("\n===== LOGOUT =====");
            System.out.println("Goodbye, " +
                    UserSession.getUserName() + "!");

            UserSession.clearSession();

            System.out.println("Logout Successful!");

        } else {
            System.out.println("No user is currently logged in!");
        }
    }
}