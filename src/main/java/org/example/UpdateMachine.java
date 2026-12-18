package org.example;

import java.sql.*;
import java.util.Scanner;

public class UpdateMachine {

    public static void updateMachine(Scanner sc) {

        if (!AccessControl.requireAdmin()) {
            return;
        }

        System.out.println("\n===== UPDATE MACHINE =====");

        System.out.print("Enter Machine ID: ");
        String input = sc.nextLine();

        int machineId;

        try {
            machineId = Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid Machine ID! Enter numbers only.");
            return;
        }

        System.out.print("Enter New Machine Name: ");
        String machineName = sc.nextLine();

        System.out.print("Enter New Location: ");
        String location = sc.nextLine();

        String sql = "UPDATE machines SET machine_name = ?, location = ? "
                + "WHERE machine_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, machineName);
            ps.setString(2, location);
            ps.setInt(3, machineId);

            int result = ps.executeUpdate();

            if (result > 0) {
                System.out.println("Machine Updated Successfully!");
            } else {
                System.out.println("Machine ID Not Found!");
            }

        } catch (Exception e) {
            System.out.println("Machine Update Failed!");
            e.printStackTrace();
        }
    }
}