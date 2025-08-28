package com.habittracker.dao;

import com.habittracker.model.Habit;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HabitDAO {
    private final Connection conn = DBConnection.getConnection();

    public Habit addHabit(int userId, String name, String type, int goal) {
        try {
            PreparedStatement stmt = conn.prepareStatement(
                    "INSERT INTO habits(user_id, habit_name, habit_type, goal) VALUES(?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS);
            stmt.setInt(1, userId);
            stmt.setString(2, name);
            stmt.setString(3, type);
            stmt.setInt(4, goal);
            int affected = stmt.executeUpdate();
            if (affected == 0) return null;
            ResultSet gk = stmt.getGeneratedKeys();
            if (gk.next()) {
                return new Habit(gk.getInt(1), userId, name, type, goal);
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public List<Habit> getHabits(int userId) {
        List<Habit> list = new ArrayList<>();
        try {
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM habits WHERE user_id = ?");
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new Habit(
                        rs.getInt("habit_id"),
                        rs.getInt("user_id"),
                        rs.getString("habit_name"),
                        rs.getString("habit_type"),
                        rs.getInt("goal")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    public Habit getHabitById(int habitId) {
        try {
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM habits WHERE habit_id = ?");
            stmt.setInt(1, habitId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Habit(
                        rs.getInt("habit_id"),
                        rs.getInt("user_id"),
                        rs.getString("habit_name"),
                        rs.getString("habit_type"),
                        rs.getInt("goal")
                );
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public boolean deleteHabit(int habitId) {
        try {
            PreparedStatement stmt = conn.prepareStatement("DELETE FROM habits WHERE habit_id = ?");
            stmt.setInt(1, habitId);
            int a = stmt.executeUpdate();
            return a > 0;
        } catch (Exception e) { e.printStackTrace(); }
        return false;
    }
}
