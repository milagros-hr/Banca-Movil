package com.atmsystem.services;

import com.atmsystem.db.DatabaseConnection;
import com.atmsystem.models.User;

import java.sql.*;

public class AuthService {

    // Login: trae desde DB y compara password
    public User login(String username, String password) {
        String sql = "SELECT username, password, account_number, balance FROM users WHERE username = ?";

        try (Connection con = DatabaseConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String stored = rs.getString("password");
                    if (stored.equals(password)) { // Plano por ahora
                        return new User(
                                rs.getString("username"),
                                stored,
                                rs.getString("account_number"),
                                rs.getBigDecimal("balance").doubleValue()
                        );
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null; // usuario o contraseña incorrectos
    }
}
