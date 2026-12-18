package org.example;

import java.sql.*;

public class UserBookingHistory {

    public static void viewHistory() {

        if (!AccessControl.requireLogin()) {
            return;
        }

        int userId = UserSession.getUserId();

        System.out.println("\n===== MY BOOKING HISTORY =====");

        String sql = "SELECT booking_id, token_number, machine_id, " +
                "booking_status, booking_time, start_time, completion_time " +
                "FROM bookings WHERE user_id = ? ORDER BY booking_time DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                while (rs.next()) {
                    found = true;

                    System.out.println("\nBooking ID: " + rs.getInt("booking_id"));
                    System.out.println("Token: " + rs.getString("token_number"));
                    System.out.println("Machine ID: " + rs.getInt("machine_id"));
                    System.out.println("Status: " + rs.getString("booking_status"));
                    System.out.println("Booking Time: " + rs.getTimestamp("booking_time"));
                    System.out.println("Start Time: " + rs.getTimestamp("start_time"));
                    System.out.println("Completion Time: " + rs.getTimestamp("completion_time"));
                    System.out.println("-----------------------------");
                }

                if (!found) {
                    System.out.println("No booking history found!");
                }
            }

        } catch (Exception e) {
            System.out.println("Unable to view booking history!");
            e.printStackTrace();
        }
    }
}