package org.example;

import java.sql.*;
import java.util.Scanner;

public class CompleteWashing {

    public static void completeWashing(Scanner sc) {

        // Check login
        if (!AccessControl.requireLogin()) {
            return;
        }

        int userId = UserSession.getUserId();

        System.out.println("\n===== COMPLETE WASHING =====");

        System.out.print("Enter Booking Token: ");
        String token = sc.nextLine().trim();

        String checkSql =
                "SELECT machine_id FROM bookings " +
                        "WHERE token_number = ? AND user_id = ? " +
                        "AND booking_status = 'IN_PROGRESS'";

        String updateBooking =
                "UPDATE bookings SET booking_status = 'COMPLETED', " +
                        "completion_time = NOW() " +
                        "WHERE token_number = ? AND user_id = ? " +
                        "AND booking_status = 'IN_PROGRESS'";

        String updateMachine =
                "UPDATE machines SET status = 'AVAILABLE' " +
                        "WHERE machine_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement check =
                         con.prepareStatement(checkSql)) {

                check.setString(1, token);
                check.setInt(2, userId);

                try (ResultSet rs = check.executeQuery()) {

                    if (rs.next()) {

                        int machineId = rs.getInt("machine_id");

                        try (PreparedStatement booking =
                                     con.prepareStatement(updateBooking)) {

                            booking.setString(1, token);
                            booking.setInt(2, userId);
                            booking.executeUpdate();
                        }

                        String historySql =
                                "INSERT INTO laundry_history " +
                                        "(booking_id, final_status, start_time, completion_time) " +
                                        "SELECT booking_id, booking_status, start_time, completion_time " +
                                        "FROM bookings WHERE token_number = ? " +
                                        "AND user_id = ? AND booking_status = 'COMPLETED'";

                        try (PreparedStatement history =
                                     con.prepareStatement(historySql)) {

                            history.setString(1, token);
                            history.setInt(2, userId);
                            history.executeUpdate();
                        }

                        try (PreparedStatement machine =
                                     con.prepareStatement(updateMachine)) {

                            machine.setInt(1, machineId);
                            machine.executeUpdate();
                        }

                        con.commit();

                        System.out.println(
                                "Washing Completed Successfully!");

                        System.out.println(
                                "Machine is now AVAILABLE.");

                        // Assign next user in FIFO order
                        QueueManager.assignNextUser(machineId);

                    } else {

                        con.rollback();

                        System.out.println(
                                "Active washing booking not found!");
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Unable to complete washing.");
            e.printStackTrace();
        }
    }
}