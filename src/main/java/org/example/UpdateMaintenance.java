package org.example;

import java.sql.*;
import java.util.Scanner;

public class UpdateMaintenance {

    public static void updateStatus(Scanner sc) {

        System.out.print("Enter Maintenance ID: ");
        int maintenanceId = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter New Status (IN_PROGRESS/RESOLVED): ");
        String status = sc.nextLine().trim().toUpperCase();

        if (!status.equals("IN_PROGRESS") &&
                !status.equals("RESOLVED")) {
            System.out.println("Invalid status!");
            return;
        }

        String findSql =
                "SELECT machine_id FROM maintenance WHERE maintenance_id = ?";

        String updateSql =
                "UPDATE maintenance SET maintenance_status = ?, " +
                        "resolved_date = ? WHERE maintenance_id = ?";

        String machineSql =
                "UPDATE machines SET status = 'AVAILABLE' " +
                        "WHERE machine_id = ? AND NOT EXISTS (" +
                        "SELECT 1 FROM maintenance " +
                        "WHERE machine_id = ? AND maintenance_id <> ? " +
                        "AND maintenance_status IN ('PENDING', 'IN_PROGRESS'))";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                int machineId;

                // Find the machine connected to this report
                try (PreparedStatement findPs =
                             con.prepareStatement(findSql)) {

                    findPs.setInt(1, maintenanceId);

                    try (ResultSet rs = findPs.executeQuery()) {

                        if (!rs.next()) {
                            System.out.println("Maintenance ID not found!");
                            con.rollback();
                            return;
                        }

                        machineId = rs.getInt("machine_id");
                    }
                }

                // Update maintenance status
                try (PreparedStatement ps =
                             con.prepareStatement(updateSql)) {

                    ps.setString(1, status);

                    if (status.equals("RESOLVED")) {
                        ps.setTimestamp(2,
                                new Timestamp(System.currentTimeMillis()));
                    } else {
                        ps.setNull(2, Types.TIMESTAMP);
                    }

                    ps.setInt(3, maintenanceId);
                    ps.executeUpdate();
                }

                // Make machine available only when no other
                // unresolved maintenance reports exist
                if (status.equals("RESOLVED")) {

                    try (PreparedStatement machinePs =
                                 con.prepareStatement(machineSql)) {

                        machinePs.setInt(1, machineId);
                        machinePs.setInt(2, machineId);
                        machinePs.setInt(3, maintenanceId);

                        machinePs.executeUpdate();
                    }
                }

                con.commit();

                System.out.println("Maintenance Status Updated!");

                if (status.equals("RESOLVED")) {
                    System.out.println(
                            "Machine availability checked successfully.");
                }

            } catch (Exception e) {
                con.rollback();
                throw e;
            }

        } catch (Exception e) {
            System.out.println("Unable to update status.");
            e.printStackTrace();
        }
    }
}