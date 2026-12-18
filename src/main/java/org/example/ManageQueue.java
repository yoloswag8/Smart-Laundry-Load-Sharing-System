package org.example;

import java.sql.*;
import java.util.Scanner;

public class ManageQueue {

    public static void manageQueue(Scanner sc) {

        if (!AccessControl.requireAdmin()) {
            return;
        }

        System.out.println("\n===== MANAGE WAITING QUEUE =====");
        System.out.println("1. View Waiting Queue");
        System.out.println("2. Remove User From Queue");
        System.out.print("Enter your choice: ");

        int choice = sc.nextInt();
        sc.nextLine();

        switch (choice) {

            case 1:
                ViewWaitingQueue.viewQueue();
                break;

            case 2:
                removeFromQueue(sc);
                break;

            default:
                System.out.println("Invalid Choice!");
        }
    }

    private static void removeFromQueue(Scanner sc) {

        System.out.print("Enter Queue ID: ");
        int queueId = sc.nextInt();
        sc.nextLine();

        String sql = "DELETE FROM waiting_queue " +
                "WHERE queue_id = ? AND queue_status = 'WAITING'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, queueId);

            int rows = ps.executeUpdate();

            if (rows > 0) {
                System.out.println("User removed from waiting queue!");
            } else {
                System.out.println("Waiting queue entry not found!");
            }

        } catch (Exception e) {
            System.out.println("Unable to manage queue!");
            e.printStackTrace();
        }
    }
}