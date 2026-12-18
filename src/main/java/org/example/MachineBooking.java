package org.example;

import java.sql.*;
import java.util.Scanner;

public class MachineBooking {

    public static void bookMachine(Scanner sc) {

        if (!AccessControl.requireLogin()) {
            return;
        }

        int userId = UserSession.getUserId();

        System.out.println("\n===== MACHINE BOOKING =====");
        System.out.println("Logged-in User: " +
                UserSession.getUserName());

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            String token = TokenGenerator.generateToken(con);

            // Check whether anyone is already waiting
            String queueSql =
                    "SELECT queue_id FROM waiting_queue " +
                            "WHERE queue_status = 'WAITING' " +
                            "ORDER BY queue_time ASC, queue_id ASC " +
                            "LIMIT 1 FOR UPDATE";

            boolean someoneWaiting = false;

            try (PreparedStatement ps =
                         con.prepareStatement(queueSql);
                 ResultSet rs = ps.executeQuery()) {

                someoneWaiting = rs.next();
            }

            int machineId = -1;

            // Only assign directly if nobody is waiting
            if (!someoneWaiting) {

                String machineSql =
                        "SELECT machine_id FROM machines " +
                                "WHERE status = 'AVAILABLE' " +
                                "ORDER BY machine_id " +
                                "LIMIT 1 FOR UPDATE";

                try (PreparedStatement ps =
                             con.prepareStatement(machineSql);
                     ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        machineId = rs.getInt("machine_id");
                    }
                }
            }

            if (machineId != -1) {

                String insertSql =
                        "INSERT INTO bookings " +
                                "(token_number, user_id, machine_id, " +
                                "booking_status, booking_time, " +
                                "start_time, completion_time) " +
                                "VALUES (?, ?, ?, 'BOOKED', NOW(), NULL, NULL)";

                try (PreparedStatement ps =
                             con.prepareStatement(insertSql)) {

                    ps.setString(1, token);
                    ps.setInt(2, userId);
                    ps.setInt(3, machineId);
                    ps.executeUpdate();
                }

                String updateSql =
                        "UPDATE machines SET status = 'BOOKED' " +
                                "WHERE machine_id = ?";

                try (PreparedStatement ps =
                             con.prepareStatement(updateSql)) {

                    ps.setInt(1, machineId);
                    ps.executeUpdate();
                }

                con.commit();

                System.out.println("Booking Successful!");
                System.out.println("Machine ID: " + machineId);
                System.out.println("Token Number: " + token);

            } else {

                String waitingSql =
                        "INSERT INTO waiting_queue " +
                                "(user_id, token_number, queue_status, queue_time) " +
                                "VALUES (?, ?, 'WAITING', NOW())";

                try (PreparedStatement ps =
                             con.prepareStatement(waitingSql)) {

                    ps.setInt(1, userId);
                    ps.setString(2, token);
                    ps.executeUpdate();
                }

                con.commit();

                System.out.println("All machines are busy, " +
                        "or users are already waiting.");
                System.out.println("Added to Waiting Queue!");
                System.out.println("Your Queue Token: " + token);
            }

        } catch (Exception e) {
            System.out.println("Booking Failed!");
            e.printStackTrace();
        }
    }
}