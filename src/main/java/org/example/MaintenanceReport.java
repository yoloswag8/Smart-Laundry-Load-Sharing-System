package org.example;

import java.sql.*;
import java.util.Scanner;

public class MaintenanceReport {

    public static void reportIssue(Scanner sc) {

        // Check login
        if (!AccessControl.requireLogin()) {
            return;
        }

        int userId = UserSession.getUserId();

        System.out.println("\n===== MAINTENANCE REPORT =====");
        System.out.println("Reported by: " + UserSession.getUserName());

        System.out.print("Enter Machine ID: ");
        int machineId = sc.nextInt();
        sc.nextLine();

        System.out.print("Describe the problem: ");
        String description = sc.nextLine();

        String sql =
                "INSERT INTO maintenance " +
                        "(machine_id, issue_description) " +
                        "VALUES (?, ?)";

        String updateSql =
                "UPDATE machines SET status = 'MAINTENANCE' " +
                        "WHERE machine_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(sql);
                 PreparedStatement updatePs =
                         con.prepareStatement(updateSql)) {

                ps.setInt(1, machineId);
                ps.setString(2, description);

                int result = ps.executeUpdate();

                if (result > 0) {

                    updatePs.setInt(1, machineId);
                    updatePs.executeUpdate();

                    con.commit();

                    System.out.println("Maintenance Report Submitted!");
                    System.out.println("Reported by User ID: " + userId);
                    System.out.println("Status: PENDING");

                } else {
                    con.rollback();
                    System.out.println("Report submission failed!");
                }
            }

        } catch (Exception e) {
            System.out.println("Unable to submit report.");
            e.printStackTrace();
        }
    }
}