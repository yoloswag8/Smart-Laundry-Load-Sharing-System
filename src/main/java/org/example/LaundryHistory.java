package org.example;

import java.sql.*;

public class LaundryHistory {

    public static void viewHistory() {

        // Check login
        if (!AccessControl.requireLogin()) {
            return;
        }

        int userId = UserSession.getUserId();

        System.out.println("\n===== MY LAUNDRY HISTORY =====");

        String sql =
                "SELECT h.history_id, h.booking_id, " +
                        "b.token_number, h.final_status, " +
                        "h.start_time, h.completion_time, h.recorded_at " +
                        "FROM laundry_history h " +
                        "JOIN bookings b ON h.booking_id = b.booking_id " +
                        "WHERE b.user_id = ? " +
                        "ORDER BY h.recorded_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                boolean found = false;

                while (rs.next()) {

                    found = true;

                    System.out.println("\nHistory ID: " +
                            rs.getInt("history_id"));

                    System.out.println("Booking ID: " +
                            rs.getInt("booking_id"));

                    System.out.println("Token: " +
                            rs.getString("token_number"));

                    System.out.println("Final Status: " +
                            rs.getString("final_status"));

                    System.out.println("Start Time: " +
                            rs.getTimestamp("start_time"));

                    System.out.println("Completion Time: " +
                            rs.getTimestamp("completion_time"));

                    System.out.println("Recorded At: " +
                            rs.getTimestamp("recorded_at"));

                    System.out.println("-----------------------------");
                }

                if (!found) {
                    System.out.println("No laundry history found!");
                }
            }

        } catch (Exception e) {
            System.out.println("Unable to load laundry history.");
            e.printStackTrace();
        }
    }
}