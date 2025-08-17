package com.reminder.ui;

import com.reminder.db.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.Calendar;

public class ReminderUI extends JFrame {

    private JTextField txtMedicine, txtTime;
    private JButton btnSave, btnRefresh;
    private JTable table;
    private DefaultTableModel tableModel;

    public ReminderUI() {
        setTitle("Medicine Reminder");
        setSize(500, 400);
        setLayout(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel lblMedicine = new JLabel("Medicine Name:");
        lblMedicine.setBounds(20, 20, 120, 25);
        add(lblMedicine);

        txtMedicine = new JTextField();
        txtMedicine.setBounds(150, 20, 150, 25);
        add(txtMedicine);

        JLabel lblTime = new JLabel("Time (HH:MM:SS):");
        lblTime.setBounds(20, 60, 120, 25);
        add(lblTime);

        txtTime = new JTextField();
        txtTime.setBounds(150, 60, 150, 25);
        add(txtTime);

        btnSave = new JButton("Set Reminder");
        btnSave.setBounds(320, 20, 140, 30);
        add(btnSave);

        btnRefresh = new JButton("Refresh List");
        btnRefresh.setBounds(320, 60, 140, 30);
        add(btnRefresh);

        // Table for showing reminders
        tableModel = new DefaultTableModel(new String[]{"ID", "Medicine Name", "Reminder Time"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Table data non-editable directly
            }
        };
        table = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(20, 110, 440, 230);
        add(scrollPane);

        btnSave.addActionListener(e -> saveReminder());
        btnRefresh.addActionListener(e -> loadReminders());

        loadReminders(); // Load reminders on startup
    }

    private void saveReminder() {
        String medicine = txtMedicine.getText().trim();
        String time = txtTime.getText().trim();

        if (medicine.isEmpty() || time.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill both fields!");
            return;
        }

        String[] parts = time.split(":");
        if (parts.length != 3) {
            JOptionPane.showMessageDialog(this, "Invalid time format! Use HH:MM:SS");
            return;
        }

        int hh, mm, ss;
        try {
            hh = Integer.parseInt(parts[0]);
            mm = Integer.parseInt(parts[1]);
            ss = Integer.parseInt(parts[2]);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Time must be numeric!");
            return;
        }

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO reminders (medicine_name, reminder_time) VALUES (?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, medicine);
            stmt.setString(2, time);
            stmt.executeUpdate();

            JOptionPane.showMessageDialog(this, "Reminder saved!");

            // Schedule Timer same as before
            Calendar cal = Calendar.getInstance();
            cal.set(Calendar.HOUR_OF_DAY, hh);
            cal.set(Calendar.MINUTE, mm);
            cal.set(Calendar.SECOND, ss);

            long delay = cal.getTimeInMillis() - System.currentTimeMillis();
            if (delay < 0) {
                JOptionPane.showMessageDialog(this, "Time already passed!");
                return;
            }

            new java.util.Timer().schedule(new java.util.TimerTask() {
                public void run() {
                    JOptionPane.showMessageDialog(null, "Time to take medicine: " + medicine);
                }
            }, delay);

            loadReminders(); // Refresh the table after insert

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database error: " + ex.getMessage());
        }
    }

    private void loadReminders() {
        tableModel.setRowCount(0); // Clear existing rows

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM reminders ORDER BY reminder_time";
            PreparedStatement stmt = conn.prepareStatement(sql);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                String medicineName = rs.getString("medicine_name");
                Time reminderTime = rs.getTime("reminder_time");

                tableModel.addRow(new Object[]{id, medicineName, reminderTime.toString()});
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Failed to load reminders: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new ReminderUI().setVisible(true));
    }
}
