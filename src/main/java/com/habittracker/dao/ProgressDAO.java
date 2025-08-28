package com.habittracker.dao;

import com.habittracker.model.Progress;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProgressDAO {
    private final Connection conn = DBConnection.getConnection();

    public void markProgress(int habitId, Date date, boolean status) {
        try {
            PreparedStatement check = conn.prepareStatement("SELECT progress_id FROM progress WHERE habit_id = ? AND date = ?");
            check.setInt(1, habitId);
            check.setDate(2, date);
            ResultSet rs = check.executeQuery();
            if (rs.next()) {
                int pid = rs.getInt("progress_id");
                PreparedStatement upd = conn.prepareStatement("UPDATE progress SET status = ? WHERE progress_id = ?");
                upd.setBoolean(1, status);
                upd.setInt(2, pid);
                upd.executeUpdate();
            } else {
                PreparedStatement stmt = conn.prepareStatement("INSERT INTO progress(habit_id, date, status) VALUES(?, ?, ?)");
                stmt.setInt(1, habitId);
                stmt.setDate(2, date);
                stmt.setBoolean(3, status);
                stmt.executeUpdate();
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    public List<Progress> getProgressForHabit(int habitId) {
        List<Progress> list = new ArrayList<>();
        try {
            PreparedStatement stmt = conn.prepareStatement("SELECT * FROM progress WHERE habit_id = ? ORDER BY date ASC");
            stmt.setInt(1, habitId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new Progress(
                        rs.getInt("progress_id"),
                        rs.getInt("habit_id"),
                        rs.getDate("date"),
                        rs.getBoolean("status")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }
}
