package org.example;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MachineAvailability {

    public static void viewMachines() {

        String sql = "SELECT machine_id, machine_name, status, location FROM machines";

        try {
            Connection con = DBConnection.getConnection();

            PreparedStatement ps = con.prepareStatement(sql);

            ResultSet rs = ps.executeQuery();

            System.out.println("===== MACHINE AVAILABILITY =====");

            while (rs.next()) {
                System.out.println("Machine ID: " + rs.getInt("machine_id"));
                System.out.println("Machine Name: " + rs.getString("machine_name"));
                System.out.println("Status: " + rs.getString("status"));
                System.out.println("Location: " + rs.getString("location"));
                System.out.println("------------------------------");
            }

            rs.close();
            ps.close();
            con.close();

        } catch (Exception e) {
            System.out.println("Unable to load machines.");
            e.printStackTrace();
        }
    }
}