package com.habittracker.ui;

import com.habittracker.dao.UserDAO;
import com.habittracker.model.User;
import com.habittracker.model.Habit;
import com.habittracker.model.Progress;
import com.habittracker.service.HabitService;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private final UserDAO userDAO = new UserDAO();
    private final HabitService habitService = new HabitService();
    private User currentUser = null;
    private final Scanner sc = new Scanner(System.in);
    private final DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public void start() {
        System.out.println("==== Smart Habit Tracker ====");
        while (true) {
            System.out.println("\nMain menu:\n1. Register\n2. Login\n3. Exit");
            System.out.print("Choose: ");
            String choice = sc.nextLine().trim();
            switch (choice) {
                case "1": register(); break;
                case "2": login(); break;
                case "3":
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option");
            }
        }
    }

    private void register() {
        System.out.print("Enter username: ");
        String u = sc.nextLine().trim();
        System.out.print("Enter password: ");
        String p = sc.nextLine().trim();
        User created = userDAO.register(u, p);
        if (created != null) {
            System.out.println("Registered successfully. You can login now.");
        } else {
            System.out.println("Registration failed — username may already exist.");
        }
    }

    private void login() {
        System.out.print("Enter username: ");
        String u = sc.nextLine().trim();
        System.out.print("Enter password: ");
        String p = sc.nextLine().trim();
        User user = userDAO.login(u, p);
        if (user != null) {
            currentUser = user;
            System.out.println("Login successful! Welcome, " + user.getUsername());
            dashboard();
        } else {
            System.out.println("Invalid credentials.");
        }
    }

    private void dashboard() {
        while (true) {
            System.out.println("\n--- Dashboard ---");
            System.out.println("1. Add Habit\n2. View Habits\n3. View Habit Details & Analytics\n4. Mark Habit Progress\n5. Delete Habit\n6. Logout");
            System.out.print("Choose: ");
            String c = sc.nextLine().trim();
            switch (c) {
                case "1": addHabit(); break;
                case "2": viewHabits(); break;
                case "3": viewHabitDetails(); break;
                case "4": markHabitProgress(); break;
                case "5": deleteHabit(); break;
                case "6": currentUser = null; System.out.println("Logged out."); return;
                default: System.out.println("Invalid option");
            }
        }
    }

    private void addHabit() {
        System.out.print("Habit name: ");
        String name = sc.nextLine().trim();
        System.out.print("Habit type (daily/weekly) [daily]: ");
        String type = sc.nextLine().trim();
        if (type.isEmpty()) type = "daily";
        System.out.print("Goal (numeric, default 1): ");
        String g = sc.nextLine().trim();
        int goal = 1;
        try { if (!g.isEmpty()) goal = Integer.parseInt(g); } catch (NumberFormatException ex) { goal = 1; }
        habitService.addHabit(currentUser.getUserId(), name, type, goal);
        System.out.println("Habit added!");
    }

    private void viewHabits() {
        List<Habit> habits = habitService.getHabits(currentUser.getUserId());
        if (habits.isEmpty()) {
            System.out.println("No habits found.");
            return;
        }
        System.out.println("Your habits:");
        for (Habit h : habits) {
            System.out.printf("%d | %s | %s | Goal: %d%n", h.getHabitId(), h.getHabitName(), h.getHabitType(), h.getGoal());
        }
    }

    private void viewHabitDetails() {
        System.out.print("Enter habit ID: ");
        String s = sc.nextLine().trim();
        int id;
        try { id = Integer.parseInt(s); } catch (NumberFormatException ex) { System.out.println("Invalid id"); return; }

        Habit h = habitService.getHabitById(id);
        if (h == null || h.getUserId() != currentUser.getUserId()) {
            System.out.println("Habit not found or not owned by you.");
            return;
        }

        System.out.println("Habit: " + h.getHabitName() + " (" + h.getHabitType() + ")");
        List<Progress> history = habitService.getProgressForHabit(id);
        if (history.isEmpty()) {
            System.out.println("No progress recorded yet.");
        } else {
            System.out.println("Date       | Completed");
            for (Progress p : history) {
                System.out.printf("%s | %s%n", p.getDate().toString(), p.isStatus());
            }
        }

        double success = habitService.getSuccessRate(id);
        int longest = habitService.getLongestStreak(id);
        System.out.printf("Success rate: %.2f%%%n", success * 100);
        System.out.println("Longest streak: " + longest + " days");
    }

    private void markHabitProgress() {
        System.out.print("Enter habit ID to mark: ");
        String sid = sc.nextLine().trim();
        int id;
        try { id = Integer.parseInt(sid); } catch (NumberFormatException ex) { System.out.println("Invalid id"); return; }

        Habit h = habitService.getHabitById(id);
        if (h == null || h.getUserId() != currentUser.getUserId()) {
            System.out.println("Habit not found or not owned by you.");
            return;
        }

        System.out.print("Enter date (YYYY-MM-DD) or press Enter for today: ");
        String dateInput = sc.nextLine().trim();
        Date date;
        if (dateInput.isEmpty()) {
            date = Date.valueOf(LocalDate.now());
        } else {
            try {
                LocalDate ld = LocalDate.parse(dateInput, dtf);
                date = Date.valueOf(ld);
            } catch (Exception ex) {
                System.out.println("Invalid date format.");
                return;
            }
        }

        System.out.print("Completed? (true/false): ");
        String st = sc.nextLine().trim();
        boolean status = Boolean.parseBoolean(st);
        habitService.markHabit(id, status, date);
        System.out.println("Progress saved for " + date.toString());
    }

    private void deleteHabit() {
        System.out.print("Enter habit ID to delete: ");
        String s = sc.nextLine().trim();
        int id;
        try { id = Integer.parseInt(s); } catch (NumberFormatException ex) { System.out.println("Invalid id"); return; }
        Habit h = habitService.getHabitById(id);
        if (h == null || h.getUserId() != currentUser.getUserId()) {
            System.out.println("Habit not found or not owned by you.");
            return;
        }
        boolean ok = habitService.deleteHabit(id);
        System.out.println(ok ? "Habit deleted." : "Delete failed.");
    }
}
