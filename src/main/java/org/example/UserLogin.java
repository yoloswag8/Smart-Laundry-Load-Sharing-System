package org.example;

import java.sql.*;
import java.util.Scanner;
import org.mindrot.jbcrypt.BCrypt;

public class UserLogin {

    public static void loginUser(Scanner sc) {

        System.out.println("\n===== USER LOGIN =====");

        System.out.print("Enter Email: ");
        String email = sc.nextLine().trim();

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        String sql = "SELECT user_id, name, role, password_hash " +
                "FROM users WHERE TRIM(email) = TRIM(?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, email);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    String storedHash = rs.getString("password_hash");

                    if (BCrypt.checkpw(password, storedHash)) {

                        int userId = rs.getInt("user_id");
                        String name = rs.getString("name");
                        String role = rs.getString("role");

                        UserSession.login(userId, name, role);

                        System.out.println("Login Successful!");
                        System.out.println("Welcome, " + name);
                        System.out.println("User ID: " + userId);
                        System.out.println("Role: " + role);

                    } else {
                        System.out.println("Incorrect Password!");
                    }

                } else {
                    System.out.println("User Not Found!");
                }
            }

        } catch (Exception e) {
            System.out.println("Login Failed!");
            e.printStackTrace();
        }
    }
}