package org.example;

import java.sql.*;

public class ViewMaintenance {

    public static void viewReports() {

        String sql =
                "SELECT maintenance_id, machine_id, " +
                        "issue_description, reported_date, " +
                        "maintenance_status, resolved_date " +
                        "FROM maintenance ORDER BY maintenance_id DESC";

        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            System.out.println("===== MAINTENANCE REPORTS =====");

            while (rs.next()) {

                System.out.println("Report ID: " +
                        rs.getInt("maintenance_id"));

                System.out.println("Machine ID: " +
                        rs.getInt("machine_id"));

                System.out.println("Problem: " +
                        rs.getString("issue_description"));

                System.out.println("Reported Date: " +
                        rs.getTimestamp("reported_date"));

                System.out.println("Status: " +
                        rs.getString("maintenance_status"));

                System.out.println("Resolved Date: " +
                        rs.getTimestamp("resolved_date"));

                System.out.println("-----------------------------");
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Unable to view reports.");
            e.printStackTrace();
        }
    }
}