package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Scanner;

public class UserRegistration {

    public static void registerUser() {

        Scanner sc = new Scanner(System.in);

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Phone: ");
        String phone = sc.nextLine();

        System.out.print("Enter Email: ");
        String email = sc.nextLine();

        System.out.print("Enter Password: ");
        String password = sc.nextLine();

        String sql = "INSERT INTO users (name, phone, role, email, password_hash) VALUES (?, ?, ?, ?, ?)";

        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, "USER");
            ps.setString(4, email);
            String hashedPassword = org.mindrot.jbcrypt.BCrypt.hashpw(
                    password, org.mindrot.jbcrypt.BCrypt.gensalt()
            );

            ps.setString(5, hashedPassword);

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println("Registration Successful!");
            }

            ps.close();
            con.close();

        } catch (SQLException e) {
            System.out.println("Registration Failed!");
            e.printStackTrace();
        }
    }
}