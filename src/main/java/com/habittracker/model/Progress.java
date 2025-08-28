package com.habittracker.model;

import java.sql.Date;

public class Progress {
    private int progressId;
    private int habitId;
    private Date date;
    private boolean status;

    public Progress(int progressId, int habitId, Date date, boolean status) {
        this.progressId = progressId;
        this.habitId = habitId;
        this.date = date;
        this.status = status;
    }

    public int getProgressId() { return progressId; }
    public int getHabitId() { return habitId; }
    public Date getDate() { return date; }
    public boolean isStatus() { return status; }
}
