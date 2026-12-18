package org.example;

import java.sql.*;
import java.util.Scanner;

public class SearchBooking {

    public static void searchBooking(Scanner sc) {

        if (!AccessControl.requireAdmin()) {
            return;
        }

        System.out.println("\n===== SEARCH BOOKING =====");

        System.out.print("Enter Booking Token Number: ");
        String token = sc.nextLine().trim();

        String sql =
                "SELECT b.booking_id, b.token_number, " +
                        "u.name, b.machine_id, b.booking_status, " +
                        "b.booking_time, b.start_time, b.completion_time " +
                        "FROM bookings b " +
                        "JOIN users u ON b.user_id = u.user_id " +
                        "WHERE b.token_number = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, token);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    System.out.println("\nBooking Found!");
                    System.out.println("Booking ID: " +
                            rs.getInt("booking_id"));
                    System.out.println("Token Number: " +
                            rs.getString("token_number"));
                    System.out.println("User Name: " +
                            rs.getString("name"));
                    System.out.println("Machine ID: " +
                            rs.getInt("machine_id"));
                    System.out.println("Status: " +
                            rs.getString("booking_status"));
                    System.out.println("Booking Time: " +
                            rs.getTimestamp("booking_time"));
                    System.out.println("Start Time: " +
                            rs.getTimestamp("start_time"));
                    System.out.println("Completion Time: " +
                            rs.getTimestamp("completion_time"));

                } else {
                    System.out.println("Booking Not Found!");
                }
            }

        } catch (Exception e) {
            System.out.println("Booking Search Failed!");
            e.printStackTrace();
        }
    }
}