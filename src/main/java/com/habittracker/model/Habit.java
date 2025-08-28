package com.habittracker.model;

public class Habit {
    private int habitId;
    private int userId;
    private String habitName;
    private String habitType;
    private int goal;

    public Habit(int habitId, int userId, String habitName, String habitType, int goal) {
        this.habitId = habitId;
        this.userId = userId;
        this.habitName = habitName;
        this.habitType = habitType;
        this.goal = goal;
    }

    public int getHabitId() { return habitId; }
    public int getUserId() { return userId; }
    public String getHabitName() { return habitName; }
    public String getHabitType() { return habitType; }
    public int getGoal() { return goal; }

    public void setHabitName(String habitName) { this.habitName = habitName; }
    public void setHabitType(String habitType) { this.habitType = habitType; }
    public void setGoal(int goal) { this.goal = goal; }
}
