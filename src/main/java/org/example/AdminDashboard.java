package org.example;

import java.sql.*;

public class AdminDashboard {

    public static void showDashboard() {

        // Only admin can access dashboard
        if (!AccessControl.requireAdmin()) {
            return;
        }

        String[] labels = {
                "Total Registered Users",
                "Total Washing Machines",
                "Available Machines",
                "Booked Machines",
                "Machines Under Maintenance",
                "Total Bookings",
                "Completed Bookings",
                "Pending Maintenance Reports"
        };

        String[] queries = {
                "SELECT COUNT(*) FROM users",
                "SELECT COUNT(*) FROM machines",
                "SELECT COUNT(*) FROM machines WHERE status = 'AVAILABLE'",
                "SELECT COUNT(*) FROM machines WHERE status = 'BOOKED'",
                "SELECT COUNT(*) FROM machines WHERE status = 'MAINTENANCE'",
                "SELECT COUNT(*) FROM bookings",
                "SELECT COUNT(*) FROM bookings WHERE booking_status = 'COMPLETED'",
                "SELECT COUNT(*) FROM maintenance WHERE maintenance_status = 'PENDING'"
        };

        System.out.println("\n===== ADMIN DASHBOARD =====");

        try (Connection con = DBConnection.getConnection()) {

            for (int i = 0; i < queries.length; i++) {

                try (Statement st = con.createStatement();
                     ResultSet rs = st.executeQuery(queries[i])) {

                    if (rs.next()) {
                        System.out.println(labels[i] + ": " + rs.getInt(1));
                    }
                }
            }

        } catch (Exception e) {
            System.out.println("Unable to load Admin Dashboard.");
            e.printStackTrace();
        }

        System.out.println("===========================\n");
    }
}