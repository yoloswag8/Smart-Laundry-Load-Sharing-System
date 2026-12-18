package org.example;

import java.sql.*;
import java.util.Scanner;

public class AddMachine {

    public static void addMachine(Scanner sc) {

        // Only admin can add machines
        if (!AccessControl.requireAdmin()) {
            return;
        }

        System.out.println("\n===== ADD WASHING MACHINE =====");

        System.out.print("Enter Machine Name: ");
        String machineName = sc.nextLine();

        System.out.print("Enter Machine Location: ");
        String location = sc.nextLine();

        String sql =
                "INSERT INTO machines " +
                        "(machine_name, status, location) " +
                        "VALUES (?, 'AVAILABLE', ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, machineName);
            ps.setString(2, location);

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println("Machine Added Successfully!");
                System.out.println("Machine Status: AVAILABLE");
            } else {
                System.out.println("Unable to Add Machine!");
            }

        } catch (Exception e) {
            System.out.println("Machine Addition Failed!");
            e.printStackTrace();
        }
    }
}