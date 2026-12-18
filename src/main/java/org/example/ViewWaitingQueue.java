package org.example;

import java.sql.*;

public class ViewWaitingQueue {

    public static void viewQueue() {

        if (!AccessControl.requireAdmin()) {
            return;
        }

        System.out.println("\n===== WAITING QUEUE =====");

        String sql = "SELECT q.queue_id, q.user_id, u.name, " +
                "q.token_number, q.queue_time, q.queue_status " +
                "FROM waiting_queue q " +
                "JOIN users u ON q.user_id = u.user_id " +
                "ORDER BY q.queue_time ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            boolean found = false;

            while (rs.next()) {
                found = true;

                System.out.println("\nQueue ID: " + rs.getInt("queue_id"));
                System.out.println("User ID: " + rs.getInt("user_id"));
                System.out.println("User Name: " + rs.getString("name"));
                System.out.println("Token: " + rs.getString("token_number"));
                System.out.println("Queue Time: " + rs.getTimestamp("queue_time"));
                System.out.println("Status: " + rs.getString("queue_status"));
                System.out.println("-----------------------------");
            }

            if (!found) {
                System.out.println("Waiting queue is empty!");
            }

        } catch (Exception e) {
            System.out.println("Unable to view waiting queue!");
            e.printStackTrace();
        }
    }
}