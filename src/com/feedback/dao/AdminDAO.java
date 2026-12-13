package com.feedback.dao;

import com.feedback.model.Admin;
import com.feedback.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Authenticates administrators against the MySQL admins table.
 */
public class AdminDAO {

    public Admin authenticate(String username, String password) throws SQLException {
        String sql = "SELECT admin_id, username, full_name, role " +
                     "FROM admins WHERE username = ? AND password_hash = ?";
        String passwordHash = DBConnection.sha256(password);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            ps.setString(2, passwordHash);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Admin(
                            rs.getInt("admin_id"),
                            rs.getString("username"),
                            rs.getString("full_name"),
                            rs.getString("role")
                    );
                }
            }
        }
        return null;
    }
}
