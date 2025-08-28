package com.habittracker.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

import com.habittracker.dao.DBConnection;
import com.habittracker.dao.PasswordUtils;
import com.habittracker.model.User;

public class UserDAO {
    private final Connection conn = DBConnection.getConnection();

    public User register(String username, String password) {
        try {
            PreparedStatement check = conn.prepareStatement("SELECT user_id FROM users WHERE username = ?");
            check.setString(1, username);
            ResultSet r = check.executeQuery();
            if (r.next()) {
                return null; // already exists
            }

            String hashed = PasswordUtils.hashPassword(password);
            PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO users(username, password) VALUES(?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            stmt.setString(1, username);
            stmt.setString(2, hashed);
            int affected = stmt.executeUpdate();
            if (affected == 0) return null;
            ResultSet gk = stmt.getGeneratedKeys();
            if (gk.next()) {
                int id = gk.getInt(1);
                return new User(id, username, null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public User login(String username, String password) {
        try {
            PreparedStatement stmt = conn.prepareStatement("SELECT user_id, password FROM users WHERE username = ?");
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String stored = rs.getString("password");
                if (PasswordUtils.verifyPassword(password, stored)) {
                    return new User(rs.getInt("user_id"), username, null);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
