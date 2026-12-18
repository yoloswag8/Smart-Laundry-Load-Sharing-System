package org.example;

import java.sql.*;
import java.util.Scanner;

public class StartWashing {

    public static void startWashing(Scanner sc) {

        // Check whether user is logged in
        if (!AccessControl.requireLogin()) {
            return;
        }

        int userId = UserSession.getUserId();

        System.out.println("\n===== START WASHING =====");

        try (Connection con = DBConnection.getConnection()) {

            // First check whether the user has a booking
            String checkSql =
                    "SELECT token_number FROM bookings " +
                            "WHERE user_id = ? AND booking_status = 'BOOKED'";

            try (PreparedStatement checkPs =
                         con.prepareStatement(checkSql)) {

                checkPs.setInt(1, userId);

                try (ResultSet rs = checkPs.executeQuery()) {

                    if (!rs.next()) {
                        System.out.println(
                                "You have not booked any washing machine.");
                        System.out.println(
                                "Please book a machine first!");
                        return;
                    }
                }
            }

            // Ask for token only if a booking exists
            System.out.println("Your booking is available.");
            System.out.print("Enter your booking token number: ");

            String token = sc.nextLine().trim();

            if (token.isEmpty()) {
                System.out.println("Token number cannot be empty!");
                return;
            }

            String updateSql =
                    "UPDATE bookings SET booking_status = 'IN_PROGRESS', " +
                            "start_time = NOW() " +
                            "WHERE token_number = ? " +
                            "AND user_id = ? " +
                            "AND booking_status = 'BOOKED'";

            try (PreparedStatement ps =
                         con.prepareStatement(updateSql)) {

                ps.setString(1, token);
                ps.setInt(2, userId);

                int result = ps.executeUpdate();

                if (result > 0) {
                    System.out.println("Washing Started Successfully!");
                } else {
                    System.out.println(
                            "Invalid token or booking not available!");
                }
            }

        } catch (Exception e) {
            System.out.println("Unable to start washing.");
            e.printStackTrace();
        }
    }
}