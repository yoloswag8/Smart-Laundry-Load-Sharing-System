package org.example;

import java.sql.*;

public class TokenGenerator {

    public static String generateToken(Connection con)
            throws SQLException {

        String sql = "INSERT INTO token_sequence VALUES ()";

        try (PreparedStatement ps = con.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {

                if (rs.next()) {
                    int number = rs.getInt(1);

                    return String.format("L%04d", number);
                }
            }
        }

        throw new SQLException("Unable to generate token");
    }
}