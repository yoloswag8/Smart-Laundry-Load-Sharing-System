package org.example;

import java.sql.*;
import java.util.Scanner;

public class DeleteMachine {

    public static void deleteMachine(Scanner sc) {

        // Only admin can delete machines
        if (!AccessControl.requireAdmin()) {
            return;
        }

        System.out.println("\n===== DELETE MACHINE =====");

        System.out.print("Enter Machine ID: ");
        int machineId = sc.nextInt();
        sc.nextLine();

        String checkSql =
                "SELECT status FROM machines WHERE machine_id = ?";

        String deleteSql =
                "DELETE FROM machines WHERE machine_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            try (PreparedStatement check =
                         con.prepareStatement(checkSql)) {

                check.setInt(1, machineId);

                try (ResultSet rs = check.executeQuery()) {

                    if (!rs.next()) {
                        System.out.println("Machine ID Not Found!");
                        return;
                    }

                    String status = rs.getString("status");

                    if (!"AVAILABLE".equalsIgnoreCase(status)) {
                        System.out.println(
                                "Cannot delete a machine that is booked or under maintenance!");
                        return;
                    }
                }
            }

            try (PreparedStatement delete =
                         con.prepareStatement(deleteSql)) {

                delete.setInt(1, machineId);

                int result = delete.executeUpdate();

                if (result > 0) {
                    System.out.println("Machine Deleted Successfully!");
                } else {
                    System.out.println("Machine Deletion Failed!");
                }
            }

        } catch (SQLIntegrityConstraintViolationException e) {
            System.out.println(
                    "Cannot delete this machine because booking or maintenance records exist.");
        } catch (Exception e) {
            System.out.println("Machine Deletion Failed!");
            e.printStackTrace();
        }
    }
}