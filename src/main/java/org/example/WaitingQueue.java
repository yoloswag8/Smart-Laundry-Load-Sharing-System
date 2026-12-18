package org.example;

import java.sql.*;

public class WaitingQueue {

    public static void addToQueue(int userId, String token) {

        String sql =
                "INSERT INTO waiting_queue " +
                        "(user_id, token_number, queue_status, queue_time) " +
                        "VALUES (?, ?, 'WAITING', NOW())";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setString(2, token);

            ps.executeUpdate();

            System.out.println("\nAdded to Waiting Queue!");
            System.out.println("Your Queue Token: " + token);

        } catch (Exception e) {
            System.out.println("Unable to join waiting queue.");
            e.printStackTrace();
        }
    }
}