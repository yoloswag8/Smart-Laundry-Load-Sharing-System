package org.example;

import java.sql.*;
import java.util.Scanner;
import org.mindrot.jbcrypt.BCrypt;

public class AdminLogin {

    public static boolean loginAdmin(Scanner sc) {

        System.out.println("\n===== ADMIN LOGIN =====");

        System.out.print("Enter Admin Email: ");
        String email = sc.nextLine().trim();

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        String sql =
                "SELECT user_id, name, role, password_hash " +
                        "FROM users WHERE TRIM(email) = TRIM(?) " +
                        "AND role = 'ADMIN'";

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

                        System.out.println("Admin Login Successful!");
                        System.out.println("Welcome, " + name);
                        System.out.println("Admin ID: " + userId);

                        return true;

                    } else {
                        System.out.println("Incorrect Password!");
                        return false;
                    }

                } else {
                    System.out.println("Admin Not Found!");
                    return false;
                }
            }

        } catch (Exception e) {
            System.out.println("Admin Login Failed!");
            e.printStackTrace();
            return false;
        }
    }
}