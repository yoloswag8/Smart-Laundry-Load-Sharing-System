package org.example;

import java.sql.*;

public class QueueManager {

    public static void assignNextUser(int machineId) {

        String selectQueue =
                "SELECT queue_id, user_id, token_number " +
                        "FROM waiting_queue " +
                        "WHERE queue_status = 'WAITING' " +
                        "ORDER BY queue_time ASC, queue_id ASC " +
                        "LIMIT 1 FOR UPDATE";

        String checkMachine =
                "SELECT status FROM machines " +
                        "WHERE machine_id = ? FOR UPDATE";

        String insertBooking =
                "INSERT INTO bookings " +
                        "(token_number, user_id, machine_id, booking_status, " +
                        "booking_time, start_time, completion_time) " +
                        "VALUES (?, ?, ?, 'BOOKED', NOW(), NULL, NULL)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int queueId;
                int userId;
                String token;

                // Get first user in FIFO queue
                try (PreparedStatement ps =
                             con.prepareStatement(selectQueue);
                     ResultSet rs = ps.executeQuery()) {

                    if (!rs.next()) {
                        con.rollback();
                        System.out.println("No users waiting.");
                        return;
                    }

                    queueId = rs.getInt("queue_id");
                    userId = rs.getInt("user_id");
                    token = rs.getString("token_number");
                }

                // Check the machine that just became available
                try (PreparedStatement ps =
                             con.prepareStatement(checkMachine)) {

                    ps.setInt(1, machineId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next() ||
                                !"AVAILABLE".equalsIgnoreCase(
                                        rs.getString("status"))) {

                            con.rollback();
                            System.out.println("Machine is not available.");
                            return;
                        }
                    }
                }

                // Create booking for the next waiting user
                try (PreparedStatement ps =
                             con.prepareStatement(insertBooking)) {

                    ps.setString(1, token);
                    ps.setInt(2, userId);
                    ps.setInt(3, machineId);
                    ps.executeUpdate();
                }

                // Mark machine as booked
                try (PreparedStatement ps =
                             con.prepareStatement(
                                     "UPDATE machines SET status = 'BOOKED' " +
                                             "WHERE machine_id = ?")) {

                    ps.setInt(1, machineId);
                    ps.executeUpdate();
                }

                // Mark queue entry as assigned
                try (PreparedStatement ps =
                             con.prepareStatement(
                                     "UPDATE waiting_queue SET queue_status = 'ASSIGNED' " +
                                             "WHERE queue_id = ?")) {

                    ps.setInt(1, queueId);
                    ps.executeUpdate();
                }

                con.commit();

                System.out.println("\n===== QUEUE ASSIGNMENT =====");
                System.out.println("Machine assigned successfully!");
                System.out.println("User ID: " + userId);
                System.out.println("Machine ID: " + machineId);
                System.out.println("Token Number: " + token);

            } catch (Exception e) {
                con.rollback();
                throw e;
            }

        } catch (Exception e) {
            System.out.println("Queue assignment failed.");
            e.printStackTrace();
        }
    }
}