package org.example;

import java.sql.*;
import java.util.Scanner;
import org.mindrot.jbcrypt.BCrypt;

public class ResetAdminPassword {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter your new Admin password: ");
        String password = sc.nextLine();

        String hashedPassword = BCrypt.hashpw(
                password, BCrypt.gensalt()
        );

        String sql = "UPDATE users SET password_hash = ? " +
                "WHERE user_id = 1 AND role = 'ADMIN'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, hashedPassword);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("Admin Password Reset Successfully!");
            } else {
                System.out.println("Admin account not found!");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}