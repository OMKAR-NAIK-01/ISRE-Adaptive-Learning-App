package ui;

import model.Student;
import model.Teacher;
import model.User;
import storage.DataHandler;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;

public class LoginScreen extends JPanel {

    private MainFrame mainFrame;

    public LoginScreen(MainFrame mainFrame) {
        this.mainFrame = mainFrame;
        setLayout(new GridBagLayout()); // Centers everything nicely
        setBackground(new Color(248, 250, 252));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // UI Components
        JLabel titleLabel = new JLabel("ISRE Login");
        titleLabel.putClientProperty("FlatLaf.styleClass", "h1"); // FlatLaf native h1 style
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setForeground(new Color(15, 23, 42));

        JLabel userLabel = new JLabel("Username:");
        userLabel.putClientProperty("FlatLaf.styleClass", "semibold");
        userLabel.setForeground(Color.DARK_GRAY);
        JTextField userField = new JTextField(15);
        userField.setBackground(Color.WHITE);
        userField.setForeground(Color.DARK_GRAY);
        userField.putClientProperty("JTextField.placeholderText", "Enter your username");

        JLabel passLabel = new JLabel("Password:");
        passLabel.putClientProperty("FlatLaf.styleClass", "semibold");
        passLabel.setForeground(Color.DARK_GRAY);
        JPasswordField passField = new JPasswordField(15);
        passField.setBackground(Color.WHITE);
        passField.setForeground(Color.DARK_GRAY);
        passField.putClientProperty("JTextField.placeholderText", "Enter your password");

        JButton loginButton = new JButton("Login");
        loginButton.putClientProperty("JButton.buttonType", "default"); // FlatLaf accent color

        JButton registerButton = new JButton("Register");
        registerButton.putClientProperty("JButton.buttonType", "outlined"); // Outlined secondary button

        JCheckBox teacherCheckBox = new JCheckBox("Register as Teacher");
        teacherCheckBox.setOpaque(false);
        teacherCheckBox.setForeground(Color.DARK_GRAY);

        // Layout placement
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(titleLabel, gbc);

        gbc.gridy = 1;
        gbc.gridwidth = 1;
        add(userLabel, gbc);
        gbc.gridx = 1;
        add(userField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        add(passLabel, gbc);
        gbc.gridx = 1;
        add(passField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        add(teacherCheckBox, gbc);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setOpaque(false);
        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        add(buttonPanel, gbc);

        // --- Button Actions ---

        loginButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = userField.getText();
                String password = new String(passField.getPassword());
                Map<String, User> db = mainFrame.getDatabase();

                if (db.containsKey(username) && db.get(username).authenticate(password)) {
                    User currentUser = db.get(username);
                    mainFrame.setLoggedInUser(currentUser);
                    JOptionPane.showMessageDialog(LoginScreen.this, "Welcome back, " + username + "!");

                    // POLYMORPHIC ROUTING!
                    if (currentUser.getRole().equals("TEACHER")) {
                        // Find the teacher dashboard component and refresh it!
                        for (Component comp : mainFrame.getContentPane().getComponents()) {
                            if (comp instanceof JPanel) {
                                for (Component innerComp : ((JPanel)comp).getComponents()) {
                                    if (innerComp instanceof TeacherDashboard) {
                                        ((TeacherDashboard)innerComp).refreshClassroomDropdown();
                                    }
                                }
                            }
                        }
                        mainFrame.navigateTo("TEACHER_DASHBOARD"); 
                    } else {
                        // NEW: Refresh the Student Dashboard too!
                        for (Component comp : mainFrame.getContentPane().getComponents()) {
                            if (comp instanceof JPanel) {
                                for (Component innerComp : ((JPanel)comp).getComponents()) {
                                    if (innerComp instanceof DashboardScreen) {
                                        ((DashboardScreen)innerComp).refreshClassroomDropdown();
                                    }
                                }
                            }
                        }
                        mainFrame.navigateTo("DASHBOARD");
                    }
                } else {
                    JOptionPane.showMessageDialog(LoginScreen.this, "Invalid credentials!", "Error",
                            JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        registerButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                String username = userField.getText();
                String password = new String(passField.getPassword());
                Map<String, User> db = mainFrame.getDatabase();

                if (username.isEmpty() || password.isEmpty()) {
                    JOptionPane.showMessageDialog(LoginScreen.this, "Fields cannot be empty.");
                    return;
                }
                if (db.containsKey(username)) {
                    JOptionPane.showMessageDialog(LoginScreen.this, "Username already exists.");
                } else {
                    User newUser;
                    if (teacherCheckBox.isSelected()) {
                        newUser = new Teacher(username, password, "General");
                    } else {
                        newUser = new Student(username, password);
                    }
                    db.put(username, newUser);
                    DataHandler.saveUsers(db);
                    JOptionPane.showMessageDialog(LoginScreen.this, "Registration Successful! You can now login.");
                }
            }
        });
    }
}