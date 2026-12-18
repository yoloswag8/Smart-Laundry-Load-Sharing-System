package org.example;

import java.sql.*;
import java.util.Scanner;

public class CancelBooking {

    public static void cancelBooking(Scanner sc) {

        // Check login
        if (!AccessControl.requireLogin()) {
            return;
        }

        // Get logged-in user's ID
        int userId = UserSession.getUserId();

        System.out.println("\n===== CANCEL BOOKING =====");

        System.out.print("Enter Booking Token: ");
        String token = sc.nextLine().trim();

        String checkSql =
                "SELECT machine_id FROM bookings " +
                        "WHERE user_id = ? AND token_number = ? " +
                        "AND booking_status = 'BOOKED'";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement check =
                         con.prepareStatement(checkSql)) {

                check.setInt(1, userId);
                check.setString(2, token);

                try (ResultSet rs = check.executeQuery()) {

                    if (rs.next()) {

                        int machineId = rs.getInt("machine_id");

                        String updateBooking =
                                "UPDATE bookings SET booking_status = 'CANCELLED' " +
                                        "WHERE user_id = ? AND token_number = ?";

                        try (PreparedStatement booking =
                                     con.prepareStatement(updateBooking)) {

                            booking.setInt(1, userId);
                            booking.setString(2, token);
                            booking.executeUpdate();
                        }

                        String updateMachine =
                                "UPDATE machines SET status = 'AVAILABLE' " +
                                        "WHERE machine_id = ?";

                        try (PreparedStatement machine =
                                     con.prepareStatement(updateMachine)) {

                            machine.setInt(1, machineId);
                            machine.executeUpdate();
                        }

                        con.commit();

                        System.out.println(
                                "Booking Cancelled Successfully!");

                        // Assign next user from FIFO queue
                        QueueManager.assignNextUser(machineId);

                    } else {

                        con.rollback();

                        System.out.println(
                                "Booking not found or already cancelled!");
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Cancellation Failed!");
            e.printStackTrace();
        }
    }
}