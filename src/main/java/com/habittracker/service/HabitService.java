package com.habittracker.service;

import com.habittracker.dao.HabitDAO;
import com.habittracker.dao.ProgressDAO;
import com.habittracker.model.Habit;
import com.habittracker.model.Progress;

import java.sql.Date;
import java.util.List;

public class HabitService {
    private final HabitDAO habitDAO = new HabitDAO();
    private final ProgressDAO progressDAO = new ProgressDAO();

    public void addHabit(int userId, String name, String type, int goal) {
        habitDAO.addHabit(userId, name, type, goal);
    }

    public List<Habit> getHabits(int userId) {
        return habitDAO.getHabits(userId);
    }

    public Habit getHabitById(int habitId) {
        return habitDAO.getHabitById(habitId);
    }

    public void markHabit(int habitId, boolean status, Date date) {
        progressDAO.markProgress(habitId, date, status);
    }

    public List<Progress> getProgressForHabit(int habitId) {
        return progressDAO.getProgressForHabit(habitId);
    }

    public double getSuccessRate(int habitId) {
        List<Progress> list = getProgressForHabit(habitId);
        if (list.isEmpty()) return 0.0;
        int total = list.size();
        int ok = 0;
        for (Progress p : list) if (p.isStatus()) ok++;
        return (double) ok / total;
    }

    public int getLongestStreak(int habitId) {
        List<Progress> list = getProgressForHabit(habitId);
        if (list.isEmpty()) return 0;
        int longest = 0;
        int current = 0;
        java.sql.Date prev = null;
        for (Progress p : list) {
            if (!p.isStatus()) {
                current = 0;
                prev = null;
                continue;
            }
            java.sql.Date curDate = p.getDate();
            if (prev == null) {
                current = 1;
            } else {
                long diff = (curDate.getTime() - prev.getTime()) / (1000L * 60 * 60 * 24);
                if (diff == 1) {
                    current++;
                } else {
                    current = 1;
                }
            }
            if (current > longest) longest = current;
            prev = curDate;
        }
        return longest;
    }

    public boolean deleteHabit(int habitId) {
        return habitDAO.deleteHabit(habitId);
    }
}
